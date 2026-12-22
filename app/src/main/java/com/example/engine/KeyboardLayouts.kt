package com.example.engine

import androidx.compose.runtime.Immutable

enum class KeyActionType {
    CHAR,
    SHIFT,
    BACKSPACE,
    SWITCH_SYMBOLS,
    SWITCH_ALPHA,
    SWITCH_EXTENDED,
    LANGUAGE,
    SPACE,
    ENTER,
    EMOJI
}

@Immutable
data class KeySpec(
    val label: String,
    val output: String = label,
    val type: KeyActionType = KeyActionType.CHAR,
    val weight: Float = 1f,
    val alternates: List<String> = emptyList(),
    val hint: String? = null
)

enum class KeyboardPage {
    ALPHA,
    DEVANAGARI,
    SYMBOLS,
    SYMBOLS_EXT
}

object KeyboardLayouts {

    val numberRow: List<KeySpec> = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
        .map { KeySpec(it) }

    val qwertyRows: List<List<KeySpec>> = listOf(
        listOf(
            KeySpec("q", hint = "1", alternates = listOf("1")),
            KeySpec("w", hint = "2", alternates = listOf("2")),
            KeySpec("e", hint = "3", alternates = listOf("3", "é", "è", "ê", "ë", "€")),
            KeySpec("r", hint = "4", alternates = listOf("4")),
            KeySpec("t", hint = "5", alternates = listOf("5", "þ")),
            KeySpec("y", hint = "6", alternates = listOf("6", "ü", "ý")),
            KeySpec("u", hint = "7", alternates = listOf("7", "ü", "ú", "ù", "û")),
            KeySpec("i", hint = "8", alternates = listOf("8", "í", "ì", "î", "ï")),
            KeySpec("o", hint = "9", alternates = listOf("9", "ö", "ó", "ò", "ô", "œ")),
            KeySpec("p", hint = "0", alternates = listOf("0"))
        ),
        listOf(
            KeySpec("a", alternates = listOf("ä", "á", "à", "â", "ã", "æ", "@")),
            KeySpec("s", alternates = listOf("ß", "ś", "š", "$")),
            KeySpec("d", alternates = listOf("ð")),
            KeySpec("f"),
            KeySpec("g"),
            KeySpec("h"),
            KeySpec("j"),
            KeySpec("k"),
            KeySpec("l")
        ),
        listOf(
            KeySpec("⇧", type = KeyActionType.SHIFT, weight = 1.4f),
            KeySpec("z", alternates = listOf("ž", "ź")),
            KeySpec("x"),
            KeySpec("c", alternates = listOf("ç", "ć", "č")),
            KeySpec("v"),
            KeySpec("b"),
            KeySpec("n", alternates = listOf("ñ", "ń")),
            KeySpec("m"),
            KeySpec("⌫", type = KeyActionType.BACKSPACE, weight = 1.4f)
        ),
        listOf(
            KeySpec("?123", type = KeyActionType.SWITCH_SYMBOLS, weight = 1.3f),
            KeySpec("😊", type = KeyActionType.EMOJI, weight = 0.95f, alternates = listOf(",", ";")),
            KeySpec("🌐", type = KeyActionType.LANGUAGE, weight = 0.95f),
            KeySpec("space", output = " ", type = KeyActionType.SPACE, weight = 4.2f, alternates = listOf(",", "?", "!", "'", "-", "@")),
            KeySpec(".", alternates = listOf("?", "!", ",", "…", "'"), weight = 0.95f),
            KeySpec("↵", type = KeyActionType.ENTER, weight = 1.45f)
        )
    )

    val devanagariRows: List<List<KeySpec>> = listOf(
        listOf(
            KeySpec("क", alternates = listOf("ख", "क़")),
            KeySpec("ग", alternates = listOf("घ", "ङ")),
            KeySpec("च", alternates = listOf("छ", "ज", "झ")),
            KeySpec("ट", alternates = listOf("ठ", "ड", "ढ", "ण")),
            KeySpec("त", alternates = listOf("थ", "द", "ध")),
            KeySpec("न", alternates = listOf("ञ", "ँ", "ं")),
            KeySpec("प", alternates = listOf("फ", "ब", "भ")),
            KeySpec("म", alternates = listOf("य", "र", "ल")),
            KeySpec("व", alternates = listOf("श", "ष", "स")),
            KeySpec("ह", alternates = listOf("क्ष", "त्र", "ज्ञ"))
        ),
        listOf(
            KeySpec("अ", alternates = listOf("आ", "इ", "ई")),
            KeySpec("ा", alternates = listOf("ॉ")),
            KeySpec("ि", alternates = listOf("ी")),
            KeySpec("ु", alternates = listOf("ू")),
            KeySpec("े", alternates = listOf("ै")),
            KeySpec("ो", alternates = listOf("ौ")),
            KeySpec("्", alternates = listOf("ं", "ँ", "ः")),
            KeySpec("र", alternates = listOf("ड़", "ढ़")),
            KeySpec("य", alternates = listOf("ल", "ळ"))
        ),
        listOf(
            KeySpec("ABC", type = KeyActionType.SWITCH_ALPHA, weight = 1.45f),
            KeySpec("उ", alternates = listOf("ऊ", "ऋ")),
            KeySpec("ए", alternates = listOf("ऐ")),
            KeySpec("ओ", alternates = listOf("औ")),
            KeySpec("द", alternates = listOf("ध")),
            KeySpec("स", alternates = listOf("श", "ष")),
            KeySpec("न"),
            KeySpec("।", alternates = listOf("?", "!")),
            KeySpec("⌫", type = KeyActionType.BACKSPACE, weight = 1.45f)
        ),
        listOf(
            KeySpec("?123", type = KeyActionType.SWITCH_SYMBOLS, weight = 1.35f),
            KeySpec("🌐", type = KeyActionType.LANGUAGE, weight = 1.0f),
            KeySpec("😊", type = KeyActionType.EMOJI, weight = 1.0f),
            KeySpec("space", output = " ", type = KeyActionType.SPACE, weight = 4.65f, alternates = listOf("।", ".", ",", "?", "!")),
            KeySpec("↵", type = KeyActionType.ENTER, weight = 1.5f)
        )
    )

    val symbolRows: List<List<KeySpec>> = listOf(
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").map { KeySpec(it) },
        listOf("@", "#", "$", "_", "&", "-", "+", "(", ")", "/").map { KeySpec(it) },
        listOf(
            KeySpec("=\\<", type = KeyActionType.SWITCH_EXTENDED, weight = 1.45f),
            KeySpec("*"), KeySpec("\""), KeySpec("'"), KeySpec(":"),
            KeySpec(";"), KeySpec("!"), KeySpec("?"),
            KeySpec("⌫", type = KeyActionType.BACKSPACE, weight = 1.45f)
        ),
        listOf(
            KeySpec("ABC", type = KeyActionType.SWITCH_ALPHA, weight = 1.35f),
            KeySpec("😊", type = KeyActionType.EMOJI, weight = 1.0f),
            KeySpec(",", alternates = listOf(";")),
            KeySpec("space", output = " ", type = KeyActionType.SPACE, weight = 3.8f),
            KeySpec(".", alternates = listOf("…")),
            KeySpec("↵", type = KeyActionType.ENTER, weight = 1.5f)
        )
    )

    val extendedSymbolRows: List<List<KeySpec>> = listOf(
        listOf("~", "`", "|", "•", "√", "π", "÷", "×", "¶", "△").map { KeySpec(it) },
        listOf("£", "¢", "€", "¥", "^", "°", "=", "{", "}", "\\").map { KeySpec(it) },
        listOf(
            KeySpec("?123", type = KeyActionType.SWITCH_SYMBOLS, weight = 1.45f),
            KeySpec("%"), KeySpec("©"), KeySpec("®"), KeySpec("™"),
            KeySpec("✓"), KeySpec("["), KeySpec("]"),
            KeySpec("⌫", type = KeyActionType.BACKSPACE, weight = 1.45f)
        ),
        listOf(
            KeySpec("ABC", type = KeyActionType.SWITCH_ALPHA, weight = 1.35f),
            KeySpec("😊", type = KeyActionType.EMOJI, weight = 1.0f),
            KeySpec("<"),
            KeySpec("space", output = " ", type = KeyActionType.SPACE, weight = 3.8f),
            KeySpec(">"),
            KeySpec("↵", type = KeyActionType.ENTER, weight = 1.5f)
        )
    )

    fun rowsFor(page: KeyboardPage, includeNumberRow: Boolean = false): List<List<KeySpec>> = when (page) {
        KeyboardPage.ALPHA -> if (includeNumberRow) listOf(numberRow) + qwertyRows else qwertyRows
        KeyboardPage.DEVANAGARI -> if (includeNumberRow) listOf(numberRow) + devanagariRows else devanagariRows
        KeyboardPage.SYMBOLS -> symbolRows
        KeyboardPage.SYMBOLS_EXT -> extendedSymbolRows
    }

    /** Normalized [0..1] key center coordinates for zero-allocation gesture typing. */
    val qwertyKeyCenters: Map<Char, Pair<Float, Float>> = buildMap {
        val row0 = "qwertyuiop"
        val row1 = "asdfghjkl"
        val row2 = "zxcvbnm"
        row0.forEachIndexed { i, c -> put(c, Pair((i + 0.5f) / 10f, 0.16f)) }
        row1.forEachIndexed { i, c -> put(c, Pair((i + 0.95f) / 10f, 0.50f)) }
        row2.forEachIndexed { i, c -> put(c, Pair((i + 1.95f) / 10f, 0.84f)) }
    }
}
