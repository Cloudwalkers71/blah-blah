package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class GlossThemeId(val id: String, val displayName: String, val tagline: String) {
    TWILIGHT_GLASS("twilight_glass", "Twilight Glass", "Frosted dusk bokeh & luminous glass rims"),
    LIQUID_GLASS("liquid_glass", "Liquid Glass", "Smoked slate & sculpted water-droplet keys"),
    DARK_PLAIN("dark_plain", "Dark Mode", "Frosted smoked-grey gloss & crisp white text"),
    LAVENDER_FROST("lavender_frost", "Lavender Frost", "Blush glass & periwinkle tint"),
    ARCTIC_BLUE("arctic_blue", "Arctic Blue", "Pearl glass & glacial blue tint"),
    NEON_PINK("neon_pink", "Neon Pink", "Pearl glass & sakura pink tint"),
    SUNSET_ORANGE("sunset_orange", "Sunset Orange", "Warm pearl glass & peach tint");

    companion object {
        fun fromId(id: String): GlossThemeId =
            entries.firstOrNull { it.id == id } ?: TWILIGHT_GLASS
    }
}

@Immutable
data class GlossThemeSpec(
    val id: GlossThemeId,
    val isLight: Boolean,
    val isLiquidDroplet: Boolean = false,
    val isPlainMatte: Boolean = false,
    val surface: Color,
    val surfaceElevated: Color,
    val keyboardDeckTop: Color,
    val keyboardDeckBottom: Color,
    val tintColor: Color,
    val ambientOrb1: Color,
    val ambientOrb2: Color,
    val ambientOrb3: Color,
    val keyTop: Color,
    val keyBottom: Color,
    val keyPressedTop: Color,
    val keyPressedBottom: Color,
    val specialKeyTop: Color,
    val specialKeyBottom: Color,
    val accentKeyBg: Color,
    val accentKeyContent: Color,
    val keyShadow: Color,
    val keyBorder: Color,
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val rimStart: Color,
    val rimEnd: Color,
    val sheenColor: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val trailColor: Color,
    val success: Color,
    val danger: Color
)

object GlossThemes {
    /**
     * Exact frosted liquid-glass theme modeled on the user's reference screenshot:
     * warm peach-cream bokeh upper left, soft blush haze mid-left, deep twilight indigo
     * right/bottom, translucent milky-tinted keys, razor-crisp white 4-sided rims, and a
     * slightly brighter frosted periwinkle-silver Enter pill.
     */
    val TwilightGlass = GlossThemeSpec(
        id = GlossThemeId.TWILIGHT_GLASS,
        isLight = false,
        surface = Color(0xFF141224),
        surfaceElevated = Color(0xFF211D33),
        keyboardDeckTop = Color(0xFF6B5A6C),
        keyboardDeckBottom = Color(0xFF111021),
        tintColor = Color(0xFF5D4F7A),
        ambientOrb1 = Color(0xFFD99A82),
        ambientOrb2 = Color(0xFFE6DAD2),
        ambientOrb3 = Color(0xFF473A72),
        keyTop = Color(0x30F0ECFA),
        keyBottom = Color(0x1EAFA8C8),
        keyPressedTop = Color(0x66EAE4FA),
        keyPressedBottom = Color(0x4CB3A8CF),
        specialKeyTop = Color(0x2AD6D0E8),
        specialKeyBottom = Color(0x1B8C84A8),
        accentKeyBg = Color(0xC2848DA8),
        accentKeyContent = Color(0xFFFFFFFF),
        keyShadow = Color(0x33000000),
        keyBorder = Color(0xCCFFFFFF),
        primary = Color(0xFFB5A9F5),
        onPrimary = Color(0xFF141224),
        secondary = Color(0xFFEBB49E),
        rimStart = Color(0xFFFFFFFF),
        rimEnd = Color(0xFFDAD2F2),
        sheenColor = Color(0xFFFFFFFF),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFCCC4DF),
        trailColor = Color(0xFFDAD2FA),
        success = Color(0xFF34D399),
        danger = Color(0xFFF0627A)
    )

    /**
     * Smoked dark slate-teal backdrop with sculpted 3D water-droplet glass keycaps,
     * crisp top specular arcs, and luminous aqua-ice lower meniscus highlights.
     */
    val LiquidGlass = GlossThemeSpec(
        id = GlossThemeId.LIQUID_GLASS,
        isLight = false,
        isLiquidDroplet = true,
        surface = Color(0xFF0C1417),
        surfaceElevated = Color(0xFF152024),
        keyboardDeckTop = Color(0xFF212E32),
        keyboardDeckBottom = Color(0xFF0A1114),
        tintColor = Color(0xFF2A4249),
        ambientOrb1 = Color(0xFF3B5E68),
        ambientOrb2 = Color(0xFF274249),
        ambientOrb3 = Color(0xFF15272C),
        keyTop = Color(0x6E27373D),
        keyBottom = Color(0x8E10191C),
        keyPressedTop = Color(0xB43D565F),
        keyPressedBottom = Color(0xA41B2B30),
        specialKeyTop = Color(0x802E4148),
        specialKeyBottom = Color(0x9C142024),
        accentKeyBg = Color(0x943C545E),
        accentKeyContent = Color(0xFFFFFFFF),
        keyShadow = Color(0x52000000),
        keyBorder = Color(0xB8CBEBF3),
        primary = Color(0xFF9CD4E2),
        onPrimary = Color(0xFF0B1417),
        secondary = Color(0xFFD5F0F7),
        rimStart = Color(0xF0FFFFFF),
        rimEnd = Color(0xFF8CC5D4),
        sheenColor = Color(0xFFE8FAFF),
        textPrimary = Color(0xFFF7FCFE),
        textSecondary = Color(0xFFABC3CA),
        trailColor = Color(0xFFAADEEB),
        success = Color(0xFF34D399),
        danger = Color(0xFFF0627A)
    )

    /**
     * Frosted smoked-grey dark mode with subtle glossy surface depth, crisp white text,
     * and minimal clean keycaps without loud edge lighting.
     */
    val DarkPlain = GlossThemeSpec(
        id = GlossThemeId.DARK_PLAIN,
        isLight = false,
        isPlainMatte = true,
        surface = Color(0xFF101012),
        surfaceElevated = Color(0xFF1C1C1F),
        keyboardDeckTop = Color(0xFF202024),
        keyboardDeckBottom = Color(0xFF101012),
        tintColor = Color(0xFF34343A),
        ambientOrb1 = Color(0xFF5A5A64),
        ambientOrb2 = Color(0xFF42424A),
        ambientOrb3 = Color(0xFF2A2A30),
        keyTop = Color(0x9C505054),
        keyBottom = Color(0x8A343438),
        keyPressedTop = Color(0xCC68686E),
        keyPressedBottom = Color(0xBA49494F),
        specialKeyTop = Color(0x883A3A3E),
        specialKeyBottom = Color(0x7C252528),
        accentKeyBg = Color(0xBA5A5A60),
        accentKeyContent = Color(0xFFFFFFFF),
        keyShadow = Color(0x28000000),
        keyBorder = Color.Transparent,
        primary = Color(0xFFE0E0E4),
        onPrimary = Color(0xFF121214),
        secondary = Color(0xFFB4B4BC),
        rimStart = Color.Transparent,
        rimEnd = Color.Transparent,
        sheenColor = Color(0xFFFFFFFF),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFC2C2C8),
        trailColor = Color(0xFFE2E2E6),
        success = Color(0xFF34D399),
        danger = Color(0xFFF0627A)
    )

    val LavenderFrost = GlossThemeSpec(
        id = GlossThemeId.LAVENDER_FROST,
        isLight = true,
        surface = Color(0xFFF6F1F8),
        surfaceElevated = Color(0xFFFFFFFF),
        keyboardDeckTop = Color(0xFFF2EBF4),
        keyboardDeckBottom = Color(0xFFECE6F1),
        tintColor = Color(0xFFD8CBEF),
        ambientOrb1 = Color(0xFF5D4B74),
        ambientOrb2 = Color(0xFFB58EA8),
        ambientOrb3 = Color(0xFF9F9CF0),
        keyTop = Color(0xA6FFFFFF),
        keyBottom = Color(0x7AF0E7F7),
        keyPressedTop = Color(0xD8E7E2FB),
        keyPressedBottom = Color(0xC0D9D2F7),
        specialKeyTop = Color(0x8EEAE1F5),
        specialKeyBottom = Color(0x64DFD3EC),
        accentKeyBg = Color(0xFF8E8BEF),
        accentKeyContent = Color(0xFFFFFFFF),
        keyShadow = Color(0x182E2240),
        keyBorder = Color(0x99FFFFFF),
        primary = Color(0xFF7B77E5),
        onPrimary = Color(0xFFFFFFFF),
        secondary = Color(0xFFC084B8),
        rimStart = Color(0xFF8E8BEF),
        rimEnd = Color(0xFFC79CC4),
        sheenColor = Color(0xFFFFFFFF),
        textPrimary = Color(0xFF1E1A2A),
        textSecondary = Color(0xFF635B75),
        trailColor = Color(0xFF8E8BEF),
        success = Color(0xFF159A6C),
        danger = Color(0xFFD93F5E)
    )

    val ArcticBlue = GlossThemeSpec(
        id = GlossThemeId.ARCTIC_BLUE,
        isLight = true,
        surface = Color(0xFFF0F6FC),
        surfaceElevated = Color(0xFFFFFFFF),
        keyboardDeckTop = Color(0xFFEAF3FC),
        keyboardDeckBottom = Color(0xFFE2EEF9),
        tintColor = Color(0xFF9FD9F8),
        ambientOrb1 = Color(0xFF3E6A94),
        ambientOrb2 = Color(0xFF7BC8EC),
        ambientOrb3 = Color(0xFF9BAEEB),
        keyTop = Color(0xA6FFFFFF),
        keyBottom = Color(0x7AE2F0FC),
        keyPressedTop = Color(0xD8D3ECFC),
        keyPressedBottom = Color(0xC0BCE1F8),
        specialKeyTop = Color(0x8EDCEBFA),
        specialKeyBottom = Color(0x64CCE0F5),
        accentKeyBg = Color(0xFF4CA8E8),
        accentKeyContent = Color(0xFFFFFFFF),
        keyShadow = Color(0x18183B5C),
        keyBorder = Color(0xCCFFFFFF),
        primary = Color(0xFF288ED6),
        onPrimary = Color(0xFFFFFFFF),
        secondary = Color(0xFF6FA8EB),
        rimStart = Color(0xFF4CA8E8),
        rimEnd = Color(0xFF8CE0F8),
        sheenColor = Color(0xFFFFFFFF),
        textPrimary = Color(0xFF142436),
        textSecondary = Color(0xFF4F6780),
        trailColor = Color(0xFF38A5EB),
        success = Color(0xFF12966C),
        danger = Color(0xFFD94462)
    )

    val NeonPink = GlossThemeSpec(
        id = GlossThemeId.NEON_PINK,
        isLight = true,
        surface = Color(0xFFFBF1F6),
        surfaceElevated = Color(0xFFFFFFFF),
        keyboardDeckTop = Color(0xFFF9EBF2),
        keyboardDeckBottom = Color(0xFFF5E3EC),
        tintColor = Color(0xFFF6B4D4),
        ambientOrb1 = Color(0xFF8C466F),
        ambientOrb2 = Color(0xFFE993BC),
        ambientOrb3 = Color(0xFFBD8AE2),
        keyTop = Color(0xA6FFFFFF),
        keyBottom = Color(0x7AF9E6F0),
        keyPressedTop = Color(0xD8FBD5E8),
        keyPressedBottom = Color(0xC0F7BDD9),
        specialKeyTop = Color(0x8EF7E1EC),
        specialKeyBottom = Color(0x64EED0E0),
        accentKeyBg = Color(0xFFE86EA9),
        accentKeyContent = Color(0xFFFFFFFF),
        keyShadow = Color(0x184C1F38),
        keyBorder = Color(0xCCFFFFFF),
        primary = Color(0xFFD64C8F),
        onPrimary = Color(0xFFFFFFFF),
        secondary = Color(0xFFB37BD6),
        rimStart = Color(0xFFEC72AE),
        rimEnd = Color(0xFFC084E8),
        sheenColor = Color(0xFFFFFFFF),
        textPrimary = Color(0xFF2B1723),
        textSecondary = Color(0xFF755267),
        trailColor = Color(0xFFE86EA9),
        success = Color(0xFF159A6C),
        danger = Color(0xFFD93F5E)
    )

    val SunsetOrange = GlossThemeSpec(
        id = GlossThemeId.SUNSET_ORANGE,
        isLight = true,
        surface = Color(0xFFFDF4EE),
        surfaceElevated = Color(0xFFFFFFFF),
        keyboardDeckTop = Color(0xFFFAF0E8),
        keyboardDeckBottom = Color(0xFFF6E8DC),
        tintColor = Color(0xFFFAC6A0),
        ambientOrb1 = Color(0xFF8D553D),
        ambientOrb2 = Color(0xFFF2A476),
        ambientOrb3 = Color(0xFFE290A2),
        keyTop = Color(0xA6FFFFFF),
        keyBottom = Color(0x7AFBEBDF),
        keyPressedTop = Color(0xD8FDE0C9),
        keyPressedBottom = Color(0xC0F8CBA8),
        specialKeyTop = Color(0x8EF8E5D7),
        specialKeyBottom = Color(0x64EED5C2),
        accentKeyBg = Color(0xFFEF8A4E),
        accentKeyContent = Color(0xFFFFFFFF),
        keyShadow = Color(0x184E2916),
        keyBorder = Color(0xCCFFFFFF),
        primary = Color(0xFFDA6D30),
        onPrimary = Color(0xFFFFFFFF),
        secondary = Color(0xFFE49B54),
        rimStart = Color(0xFFF29156),
        rimEnd = Color(0xFFF5B672),
        sheenColor = Color(0xFFFFFFFF),
        textPrimary = Color(0xFF2C1B12),
        textSecondary = Color(0xFF785A4A),
        trailColor = Color(0xFFEF8A4E),
        success = Color(0xFF159A6C),
        danger = Color(0xFFD93F54)
    )

    val all: List<GlossThemeSpec> = listOf(
        TwilightGlass,
        LiquidGlass,
        DarkPlain,
        LavenderFrost,
        ArcticBlue,
        NeonPink,
        SunsetOrange
    )

    fun byId(id: GlossThemeId): GlossThemeSpec = when (id) {
        GlossThemeId.TWILIGHT_GLASS -> TwilightGlass
        GlossThemeId.LIQUID_GLASS -> LiquidGlass
        GlossThemeId.DARK_PLAIN -> DarkPlain
        GlossThemeId.LAVENDER_FROST -> LavenderFrost
        GlossThemeId.ARCTIC_BLUE -> ArcticBlue
        GlossThemeId.NEON_PINK -> NeonPink
        GlossThemeId.SUNSET_ORANGE -> SunsetOrange
    }
}
