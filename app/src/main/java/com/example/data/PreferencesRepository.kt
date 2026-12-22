package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.GlossThemeId
import com.example.ui.theme.KeyboardFontId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.glossKeyDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "glosskey_prefs"
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_ID = stringPreferencesKey("theme_id")
        val KEYBOARD_OPACITY = floatPreferencesKey("keyboard_opacity_glass")
        val TINT_STRENGTH = floatPreferencesKey("tint_strength")
        val GLOSS_INTENSITY = floatPreferencesKey("gloss_intensity")
        val RIM_GLOW = booleanPreferencesKey("rim_glow")
        val SHOW_NUMBER_ROW = booleanPreferencesKey("show_number_row")
        val SHOW_NUMERIC_HINTS = booleanPreferencesKey("show_numeric_hints")
        val KEY_POPUP = booleanPreferencesKey("key_popup")
        val TYPING_RIPPLES = booleanPreferencesKey("typing_ripples")
        val CORNER_RADIUS = floatPreferencesKey("corner_radius_rect")
        val KEY_HEIGHT = floatPreferencesKey("key_height")
        val ECO_MODE = booleanPreferencesKey("eco_mode")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SOUND_PROFILE = stringPreferencesKey("sound_profile")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")
        val HAPTIC_PROFILE = stringPreferencesKey("haptic_profile")
        val HAPTIC_DURATION = intPreferencesKey("haptic_duration")
        val HAPTIC_STRENGTH = floatPreferencesKey("haptic_strength")
        val FONT_ID = stringPreferencesKey("font_id")
        val CUSTOM_FONT_PATH = stringPreferencesKey("custom_font_path")
        val CUSTOM_FONT_NAME = stringPreferencesKey("custom_font_name")
        val ENABLED_LANGUAGES = stringPreferencesKey("enabled_languages")
        val ACTIVE_LANGUAGE = stringPreferencesKey("active_language")
        val DEVANAGARI_MODE = booleanPreferencesKey("devanagari_mode")
        val GESTURE_TYPING = booleanPreferencesKey("gesture_typing")
        val AUTO_CORRECT = booleanPreferencesKey("auto_correct")
        val RECENT_EMOJIS = stringPreferencesKey("recent_emojis")
        val ACTIVATION_DISMISSED = booleanPreferencesKey("activation_dismissed")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val PRIVACY_ACCEPTED = booleanPreferencesKey("privacy_accepted")
    }

    val preferencesFlow: Flow<KeyboardPreferences> = context.applicationContext.glossKeyDataStore.data
        .catch { e ->
            if (e is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw e
        }
        .map { prefs ->
            val enabledRaw = prefs[Keys.ENABLED_LANGUAGES]
            val enabledList = enabledRaw
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { code -> SupportedLanguage.entries.any { it.code == code } }
                ?.distinct()
                ?.takeIf { it.isNotEmpty() }
                ?: SupportedLanguage.defaultCodes

            val activeRaw = prefs[Keys.ACTIVE_LANGUAGE] ?: SupportedLanguage.ENGLISH.code
            val activeCode = if (activeRaw in enabledList) activeRaw else enabledList.first()

            val recentRaw = prefs[Keys.RECENT_EMOJIS].orEmpty()
            val recent = if (recentRaw.isBlank()) emptyList()
            else recentRaw.split("\u001F").filter { it.isNotBlank() }.take(40)

            KeyboardPreferences(
                themeId = GlossThemeId.fromId(prefs[Keys.THEME_ID] ?: GlossThemeId.TWILIGHT_GLASS.id),
                keyboardOpacity = (prefs[Keys.KEYBOARD_OPACITY] ?: 0.46f).coerceIn(0.15f, 1f),
                tintStrength = (prefs[Keys.TINT_STRENGTH] ?: 0.24f).coerceIn(0f, 1f),
                glossIntensity = (prefs[Keys.GLOSS_INTENSITY] ?: 0.92f).coerceIn(0.15f, 1f),
                rimGlowEnabled = prefs[Keys.RIM_GLOW] ?: false,
                showNumberRow = prefs[Keys.SHOW_NUMBER_ROW] ?: true,
                showNumericHints = prefs[Keys.SHOW_NUMERIC_HINTS] ?: false,
                keyPopupEnabled = prefs[Keys.KEY_POPUP] ?: true,
                typingRipplesEnabled = prefs[Keys.TYPING_RIPPLES] ?: true,
                cornerRadiusDp = (prefs[Keys.CORNER_RADIUS] ?: 9f).coerceIn(4f, 18f),
                keyHeightDp = (prefs[Keys.KEY_HEIGHT] ?: 48f).coerceIn(38f, 56f),
                ecoModeEnabled = prefs[Keys.ECO_MODE] ?: false,
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: false,
                soundProfile = SoundProfile.fromId(prefs[Keys.SOUND_PROFILE] ?: SoundProfile.CRYSTAL.id),
                soundVolume = (prefs[Keys.SOUND_VOLUME] ?: 0.65f).coerceIn(0f, 1f),
                hapticProfile = HapticProfile.fromId(prefs[Keys.HAPTIC_PROFILE] ?: HapticProfile.CRISP.id),
                hapticDurationMs = (prefs[Keys.HAPTIC_DURATION] ?: 12).coerceIn(5, 36),
                hapticStrength = (prefs[Keys.HAPTIC_STRENGTH] ?: 0.75f).coerceIn(0.15f, 1f),
                fontId = KeyboardFontId.fromId(prefs[Keys.FONT_ID] ?: KeyboardFontId.SYSTEM_SANS.id),
                customFontPath = prefs[Keys.CUSTOM_FONT_PATH],
                customFontName = prefs[Keys.CUSTOM_FONT_NAME],
                enabledLanguageCodes = enabledList,
                activeLanguageCode = activeCode,
                devanagariScriptMode = prefs[Keys.DEVANAGARI_MODE] ?: false,
                gestureTypingEnabled = prefs[Keys.GESTURE_TYPING] ?: true,
                autoCorrectEnabled = prefs[Keys.AUTO_CORRECT] ?: true,
                recentEmojis = recent,
                activationBannerDismissed = prefs[Keys.ACTIVATION_DISMISSED] ?: false,
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
                privacyAccepted = prefs[Keys.PRIVACY_ACCEPTED] ?: false
            )
        }

    suspend fun setTheme(id: GlossThemeId) {
        context.applicationContext.glossKeyDataStore.edit { it[Keys.THEME_ID] = id.id }
    }

    suspend fun setKeyboardOpacity(value: Float) {
        context.applicationContext.glossKeyDataStore.edit {
            it[Keys.KEYBOARD_OPACITY] = value.coerceIn(0.15f, 1f)
        }
    }

    suspend fun setTintStrength(value: Float) {
        context.applicationContext.glossKeyDataStore.edit {
            it[Keys.TINT_STRENGTH] = value.coerceIn(0f, 1f)
        }
    }

    suspend fun setGlossIntensity(value: Float) {
        context.applicationContext.glossKeyDataStore.edit {
            it[Keys.GLOSS_INTENSITY] = value.coerceIn(0.15f, 1f)
        }
    }

    suspend fun setRimGlow(enabled: Boolean) {
        context.applicationContext.glossKeyDataStore.edit { it[Keys.RIM_GLOW] = enabled }
    }

    suspend fun setShowNumberRow(enabled: Boolean) {
        context.applicationContext.glossKeyDataStore.edit { it[Keys.SHOW_NUMBER_ROW] = enabled }
    }

    suspend fun setShowNumericHints(enabled: Boolean) {
        context.applicationContext.glossKeyDataStore.edit { it[Keys.SHOW_NUMERIC_HINTS] = enabled }
    }

    suspend fun setKeyPopupEnabled(enabled: Boolean) {
        context.applicationContext.glossKeyDataStore.edit { it[Keys.KEY_POPUP] = enabled }
    }

    suspend fun setTypingRipples(enabled: Boolean) {
        context.applicationContext.glossKeyDataStore.edit { it[Keys.TYPING_RIPPLES] = enabled }
    }

    suspend fun setCornerRadius(dp: Float) {
        context.applicationContext.glossKeyDataStore.edit {
            it[Keys.CORNER_RADIUS] = dp.coerceIn(4f, 18f)
        }
    }

    suspend fun setKeyHeight(dp: Float) {
        context.applicationContext.glossKeyDataStore.edit {
            it[Keys.KEY_HEIGHT] = dp.coerceIn(38f, 56f)
        }
    }

    suspend fun setEcoMode(enabled: Boolean) {
        context.applicationContext.glossKeyDataStore.edit { it[Keys.ECO_MODE] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.applicationContext.glossKeyDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setSoundProfile(profile: SoundProfile) {
        context.applicationContext.glossKeyDataStore.edit { it[Keys.SOUND_PROFILE] = profile.id }
    }

    suspend fun setSoundVolume(volume: Float) {
        context.applicationContext.glossKeyDataStore.edit {
            it[Keys.SOUND_VOLUME] = volume.coerceIn(0f, 1f)
        }
    }

    suspend fun setHapticProfile(profile: HapticProfile) {
        context.applicationContext.glossKeyDataStore.edit { it[Keys.HAPTIC_PROFILE] = profile.id }
    }

    suspend fun setHapticDuration(ms: Int) {
        context.applicationContext.glossKeyDataStore.edit {
            it[Keys.HAPTIC_DURATION] = ms.coerceIn(5, 36)
        }
    }

    suspend fun setHapticStrength(value: Float) {
        context.applicationContext.glossKeyDataStore.edit {
            it[Keys.HAPTIC_STRENGTH] = value.coerceIn(0.15f, 1f)
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean, privacyAccepted: Boolean) {
        context.applicationContext.glossKeyDataStore.edit {
            it[Keys.ONBOARDING_COMPLETED] = completed
            it[Keys.PRIVACY_ACCEPTED] = privacyAccepted
        }
    }

    suspend fun setFont(id: KeyboardFontId) {
        context.applicationContext.glossKeyDataStore.edit { it[Keys.FONT_ID] = id.id }
    }

    suspend fun setCustomFont(path: String, displayName: String) {
        context.applicationContext.glossKeyDataStore.edit {
            it[Keys.CUSTOM_FONT_PATH] = path
            it[Keys.CUSTOM_FONT_NAME] = displayName
            it[Keys.FONT_ID] = KeyboardFontId.CUSTOM.id
        }
    }

    suspend fun setActiveLanguage(code: String) {
        context.applicationContext.glossKeyDataStore.edit {
            it[Keys.ACTIVE_LANGUAGE] = code
        }
    }

    suspend fun toggleLanguageEnabled(code: String) {
        context.applicationContext.glossKeyDataStore.edit { prefs ->
            val current = prefs[Keys.ENABLED_LANGUAGES]
                ?.split(",")
                ?.filter { c -> SupportedLanguage.entries.any { it.code == c } }
                ?.toMutableList()
                ?: SupportedLanguage.defaultCodes.toMutableList()
            if (code in current) {
                if (current.size > 1) {
                    current.remove(code)
                    if (prefs[Keys.ACTIVE_LANGUAGE] == code) {
                        prefs[Keys.ACTIVE_LANGUAGE] = current.first()
                    }
                }
            } else {
                current.add(code)
            }
            prefs[Keys.ENABLED_LANGUAGES] = current.distinct().joinToString(",")
        }
    }

    suspend fun setDevanagariScriptMode(enabled: Boolean) {
        context.applicationContext.glossKeyDataStore.edit { it[Keys.DEVANAGARI_MODE] = enabled }
    }

    suspend fun setGestureTyping(enabled: Boolean) {
        context.applicationContext.glossKeyDataStore.edit { it[Keys.GESTURE_TYPING] = enabled }
    }

    suspend fun setAutoCorrect(enabled: Boolean) {
        context.applicationContext.glossKeyDataStore.edit { it[Keys.AUTO_CORRECT] = enabled }
    }

    suspend fun pushRecentEmoji(emoji: String) {
        context.applicationContext.glossKeyDataStore.edit { prefs ->
            val existing = prefs[Keys.RECENT_EMOJIS]
                .orEmpty()
                .split("\u001F")
                .filter { it.isNotBlank() && it != emoji }
            val updated = (listOf(emoji) + existing).take(40)
            prefs[Keys.RECENT_EMOJIS] = updated.joinToString("\u001F")
        }
    }

    suspend fun setActivationBannerDismissed(dismissed: Boolean) {
        context.applicationContext.glossKeyDataStore.edit {
            it[Keys.ACTIVATION_DISMISSED] = dismissed
        }
    }
}
