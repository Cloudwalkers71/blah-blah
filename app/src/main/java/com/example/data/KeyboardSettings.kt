package com.example.data

import androidx.compose.runtime.Immutable
import com.example.ui.theme.GlossThemeId
import com.example.ui.theme.KeyboardFontId

enum class SoundProfile(val id: String, val displayName: String) {
    CRYSTAL("crystal", "Crystal Click"),
    THOCK("thock", "Mech Thock"),
    DROP("drop", "Water Drop"),
    TYPEWRITER("typewriter", "Typewriter"),
    SILENT("silent", "Silent");

    companion object {
        fun fromId(id: String): SoundProfile = entries.firstOrNull { it.id == id } ?: CRYSTAL
    }
}

enum class HapticProfile(val id: String, val displayName: String) {
    CRISP("crisp", "Crisp"),
    SOFT("soft", "Soft"),
    HEAVY("heavy", "Heavy"),
    DOUBLE("double", "Double-Tap"),
    OFF("off", "Off");

    companion object {
        fun fromId(id: String): HapticProfile = entries.firstOrNull { it.id == id } ?: CRISP
    }
}

enum class SupportedLanguage(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val shortCode: String,
    val speechLocale: String,
    val isDevanagari: Boolean = false
) {
    ENGLISH("en", "English", "English", "EN", "en-US"),
    NEPALI("ne", "Nepali", "नेपाली", "NE", "ne-NP", isDevanagari = true),
    SPANISH("es", "Spanish", "Español", "ES", "es-ES"),
    FRENCH("fr", "French", "Français", "FR", "fr-FR"),
    GERMAN("de", "German", "Deutsch", "DE", "de-DE"),
    HINDI("hi", "Hindi", "हिन्दी", "HI", "hi-IN", isDevanagari = true);

    companion object {
        val defaultCodes: List<String> = entries.map { it.code }
        fun fromCode(code: String): SupportedLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

@Immutable
data class KeyboardPreferences(
    val themeId: GlossThemeId = GlossThemeId.TWILIGHT_GLASS,
    val keyboardOpacity: Float = 0.46f,
    val tintStrength: Float = 0.24f,
    val glossIntensity: Float = 0.92f,
    val rimGlowEnabled: Boolean = false,
    val showNumberRow: Boolean = true,
    val showNumericHints: Boolean = false,
    val keyPopupEnabled: Boolean = true,
    val typingRipplesEnabled: Boolean = true,
    val cornerRadiusDp: Float = 9f,
    val keyHeightDp: Float = 48f,
    val ecoModeEnabled: Boolean = false,
    val soundEnabled: Boolean = false,
    val soundProfile: SoundProfile = SoundProfile.CRYSTAL,
    val soundVolume: Float = 0.65f,
    val hapticProfile: HapticProfile = HapticProfile.CRISP,
    val hapticDurationMs: Int = 12,
    val hapticStrength: Float = 0.75f,
    val fontId: KeyboardFontId = KeyboardFontId.SYSTEM_SANS,
    val customFontPath: String? = null,
    val customFontName: String? = null,
    val enabledLanguageCodes: List<String> = SupportedLanguage.defaultCodes,
    val activeLanguageCode: String = SupportedLanguage.ENGLISH.code,
    val devanagariScriptMode: Boolean = false,
    val gestureTypingEnabled: Boolean = true,
    val autoCorrectEnabled: Boolean = true,
    val recentEmojis: List<String> = emptyList(),
    val activationBannerDismissed: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val privacyAccepted: Boolean = false
)
