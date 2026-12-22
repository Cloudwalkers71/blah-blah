package com.example.engine

import android.content.Context
import com.example.data.GlossKeyLocalDatabase
import com.example.data.UserWordEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean

data class TypingStyleSummary(
    val totalLearnedWords: Int = 0,
    val totalBigrams: Int = 0,
    val totalTrigrams: Int = 0,
    val topPhrase: String = "",
    val avgWordLength: Float = 0f
)

/**
 * Shared on-device personal typing-style learner across both the system IME and in-app studio.
 * Analyzes word frequency (Room `user_words`), bigrams, and 3-word sentence trigrams locally
 * so Slot 2 suggestions adapt to the user's writing style while never leaving the device.
 */
object PersonalTypingLearner {

    private const val PREFS_NAME = "glosskey_personal_bigrams"
    private const val KEY_BIGRAMS_PREFIX = "bigrams_"
    private const val KEY_TRIGRAMS_PREFIX = "trigrams_"
    private const val MAX_BIGRAM_PAIRS = 260
    private const val MAX_TRIGRAM_PAIRS = 220

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val boostsByLang = ConcurrentHashMap<String, ConcurrentHashMap<String, Int>>()
    private val bigramsByLang = ConcurrentHashMap<String, ConcurrentHashMap<String, MutableMap<String, Int>>>()
    private val trigramsByLang = ConcurrentHashMap<String, ConcurrentHashMap<String, MutableMap<String, Int>>>()
    private val loadedLangs = ConcurrentHashMap.newKeySet<String>()
    private val summaryRefreshQueued = AtomicBoolean(false)

    private val _activeBoosts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val activeBoosts: StateFlow<Map<String, Int>> = _activeBoosts.asStateFlow()

    private val _styleSummary = MutableStateFlow(TypingStyleSummary())
    val styleSummary: StateFlow<TypingStyleSummary> = _styleSummary.asStateFlow()

    suspend fun loadForLanguage(context: Context, langCode: String): Map<String, Int> {
        val appCtx = context.applicationContext
        ensureLoaded(appCtx, langCode)
        val dao = GlossKeyLocalDatabase.getInstance(appCtx).userWordDao()
        val list = dao.getTopWordsForLanguage(langCode)
        val filtered = if (langCode == "en") {
            // Strip any accidental known typos previously stored before typo-guard was added
            list.filter { !EnglishDictionaryPack.commonTypos.containsKey(it.word.lowercase()) }
        } else {
            list
        }
        val map = ConcurrentHashMap<String, Int>(filtered.size + 8)
        for (item in filtered) {
            map[item.word] = item.frequency
        }
        boostsByLang[langCode] = map
        _activeBoosts.value = map
        refreshSummary(langCode)
        return map
    }

    fun getBoosts(langCode: String): Map<String, Int> =
        boostsByLang[langCode].orEmpty()

    /**
     * Returns the user's most likely next words after `[twoWordsAgo] [previousWord]`,
     * prioritizing exact 3-word sentence trigrams before 2-word bigrams.
     */
    fun getLearnedNextWords(
        langCode: String,
        previousWord: String,
        twoWordsAgo: String = "",
        limit: Int = 3
    ): List<String> {
        val prev = cleanToken(previousWord).lowercase()
        val prior = cleanToken(twoWordsAgo).lowercase()
        if (prev.isEmpty()) return emptyList()

        val merged = LinkedHashSet<String>(limit * 2)
        if (prior.isNotEmpty() && prev.isNotEmpty()) {
            val triKey = "$prior $prev"
            trigramsByLang[langCode]?.get(triKey)?.let { nextMap ->
                synchronized(nextMap) {
                    if (nextMap.size == 1) {
                        merged.add(nextMap.keys.first())
                    } else if (nextMap.size > 1) {
                        nextMap.entries.sortedByDescending { it.value }.forEach {
                            if (merged.size < limit) merged.add(it.key)
                        }
                    }
                }
            }
        }
        if (merged.size < limit && (prev.length >= 2 || prev == "i")) {
            bigramsByLang[langCode]?.get(prev)?.let { nextMap ->
                synchronized(nextMap) {
                    if (nextMap.size == 1) {
                        merged.add(nextMap.keys.first())
                    } else if (nextMap.size > 1) {
                        nextMap.entries.sortedByDescending { it.value }.forEach {
                            if (merged.size < limit) merged.add(it.key)
                        }
                    }
                }
            }
        }
        return if (merged.isEmpty()) emptyList() else merged.toList()
    }

    fun learnCommit(
        context: Context,
        langCode: String,
        rawWord: String,
        previousWord: String = "",
        twoWordsAgo: String = ""
    ) {
        val clean = cleanToken(rawWord)
        if (clean.length !in 2..28) return
        if (clean.any { it.isDigit() } || clean.contains("://") || clean.contains("@")) return
        // Never poison the user's personal model with known English typos
        if (langCode == "en" && EnglishDictionaryPack.commonTypos.containsKey(clean.lowercase())) return

        val appCtx = context.applicationContext
        val langBoosts = boostsByLang.getOrPut(langCode) { ConcurrentHashMap() }
        val newFreq = (langBoosts[clean] ?: 0) + 1
        langBoosts[clean] = newFreq

        val cleanPrev = cleanToken(previousWord).lowercase()
        val cleanPrior = cleanToken(twoWordsAgo).lowercase()

        var learnedBigram = false
        var learnedTrigram = false

        if ((cleanPrev.length in 2..24 || cleanPrev == "i") && !cleanPrev.any { it.isDigit() }) {
            val langBigrams = bigramsByLang.getOrPut(langCode) { ConcurrentHashMap() }
            val nextMap = langBigrams.getOrPut(cleanPrev) { LinkedHashMap() }
            synchronized(nextMap) {
                nextMap[clean] = (nextMap[clean] ?: 0) + 1
            }
            learnedBigram = true
        }

        if (cleanPrior.isNotEmpty() && cleanPrev.isNotEmpty() && !cleanPrior.any { it.isDigit() }) {
            val triKey = "$cleanPrior $cleanPrev"
            val langTrigrams = trigramsByLang.getOrPut(langCode) { ConcurrentHashMap() }
            val nextMap = langTrigrams.getOrPut(triKey) { LinkedHashMap() }
            synchronized(nextMap) {
                nextMap[clean] = (nextMap[clean] ?: 0) + 1
            }
            learnedTrigram = true
        }

        val shouldQueueSummary = summaryRefreshQueued.compareAndSet(false, true)
        ioScope.launch {
            try {
                ensureLoaded(appCtx, langCode)
                val dao = GlossKeyLocalDatabase.getInstance(appCtx).userWordDao()
                val dbFreq = (dao.getFrequency(clean, langCode) ?: 0) + 1
                dao.upsert(
                    UserWordEntity(
                        word = clean,
                        languageCode = langCode,
                        frequency = maxOf(dbFreq, newFreq),
                        lastUsedAtMs = System.currentTimeMillis()
                    )
                )
                if (learnedBigram) persistMap(appCtx, KEY_BIGRAMS_PREFIX + langCode, bigramsByLang[langCode], MAX_BIGRAM_PAIRS)
                if (learnedTrigram) persistMap(appCtx, KEY_TRIGRAMS_PREFIX + langCode, trigramsByLang[langCode], MAX_TRIGRAM_PAIRS)
                if (shouldQueueSummary) {
                    refreshSummary(langCode)
                    _activeBoosts.value = HashMap(langBoosts)
                }
            } finally {
                if (shouldQueueSummary) summaryRefreshQueued.set(false)
            }
        }
    }

    suspend fun clearLearnedData(context: Context, langCode: String) {
        val appCtx = context.applicationContext
        boostsByLang.remove(langCode)
        bigramsByLang.remove(langCode)
        trigramsByLang.remove(langCode)
        loadedLangs.remove(langCode)
        _activeBoosts.value = emptyMap()
        _styleSummary.value = TypingStyleSummary()
        GlossKeyLocalDatabase.getInstance(appCtx).userWordDao().clearForLanguage(langCode)
        appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_BIGRAMS_PREFIX + langCode)
            .remove(KEY_TRIGRAMS_PREFIX + langCode)
            .apply()
    }

    private fun refreshSummary(langCode: String) {
        val boosts = boostsByLang[langCode].orEmpty()
        val bigrams = bigramsByLang[langCode]
        val trigrams = trigramsByLang[langCode]

        var biCount = 0
        var topPair = ""
        var topPairFreq = 0
        bigrams?.forEach { (prev, map) ->
            synchronized(map) {
                biCount += map.size
                for ((next, count) in map) {
                    if (count > topPairFreq) {
                        topPairFreq = count
                        topPair = "$prev $next"
                    }
                }
            }
        }

        var triCount = 0
        var topTri = ""
        var topTriFreq = 0
        trigrams?.forEach { (key, map) ->
            synchronized(map) {
                triCount += map.size
                for ((next, count) in map) {
                    if (count > topTriFreq) {
                        topTriFreq = count
                        topTri = "$key $next"
                    }
                }
            }
        }

        val avgLen = if (boosts.isEmpty()) 0f else {
            var totalLen = 0f
            var totalWeight = 0f
            for ((w, f) in boosts) {
                totalLen += w.length * f
                totalWeight += f
            }
            if (totalWeight > 0f) totalLen / totalWeight else 0f
        }

        _styleSummary.value = TypingStyleSummary(
            totalLearnedWords = boosts.size,
            totalBigrams = biCount,
            totalTrigrams = triCount,
            topPhrase = if (topTriFreq >= 2) topTri else topPair,
            avgWordLength = avgLen
        )
    }

    private fun cleanToken(raw: String): String =
        raw.trim().trim { ch ->
            ch == '.' || ch == ',' || ch == '!' || ch == '?' ||
                ch == ';' || ch == ':' || ch == '"' || ch == '(' || ch == ')' ||
                ch == '[' || ch == ']'
        }

    private fun ensureLoaded(context: Context, langCode: String) {
        if (!loadedLangs.add(langCode)) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        loadMap(prefs.getString(KEY_BIGRAMS_PREFIX + langCode, null), bigramsByLang.getOrPut(langCode) { ConcurrentHashMap() })
        loadMap(prefs.getString(KEY_TRIGRAMS_PREFIX + langCode, null), trigramsByLang.getOrPut(langCode) { ConcurrentHashMap() })
    }

    private fun loadMap(
        raw: String?,
        target: ConcurrentHashMap<String, MutableMap<String, Int>>
    ) {
        if (raw.isNullOrBlank()) return
        raw.split(';').forEach { entry ->
            val parts = entry.split('\u001F')
            if (parts.size == 3) {
                val key = parts[0]
                val next = parts[1]
                val count = parts[2].toIntOrNull() ?: return@forEach
                if (key.isNotEmpty() && next.isNotEmpty() && count > 0) {
                    val map = target.getOrPut(key) { LinkedHashMap() }
                    synchronized(map) {
                        map[next] = count
                    }
                }
            }
        }
    }

    private fun persistMap(
        context: Context,
        prefKey: String,
        source: ConcurrentHashMap<String, MutableMap<String, Int>>?,
        maxPairs: Int
    ) {
        if (source == null) return
        val flattened = ArrayList<Triple<String, String, Int>>(128)
        for ((key, nextMap) in source) {
            synchronized(nextMap) {
                for ((next, count) in nextMap) {
                    flattened.add(Triple(key, next, count))
                }
            }
        }
        val encoded = flattened
            .sortedByDescending { it.third }
            .take(maxPairs)
            .joinToString(";") { "${it.first}\u001F${it.second}\u001F${it.third}" }

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(prefKey, encoded)
            .apply()
    }
}
