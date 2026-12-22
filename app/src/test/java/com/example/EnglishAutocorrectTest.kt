package com.example

import com.example.engine.EnglishAutocorrectEngine
import com.example.engine.MultilingualDictionary
import com.example.ui.theme.GlossThemeId
import com.example.ui.theme.GlossThemes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EnglishAutocorrectTest {

    @Test
    fun `transpositions and adjacent qwerty typos auto-correct accurately`() {
        assertEquals("the", EnglishAutocorrectEngine.autoCorrectOnCommit("teh", ""))
        assertEquals("the", EnglishAutocorrectEngine.autoCorrectOnCommit("hte", ""))
        assertEquals("receive", EnglishAutocorrectEngine.autoCorrectOnCommit("recieve", ""))
        assertEquals("friend", EnglishAutocorrectEngine.autoCorrectOnCommit("freind", ""))
        assertEquals("hello", EnglishAutocorrectEngine.autoCorrectOnCommit("helo", ""))
        assertEquals("morning", EnglishAutocorrectEngine.autoCorrectOnCommit("mornimg", "good"))
        assertEquals("work", EnglishAutocorrectEngine.autoCorrectOnCommit("wprk", ""))
        assertEquals("thank you", EnglishAutocorrectEngine.autoCorrectOnCommit("thankyou", ""))
        assertEquals("responsive", EnglishAutocorrectEngine.autoCorrectOnCommit("responsve", ""))
        assertEquals("mechanics", EnglishAutocorrectEngine.autoCorrectOnCommit("menchanucs", ""))
        assertEquals("ripple", EnglishAutocorrectEngine.autoCorrectOnCommit("rippple", ""))
        assertEquals("word", EnglishAutocorrectEngine.autoCorrectOnCommit("wrod", ""))
        assertEquals("from", EnglishAutocorrectEngine.autoCorrectOnCommit("frim", ""))
    }

    @Test
    fun `oxford dictionary spelling traps and doubled characters auto-correct`() {
        assertEquals("definitely", EnglishAutocorrectEngine.autoCorrectOnCommit("definately", ""))
        assertEquals("accommodate", EnglishAutocorrectEngine.autoCorrectOnCommit("accomodate", ""))
        assertEquals("environment", EnglishAutocorrectEngine.autoCorrectOnCommit("enviroment", ""))
        assertEquals("government", EnglishAutocorrectEngine.autoCorrectOnCommit("goverment", ""))
        assertEquals("occurred", EnglishAutocorrectEngine.autoCorrectOnCommit("occured", ""))
        assertEquals("separate", EnglishAutocorrectEngine.autoCorrectOnCommit("seperate", ""))
        assertEquals("bureaucracy", EnglishAutocorrectEngine.autoCorrectOnCommit("bureacracy", ""))
        assertEquals("millennium", EnglishAutocorrectEngine.autoCorrectOnCommit("millenium", ""))
        assertEquals("hello", EnglishAutocorrectEngine.autoCorrectOnCommit("helllo", ""))
        assertEquals("until", EnglishAutocorrectEngine.autoCorrectOnCommit("untill", ""))
        assertEquals("beginning", EnglishAutocorrectEngine.autoCorrectOnCommit("begining", ""))
    }

    @Test
    fun `casing preservation, contractions, acronyms, and valid inflections behave safely`() {
        assertEquals("Hello", EnglishAutocorrectEngine.autoCorrectOnCommit("Helo", ""))
        assertEquals("I", EnglishAutocorrectEngine.autoCorrectOnCommit("i", ""))
        assertEquals("I'm", EnglishAutocorrectEngine.autoCorrectOnCommit("im", ""))
        assertEquals("don't", EnglishAutocorrectEngine.autoCorrectOnCommit("dont", ""))

        // Acronyms and valid inflections must not be overwritten
        assertNull(EnglishAutocorrectEngine.autoCorrectOnCommit("NASA", ""))
        assertNull(EnglishAutocorrectEngine.autoCorrectOnCommit("API", ""))
        assertNull(EnglishAutocorrectEngine.autoCorrectOnCommit("accommodating", ""))
        assertNull(EnglishAutocorrectEngine.autoCorrectOnCommit("achievements", ""))
        assertNull(EnglishAutocorrectEngine.autoCorrectOnCommit("environments", ""))
        assertNull(EnglishAutocorrectEngine.autoCorrectOnCommit("heavy", ""))
        assertNull(EnglishAutocorrectEngine.autoCorrectOnCommit("rain", "heavy"))
    }

    @Test
    fun `oxford collocations boost next word hints and suggestions`() {
        val heavyNext = MultilingualDictionary.suggest("en", "", "heavy")
        assertEquals("rain", heavyNext.first())

        val strongNext = MultilingualDictionary.suggest("en", "", "strong")
        assertEquals("wind", strongNext.first())

        val reachNext = MultilingualDictionary.suggest("en", "", "reach")
        assertEquals("agreement", reachNext.first())

        val bitterlyNext = MultilingualDictionary.suggest("en", "", "bitterly")
        assertEquals("cold", bitterlyNext.first())
    }

    @Test
    fun `forgotten bridge word auto-insert catches skipped words and guards valid grammar`() {
        assertEquals("am", EnglishAutocorrectEngine.detectForgottenBridgeWord("", "I", "going"))
        assertEquals("to", EnglishAutocorrectEngine.detectForgottenBridgeWord("", "want", "go"))
        assertEquals("you", EnglishAutocorrectEngine.detectForgottenBridgeWord("", "thank", "much"))
        assertEquals("of", EnglishAutocorrectEngine.detectForgottenBridgeWord("", "one", "the"))
        assertEquals("for", EnglishAutocorrectEngine.detectForgottenBridgeWord("", "wait", "me"))
        assertEquals("is", EnglishAutocorrectEngine.detectForgottenBridgeWord("", "there", "a"))
        assertEquals("me", EnglishAutocorrectEngine.detectForgottenBridgeWord("", "let", "know"))

        // Context guards prevent duplicate insertion on already-grammatical phrases
        assertNull(EnglishAutocorrectEngine.detectForgottenBridgeWord("are", "you", "going"))
        assertNull(EnglishAutocorrectEngine.detectForgottenBridgeWord("is", "this", "good"))
        assertNull(EnglishAutocorrectEngine.detectForgottenBridgeWord("to", "want", "go"))
        assertNull(EnglishAutocorrectEngine.detectForgottenBridgeWord("am", "I", "going"))
        assertNull(EnglishAutocorrectEngine.detectForgottenBridgeWord("", "most", "people"))
    }

    @Test
    fun `personal typing learner next words populate slot 2 while slot 1 stays grammar continuity`() {
        val hints = MultilingualDictionary.suggest(
            code = "en",
            currentWord = "",
            previousWord = "am",
            twoWordsAgo = "I",
            personalNextWords = listOf("Alex")
        )
        assertEquals(3, hints.size)
        assertEquals("going", hints[0])   // Slot 1: grammar / sentence continuity
        assertEquals("Alex", hints[1])    // Slot 2: user's personal preference
        assertEquals(3, hints.map { it.lowercase() }.toSet().size) // Slot 3: distinct smart pick
    }

    @Test
    fun `tht yime and dropped-vowel typos fix even when previously seen in user boosts`() {
        val poisonedBoosts = mapOf("tht" to 4, "yime" to 5)
        assertEquals("that", EnglishAutocorrectEngine.autoCorrectOnCommit("tht", "", poisonedBoosts))
        assertEquals("time", EnglishAutocorrectEngine.autoCorrectOnCommit("yime", "", poisonedBoosts))
        assertEquals("grammar", EnglishAutocorrectEngine.autoCorrectOnCommit("gammar", ""))
        assertEquals("sentences", EnglishAutocorrectEngine.autoCorrectOnCommit("sentneces", ""))
        assertEquals("autocorrect", EnglishAutocorrectEngine.autoCorrectOnCommit("autocoreect", ""))
        assertEquals("what", EnglishAutocorrectEngine.autoCorrectOnCommit("wht", ""))
        assertEquals("from", EnglishAutocorrectEngine.autoCorrectOnCommit("frm", ""))
    }

    @Test
    fun `v1 through v5 verb forms validate cleanly and wrong tense fixes in context`() {
        // All 5 forms of core irregular verbs are valid words
        listOf("see", "saw", "seen", "seeing", "sees", "write", "wrote", "written", "writing", "writes").forEach {
            assertTrue("Expected $it to be valid", EnglishAutocorrectEngine.isValidWord(it))
        }

        // Auxiliary + verb tense agreement corrections
        assertEquals("seen", EnglishAutocorrectEngine.autoCorrectOnCommit("saw", "have", twoWordsAgo = "I"))
        assertEquals("gone", EnglishAutocorrectEngine.autoCorrectOnCommit("went", "has", twoWordsAgo = "she"))
        assertEquals("written", EnglishAutocorrectEngine.autoCorrectOnCommit("wrote", "had", twoWordsAgo = "he"))
        assertEquals("going", EnglishAutocorrectEngine.autoCorrectOnCommit("go", "am", twoWordsAgo = "I"))
        assertEquals("seeing", EnglishAutocorrectEngine.autoCorrectOnCommit("see", "is", twoWordsAgo = "she"))
        assertEquals("go", EnglishAutocorrectEngine.autoCorrectOnCommit("went", "didn't", twoWordsAgo = "I"))
        assertEquals("see", EnglishAutocorrectEngine.autoCorrectOnCommit("saw", "will", twoWordsAgo = "we"))
        assertEquals("goes", EnglishAutocorrectEngine.autoCorrectOnCommit("go", "he"))
    }

    @Test
    fun `liquid glass theme is registered with droplet keycap styling`() {
        val spec = GlossThemes.byId(GlossThemeId.LIQUID_GLASS)
        assertEquals("Liquid Glass", spec.id.displayName)
        assertTrue(spec.isLiquidDroplet)
    }

    @Test
    fun `frosted dark mode theme uses translucent grey keys, white text, and no hard edge border`() {
        val spec = GlossThemes.byId(GlossThemeId.DARK_PLAIN)
        assertEquals("Dark Mode", spec.id.displayName)
        assertTrue(spec.isPlainMatte)
        assertFalse(spec.isLight)
        assertFalse(spec.isLiquidDroplet)
        assertEquals(androidx.compose.ui.graphics.Color.White, spec.textPrimary)
        assertEquals(0f, spec.keyBorder.alpha, 0.001f)
        assertTrue(spec.sheenColor.alpha > 0.5f)
        assertTrue(spec.keyTop.alpha in 0.4f..0.85f)
    }

    @Test
    fun `undone raw word is suppressed and disabled autocorrect avoids fuzzy replacement`() {
        assertNull(
            EnglishAutocorrectEngine.autoCorrectOnCommit(
                rawWord = "helo",
                previousWord = "",
                undoneRawWords = setOf("helo")
            )
        )

        val enabledSuggestions = MultilingualDictionary.suggest(
            code = "en",
            currentWord = "helo",
            previousWord = "",
            autoCorrectEnabled = true
        )
        assertEquals("hello", enabledSuggestions.first())

        val disabledSuggestions = MultilingualDictionary.suggest(
            code = "en",
            currentWord = "helo",
            previousWord = "",
            autoCorrectEnabled = false
        )
        assertFalse("hello" in disabledSuggestions)
        assertTrue(EnglishAutocorrectEngine.isValidWord("accommodation"))
    }
}
