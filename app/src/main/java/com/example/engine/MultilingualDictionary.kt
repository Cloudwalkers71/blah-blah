package com.example.engine

import com.example.data.SupportedLanguage

/**
 * Memory-light offline multilingual dictionary supporting:
 * English (en, backed by Oxford Collocations Dictionary + autocorrect engine),
 * Nepali (ne), Spanish (es), French (fr), German (de), and Hindi (hi).
 * Includes Romanized-to-Devanagari transliteration suggestions for Nepali & Hindi.
 */
object MultilingualDictionary {

    private var cachedLang: String? = null
    private var activeWords: List<String> = emptyList()
    private var activeTranslit: Map<String, String> = emptyMap()

    fun ensureLoaded(code: String) {
        if (code == SupportedLanguage.ENGLISH.code) {
            cachedLang = code
            activeTranslit = emptyMap()
            EnglishAutocorrectEngine.warmUp()
            return
        }
        if (cachedLang == code && activeWords.isNotEmpty()) return
        cachedLang = code
        activeWords = wordsFor(code)
        activeTranslit = transliterationFor(code)
    }

    fun releaseInactive() {
        if (activeWords.size > 400) {
            activeWords = activeWords.take(250)
        }
    }

    fun getGestureCandidates(code: String): List<String> {
        ensureLoaded(code)
        return when (code) {
            "en" -> EnglishAutocorrectEngine.getCoreWords().take(360)
            "ne", "hi" -> (activeTranslit.keys.toList() + EnglishAutocorrectEngine.getCoreWords().take(60))
            else -> activeWords
        }
    }

    fun mapTransliteration(code: String, word: String): String {
        ensureLoaded(code)
        return activeTranslit[word.lowercase()] ?: word
    }

    fun autoCorrectOnCommit(
        code: String,
        currentWord: String,
        previousWord: String,
        userBoosts: Map<String, Int> = emptyMap(),
        undoneRawWords: Set<String> = emptySet(),
        twoWordsAgo: String = ""
    ): String? {
        if (code != SupportedLanguage.ENGLISH.code) return null
        ensureLoaded(code)
        return EnglishAutocorrectEngine.autoCorrectOnCommit(
            rawWord = currentWord,
            previousWord = previousWord,
            userBoosts = userBoosts,
            undoneRawWords = undoneRawWords,
            twoWordsAgo = twoWordsAgo
        )
    }

    fun detectForgottenBridgeWord(
        code: String,
        twoWordsAgo: String,
        previousWord: String,
        committedWord: String
    ): String? {
        if (code != SupportedLanguage.ENGLISH.code) return null
        ensureLoaded(code)
        return EnglishAutocorrectEngine.detectForgottenBridgeWord(
            twoWordsAgo = twoWordsAgo,
            previousWord = previousWord,
            committedWord = committedWord
        )
    }

    fun suggest(
        code: String,
        currentWord: String,
        previousWord: String,
        userBoosts: Map<String, Int> = emptyMap(),
        personalNextWords: List<String> = emptyList(),
        autoCorrectEnabled: Boolean = true,
        twoWordsAgo: String = "",
        limit: Int = 3
    ): List<String> {
        ensureLoaded(code)
        if (code == SupportedLanguage.ENGLISH.code) {
            return EnglishAutocorrectEngine.suggest(
                currentWord = currentWord,
                previousWord = previousWord,
                userBoosts = userBoosts,
                personalNextWords = personalNextWords,
                autoCorrectEnabled = autoCorrectEnabled,
                twoWordsAgo = twoWordsAgo,
                limit = limit
            )
        }

        val clean = currentWord.trim()
        if (clean.isEmpty()) {
            return nextWordHints(code, previousWord).take(limit)
        }

        val lower = clean.lowercase()
        val results = LinkedHashSet<String>()

        // 1. Direct Romanized transliteration hit for Nepali/Hindi
        val exactTranslit = activeTranslit[lower]
        if (exactTranslit != null) {
            results.add(exactTranslit)
        }

        // 2. Prefix match inside transliteration table (e.g. "nam" -> "नमस्ते")
        if (activeTranslit.isNotEmpty()) {
            activeTranslit.entries
                .asSequence()
                .filter { it.key.startsWith(lower) }
                .take(3)
                .forEach { results.add(it.value) }
        }

        // 3. Personal learned words boosted first
        if (userBoosts.isNotEmpty()) {
            userBoosts.entries
                .asSequence()
                .filter { it.key.lowercase().startsWith(lower) && !it.key.equals(clean, ignoreCase = true) }
                .sortedByDescending { it.value }
                .take(2)
                .forEach { results.add(it.key) }
        }

        // 4. Active language dictionary prefix match
        activeWords
            .asSequence()
            .filter { it.lowercase().startsWith(lower) && !it.equals(clean, ignoreCase = true) }
            .take(limit * 2)
            .forEach { results.add(it) }

        val isCapitalized = clean.firstOrNull()?.isUpperCase() == true
        return results
            .take(limit)
            .map { word ->
                if (isCapitalized && word.isNotEmpty() && word.first().isLetter() && word.first().isLowerCase()) {
                    word.replaceFirstChar { it.uppercaseChar() }
                } else {
                    word
                }
            }
    }

    private fun nextWordHints(code: String, prev: String): List<String> {
        val p = prev.lowercase().trim()
        return when (code) {
            "ne" -> when (p) {
                "नमस्ते" -> listOf("कस्तो", "सञ्चै", "हजुर")
                "कस्तो" -> listOf("हुनुहुन्छ", "छ", "लाग्यो")
                "शुभ" -> listOf("प्रभात", "रात्री", "कामना")
                else -> listOf("नमस्ते", "धन्यवाद", "राम्रो")
            }
            "hi" -> when (p) {
                "नमस्ते" -> listOf("कैसे", "आप", "जी")
                "शुभ" -> listOf("प्रभात", "रात्रि", "दिन")
                "बहुत" -> listOf("अच्छा", "धन्यवाद", "बढ़िया")
                else -> listOf("नमस्ते", "धन्यवाद", "अच्छा")
            }
            "es" -> when (p) {
                "buenos" -> listOf("días", "dias")
                "muchas" -> listOf("gracias")
                "por" -> listOf("favor", "eso", "qué")
                else -> listOf("hola", "gracias", "bien")
            }
            "fr" -> when (p) {
                "bonjour" -> listOf("comment", "à", "tous")
                "merci" -> listOf("beaucoup", "bien", "infiniment")
                "comment" -> listOf("allez-vous", "vas-tu", "ça")
                else -> listOf("bonjour", "merci", "oui")
            }
            "de" -> when (p) {
                "guten" -> listOf("Morgen", "Tag", "Abend")
                "vielen" -> listOf("Dank")
                "wie" -> listOf("geht", "spät", "schön")
                else -> listOf("hallo", "danke", "bitte")
            }
            else -> EnglishAutocorrectEngine.nextWordHints(p)
        }
    }

    private fun transliterationFor(code: String): Map<String, String> = when (code) {
        "ne" -> nepaliTranslit
        "hi" -> hindiTranslit
        else -> emptyMap()
    }

    private fun wordsFor(code: String): List<String> = when (SupportedLanguage.fromCode(code)) {
        SupportedLanguage.ENGLISH -> EnglishAutocorrectEngine.getCoreWords()
        SupportedLanguage.NEPALI -> nepaliWords
        SupportedLanguage.SPANISH -> spanishWords
        SupportedLanguage.FRENCH -> frenchWords
        SupportedLanguage.GERMAN -> germanWords
        SupportedLanguage.HINDI -> hindiWords
    }

    private val nepaliTranslit = mapOf(
        "namaste" to "नमस्ते",
        "namaskar" to "नमस्कार",
        "dhanyabad" to "धन्यवाद",
        "dhanyavaad" to "धन्यवाद",
        "kasto" to "कस्तो",
        "sanchai" to "सञ्चै",
        "hunuhuncha" to "हुनुहुन्छ",
        "ramro" to "राम्रो",
        "dherai" to "धेरै",
        "maya" to "माया",
        "sathi" to "साथी",
        "nepal" to "नेपाल",
        "kathmandu" to "काठमाडौं",
        "pokhara" to "पोखरा",
        "ghar" to "घर",
        "khana" to "खाना",
        "pani" to "पानी",
        "hajur" to "हजुर",
        "tapai" to "तपाईं",
        "tapailai" to "तपाईंलाई",
        "mero" to "मेरो",
        "hamro" to "हाम्रो",
        "thikai" to "ठिकै",
        "shubha" to "शुभ",
        "prabhat" to "प्रभात",
        "ratri" to "रात्री",
        "subhakamana" to "शुभकामना",
        "khabar" to "खबर",
        "bhet" to "भेट",
        "khushi" to "खुसी",
        "samaya" to "समय",
        "kaam" to "काम",
        "bihana" to "बिहान",
        "bholi" to "भोलि",
        "aaja" to "आज",
        "hijo" to "हिजो",
        "chito" to "छिटो",
        "sundar" to "सुन्दर"
    )

    private val nepaliWords = listOf(
        "नमस्ते", "नमस्कार", "धन्यवाद", "तपाईं", "कस्तो", "हुनुहुन्छ", "सञ्चै", "छ",
        "राम्रो", "धेरै", "माया", "साथी", "नेपाल", "काठमाडौं", "पोखरा", "घर",
        "खाना", "पानी", "हजुर", "मेरो", "हाम्रो", "ठिकै", "शुभ", "प्रभात",
        "रात्री", "शुभकामना", "खबर", "भेट", "खुसी", "समय", "काम", "बिहान",
        "भोलि", "आज", "हिजो", "छिटो", "सुन्दर", "भाषा", "किबोर्ड", "परिवार",
        "सन्देश", "सुस्वागतम", "कृपया", "माफ", "गर्नुहोस्"
    )

    private val hindiTranslit = mapOf(
        "namaste" to "नमस्ते",
        "namaskar" to "नमस्कार",
        "dhanyawad" to "धन्यवाद",
        "dhanyavad" to "धन्यवाद",
        "shukriya" to "शुक्रिया",
        "aap" to "आप",
        "kaise" to "कैसे",
        "kaisi" to "कैसी",
        "accha" to "अच्छा",
        "achha" to "अच्छा",
        "bahut" to "बहुत",
        "theek" to "ठीक",
        "thik" to "ठीक",
        "dost" to "दोस्त",
        "bhai" to "भाई",
        "behen" to "बहन",
        "parivar" to "परिवार",
        "bharat" to "भारत",
        "pyar" to "प्यार",
        "ghar" to "घर",
        "khana" to "खाना",
        "paani" to "पानी",
        "pani" to "पानी",
        "chai" to "चाय",
        "samay" to "समय",
        "shubh" to "शुभ",
        "prabhat" to "प्रभात",
        "ratri" to "रात्रि",
        "suprabhat" to "सुप्रभात",
        "khushi" to "खुशी",
        "kal" to "कल",
        "aaj" to "आज",
        "sundar" to "सुंदर",
        "swagat" to "स्वागत",
        "kripya" to "कृपया",
        "maaf" to "माफ़",
        "mera" to "मेरा",
        "hamara" to "हमारा",
        "bhasha" to "भाषा"
    )

    private val hindiWords = listOf(
        "नमस्ते", "नमस्कार", "धन्यवाद", "शुक्रिया", "आप", "कैसे", "कैसी", "हैं",
        "अच्छा", "बहुत", "ठीक", "दोस्त", "भाई", "बहन", "परिवार", "भारत",
        "प्यार", "घर", "खाना", "पानी", "चाय", "समय", "शुभ", "प्रभात",
        "रात्रि", "सुप्रभात", "खुशी", "कल", "आज", "सुंदर", "स्वागत", "कृपया",
        "माफ़", "मेरा", "हमारा", "भाषा", "कीबोर्ड", "संदेश", "बढ़िया", "दोपहर"
    )

    private val spanishWords = listOf(
        "hola", "gracias", "muchas", "buenos", "buenas", "días", "tardes", "noches",
        "por", "favor", "cómo", "estás", "bien", "muy", "amigo", "amiga", "familia",
        "tiempo", "mañana", "hoy", "ayer", "siempre", "nunca", "también", "pero",
        "porque", "cuando", "donde", "casa", "agua", "café", "música", "amor",
        "feliz", "trabajo", "teléfono", "teclado", "brillo", "azul", "rosa", "naranja",
        "español", "mensaje", "enviar", "copiar", "pegar", "rápido", "suave", "todo"
    )

    private val frenchWords = listOf(
        "bonjour", "bonsoir", "salut", "merci", "beaucoup", "comment", "allez-vous",
        "bien", "très", "ami", "amie", "famille", "maison", "temps", "demain",
        "aujourd'hui", "hier", "toujours", "jamais", "avec", "pour", "dans", "mais",
        "parce", "français", "clavier", "bleu", "rose", "orange", "sombre", "lisse",
        "rapide", "message", "envoyer", "copier", "coller", "musique", "café", "eau",
        "amour", "heureux", "sourire", "travail", "oui", "non", "pardon", "bravo"
    )

    private val germanWords = listOf(
        "hallo", "guten", "morgen", "tag", "abend", "nacht", "danke", "vielen",
        "dank", "bitte", "wie", "geht", "gut", "sehr", "freund", "familie",
        "haus", "zeit", "heute", "immer", "nicht", "aber", "weil", "wann",
        "deutsch", "tastatur", "schnell", "glanz", "blau", "rosa", "orange", "dunkel",
        "nachricht", "senden", "kopieren", "einfügen", "musik", "kaffee", "wasser",
        "liebe", "glücklich", "arbeit", "schön", "super", "genau", "ja", "nein"
    )
}
