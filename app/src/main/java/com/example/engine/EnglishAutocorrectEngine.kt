package com.example.engine

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.min

/**
 * Lightweight, 144Hz-safe English Autocorrect & Oxford Collocation Ranking Engine.
 * Uses:
 * 1. Curated Oxford Collocations Dictionary vocabulary + morphological inflection checks
 * 2. Precomputed 26x26 QWERTY key-proximity matrix from [KeyboardLayouts.qwertyKeyCenters]
 * 3. Weighted Damerau-Levenshtein edit distance (adjacent keys, doubled chars, transpositions)
 * 4. Collocation bigram boosting based on the previous word
 */
object EnglishAutocorrectEngine {

    private data class ScoredCandidate(
        val word: String,
        val editCost: Float,
        val score: Float
    )

    private val words: List<String> by lazy { EnglishDictionaryPack.orderedWords }

    private val wordRank: Map<String, Int> by lazy {
        HashMap<String, Int>(words.size * 2).apply {
            words.forEachIndexed { idx, w -> put(w, idx) }
        }
    }

    private val lengthBuckets: Map<Int, IntArray> by lazy {
        val grouped = HashMap<Int, MutableList<Int>>(24)
        words.forEachIndexed { idx, w ->
            grouped.getOrPut(w.length) { ArrayList(64) }.add(idx)
        }
        grouped.mapValues { (_, list) -> list.toIntArray() }
    }

    // 26 first-letter buckets so prefix matching skips ~95% of the dictionary per keystroke
    private val firstLetterBuckets: Array<IntArray> by lazy {
        val grouped = Array(26) { ArrayList<Int>(160) }
        words.forEachIndexed { idx, w ->
            if (w.isNotEmpty()) {
                val c = w[0] - 'a'
                if (c in 0..25) grouped[c].add(idx)
            }
        }
        Array(26) { i -> grouped[i].toIntArray() }
    }

    // 26x26 QWERTY substitution cost table (zero allocations at runtime)
    private val keySubCosts: FloatArray by lazy {
        FloatArray(26 * 26) { i ->
            val aIdx = i / 26
            val bIdx = i % 26
            if (aIdx == bIdx) {
                0f
            } else {
                val a = ('a'.code + aIdx).toChar()
                val b = ('a'.code + bIdx).toChar()
                val ca = KeyboardLayouts.qwertyKeyCenters[a]
                val cb = KeyboardLayouts.qwertyKeyCenters[b]
                if (ca == null || cb == null) {
                    1.15f
                } else {
                    val dx = ca.first - cb.first
                    // Scale row spacing (0.34f) to match key pitch (~0.105f)
                    val dy = (ca.second - cb.second) * 0.31f
                    val dist = hypot(dx, dy)
                    when {
                        dist <= 0.165f -> 0.58f + (dist * 0.6f)
                        dist <= 0.27f -> 0.92f
                        else -> 1.22f
                    }
                }
            }
        }
    }

    fun warmUp() {
        // Materialize lazy indices cleanly on background or idle startup
        wordRank.size
        lengthBuckets.size
        firstLetterBuckets.size
        keySubCosts.size
    }

    fun getCoreWords(): List<String> = words

    fun isValidWord(rawWord: String): Boolean {
        val clean = rawWord.trim()
        if (clean.isEmpty()) return false
        val lower = clean.lowercase()
        // Lowercase standalone "i" and known misspellings (e.g. "occured", "prefered") must still correct
        if (clean == "i") return false
        if (EnglishDictionaryPack.commonTypos.containsKey(lower)) return false
        if (wordRank.containsKey(lower)) return true
        return isKnownInflection(lower)
    }

    fun nextWordHints(
        previousWord: String,
        personalNextWords: List<String> = emptyList(),
        twoWordsAgo: String = "",
        limit: Int = 3
    ): List<String> {
        val prev = previousWord.trim().lowercase().trimEnd('.', ',', '!', '?', ';', ':')
        val prior = twoWordsAgo.trim().lowercase().trimEnd('.', ',', '!', '?', ';', ':')
        val triKey = if (prior.isNotEmpty() && prev.isNotEmpty()) "$prior $prev" else ""

        // Gather ranked sentence-continuity candidates: Trigrams -> Oxford Collocations -> Conversational Bigrams -> V1-V5 forms
        val continuity = LinkedHashSet<String>(16)
        if (triKey.isNotEmpty()) {
            EnglishVerbForms.trigramContinuity[triKey]?.let { continuity.addAll(it) }
        }
        EnglishDictionaryPack.collocations[prev]?.let { continuity.addAll(it) }
        EnglishVerbForms.conversationalBigrams[prev]?.let { continuity.addAll(it) }
        EnglishVerbForms.contextualVerbCandidates(prior, prev).forEach { continuity.add(it) }
        if (continuity.isEmpty()) {
            continuity.addAll(listOf("the", "I", "you", "and", "it"))
        }

        val grammarList = continuity.toList()
        val personalList = personalNextWords.filter { it.isNotBlank() }

        if (limit < 3) {
            val out = LinkedHashSet<String>(limit)
            grammarList.firstOrNull()?.let { out.add(it) }
            personalList.firstOrNull()?.let { out.add(it) }
            grammarList.forEach { if (out.size < limit) out.add(it) }
            return out.take(limit)
        }

        // Exact 3-slot semantic contract:
        // Slot 1: Best grammatically correct word for sentence continuity
        // Slot 2: What the user usually types next after that phrase/word
        // Slot 3: Smart complementary contextual pick
        val slot1 = grammarList.firstOrNull() ?: "the"
        val slot2 = personalList.firstOrNull { !it.equals(slot1, ignoreCase = true) }
            ?: grammarList.firstOrNull { !it.equals(slot1, ignoreCase = true) }
            ?: "I"
        val used = hashSetOf(slot1.lowercase(), slot2.lowercase())
        val slot3 = smartContextualPick(prior, prev, used, grammarList, personalList)

        return listOf(slot1, slot2, slot3)
    }

    private fun smartContextualPick(
        prior: String,
        prev: String,
        used: Set<String>,
        grammarList: List<String>,
        personalList: List<String>
    ): String {
        // Prefer a strong V1-V5 verb form or collocation/trigram distinct from Slots 1 & 2
        val verbPool = EnglishVerbForms.contextualVerbCandidates(prior, prev)
        verbPool.firstOrNull { it.lowercase() !in used }?.let { return it }
        grammarList.firstOrNull { it.lowercase() !in used }?.let { return it }
        personalList.firstOrNull { it.lowercase() !in used }?.let { return it }
        val defaults = listOf("that", "you", "it", "the", "and", "to", "for")
        return defaults.firstOrNull { it.lowercase() !in used } ?: "and"
    }

    fun suggest(
        currentWord: String,
        previousWord: String,
        userBoosts: Map<String, Int> = emptyMap(),
        personalNextWords: List<String> = emptyList(),
        autoCorrectEnabled: Boolean = true,
        twoWordsAgo: String = "",
        limit: Int = 3
    ): List<String> {
        val clean = currentWord.trim()
        if (clean.isEmpty()) {
            return nextWordHints(previousWord, personalNextWords, twoWordsAgo, limit)
        }

        val lower = clean.lowercase()
        val prevLower = previousWord.trim().lowercase().trimEnd('.', ',', '!', '?', ';', ':')
        val priorLower = twoWordsAgo.trim().lowercase().trimEnd('.', ',', '!', '?', ';', ':')
        val triKey = if (priorLower.isNotEmpty() && prevLower.isNotEmpty()) "$priorLower $prevLower" else ""

        val verbCandidates = EnglishVerbForms.contextualVerbCandidates(priorLower, prevLower)
        val continuitySet = HashSet<String>(16).apply {
            if (triKey.isNotEmpty()) EnglishVerbForms.trigramContinuity[triKey]?.let { addAll(it) }
            EnglishDictionaryPack.collocations[prevLower]?.let { addAll(it) }
            EnglishVerbForms.conversationalBigrams[prevLower]?.let { addAll(it) }
            addAll(verbCandidates)
        }

        val exactValid = isValidWord(clean)
        val fuzzyAllowed = autoCorrectEnabled &&
            clean.length >= 2 &&
            isAlphaCandidate(lower)
        val isTrustedCustomWord = !EnglishDictionaryPack.commonTypos.containsKey(lower) &&
            isTrustedCustom(clean, lower, userBoosts)

        // Slot 1 candidates: grammar/tense fix, typo correction, or best sentence-continuity prefix match
        val grammarPool = ArrayList<String>(8)
        var cachedCorrections: List<ScoredCandidate>? = null
        if (fuzzyAllowed) {
            val verbFix = EnglishVerbForms.suggestVerbFormFix(priorLower, prevLower, clean)
            if (verbFix != null) {
                grammarPool.add(preserveCase(clean, verbFix))
            }
            if (!exactValid && !isTrustedCustomWord) {
                val fastHit = EnglishDictionaryPack.commonTypos[lower]
                if (fastHit != null) {
                    grammarPool.add(preserveCase(clean, fastHit))
                }
                val corrections = findCorrections(lower, continuitySet, userBoosts, limit = limit)
                cachedCorrections = corrections
                for (i in 0 until min(2, corrections.size)) {
                    val cased = preserveCase(clean, corrections[i].word)
                    if (grammarPool.none { it.equals(cased, ignoreCase = true) }) {
                        grammarPool.add(cased)
                    }
                }
            }
        }

        // Fast prefix matching scoped strictly to the typed word's first-letter bucket
        val prefixMatches = ArrayList<Pair<String, Float>>(16)
        val firstIdx = lower[0] - 'a'
        if (firstIdx in 0..25) {
            val bucket = firstLetterBuckets[firstIdx]
            for (wordIdx in bucket) {
                val w = words[wordIdx]
                if (w.startsWith(lower) && w != lower) {
                    val collBonus = if (w in continuitySet) -450f else 0f
                    val lenBias = (w.length - lower.length) * 3.5f
                    prefixMatches.add(w to (wordIdx.toFloat() + collBonus + lenBias))
                    if (prefixMatches.size >= 24 && continuitySet.isEmpty()) break
                }
            }
        }
        if (prefixMatches.size > 1) {
            prefixMatches.sortBy { it.second }
        }
        for ((w, _) in prefixMatches) {
            val cased = preserveCase(clean, w)
            if (grammarPool.none { it.equals(cased, ignoreCase = true) }) {
                grammarPool.add(cased)
            }
            if (grammarPool.size >= 8) break
        }

        // Slot 2 candidates: user's personal vocabulary & learned phrases matching prefix
        val userPool = ArrayList<String>(4)
        for (p in personalNextWords) {
            if (p.lowercase().startsWith(lower) && !p.equals(clean, ignoreCase = true)) {
                userPool.add(p)
            }
        }
        if (userBoosts.isNotEmpty()) {
            val matchedBoosts = ArrayList<Map.Entry<String, Int>>(8)
            for (entry in userBoosts.entries) {
                val kLower = entry.key.lowercase()
                if (kLower.startsWith(lower) &&
                    kLower != lower &&
                    !EnglishDictionaryPack.commonTypos.containsKey(kLower)
                ) {
                    matchedBoosts.add(entry)
                }
            }
            if (matchedBoosts.size > 1) {
                matchedBoosts.sortByDescending { it.value }
            }
            for (i in 0 until min(3, matchedBoosts.size)) {
                val key = matchedBoosts[i].key
                if (userPool.none { it.equals(key, ignoreCase = true) }) {
                    userPool.add(key)
                }
            }
        }

        // Reuse cached fuzzy corrections or run ONCE only if candidates are still short
        val extraPool = ArrayList<String>(4)
        if (fuzzyAllowed) {
            val totalDistinct = grammarPool.size + userPool.size
            val corrections = cachedCorrections ?: if (totalDistinct < limit && !exactValid) {
                findCorrections(lower, continuitySet, userBoosts, limit = limit)
            } else {
                emptyList()
            }
            for (corr in corrections) {
                val cased = preserveCase(clean, corr.word)
                if (!cased.equals(clean, ignoreCase = true)) {
                    extraPool.add(cased)
                }
            }
        }

        val fallbackPool = ArrayList<String>(grammarPool.size + extraPool.size + userPool.size)
        fallbackPool.addAll(grammarPool)
        fallbackPool.addAll(extraPool)
        fallbackPool.addAll(userPool)

        val slot1 = grammarPool.firstOrNull()
            ?: extraPool.firstOrNull()
            ?: userPool.firstOrNull()
            ?: return emptyList()
        if (limit == 1) return listOf(slot1)

        val slot2 = userPool.firstOrNull { !it.equals(slot1, ignoreCase = true) }
            ?: grammarPool.firstOrNull { !it.equals(slot1, ignoreCase = true) }
            ?: extraPool.firstOrNull { !it.equals(slot1, ignoreCase = true) }
            ?: return listOf(slot1)
        if (limit == 2) return listOf(slot1, slot2)

        val s1Lower = slot1.lowercase()
        val s2Lower = slot2.lowercase()
        val slot3 = fallbackPool.firstOrNull {
            val wl = it.lowercase()
            wl != s1Lower && wl != s2Lower
        } ?: verbCandidates.firstOrNull {
            val wl = it.lowercase()
            wl.startsWith(lower) && wl != s1Lower && wl != s2Lower
        } ?: return listOf(slot1, slot2)

        return listOf(slot1, slot2, slot3)
    }

    private fun isTrustedCustom(clean: String, lower: String, userBoosts: Map<String, Int>): Boolean {
        if (userBoosts.isEmpty()) return false
        if ((userBoosts[clean] ?: 0) >= 3 || (userBoosts[lower] ?: 0) >= 3) return true
        for ((k, v) in userBoosts) {
            if (v >= 3 && k.equals(clean, ignoreCase = true)) return true
        }
        return false
    }

    /**
     * Returns an autocorrection replacement for [rawWord] when committed on space/punctuation,
     * or null if [rawWord] is already valid, ambiguous, suppressed, or outside edit budget.
     */
    fun autoCorrectOnCommit(
        rawWord: String,
        previousWord: String,
        userBoosts: Map<String, Int> = emptyMap(),
        undoneRawWords: Set<String> = emptySet(),
        twoWordsAgo: String = ""
    ): String? {
        if (rawWord.isEmpty()) return null
        if (rawWord == "i") return "I"

        if (rawWord.length < 2) return null
        // Preserve ALL-CAPS acronyms (e.g. OK, USA, API, FYI)
        if (rawWord.all { it.isUpperCase() }) return null

        val lower = rawWord.lowercase()
        if (lower in undoneRawWords) return null
        if (!isAlphaCandidate(lower)) return null

        // 1. Direct curated typo / shorthand / contraction hit ALWAYS takes priority
        //    (so an accidental past commit can never suppress fixing "tht", "yime", "teh", etc.)
        val fastHit = EnglishDictionaryPack.commonTypos[lower]
        if (fastHit != null) {
            val cased = preserveCase(rawWord, fastHit)
            return if (cased == rawWord) null else cased
        }

        // 2. Grammar verb-form fix (V1..V5) for clear auxiliary + wrong-tense mistakes
        //    (e.g. "have saw" -> "seen", "didn't went" -> "go", "am go" -> "going", "he go" -> "goes")
        val verbFix = EnglishVerbForms.suggestVerbFormFix(twoWordsAgo, previousWord, rawWord)
        if (verbFix != null) {
            val cased = preserveCase(rawWord, verbFix)
            return if (cased == rawWord) null else cased
        }

        // Do not overwrite known valid English words or frequently-used custom words (freq >= 3)
        if (isValidWord(rawWord)) return null
        if (isTrustedCustom(rawWord, lower, userBoosts)) {
            return null
        }

        // 3. Weighted Damerau-Levenshtein + QWERTY proximity + missing-vowel + collocation scoring
        val prevLower = previousWord.trim().lowercase().trimEnd('.', ',', '!', '?', ';', ':')
        val priorLower = twoWordsAgo.trim().lowercase().trimEnd('.', ',', '!', '?', ';', ':')
        val triKey = if (priorLower.isNotEmpty() && prevLower.isNotEmpty()) "$priorLower $prevLower" else ""
        val collocationSet = HashSet<String>(12).apply {
            if (triKey.isNotEmpty()) EnglishVerbForms.trigramContinuity[triKey]?.let { addAll(it) }
            EnglishDictionaryPack.collocations[prevLower]?.let { addAll(it) }
            EnglishVerbForms.conversationalBigrams[prevLower]?.let { addAll(it) }
        }
        val best = findCorrections(lower, collocationSet, userBoosts, limit = 1).firstOrNull()
            ?: return null

        val maxEditBudget = when {
            lower.length <= 2 -> 0.82f
            lower.length == 3 -> 1.18f
            lower.length <= 5 -> 1.55f
            else -> 2.25f
        }
        if (best.editCost > maxEditBudget) return null
        val corrected = preserveCase(rawWord, best.word)
        return if (corrected == rawWord) null else corrected
    }

    /**
     * Detects when the user accidentally skipped a short essential connecting/auxiliary word
     * between [previousWord] and [committedWord] (e.g. "I going" -> "am", "want go" -> "to",
     * "thank much" -> "you", "one the" -> "of", "wait me" -> "for", "there a" -> "is").
     * Uses [twoWordsAgo] as a strict guard so already-grammatical phrases are never duplicated.
     */
    fun detectForgottenBridgeWord(
        twoWordsAgo: String,
        previousWord: String,
        committedWord: String
    ): String? {
        val prev = previousWord.trim().lowercase().trimEnd('.', ',', '!', '?', ';', ':')
        val curr = committedWord.trim().lowercase().trimEnd('.', ',', '!', '?', ';', ':')
        val prior = twoWordsAgo.trim().lowercase().trimEnd('.', ',', '!', '?', ';', ':')
        if (prev.isEmpty() || curr.isEmpty()) return null
        if (!isAlphaCandidate(curr)) return null

        val auxGuard = prior in auxWords
        val prepGuard = prior in prepWords

        // 1. Missing "am" ("I going" -> "I am going")
        if (prev == "i" && !auxGuard && prior != "when" && prior != "if" && curr in iAmTargets) {
            return "am"
        }

        // 2. Missing "is" ("he going", "it working", "this good", "there a")
        if (prev in singularBeSubjects && !auxGuard && curr in singularIsTargets) {
            return "is"
        }

        // 3. Missing "are" ("we going", "you doing", "they coming")
        if (prev in pluralBeSubjects && !auxGuard && curr in pluralAreTargets) {
            return "are"
        }

        // 4. Missing infinitive/preposition "to" ("want go", "need finish", "listen me", "forward seeing")
        if (prior != "to" && prior != "not") {
            if (prev in toVerbTriggers && curr in baseVerbsAfterTo) {
                return "to"
            }
            if (prev == "listen" && curr in objectTargets) {
                return "to"
            }
            if (prev == "forward" && curr in forwardToTargets) {
                return "to"
            }
            if (prev == "according" && curr in determinerTargets) {
                return "to"
            }
        }

        // 5. Missing "of" ("one the", "some the", "instead going", "lot people")
        if (!prepGuard && prior != "of") {
            if (prev in ofDeterminerHeads && curr in determinerTargets) {
                return "of"
            }
            if (prev in ofQuantityHeads && curr in quantityNouns) {
                return "of"
            }
            if (prev == "instead" && (curr in determinerTargets || curr.endsWith("ing"))) {
                return "of"
            }
        }

        // 6. Missing "for" / "at" / "you" / "me" / "a"
        if (prev == "wait" && prior != "for" && curr in objectTargets) {
            return "for"
        }
        if (prev == "look" && prior != "at" && curr in objectTargets) {
            return "at"
        }
        if (prev == "thank" && curr in thankYouFollowers) {
            return "you"
        }
        if (prev == "thanks" && curr == "lot") {
            return "a"
        }
        if (prev == "see" && prior != "to" && curr in seeYouFollowers) {
            return "you"
        }
        if (prev == "let" && curr == "know") {
            return "me"
        }

        return null
    }

    private fun findCorrections(
        lower: String,
        collocationSet: Set<String>,
        userBoosts: Map<String, Int>,
        limit: Int
    ): List<ScoredCandidate> {
        val candidates = ArrayList<ScoredCandidate>(8)

        val fastHit = EnglishDictionaryPack.commonTypos[lower]
        if (fastHit != null) {
            candidates.add(ScoredCandidate(fastHit, editCost = 0.35f, score = 0.35f))
        }

        // Also check user-learned words for personal autocorrect
        for ((userWord, freq) in userBoosts) {
            val uLower = userWord.lowercase()
            if (uLower == lower || abs(uLower.length - lower.length) > 2 || !isAlphaCandidate(uLower)) continue
            val dist = weightedEditDistance(lower, uLower, maxBudget = 1.65f)
            if (dist <= 1.65f) {
                val boostOffset = -(ln(1f + freq.toFloat()) * 0.14f)
                candidates.add(ScoredCandidate(userWord, dist, dist + boostOffset))
            }
        }

        val minLen = (lower.length - if (lower.length >= 6) 2 else 1).coerceAtLeast(2)
        val maxLen = (lower.length + if (lower.length >= 6) 2 else 1).coerceAtMost(24)
        val maxBudget = when {
            lower.length <= 2 -> 0.85f
            lower.length == 3 -> 1.15f
            lower.length <= 5 -> 1.48f
            else -> 2.20f
        }

        val firstChar = lower[0]
        val secondChar = lower.getOrNull(1)

        for (len in minLen..maxLen) {
            val bucket = lengthBuckets[len] ?: continue
            for (wordIdx in bucket) {
                val cand = words[wordIdx]
                if (cand == lower || cand == fastHit) continue

                // Fast initial filter: matching start letter, transposed first-two, or adjacent key
                val c0 = cand[0]
                val c1 = cand.getOrNull(1)
                val plausibleStart = c0 == firstChar ||
                    (secondChar != null && c0 == secondChar && c1 == firstChar) ||
                    (c0 == secondChar && lower.length >= 3) ||
                    (firstChar == c1 && lower.length >= 3) ||
                    substitutionCost(firstChar, c0) <= 0.82f
                if (!plausibleStart) continue

                val editCost = weightedEditDistance(lower, cand, maxBudget)
                if (editCost <= maxBudget) {
                    val freqPenalty = ln(1f + wordIdx.toFloat()) * 0.078f
                    val collBonus = if (cand in collocationSet) -0.42f else 0f
                    val firstMismatch = if (c0 != firstChar) 0.14f else 0f
                    val score = editCost + freqPenalty + collBonus + firstMismatch
                    candidates.add(ScoredCandidate(cand, editCost, score))
                }
            }
        }

        if (candidates.isEmpty()) return emptyList()
        candidates.sortBy { it.score }

        val deduped = ArrayList<ScoredCandidate>(limit)
        val seen = HashSet<String>(limit * 2)
        for (item in candidates) {
            if (seen.add(item.word.lowercase())) {
                deduped.add(item)
                if (deduped.size >= limit) break
            }
        }
        return deduped
    }

    private fun substitutionCost(a: Char, b: Char): Float {
        if (a == b) return 0f
        val ai = a - 'a'
        val bi = b - 'a'
        if (ai !in 0..25 || bi !in 0..25) return 1.15f
        return keySubCosts[ai * 26 + bi]
    }

    /**
     * Weighted Optimal String Alignment (restricted Damerau-Levenshtein) with:
     * - QWERTY key-proximity substitution weighting
     * - Adjacent character transposition discount (0.68)
     * - Doubled-character insertion/omission discount (0.62)
     */
    internal fun weightedEditDistance(a: String, b: String, maxBudget: Float): Float {
        val n = a.length
        val m = b.length
        if (abs(n - m) > 2) return maxBudget + 1f
        if (n == 0) return m.toFloat()
        if (m == 0) return n.toFloat()

        val stride = m + 1
        val dp = FloatArray((n + 1) * stride)
        for (i in 0..n) dp[i * stride] = i.toFloat()
        for (j in 0..m) dp[j] = j.toFloat()

        for (i in 1..n) {
            val ai = a[i - 1]
            var rowMin = Float.MAX_VALUE
            val rowOffset = i * stride
            val prevOffset = (i - 1) * stride

            for (j in 1..m) {
                val bj = b[j - 1]
                val sub = dp[prevOffset + j - 1] + substitutionCost(ai, bj)

                // Deleting an accidental double letter in typed input (e.g. "helllo" -> "hello")
                val delWeight = if (i >= 2 && a[i - 1] == a[i - 2]) 0.62f else 1.0f
                val del = dp[prevOffset + j] + delWeight

                // Inserting a missing doubled letter or dropped vowel (e.g. "tht" -> "that", "begining" -> "beginning")
                val insWeight = when {
                    j >= 2 && b[j - 1] == b[j - 2] -> 0.62f
                    bj == 'a' || bj == 'e' || bj == 'i' || bj == 'o' || bj == 'u' -> 0.72f
                    else -> 1.0f
                }
                val ins = dp[rowOffset + j - 1] + insWeight

                var best = min(sub, min(del, ins))
                if (i > 1 && j > 1 && ai == b[j - 2] && a[i - 2] == bj && ai != bj) {
                    val trans = dp[(i - 2) * stride + (j - 2)] + 0.68f
                    if (trans < best) best = trans
                }

                dp[rowOffset + j] = best
                if (best < rowMin) rowMin = best
            }
            if (rowMin > maxBudget + 0.7f) {
                return maxBudget + 1f
            }
        }
        return dp[n * stride + m]
    }

    private fun isAlphaCandidate(lower: String): Boolean {
        if (lower.isEmpty() || lower.length > 26) return false
        for (i in lower.indices) {
            val ch = lower[i]
            val ok = (ch in 'a'..'z') || (ch == '\'' && i in 1 until lower.lastIndex)
            if (!ok) return false
        }
        return true
    }

    private fun isKnownInflection(lower: String): Boolean {
        if (lower.endsWith("'s") && lower.length > 3) {
            if (wordRank.containsKey(lower.dropLast(2))) return true
        }
        if (lower.endsWith("s") && lower.length > 3) {
            val base = lower.dropLast(1)
            if (wordRank.containsKey(base)) return true
        }
        if (lower.endsWith("es") && lower.length > 4) {
            if (wordRank.containsKey(lower.dropLast(2))) return true
        }
        if (lower.endsWith("ies") && lower.length > 4) {
            if (wordRank.containsKey(lower.dropLast(3) + "y")) return true
        }
        if (lower.endsWith("ed") && lower.length > 4) {
            val stem = lower.dropLast(2)
            if (wordRank.containsKey(stem) || wordRank.containsKey(stem + "e")) return true
            if (stem.length >= 2 && stem.last() == stem[stem.length - 2] &&
                wordRank.containsKey(stem.dropLast(1))
            ) return true
        }
        if (lower.endsWith("ied") && lower.length > 4) {
            if (wordRank.containsKey(lower.dropLast(3) + "y")) return true
        }
        if (lower.endsWith("ing") && lower.length > 5) {
            val stem = lower.dropLast(3)
            if (wordRank.containsKey(stem) || wordRank.containsKey(stem + "e")) return true
            if (stem.length >= 2 && stem.last() == stem[stem.length - 2] &&
                wordRank.containsKey(stem.dropLast(1))
            ) return true
        }
        if (lower.endsWith("ly") && lower.length > 4) {
            val stem = lower.dropLast(2)
            if (wordRank.containsKey(stem) || wordRank.containsKey(stem + "e")) return true
            if (lower.endsWith("ily") && wordRank.containsKey(lower.dropLast(3) + "y")) return true
        }
        if (lower.endsWith("er") && lower.length > 4) {
            val stem = lower.dropLast(2)
            if (wordRank.containsKey(stem) || wordRank.containsKey(stem + "e")) return true
        }
        if (lower.endsWith("ers") && lower.length > 5) {
            val stem = lower.dropLast(3)
            if (wordRank.containsKey(stem) || wordRank.containsKey(stem + "e")) return true
        }
        return false
    }

    private fun preserveCase(rawWord: String, replacement: String): String {
        if (replacement.isEmpty()) return replacement
        // Always keep "I", "I'm", "I've", etc. properly capitalized
        if (replacement == "I" || replacement.startsWith("I'")) return replacement
        val firstUpper = rawWord.firstOrNull()?.isUpperCase() == true
        return if (firstUpper && replacement.first().isLowerCase()) {
            replacement.replaceFirstChar { it.uppercaseChar() }
        } else {
            replacement
        }
    }

    private val auxWords = hashSetOf(
        "am", "is", "are", "was", "were", "be", "been", "being", "not", "never",
        "don't", "didn't", "doesn't", "won't", "can't", "couldn't", "shouldn't", "wouldn't"
    )
    private val prepWords = hashSetOf("of", "for", "at", "in", "on", "with", "by", "from", "about")

    private val iAmTargets = hashSetOf(
        "going", "coming", "trying", "looking", "working", "waiting", "thinking",
        "having", "getting", "making", "taking", "doing", "feeling", "running",
        "happy", "sorry", "ready", "sure", "fine", "late", "tired", "busy"
    )
    private val singularBeSubjects = hashSetOf("he", "she", "it", "this", "that", "there")
    private val singularIsTargets = hashSetOf(
        "going", "coming", "working", "waiting", "looking", "happening", "getting",
        "making", "ready", "good", "great", "fine", "true", "important", "nice", "a"
    )
    private val pluralBeSubjects = hashSetOf("we", "you", "they")
    private val pluralAreTargets = hashSetOf(
        "going", "coming", "trying", "looking", "working", "waiting", "doing",
        "making", "getting", "talking", "ready", "welcome"
    )
    private val toVerbTriggers = hashSetOf(
        "want", "need", "going", "used", "supposed", "able", "ready", "happy",
        "glad", "nice", "forgot", "forget", "trying", "tried", "decided", "planning", "hoping"
    )
    private val baseVerbsAfterTo = hashSetOf(
        "go", "be", "do", "make", "take", "get", "see", "come", "find", "know",
        "say", "tell", "give", "help", "play", "learn", "meet", "talk", "ask",
        "try", "check", "fix", "send", "add", "delete", "open", "close", "buy",
        "eat", "sleep", "stay", "leave", "finish", "wait", "read", "write", "use",
        "keep", "live", "call", "visit", "pay", "bring", "move"
    )
    private val objectTargets = hashSetOf("me", "you", "us", "them", "her", "him", "it", "this", "that")
    private val forwardToTargets = hashSetOf("seeing", "meeting", "hearing", "working", "visiting", "it", "this")
    private val determinerTargets = hashSetOf(
        "the", "my", "our", "your", "his", "her", "their", "this", "that", "these", "those", "us", "them"
    )
    private val ofDeterminerHeads = hashSetOf("one", "some", "none", "couple")
    private val ofQuantityHeads = hashSetOf("lot", "lots", "plenty")
    private val quantityNouns = hashSetOf("people", "time", "money", "work", "things", "fun", "the")
    private val thankYouFollowers = hashSetOf("much", "so", "again", "everyone", "all")
    private val seeYouFollowers = hashSetOf("soon", "tomorrow", "later", "tonight", "again", "there")
}
