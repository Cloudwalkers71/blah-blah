package com.example.engine

/**
 * Full V1 / V2 / V3 / V4 / V5 English verb-form database + context-aware grammar
 * continuity engine (trigrams, bigrams, and auxiliary/tense agreement).
 *
 * - V1: base form (see, go, write)
 * - V2: past simple (saw, went, wrote)
 * - V3: past participle (seen, gone, written)
 * - V4: present participle / -ing (seeing, going, writing)
 * - V5: third-person singular / -s/-es (sees, goes, writes)
 */
internal object EnglishVerbForms {

    data class VerbParadigm(
        val v1: String,
        val v2: String,
        val v3: String,
        val v4: String,
        val v5: String
    )

    enum class ExpectedForm { V1, V2, V3, V4, V5 }

    val paradigms: List<VerbParadigm> = listOf(
        VerbParadigm("see", "saw", "seen", "seeing", "sees"),
        VerbParadigm("go", "went", "gone", "going", "goes"),
        VerbParadigm("do", "did", "done", "doing", "does"),
        VerbParadigm("be", "was", "been", "being", "is"),
        VerbParadigm("have", "had", "had", "having", "has"),
        VerbParadigm("say", "said", "said", "saying", "says"),
        VerbParadigm("make", "made", "made", "making", "makes"),
        VerbParadigm("know", "knew", "known", "knowing", "knows"),
        VerbParadigm("think", "thought", "thought", "thinking", "thinks"),
        VerbParadigm("take", "took", "taken", "taking", "takes"),
        VerbParadigm("come", "came", "come", "coming", "comes"),
        VerbParadigm("want", "wanted", "wanted", "wanting", "wants"),
        VerbParadigm("look", "looked", "looked", "looking", "looks"),
        VerbParadigm("use", "used", "used", "using", "uses"),
        VerbParadigm("find", "found", "found", "finding", "finds"),
        VerbParadigm("give", "gave", "given", "giving", "gives"),
        VerbParadigm("tell", "told", "told", "telling", "tells"),
        VerbParadigm("work", "worked", "worked", "working", "works"),
        VerbParadigm("call", "called", "called", "calling", "calls"),
        VerbParadigm("try", "tried", "tried", "trying", "tries"),
        VerbParadigm("ask", "asked", "asked", "asking", "asks"),
        VerbParadigm("need", "needed", "needed", "needing", "needs"),
        VerbParadigm("feel", "felt", "felt", "feeling", "feels"),
        VerbParadigm("become", "became", "become", "becoming", "becomes"),
        VerbParadigm("leave", "left", "left", "leaving", "leaves"),
        VerbParadigm("put", "put", "put", "putting", "puts"),
        VerbParadigm("mean", "meant", "meant", "meaning", "means"),
        VerbParadigm("keep", "kept", "kept", "keeping", "keeps"),
        VerbParadigm("let", "let", "let", "letting", "lets"),
        VerbParadigm("begin", "began", "begun", "beginning", "begins"),
        VerbParadigm("seem", "seemed", "seemed", "seeming", "seems"),
        VerbParadigm("help", "helped", "helped", "helping", "helps"),
        VerbParadigm("talk", "talked", "talked", "talking", "talks"),
        VerbParadigm("turn", "turned", "turned", "turning", "turns"),
        VerbParadigm("start", "started", "started", "starting", "starts"),
        VerbParadigm("show", "showed", "shown", "showing", "shows"),
        VerbParadigm("hear", "heard", "heard", "hearing", "hears"),
        VerbParadigm("play", "played", "played", "playing", "plays"),
        VerbParadigm("run", "ran", "run", "running", "runs"),
        VerbParadigm("move", "moved", "moved", "moving", "moves"),
        VerbParadigm("like", "liked", "liked", "liking", "likes"),
        VerbParadigm("live", "lived", "lived", "living", "lives"),
        VerbParadigm("believe", "believed", "believed", "believing", "believes"),
        VerbParadigm("hold", "held", "held", "holding", "holds"),
        VerbParadigm("bring", "brought", "brought", "bringing", "brings"),
        VerbParadigm("happen", "happened", "happened", "happening", "happens"),
        VerbParadigm("write", "wrote", "written", "writing", "writes"),
        VerbParadigm("sit", "sat", "sat", "sitting", "sits"),
        VerbParadigm("stand", "stood", "stood", "standing", "stands"),
        VerbParadigm("lose", "lost", "lost", "losing", "loses"),
        VerbParadigm("pay", "paid", "paid", "paying", "pays"),
        VerbParadigm("meet", "met", "met", "meeting", "meets"),
        VerbParadigm("set", "set", "set", "setting", "sets"),
        VerbParadigm("learn", "learned", "learned", "learning", "learns"),
        VerbParadigm("change", "changed", "changed", "changing", "changes"),
        VerbParadigm("lead", "led", "led", "leading", "leads"),
        VerbParadigm("understand", "understood", "understood", "understanding", "understands"),
        VerbParadigm("watch", "watched", "watched", "watching", "watches"),
        VerbParadigm("follow", "followed", "followed", "following", "follows"),
        VerbParadigm("stop", "stopped", "stopped", "stopping", "stops"),
        VerbParadigm("create", "created", "created", "creating", "creates"),
        VerbParadigm("speak", "spoke", "spoken", "speaking", "speaks"),
        VerbParadigm("read", "read", "read", "reading", "reads"),
        VerbParadigm("allow", "allowed", "allowed", "allowing", "allows"),
        VerbParadigm("add", "added", "added", "adding", "adds"),
        VerbParadigm("spend", "spent", "spent", "spending", "spends"),
        VerbParadigm("grow", "grew", "grown", "growing", "grows"),
        VerbParadigm("open", "opened", "opened", "opening", "opens"),
        VerbParadigm("walk", "walked", "walked", "walking", "walks"),
        VerbParadigm("win", "won", "won", "winning", "wins"),
        VerbParadigm("offer", "offered", "offered", "offering", "offers"),
        VerbParadigm("remember", "remembered", "remembered", "remembering", "remembers"),
        VerbParadigm("love", "loved", "loved", "loving", "loves"),
        VerbParadigm("buy", "bought", "bought", "buying", "buys"),
        VerbParadigm("wait", "waited", "waited", "waiting", "waits"),
        VerbParadigm("send", "sent", "sent", "sending", "sends"),
        VerbParadigm("build", "built", "built", "building", "builds"),
        VerbParadigm("stay", "stayed", "stayed", "staying", "stays"),
        VerbParadigm("fall", "fell", "fallen", "falling", "falls"),
        VerbParadigm("cut", "cut", "cut", "cutting", "cuts"),
        VerbParadigm("eat", "ate", "eaten", "eating", "eats"),
        VerbParadigm("drink", "drank", "drunk", "drinking", "drinks"),
        VerbParadigm("break", "broke", "broken", "breaking", "breaks"),
        VerbParadigm("choose", "chose", "chosen", "choosing", "chooses"),
        VerbParadigm("drive", "drove", "driven", "driving", "drives"),
        VerbParadigm("forget", "forgot", "forgotten", "forgetting", "forgets"),
        VerbParadigm("forgive", "forgave", "forgiven", "forgiving", "forgives"),
        VerbParadigm("get", "got", "gotten", "getting", "gets"),
        VerbParadigm("hide", "hid", "hidden", "hiding", "hides"),
        VerbParadigm("ride", "rode", "ridden", "riding", "rides"),
        VerbParadigm("ring", "rang", "rung", "ringing", "rings"),
        VerbParadigm("rise", "rose", "risen", "rising", "rises"),
        VerbParadigm("sell", "sold", "sold", "selling", "sells"),
        VerbParadigm("sing", "sang", "sung", "singing", "sings"),
        VerbParadigm("sleep", "slept", "slept", "sleeping", "sleeps"),
        VerbParadigm("steal", "stole", "stolen", "stealing", "steals"),
        VerbParadigm("swim", "swam", "swum", "swimming", "swims"),
        VerbParadigm("teach", "taught", "taught", "teaching", "teaches"),
        VerbParadigm("throw", "threw", "thrown", "throwing", "throws"),
        VerbParadigm("wake", "woke", "woken", "waking", "wakes"),
        VerbParadigm("wear", "wore", "worn", "wearing", "wears"),
        VerbParadigm("fly", "flew", "flown", "flying", "flies"),
        VerbParadigm("draw", "drew", "drawn", "drawing", "draws"),
        VerbParadigm("catch", "caught", "caught", "catching", "catches"),
        VerbParadigm("fight", "fought", "fought", "fighting", "fights"),
        VerbParadigm("freeze", "froze", "frozen", "freezing", "freezes"),
        VerbParadigm("bite", "bit", "bitten", "biting", "bites"),
        VerbParadigm("blow", "blew", "blown", "blowing", "blows"),
        VerbParadigm("beat", "beat", "beaten", "beating", "beats"),
        VerbParadigm("shake", "shook", "shaken", "shaking", "shakes"),
        VerbParadigm("shine", "shone", "shone", "shining", "shines"),
        VerbParadigm("shoot", "shot", "shot", "shooting", "shoots"),
        VerbParadigm("tear", "tore", "torn", "tearing", "tears"),
        VerbParadigm("swear", "swore", "sworn", "swearing", "swears"),
        VerbParadigm("sink", "sank", "sunk", "sinking", "sinks"),
        VerbParadigm("seek", "sought", "sought", "seeking", "seeks"),
        VerbParadigm("deal", "dealt", "dealt", "dealing", "deals"),
        VerbParadigm("sweep", "swept", "swept", "sweeping", "sweeps"),
        VerbParadigm("stick", "stuck", "stuck", "sticking", "sticks"),
        VerbParadigm("lend", "lent", "lent", "lending", "lends"),
        VerbParadigm("feed", "fed", "fed", "feeding", "feeds"),
        VerbParadigm("hurt", "hurt", "hurt", "hurting", "hurts"),
        VerbParadigm("hit", "hit", "hit", "hitting", "hits"),
        VerbParadigm("fix", "fixed", "fixed", "fixing", "fixes"),
        VerbParadigm("check", "checked", "checked", "checking", "checks"),
        VerbParadigm("save", "saved", "saved", "saving", "saves"),
        VerbParadigm("close", "closed", "closed", "closing", "closes"),
        VerbParadigm("finish", "finished", "finished", "finishing", "finishes"),
        VerbParadigm("enjoy", "enjoyed", "enjoyed", "enjoying", "enjoys"),
        VerbParadigm("miss", "missed", "missed", "missing", "misses"),
        VerbParadigm("type", "typed", "typed", "typing", "types"),
        VerbParadigm("update", "updated", "updated", "updating", "updates"),
        VerbParadigm("share", "shared", "shared", "sharing", "shares")
    )

    val byAnyForm: Map<String, VerbParadigm> by lazy {
        HashMap<String, VerbParadigm>(paradigms.size * 6).apply {
            for (p in paradigms) {
                putIfAbsent(p.v1, p)
                putIfAbsent(p.v2, p)
                putIfAbsent(p.v3, p)
                putIfAbsent(p.v4, p)
                putIfAbsent(p.v5, p)
            }
        }
    }

    val allForms: Set<String> by lazy { byAnyForm.keys }

    fun formOf(paradigm: VerbParadigm, expected: ExpectedForm): String = when (expected) {
        ExpectedForm.V1 -> paradigm.v1
        ExpectedForm.V2 -> paradigm.v2
        ExpectedForm.V3 -> paradigm.v3
        ExpectedForm.V4 -> paradigm.v4
        ExpectedForm.V5 -> paradigm.v5
    }

    /**
     * Determines what verb form (V1..V5) naturally follows [twoWordsAgo] + [previousWord].
     */
    fun expectedVerbForm(twoWordsAgo: String, previousWord: String): ExpectedForm? {
        val prev = previousWord.trim().lowercase().trimEnd('.', ',', '!', '?', ';', ':')
        val prior = twoWordsAgo.trim().lowercase().trimEnd('.', ',', '!', '?', ';', ':')

        return when {
            // Perfect auxiliaries require V3 (e.g. "have seen", "has gone", "had written", "i've done")
            prev in perfectAux -> ExpectedForm.V3
            // Continuous/progressive auxiliaries require V4 (e.g. "am going", "is seeing", "was working")
            prev in continuousAux -> ExpectedForm.V4
            // Keep/enjoy/avoid/finish/start gerund triggers
            prev in gerundTriggers -> ExpectedForm.V4
            // Modals, "to", and do-support require V1 (e.g. "will go", "did see", "to write", "don't know")
            prev in v1Triggers -> ExpectedForm.V1
            // Third-person singular subjects in simple present take V5 (e.g. "he sees", "she goes")
            prev in thirdPersonSingular && prior !in v1Triggers && prior !in continuousAux -> ExpectedForm.V5
            // Explicit past-time markers favor V2 (e.g. "yesterday saw", "last went")
            prev in pastTimeMarkers || prior in pastTimeMarkers -> ExpectedForm.V2
            // "have/has/had" followed by pronoun/adverb then verb -> V3 (e.g. "have already seen")
            prior in perfectAux && prev in bridgeAdverbs -> ExpectedForm.V3
            // "am/is/are/was/were" followed by adverb -> V4 (e.g. "is really going")
            prior in continuousAux && prev in bridgeAdverbs -> ExpectedForm.V4
            // "to/will/would/can/could/did" followed by adverb -> V1 (e.g. "didn't even know")
            prior in v1Triggers && prev in bridgeAdverbs -> ExpectedForm.V1
            else -> null
        }
    }

    /**
     * Suggests a grammatical verb-form fix when the user typed the wrong tense after an auxiliary
     * (e.g. "I have saw" -> "seen", "he go" -> "goes", "didn't went" -> "go", "am go" -> "going").
     */
    fun suggestVerbFormFix(
        twoWordsAgo: String,
        previousWord: String,
        currentWord: String
    ): String? {
        val prev = previousWord.trim().lowercase().trimEnd('.', ',', '!', '?', ';', ':')
        val prior = twoWordsAgo.trim().lowercase().trimEnd('.', ',', '!', '?', ';', ':')
        val lower = currentWord.trim().lowercase()
        if (lower.isEmpty()) return null
        val p = byAnyForm[lower] ?: return null
        // Avoid altering noun/ambiguous words like "be", "back", "mean", "work", "play", "like", "love", "need", "want" in risky contexts
        if (lower == "be" || lower == "like" || lower == "love" || lower == "work" || lower == "play") return null

        val expected = expectedVerbForm(prior, prev) ?: return null
        return when (expected) {
            ExpectedForm.V3 -> {
                // Only flag clear V2->V3 errors where V2 != V3 (e.g. "have saw"->"seen", "has went"->"gone", "had wrote"->"written")
                if (p.v2 != p.v3 && lower == p.v2) p.v3
                else if (p.v1 != p.v3 && lower == p.v1 && prev in strictPerfectAux && lower !in nounSafeV1) p.v3
                else null
            }
            ExpectedForm.V1 -> {
                // e.g. "didn't went" -> "go", "will saw" -> "see", "to took" -> "take", "can't did" -> "do"
                if (p.v2 != p.v1 && lower == p.v2) p.v1
                else if (p.v3 != p.v1 && lower == p.v3 && p.v3 != p.v2) p.v1
                else if (p.v5 != p.v1 && lower == p.v5) p.v1
                else null
            }
            ExpectedForm.V4 -> {
                // e.g. "am go" -> "going", "is see" -> "seeing", "are do" -> "doing"
                if (prev in strictContinuousAux && lower == p.v1 && lower in clearDynamicVerbs) p.v4
                else null
            }
            ExpectedForm.V5 -> {
                // e.g. "he go" -> "goes", "she see" -> "sees", "it do" -> "does"
                if (prev in thirdPersonSingular && lower == p.v1 && lower in clearThirdPersonV1) p.v5
                else null
            }
            ExpectedForm.V2 -> null
        }
    }

    /**
     * Ranks verb forms for the active prefix so e.g. after "have" typing "se" prioritizes "seen",
     * after "am" typing "se" prioritizes "seeing", after "to" typing "se" prioritizes "see".
     */
    fun contextualVerbCandidates(twoWordsAgo: String, previousWord: String): List<String> {
        val expected = expectedVerbForm(twoWordsAgo, previousWord) ?: return emptyList()
        val prev = previousWord.trim().lowercase().trimEnd('.', ',', '!', '?', ';', ':')
        val seedVerbs = when (expected) {
            ExpectedForm.V3 -> listOf("seen", "been", "done", "gone", "had", "got", "made", "taken", "found", "written", "spoken", "told", "heard", "given", "known", "forgotten")
            ExpectedForm.V4 -> when (prev) {
                "enjoy", "avoid", "finish", "finished", "keep", "keeps", "kept" ->
                    listOf("working", "doing", "making", "talking", "playing", "reading", "writing", "seeing")
                else -> listOf("going", "doing", "working", "looking", "getting", "trying", "making", "seeing", "coming", "waiting", "thinking", "feeling", "talking", "writing", "checking")
            }
            ExpectedForm.V1 -> listOf("be", "do", "go", "have", "get", "make", "see", "know", "take", "come", "give", "find", "tell", "say", "write", "work", "check", "help", "try", "talk")
            ExpectedForm.V5 -> listOf("is", "has", "does", "goes", "makes", "takes", "sees", "looks", "seems", "works", "feels", "knows", "gets", "gives", "says", "wants", "needs")
            ExpectedForm.V2 -> listOf("saw", "went", "did", "was", "had", "got", "made", "took", "came", "found", "gave", "told", "felt", "wrote", "spoke", "left", "heard", "met")
        }
        return seedVerbs
    }

    /**
     * Rich sentence-continuity trigram predictions: `"word1 word2" -> listOf(next candidates)`.
     */
    val trigramContinuity: Map<String, List<String>> = mapOf(
        "i am" to listOf("going", "sorry", "not", "here", "ready", "happy", "working", "trying", "fine"),
        "i have" to listOf("been", "to", "a", "not", "seen", "done", "got", "made", "no"),
        "i had" to listOf("to", "a", "been", "no", "seen", "already", "just"),
        "i was" to listOf("just", "going", "not", "thinking", "trying", "looking", "in"),
        "i will" to listOf("be", "send", "check", "let", "call", "try", "get", "go", "see"),
        "i would" to listOf("like", "love", "be", "prefer", "suggest", "really"),
        "i can" to listOf("help", "do", "see", "get", "send", "check", "make", "go"),
        "i could" to listOf("not", "be", "do", "get", "see", "help"),
        "i should" to listOf("be", "have", "go", "check", "try", "do"),
        "i don't" to listOf("know", "think", "want", "have", "like", "remember", "care", "need"),
        "i didn't" to listOf("know", "see", "mean", "get", "think", "want", "have", "go"),
        "i can't" to listOf("wait", "believe", "find", "see", "do", "stop", "make"),
        "i won't" to listOf("be", "forget", "let", "do", "go"),
        "i want" to listOf("to", "you", "a", "it", "this", "some"),
        "i need" to listOf("to", "a", "some", "your", "help", "more"),
        "i think" to listOf("so", "it", "we", "that", "you", "this", "i"),
        "i feel" to listOf("like", "good", "better", "great", "so", "bad"),
        "i know" to listOf("you", "that", "what", "how", "it", "this", "right"),
        "i just" to listOf("want", "got", "saw", "finished", "need", "wanted", "found"),
        "i really" to listOf("like", "appreciate", "want", "need", "love", "hope"),
        "i'm going" to listOf("to", "home", "out", "back", "now"),
        "going to" to listOf("be", "go", "do", "get", "make", "see", "have", "try"),
        "want to" to listOf("go", "see", "know", "make", "do", "be", "get", "try", "talk"),
        "need to" to listOf("go", "be", "get", "do", "check", "fix", "make", "send", "know"),
        "have to" to listOf("go", "be", "do", "get", "say", "check", "work"),
        "has been" to listOf("a", "working", "very", "done", "seen", "great"),
        "have been" to listOf("working", "trying", "waiting", "looking", "doing", "using"),
        "have you" to listOf("seen", "ever", "been", "done", "tried", "heard", "got"),
        "had been" to listOf("working", "waiting", "looking", "there", "told"),
        "trying to" to listOf("get", "find", "make", "figure", "do", "fix", "learn"),
        "used to" to listOf("be", "go", "have", "do", "make", "live"),
        "able to" to listOf("get", "do", "see", "find", "make", "help", "go"),
        "happy to" to listOf("help", "see", "hear", "be", "work"),
        "glad to" to listOf("hear", "see", "help", "know"),
        "nice to" to listOf("meet", "see", "know", "hear"),
        "looking forward" to listOf("to", "for"),
        "forward to" to listOf("seeing", "meeting", "hearing", "working", "it"),
        "thank you" to listOf("so", "very", "for", "much", "again"),
        "thanks for" to listOf("the", "your", "helping", "letting", "sharing", "everything"),
        "how are" to listOf("you", "things", "we", "they"),
        "how is" to listOf("it", "your", "everything", "that", "this"),
        "what are" to listOf("you", "we", "they", "the"),
        "what is" to listOf("the", "your", "this", "that", "going", "wrong"),
        "what do" to listOf("you", "we", "they"),
        "where are" to listOf("you", "we", "they"),
        "where is" to listOf("the", "it", "your", "my"),
        "who is" to listOf("the", "that", "this", "going"),
        "why are" to listOf("you", "we", "they"),
        "why is" to listOf("it", "this", "that", "the"),
        "do you" to listOf("have", "want", "know", "think", "need", "like", "mean"),
        "did you" to listOf("get", "see", "know", "go", "do", "find", "say", "check"),
        "can you" to listOf("help", "send", "check", "please", "tell", "see", "make", "do"),
        "are you" to listOf("going", "sure", "okay", "free", "coming", "ready", "still"),
        "will you" to listOf("be", "come", "go", "help", "send", "do"),
        "would you" to listOf("like", "mind", "be", "prefer"),
        "could you" to listOf("please", "help", "send", "check", "tell"),
        "you are" to listOf("right", "welcome", "going", "doing", "the", "so", "not"),
        "you can" to listOf("use", "see", "do", "get", "try", "also", "check"),
        "you have" to listOf("to", "a", "been", "done", "seen", "the"),
        "he is" to listOf("going", "not", "a", "very", "the", "coming", "working"),
        "she is" to listOf("going", "not", "a", "very", "the", "coming", "working"),
        "it is" to listOf("a", "not", "very", "the", "going", "good", "working", "just"),
        "this is" to listOf("a", "the", "my", "not", "so", "very", "great", "what"),
        "that is" to listOf("a", "the", "why", "not", "what", "great", "true", "fine"),
        "there is" to listOf("a", "no", "one", "not", "something", "nothing"),
        "there are" to listOf("no", "many", "some", "two", "a"),
        "we are" to listOf("going", "not", "getting", "working", "all", "ready"),
        "we can" to listOf("do", "go", "make", "get", "try", "see", "talk"),
        "we have" to listOf("to", "a", "been", "not", "done", "seen"),
        "we need" to listOf("to", "more", "some", "a", "help"),
        "they are" to listOf("going", "not", "coming", "all", "very"),
        "one of" to listOf("the", "my", "our", "those", "these", "best"),
        "some of" to listOf("the", "my", "them", "us", "those"),
        "most of" to listOf("the", "them", "us", "time"),
        "a lot" to listOf("of", "better", "more", "easier"),
        "lot of" to listOf("people", "time", "work", "things", "fun", "money"),
        "make sure" to listOf("you", "to", "it", "the", "that"),
        "let me" to listOf("know", "see", "check", "help", "try", "tell", "go"),
        "talk to" to listOf("you", "me", "him", "her", "them"),
        "see you" to listOf("soon", "tomorrow", "later", "tonight", "there"),
        "as soon" to listOf("as"),
        "soon as" to listOf("possible", "you", "i", "we"),
        "right now" to listOf("and", "i", "it", "so", "but"),
        "in the" to listOf("morning", "evening", "world", "same", "first", "next", "app", "middle"),
        "on the" to listOf("way", "other", "phone", "top", "same", "screen", "internet"),
        "at the" to listOf("same", "moment", "end", "time", "top", "bottom"),
        "for the" to listOf("first", "best", "same", "next", "most", "time"),
        "of the" to listOf("time", "day", "year", "world", "same", "best"),
        "to the" to listOf("next", "same", "top", "point", "end", "home"),
        "if you" to listOf("want", "need", "have", "can", "like", "are", "don't"),
        "when you" to listOf("get", "have", "are", "can", "see", "want"),
        "because i" to listOf("have", "am", "was", "want", "think", "don't", "need"),
        "that was" to listOf("a", "so", "very", "great", "not", "the"),
        "it was" to listOf("a", "so", "very", "good", "great", "not", "the"),
        "i've been" to listOf("working", "trying", "waiting", "looking", "doing", "using"),
        "i've never" to listOf("seen", "been", "done", "had", "heard", "tried"),
        "you've been" to listOf("so", "very", "doing", "working", "great"),
        "he's been" to listOf("working", "doing", "very", "trying", "here"),
        "she's been" to listOf("working", "doing", "very", "trying", "here")
    )

    /**
     * Expanded conversational & grammar bigrams (supplements Oxford Collocations in EnglishDictionaryPack).
     */
    val conversationalBigrams: Map<String, List<String>> = mapOf(
        "i" to listOf("am", "have", "think", "will", "want", "can", "know", "just", "was", "don't"),
        "you" to listOf("are", "can", "have", "want", "know", "should", "need", "did", "will", "don't"),
        "he" to listOf("is", "was", "has", "can", "will", "said", "goes", "wants", "sees"),
        "she" to listOf("is", "was", "has", "can", "will", "said", "goes", "wants", "sees"),
        "it" to listOf("is", "was", "will", "can", "has", "works", "looks", "seems", "feels"),
        "we" to listOf("are", "can", "have", "need", "should", "will", "did", "want", "were"),
        "they" to listOf("are", "were", "have", "will", "can", "said", "want", "know"),
        "this" to listOf("is", "was", "one", "will", "time", "can", "way", "works"),
        "that" to listOf("is", "was", "it", "you", "i", "we", "will", "one", "sounds"),
        "there" to listOf("is", "are", "was", "were", "will", "should"),
        "what" to listOf("is", "are", "do", "you", "about", "if", "time", "else"),
        "how" to listOf("are", "is", "to", "do", "much", "about", "long", "many"),
        "why" to listOf("is", "are", "do", "did", "not", "don't", "would"),
        "where" to listOf("are", "is", "do", "did", "can", "we", "you"),
        "when" to listOf("you", "i", "it", "we", "are", "is", "did", "they"),
        "who" to listOf("is", "are", "was", "did", "can", "will"),
        "which" to listOf("one", "is", "are", "you", "we", "way"),
        "have" to listOf("been", "to", "a", "you", "seen", "done", "had", "got", "fun", "access"),
        "has" to listOf("been", "to", "a", "seen", "done", "got", "made", "written", "gone"),
        "had" to listOf("to", "been", "a", "seen", "done", "no", "already", "never"),
        "am" to listOf("going", "not", "here", "ready", "trying", "working", "sorry", "happy", "fine"),
        "is" to listOf("a", "the", "not", "it", "going", "good", "great", "working", "very", "that"),
        "are" to listOf("you", "going", "we", "not", "the", "good", "doing", "ready", "here"),
        "was" to listOf("a", "the", "not", "just", "very", "so", "going", "good", "great"),
        "were" to listOf("you", "not", "the", "going", "so", "very", "there"),
        "been" to listOf("a", "working", "doing", "trying", "waiting", "very", "there", "seen"),
        "will" to listOf("be", "get", "go", "do", "see", "send", "make", "check", "call", "have"),
        "would" to listOf("be", "like", "love", "have", "you", "not", "do", "go"),
        "can" to listOf("you", "i", "we", "be", "do", "get", "see", "help", "send", "make"),
        "could" to listOf("you", "be", "not", "have", "do", "get", "see"),
        "should" to listOf("be", "i", "we", "you", "have", "do", "go", "check"),
        "must" to listOf("be", "have", "go", "do", "see"),
        "do" to listOf("you", "not", "it", "this", "we", "that", "research", "homework"),
        "did" to listOf("you", "not", "it", "he", "she", "they", "we"),
        "does" to listOf("not", "it", "he", "she", "that", "this"),
        "don't" to listOf("know", "think", "want", "have", "like", "worry", "care", "forget"),
        "didn't" to listOf("know", "see", "mean", "get", "want", "have", "go", "do"),
        "doesn't" to listOf("matter", "work", "make", "look", "seem", "have", "know"),
        "can't" to listOf("wait", "believe", "see", "find", "do", "stop", "make", "get"),
        "won't" to listOf("be", "work", "forget", "let", "go", "do"),
        "to" to listOf("be", "the", "go", "do", "get", "make", "see", "you", "have", "know"),
        "the" to listOf("best", "same", "first", "way", "time", "most", "new", "next", "only"),
        "a" to listOf("good", "great", "lot", "little", "new", "bit", "few", "very", "quick"),
        "an" to listOf("hour", "idea", "email", "issue", "app", "update", "easy"),
        "and" to listOf("i", "the", "it", "you", "then", "also", "more", "very", "we"),
        "but" to listOf("i", "it", "you", "we", "not", "also", "still", "that"),
        "or" to listOf("not", "something", "the", "maybe", "you", "just"),
        "if" to listOf("you", "i", "it", "we", "they", "there", "that"),
        "so" to listOf("much", "i", "good", "far", "we", "you", "fast", "smooth"),
        "my" to listOf("phone", "name", "friend", "work", "home", "time", "life", "mind", "bad"),
        "your" to listOf("time", "help", "name", "phone", "work", "day", "message", "life"),
        "our" to listOf("team", "app", "time", "work", "best", "plan"),
        "their" to listOf("own", "time", "work", "home", "way"),
        "with" to listOf("you", "me", "the", "a", "my", "this", "that", "it"),
        "from" to listOf("the", "my", "you", "here", "home", "now", "this"),
        "about" to listOf("it", "the", "you", "this", "that", "my", "to"),
        "into" to listOf("the", "a", "it", "this", "my"),
        "of" to listOf("the", "course", "this", "it", "my", "you", "that", "all"),
        "in" to listOf("the", "a", "my", "this", "time", "touch", "fact", "order"),
        "on" to listOf("the", "time", "my", "it", "this", "track", "your"),
        "at" to listOf("the", "all", "least", "home", "work", "night", "last", "once"),
        "for" to listOf("the", "you", "me", "a", "this", "sure", "now", "example"),
        "just" to listOf("want", "got", "saw", "like", "need", "a", "let", "trying"),
        "really" to listOf("good", "nice", "like", "want", "need", "appreciate", "great"),
        "very" to listOf("good", "much", "nice", "well", "fast", "smooth", "important"),
        "more" to listOf("than", "information", "time", "smooth", "details", "responsive"),
        "want" to listOf("to", "you", "a", "it", "some", "this"),
        "need" to listOf("to", "a", "help", "some", "more", "your"),
        "going" to listOf("to", "back", "home", "out", "well", "great"),
        "getting" to listOf("better", "ready", "late", "started", "used"),
        "trying" to listOf("to", "my", "it", "something"),
        "let" to listOf("me", "us", "it", "you", "him", "them"),
        "like" to listOf("this", "that", "it", "to", "a", "you", "the"),
        "know" to listOf("what", "how", "that", "if", "you", "it", "where", "when"),
        "think" to listOf("it", "so", "that", "you", "we", "about", "i"),
        "feel" to listOf("like", "good", "better", "great", "so", "free"),
        "see" to listOf("you", "if", "it", "that", "the", "what", "how"),
        "saw" to listOf("you", "it", "the", "that", "him", "her", "a"),
        "seen" to listOf("it", "that", "you", "the", "this", "him", "her"),
        "seeing" to listOf("you", "it", "the", "that", "this"),
        "go" to listOf("to", "back", "home", "out", "ahead", "with"),
        "went" to listOf("to", "back", "home", "out", "well"),
        "gone" to listOf("to", "back", "home", "wrong", "too"),
        "get" to listOf("it", "a", "back", "the", "to", "ready", "better", "some"),
        "got" to listOf("it", "a", "the", "to", "back", "home", "one"),
        "make" to listOf("it", "sure", "a", "the", "sense", "decision", "progress"),
        "made" to listOf("it", "a", "me", "the", "decision", "progress", "mistake"),
        "send" to listOf("me", "it", "you", "a", "the", "him", "her"),
        "check" to listOf("it", "the", "your", "out", "this", "back"),
        "please" to listOf("let", "check", "send", "help", "tell", "wait", "try"),
        "always" to listOf("be", "have", "make", "get", "good", "there"),
        "never" to listOf("been", "seen", "mind", "had", "forget", "got"),
        "already" to listOf("have", "did", "done", "seen", "got", "tried", "know"),
        "still" to listOf("working", "waiting", "not", "have", "here", "going", "need"),
        "even" to listOf("better", "more", "if", "though", "the", "smoother"),
        "not" to listOf("sure", "yet", "the", "a", "even", "only", "working", "really"),
        "also" to listOf("add", "have", "make", "be", "check", "the"),
        "right" to listOf("now", "away", "here", "there", "time"),
        "good" to listOf("morning", "night", "idea", "luck", "one", "time", "job", "evening"),
        "great" to listOf("idea", "job", "time", "work", "deal", "success"),
        "thank" to listOf("you", "goodness", "everyone"),
        "thanks" to listOf("for", "a", "again", "so", "everyone"),
        "wait" to listOf("for", "a", "here", "until", "till"),
        "look" to listOf("at", "like", "for", "good", "great"),
        "listen" to listOf("to", "up"),
        "write" to listOf("it", "a", "to", "me", "back"),
        "wrote" to listOf("it", "a", "to", "me", "that"),
        "written" to listOf("by", "in", "it", "a", "down"),
        "speak" to listOf("to", "with", "about", "up"),
        "spoke" to listOf("to", "with", "about"),
        "spoken" to listOf("to", "with", "about"),
        "forgot" to listOf("to", "about", "my", "the", "it"),
        "forgotten" to listOf("to", "about", "the", "word"),
        "same" to listOf("time", "thing", "way", "as", "here"),
        "better" to listOf("than", "now", "to", "and", "idea"),
        "next" to listOf("time", "week", "day", "month", "year", "step"),
        "last" to listOf("time", "night", "week", "month", "year", "day"),
        "every" to listOf("day", "time", "one", "thing", "night", "week"),
        "too" to listOf("much", "many", "bad", "good", "late", "fast"),
        "after" to listOf("that", "the", "all", "this", "a", "work"),
        "before" to listOf("you", "i", "the", "that", "it", "we"),
        "because" to listOf("of", "i", "it", "the", "you", "we", "that"),
        "maybe" to listOf("we", "i", "you", "it", "tomorrow", "later"),
        "probably" to listOf("the", "be", "not", "just", "going", "a"),
        "pretty" to listOf("good", "much", "sure", "cool", "nice", "fast")
    )

    private val strictPerfectAux = hashSetOf("have", "has", "had", "i've", "you've", "we've", "they've", "he's", "she's")
    private val perfectAux = hashSetOf("have", "has", "had", "having", "i've", "you've", "we've", "they've")
    private val strictContinuousAux = hashSetOf("am", "is", "are", "was", "were", "i'm", "you're", "we're", "they're")
    private val continuousAux = hashSetOf("am", "is", "are", "was", "were", "i'm", "you're", "we're", "they're", "keep", "keeps", "kept")
    private val gerundTriggers = hashSetOf("enjoy", "enjoys", "enjoyed", "avoid", "finish", "finished", "stop", "stopped", "start", "started", "miss", "worth")
    private val v1Triggers = hashSetOf(
        "to", "will", "would", "can", "could", "should", "must", "shall", "may", "might",
        "did", "didn't", "do", "don't", "does", "doesn't", "won't", "can't", "couldn't",
        "shouldn't", "wouldn't", "let", "let's", "please"
    )
    private val thirdPersonSingular = hashSetOf("he", "she", "it", "everyone", "everybody", "nobody", "someone")
    private val pastTimeMarkers = hashSetOf("yesterday", "ago", "earlier", "already")
    private val bridgeAdverbs = hashSetOf("already", "never", "ever", "just", "really", "also", "still", "always", "not", "even", "almost")
    private val nounSafeV1 = hashSetOf("work", "play", "run", "call", "set", "cut", "hit", "read", "show", "help", "talk", "need", "want", "look", "use", "turn", "start", "move", "change", "stop", "open", "walk", "win", "offer", "stay", "fall", "fix", "check", "save", "close", "miss", "type", "update", "share", "deal", "stick", "hurt", "ride", "ring", "rise", "fly", "fall", "try", "ask", "pay", "lead", "meet")
    private val clearDynamicVerbs = hashSetOf("go", "see", "do", "come", "eat", "drink", "write", "speak", "take", "give", "make", "get", "wait", "try", "learn", "read", "sleep", "run", "swim", "drive", "send", "check", "think", "feel", "talk", "listen", "watch", "look")
    private val clearThirdPersonV1 = hashSetOf("go", "see", "do", "have", "get", "make", "take", "give", "know", "think", "come", "say", "tell", "feel", "write", "speak", "seem", "look", "work", "want", "need", "mean", "keep", "run", "live", "eat", "drink")
}
