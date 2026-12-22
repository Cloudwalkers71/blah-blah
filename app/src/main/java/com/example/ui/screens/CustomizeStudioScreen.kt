package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.HapticProfile
import com.example.data.KeyboardPreferences
import com.example.data.SoundProfile
import com.example.data.SupportedLanguage
import com.example.engine.HighRefreshRateHelper
import com.example.ui.theme.GlossThemeSpec
import com.example.ui.theme.GlossThemes
import com.example.ui.theme.KeyboardFontId
import com.example.ui.theme.LocalGlossTheme
import com.example.ui.theme.resolveBuiltInFontFamily
import kotlin.math.roundToInt

@Composable
fun CustomizeStudioScreen(
    viewModel: StudioViewModel,
    prefs: KeyboardPreferences,
    onPickCustomFont: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalGlossTheme.current
    val context = LocalContext.current
    val styleSummary by viewModel.typingStyleSummary.collectAsStateWithLifecycle()
    var showPolicyDialog by remember { mutableStateOf(false) }

    val hairline = theme.textSecondary.copy(alpha = if (theme.isLight) 0.14f else 0.16f)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Text(
                text = "Studio",
                style = MaterialTheme.typography.displayLarge,
                color = theme.textPrimary
            )

            // Appearance Section
            MinimalGroup(label = "Appearance") {
                Column(
                    modifier = Modifier.padding(vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlossThemes.all.forEach { spec ->
                            ThemePreviewCard(
                                spec = spec,
                                selected = spec.id == prefs.themeId,
                                onClick = { viewModel.setTheme(spec.id) }
                            )
                        }
                    }

                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = hairline,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        MinimalSliderRow(
                            label = "Deck Opacity",
                            valueText = "${(prefs.keyboardOpacity * 100).roundToInt()}%",
                            value = prefs.keyboardOpacity,
                            range = 0.15f..1f,
                            onValueChange = { viewModel.setKeyboardOpacity(it) }
                        )
                        MinimalSliderRow(
                            label = "Tint Strength",
                            valueText = "${(prefs.tintStrength * 100).roundToInt()}%",
                            value = prefs.tintStrength,
                            range = 0f..1f,
                            onValueChange = { viewModel.setTintStrength(it) }
                        )
                        MinimalSliderRow(
                            label = "Glass Sheen",
                            valueText = "${(prefs.glossIntensity * 100).roundToInt()}%",
                            value = prefs.glossIntensity,
                            range = 0.15f..1f,
                            onValueChange = { viewModel.setGlossIntensity(it) }
                        )
                        MinimalSliderRow(
                            label = "Corner Radius",
                            valueText = "${prefs.cornerRadiusDp.roundToInt()} dp",
                            value = prefs.cornerRadiusDp,
                            range = 4f..18f,
                            onValueChange = { viewModel.setCornerRadius(it) }
                        )
                        MinimalSliderRow(
                            label = "Key Height",
                            valueText = "${prefs.keyHeightDp.roundToInt()} dp",
                            value = prefs.keyHeightDp,
                            range = 38f..56f,
                            onValueChange = { viewModel.setKeyHeight(it) }
                        )
                    }

                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = hairline,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MinimalToggleRow(
                            label = "Number Row",
                            subtitle = "Show 1–0 row above letters",
                            checked = prefs.showNumberRow,
                            onCheckedChange = { viewModel.setShowNumberRow(it) },
                            testTag = "toggle_number_row"
                        )
                        HorizontalDivider(thickness = 0.5.dp, color = hairline)
                        MinimalToggleRow(
                            label = "Key Pop-up",
                            subtitle = "Floating letter preview while tapping",
                            checked = prefs.keyPopupEnabled,
                            onCheckedChange = { viewModel.setKeyPopupEnabled(it) },
                            testTag = "toggle_key_popup"
                        )
                        HorizontalDivider(thickness = 0.5.dp, color = hairline)
                        MinimalToggleRow(
                            label = "Number Hints",
                            subtitle = "Subtle 1–0 labels on top row",
                            checked = prefs.showNumericHints,
                            onCheckedChange = { viewModel.setShowNumericHints(it) },
                            testTag = "toggle_numeric_hints"
                        )
                        HorizontalDivider(thickness = 0.5.dp, color = hairline)
                        MinimalToggleRow(
                            label = "Edge Rim Glow",
                            subtitle = "Subtle accent border around keycaps",
                            checked = prefs.rimGlowEnabled,
                            onCheckedChange = { viewModel.setRimGlow(it) },
                            testTag = "toggle_rim_glow"
                        )
                        HorizontalDivider(thickness = 0.5.dp, color = hairline)
                        MinimalToggleRow(
                            label = "Typing Ripples",
                            subtitle = "Subtle wave lines behind keys when typing",
                            checked = prefs.typingRipplesEnabled,
                            onCheckedChange = { viewModel.setTypingRipples(it) },
                            testTag = "toggle_typing_ripples"
                        )
                    }
                }
            }

            // Feel & Motion Section
            MinimalGroup(label = "Feel & Motion") {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HapticProfile.entries.forEach { profile ->
                            MinimalPillChip(
                                label = profile.displayName,
                                selected = prefs.hapticProfile == profile,
                                onClick = { viewModel.setHapticProfile(profile) }
                            )
                        }
                    }

                    if (prefs.hapticProfile != HapticProfile.OFF) {
                        MinimalSliderRow(
                            label = "Haptic Strength",
                            valueText = "${(prefs.hapticStrength * 100).roundToInt()}%",
                            value = prefs.hapticStrength,
                            range = 0.2f..1f,
                            onValueChange = { viewModel.setHapticStrength(it) },
                            onValueChangeFinished = { viewModel.previewHaptic() }
                        )
                        MinimalSliderRow(
                            label = "Pulse Crispness",
                            valueText = "${prefs.hapticDurationMs} ms",
                            value = prefs.hapticDurationMs.toFloat(),
                            range = 5f..36f,
                            onValueChange = { viewModel.setHapticDuration(it.roundToInt()) },
                            onValueChangeFinished = { viewModel.previewHaptic() }
                        )
                    }

                    HorizontalDivider(thickness = 0.5.dp, color = hairline)
                    MinimalToggleRow(
                        label = "Auto-Correct",
                        subtitle = "Fix English typos, skipped words & verb forms on space",
                        checked = prefs.autoCorrectEnabled,
                        onCheckedChange = { viewModel.setAutoCorrect(it) },
                        testTag = "toggle_auto_correct"
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = hairline)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Typing Style Learning (On-Device)",
                                style = MaterialTheme.typography.bodyLarge,
                                color = theme.textPrimary
                            )
                            val phraseNote = if (styleSummary.topPhrase.isNotBlank()) {
                                " · Top: \"${styleSummary.topPhrase}\""
                            } else ""
                            Text(
                                text = "${styleSummary.totalLearnedWords} words · ${styleSummary.totalBigrams + styleSummary.totalTrigrams} patterns$phraseNote",
                                style = MaterialTheme.typography.bodySmall,
                                color = theme.textSecondary
                            )
                        }
                        OutlinedButton(
                            onClick = { viewModel.resetLearnedTypingData() },
                            border = BorderStroke(0.75.dp, hairline),
                            enabled = styleSummary.totalLearnedWords > 0 || styleSummary.totalBigrams > 0,
                            modifier = Modifier.testTag("reset_learned_data_button")
                        ) {
                            Text("Reset", color = theme.textPrimary, fontSize = 12.sp)
                        }
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = hairline)
                    MinimalToggleRow(
                        label = "Gesture Typing",
                        subtitle = "Glide across keys · Space moves cursor",
                        checked = prefs.gestureTypingEnabled,
                        onCheckedChange = { viewModel.setGestureTyping(it) },
                        testTag = "toggle_gesture_typing"
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = hairline)
                    MinimalToggleRow(
                        label = "Reduced Motion",
                        subtitle = "Disable spring bounce to conserve battery",
                        checked = prefs.ecoModeEnabled,
                        onCheckedChange = { viewModel.setEcoMode(it) },
                        testTag = "toggle_eco_mode"
                    )
                }
            }

            // Key Sound Section (off by default)
            MinimalGroup(label = "Sound") {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MinimalToggleRow(
                        label = "Key Sounds",
                        subtitle = "Off by default for silent typing",
                        checked = prefs.soundEnabled,
                        onCheckedChange = { viewModel.setSoundEnabled(it) },
                        testTag = "toggle_sound_enabled"
                    )
                    if (prefs.soundEnabled) {
                        HorizontalDivider(thickness = 0.5.dp, color = hairline)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SoundProfile.entries.filter { it != SoundProfile.SILENT }.forEach { profile ->
                                MinimalPillChip(
                                    label = profile.displayName,
                                    selected = prefs.soundProfile == profile,
                                    onClick = { viewModel.setSoundProfile(profile) }
                                )
                            }
                        }
                        MinimalSliderRow(
                            label = "Volume",
                            valueText = "${(prefs.soundVolume * 100).roundToInt()}%",
                            value = prefs.soundVolume,
                            range = 0f..1f,
                            onValueChange = { viewModel.setSoundVolume(it) }
                        )
                    }
                }
            }

            // Fonts Section
            MinimalGroup(label = "Typography") {
                Column(
                    modifier = Modifier.padding(vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KeyboardFontId.entries
                            .filter { it != KeyboardFontId.CUSTOM || prefs.customFontPath != null }
                            .forEach { fontId ->
                                val selected = prefs.fontId == fontId
                                val label = if (fontId == KeyboardFontId.CUSTOM) {
                                    prefs.customFontName ?: "Custom"
                                } else fontId.displayName
                                Column(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .width(104.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (selected) theme.primary.copy(alpha = if (theme.isLight) 0.12f else 0.16f)
                                            else Color.Transparent
                                        )
                                        .border(
                                            width = if (selected) 1.dp else 0.75.dp,
                                            color = if (selected) theme.primary else hairline,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { viewModel.setFont(fontId) }
                                        .padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = fontId.sampleGlyph,
                                        fontFamily = resolveBuiltInFontFamily(fontId),
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) theme.primary else theme.textPrimary
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = theme.textSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                    }

                    OutlinedButton(
                        onClick = onPickCustomFont,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(0.75.dp, hairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(48.dp)
                            .testTag("import_font_button")
                    ) {
                        Icon(Icons.Filled.UploadFile, null, tint = theme.textPrimary, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Import font (.ttf / .otf)", color = theme.textPrimary)
                    }
                }
            }

            // Languages Section
            MinimalGroup(label = "Languages") {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    SupportedLanguage.entries.forEachIndexed { idx, lang ->
                        val enabled = lang.code in prefs.enabledLanguageCodes
                        val active = lang.code == prefs.activeLanguageCode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (!enabled) viewModel.toggleLanguageEnabled(lang.code)
                                    viewModel.setActiveLanguage(lang.code)
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${lang.displayName}  ·  ${lang.nativeName}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (active) theme.primary else theme.textPrimary
                                )
                                if (lang.isDevanagari) {
                                    Text(
                                        text = "Devanagari + Romanized typing",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = theme.textSecondary
                                    )
                                }
                            }
                            Switch(
                                checked = enabled,
                                onCheckedChange = { viewModel.toggleLanguageEnabled(lang.code) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = theme.onPrimary,
                                    checkedTrackColor = theme.primary,
                                    uncheckedBorderColor = hairline
                                )
                            )
                        }
                        if (idx < SupportedLanguage.entries.lastIndex) {
                            HorizontalDivider(thickness = 0.5.dp, color = hairline)
                        }
                    }
                }
            }

            // Setup, Privacy & About
            MinimalGroup(label = "About") {
                Column {
                    // Clickable "Made by" Cloudwalkers logo row redirecting to https://walkerscloud.ai.studio/#home
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { HighRefreshRateHelper.openCloudwalkersHome(context) }
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                            .testTag("settings_cloudwalkers_logo"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Made by",
                                style = MaterialTheme.typography.labelSmall,
                                color = theme.textSecondary
                            )
                            Image(
                                painter = painterResource(R.drawable.cloudwalkers_logo),
                                contentDescription = "Made by Cloudwalkers — tap to open website",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.height(24.dp)
                            )
                            Text(
                                text = "walkerscloud.ai.studio",
                                style = MaterialTheme.typography.bodySmall,
                                color = theme.textSecondary.copy(alpha = 0.78f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Open Cloudwalkers website",
                            tint = theme.textSecondary
                        )
                    }

                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = hairline,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showPolicyDialog = true }
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("studio_privacy_policy_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Privacy Policy", style = MaterialTheme.typography.bodyLarge, color = theme.textPrimary)
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = theme.textSecondary)
                    }

                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = hairline,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.openSetupGuide() }
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("studio_setup_guide_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Run Setup Guide", style = MaterialTheme.typography.bodyLarge, color = theme.textPrimary)
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = theme.textSecondary)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
        }
    }

    if (showPolicyDialog) {
        PrivacyPolicyDialog(onDismiss = { showPolicyDialog = false })
    }
}

@Composable
private fun MinimalGroup(
    label: String,
    content: @Composable () -> Unit
) {
    val theme = LocalGlossTheme.current
    val hairline = theme.textSecondary.copy(alpha = if (theme.isLight) 0.14f else 0.16f)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = theme.textSecondary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(theme.surfaceElevated)
                .border(0.75.dp, hairline, RoundedCornerShape(18.dp))
        ) {
            content()
        }
    }
}

@Composable
private fun ThemePreviewCard(
    spec: GlossThemeSpec,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(136.dp)
            .clip(RoundedCornerShape(14.dp))
            .drawBehind {
                if (spec.isPlainMatte) {
                    drawRect(spec.keyboardDeckBottom)
                } else {
                    drawRect(Brush.verticalGradient(listOf(spec.keyboardDeckTop, spec.keyboardDeckBottom)))
                    val orbAlpha = 0.38f
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(spec.ambientOrb1.copy(alpha = orbAlpha), Color.Transparent),
                            center = Offset(size.width * 0.25f, size.height * 0.18f),
                            radius = size.width * 0.55f
                        ),
                        radius = size.width * 0.55f,
                        center = Offset(size.width * 0.25f, size.height * 0.18f)
                    )
                    drawRect(spec.tintColor.copy(alpha = 0.24f))
                }
            }
            .border(
                width = if (selected) 1.75.dp else 0.75.dp,
                color = when {
                    selected -> spec.primary
                    spec.isPlainMatte -> Color.White.copy(alpha = 0.12f)
                    else -> spec.keyBorder
                },
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(11.dp)
            .testTag("theme_card_${spec.id.id}"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(2) {
                    Box(
                        modifier = Modifier
                            .size(width = 18.dp, height = 16.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Brush.verticalGradient(listOf(spec.keyTop, spec.keyBottom)))
                            .then(
                                if (spec.isPlainMatte) Modifier
                                else Modifier.border(0.85.dp, spec.keyBorder, RoundedCornerShape(5.dp))
                            )
                    )
                }
                Box(
                    modifier = Modifier
                        .size(width = 18.dp, height = 16.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(spec.accentKeyBg)
                        .then(
                            if (spec.isPlainMatte) Modifier
                            else Modifier.border(0.85.dp, spec.keyBorder, RoundedCornerShape(5.dp))
                        )
                )
            }
            if (selected) {
                Icon(Icons.Filled.Check, null, tint = spec.primary, modifier = Modifier.size(15.dp))
            }
        }
        Text(
            text = spec.id.displayName,
            style = MaterialTheme.typography.labelLarge,
            color = spec.textPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun MinimalPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val theme = LocalGlossTheme.current
    val hairline = theme.textSecondary.copy(alpha = if (theme.isLight) 0.16f else 0.18f)
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (selected) theme.primary else Color.Transparent
            )
            .border(
                width = 0.75.dp,
                color = if (selected) theme.primary else hairline,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) theme.onPrimary else theme.textPrimary
        )
    }
}

@Composable
private fun MinimalSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: (() -> Unit)? = null
) {
    val theme = LocalGlossTheme.current
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = theme.textPrimary)
            Text(valueText, style = MaterialTheme.typography.bodySmall, color = theme.textSecondary)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = theme.primary,
                activeTrackColor = theme.primary,
                inactiveTrackColor = theme.textSecondary.copy(alpha = 0.2f)
            )
        )
    }
}

@Composable
private fun MinimalToggleRow(
    label: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val theme = LocalGlossTheme.current
    val hairline = theme.textSecondary.copy(alpha = if (theme.isLight) 0.16f else 0.2f)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge, color = theme.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = theme.textSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = theme.onPrimary,
                checkedTrackColor = theme.primary,
                uncheckedBorderColor = hairline
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
