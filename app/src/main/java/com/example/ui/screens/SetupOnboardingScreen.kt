package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.HapticProfile
import com.example.data.KeyboardPreferences
import com.example.engine.HapticKeyKind
import com.example.engine.ImeStatus
import com.example.engine.ImeStatusHelper
import com.example.ui.keyboard.frostedGlassDeck
import com.example.ui.theme.GlossThemeSpec
import com.example.ui.theme.GlossThemes
import com.example.ui.theme.LocalGlossTheme
import kotlin.math.roundToInt

private const val TOTAL_SETUP_STEPS = 4

@Composable
fun SetupOnboardingScreen(
    viewModel: StudioViewModel,
    prefs: KeyboardPreferences,
    imeStatus: ImeStatus,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalGlossTheme.current
    val context = LocalContext.current

    var step by remember { mutableIntStateOf(0) }
    var privacyAccepted by remember(prefs.privacyAccepted) { mutableStateOf(prefs.privacyAccepted) }
    var showPolicyDialog by remember { mutableStateOf(false) }

    val rimBrush = remember(theme) { Brush.linearGradient(listOf(theme.rimStart, theme.rimEnd)) }

    BackHandler(enabled = step > 0) {
        step -= 1
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .frostedGlassDeck(
                theme = theme,
                tintStrength = prefs.tintStrength * 0.7f,
                rimGlowEnabled = false,
                rimBrush = rimBrush
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Back + Step Indicator + Skip (only after consent)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (step > 0) {
                    IconButton(
                        onClick = { step -= 1 },
                        modifier = Modifier.testTag("setup_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Previous step",
                            tint = theme.textPrimary
                        )
                    }
                } else {
                    Spacer(Modifier.size(48.dp))
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(TOTAL_SETUP_STEPS) { idx ->
                        val active = idx == step
                        val done = idx < step
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 28.dp else 10.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        active -> theme.primary
                                        done -> theme.primary.copy(alpha = 0.45f)
                                        else -> theme.textSecondary.copy(alpha = 0.24f)
                                    }
                                )
                        )
                    }
                }

                if (privacyAccepted && step < TOTAL_SETUP_STEPS - 1) {
                    TextButton(
                        onClick = {
                            viewModel.completeOnboarding(privacyAccepted = true)
                            onFinished()
                        },
                        modifier = Modifier.testTag("setup_skip_button")
                    ) {
                        Text("Skip", color = theme.textSecondary)
                    }
                } else {
                    Spacer(Modifier.size(48.dp))
                }
            }

            // Step Content with smooth slide + fade transition
            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    val forward = targetState > initialState
                    (slideInHorizontally(tween(220)) { if (forward) it / 4 else -it / 4 } + fadeIn(tween(180))) togetherWith
                        (slideOutHorizontally(tween(180)) { if (forward) -it / 4 else it / 4 } + fadeOut(tween(140)))
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                label = "setupStep"
            ) { currentStep ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    when (currentStep) {
                        0 -> WelcomePrivacyStep(
                            privacyAccepted = privacyAccepted,
                            onPrivacyToggle = { privacyAccepted = it },
                            onReadPolicy = { showPolicyDialog = true }
                        )
                        1 -> ThemeSetupStep(
                            viewModel = viewModel,
                            prefs = prefs
                        )
                        2 -> SizeAndFeelStep(
                            viewModel = viewModel,
                            prefs = prefs
                        )
                        else -> ActivateKeyboardStep(
                            imeStatus = imeStatus,
                            onEnableClick = { ImeStatusHelper.openInputMethodSettings(context) },
                            onSwitchClick = { ImeStatusHelper.showInputMethodPicker(context) }
                        )
                    }
                }
            }

            // Bottom Primary Action Button
            val canProceed = step != 0 || privacyAccepted
            val buttonText = when (step) {
                0 -> "Agree & Continue"
                TOTAL_SETUP_STEPS - 1 -> "Finish & Try Keyboard"
                else -> "Continue"
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (step == 0 && !privacyAccepted) {
                    Text(
                        text = "Please accept the Privacy Policy to continue.",
                        style = MaterialTheme.typography.bodySmall,
                        color = theme.textSecondary,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
                Button(
                    onClick = {
                        viewModel.triggerKeyFeedback(HapticKeyKind.CONFIRM)
                        if (step < TOTAL_SETUP_STEPS - 1) {
                            step += 1
                        } else {
                            viewModel.completeOnboarding(privacyAccepted = privacyAccepted)
                            onFinished()
                        }
                    },
                    enabled = canProceed,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = theme.primary,
                        contentColor = theme.onPrimary,
                        disabledContainerColor = theme.textSecondary.copy(alpha = 0.2f),
                        disabledContentColor = theme.textSecondary
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("setup_next_button")
                ) {
                    Text(
                        text = buttonText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    if (step < TOTAL_SETUP_STEPS - 1) {
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }

    if (showPolicyDialog) {
        PrivacyPolicyDialog(onDismiss = { showPolicyDialog = false })
    }
}

@Composable
private fun WelcomePrivacyStep(
    privacyAccepted: Boolean,
    onPrivacyToggle: (Boolean) -> Unit,
    onReadPolicy: () -> Unit
) {
    val theme = LocalGlossTheme.current

    val context = LocalContext.current
    val hairline = theme.textSecondary.copy(alpha = if (theme.isLight) 0.14f else 0.16f)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable { com.example.engine.HighRefreshRateHelper.openCloudwalkersHome(context) }
                .padding(vertical = 4.dp)
        ) {
            Text(
                text = "Made by",
                style = MaterialTheme.typography.labelSmall,
                color = theme.textSecondary
            )
            Image(
                painter = painterResource(R.drawable.cloudwalkers_logo),
                contentDescription = "Made by Cloudwalkers logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier.height(26.dp)
            )
        }
        Text(
            text = "Welcome to GlossKey",
            style = MaterialTheme.typography.headlineLarge,
            color = theme.textPrimary
        )
        Text(
            text = "A smooth, lightweight frosted-glass keyboard built for privacy and crisp tactile typing.",
            style = MaterialTheme.typography.bodyLarge,
            color = theme.textSecondary
        )
    }

    // Concise Privacy Summary Cards
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(theme.surfaceElevated)
            .border(0.75.dp, hairline, RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Policy, null, tint = theme.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Privacy & Data Consent",
                style = MaterialTheme.typography.titleMedium,
                color = theme.textPrimary
            )
        }
        PrivacyBulletRow(
            icon = Icons.Filled.Lock,
            title = "No keystroke logging",
            body = "What you type, passwords, and personal words stay strictly on your device."
        )
        PrivacyBulletRow(
            icon = Icons.Filled.CloudOff,
            title = "Guest Mode by default",
            body = "Clipboard history stays local unless you choose Google Sign-In for cloud sync."
        )
        PrivacyBulletRow(
            icon = Icons.Filled.Mic,
            title = "Permission only when used",
            body = "Voice typing uses Android Speech Recognition and only requests microphone access when tapped."
        )

        OutlinedButton(
            onClick = onReadPolicy,
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, theme.primary.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("read_privacy_policy_button")
        ) {
            Text("Read Full Privacy Policy", color = theme.primary)
        }
    }

    // Explicit Consent Checkbox Row
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (privacyAccepted) theme.primary.copy(alpha = 0.12f)
                else theme.surfaceElevated.copy(alpha = 0.72f)
            )
            .border(
                width = if (privacyAccepted) 1.5.dp else 1.dp,
                color = if (privacyAccepted) theme.primary else theme.textSecondary.copy(alpha = 0.25f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onPrivacyToggle(!privacyAccepted) }
            .padding(horizontal = 8.dp, vertical = 10.dp)
            .testTag("privacy_consent_row"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = privacyAccepted,
            onCheckedChange = onPrivacyToggle,
            colors = CheckboxDefaults.colors(
                checkedColor = theme.primary,
                checkmarkColor = theme.onPrimary
            ),
            modifier = Modifier.testTag("privacy_consent_checkbox")
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "I agree to the Privacy Policy & Consent terms",
                style = MaterialTheme.typography.labelLarge,
                color = theme.textPrimary
            )
            Text(
                text = "You can review or revisit these settings anytime in Studio.",
                style = MaterialTheme.typography.bodySmall,
                color = theme.textSecondary
            )
        }
    }
}

@Composable
private fun ThemeSetupStep(
    viewModel: StudioViewModel,
    prefs: KeyboardPreferences
) {
    val theme = LocalGlossTheme.current

    val hairline = theme.textSecondary.copy(alpha = if (theme.isLight) 0.14f else 0.16f)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Palette, null, tint = theme.primary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Pick your glass tint",
                style = MaterialTheme.typography.headlineMedium,
                color = theme.textPrimary
            )
        }
        Text(
            text = "Themes gently tint the frosted glass keyboard behind your keys.",
            style = MaterialTheme.typography.bodyMedium,
            color = theme.textSecondary
        )
    }

    // Horizontal swipeable theme cards
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        GlossThemes.all.forEach { spec ->
            OnboardingThemeCard(
                spec = spec,
                selected = spec.id == prefs.themeId,
                onClick = {
                    viewModel.triggerKeyFeedback(HapticKeyKind.MODIFIER)
                    viewModel.setTheme(spec.id)
                }
            )
        }
    }

    // Tint strength slider
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(theme.surfaceElevated)
            .border(0.75.dp, hairline, RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Tint Strength", style = MaterialTheme.typography.labelLarge, color = theme.textPrimary)
            Text("${(prefs.tintStrength * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge, color = theme.primary)
        }
        Slider(
            value = prefs.tintStrength,
            onValueChange = { viewModel.setTintStrength(it) },
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = theme.primary,
                activeTrackColor = theme.primary,
                inactiveTrackColor = theme.textSecondary.copy(alpha = 0.22f)
            )
        )
    }

    // Interactive mini preview keys to feel inward press + tint live
    InteractiveKeyPreviewStrip(
        letters = listOf("Q", "W", "E", "R", "T"),
        keyHeight = prefs.keyHeightDp.dp,
        cornerRadius = prefs.cornerRadiusDp.dp,
        tintStrength = prefs.tintStrength,
        onKeyTap = { viewModel.triggerKeyFeedback(HapticKeyKind.CHAR) }
    )
}

@Composable
private fun SizeAndFeelStep(
    viewModel: StudioViewModel,
    prefs: KeyboardPreferences
) {
    val theme = LocalGlossTheme.current

    val hairline = theme.textSecondary.copy(alpha = if (theme.isLight) 0.14f else 0.16f)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.TouchApp, null, tint = theme.primary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Keyboard size & feel",
                style = MaterialTheme.typography.headlineMedium,
                color = theme.textPrimary
            )
        }
        Text(
            text = "Choose a comfortable key height and test the inward press haptics.",
            style = MaterialTheme.typography.bodyMedium,
            color = theme.textSecondary
        )
    }

    // Size Presets + Slider
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(theme.surfaceElevated)
            .border(0.75.dp, hairline, RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val presets = listOf("Compact" to 42f, "Standard" to 48f, "Tall" to 54f)
            presets.forEach { (label, heightDp) ->
                val selected = kotlin.math.abs(prefs.keyHeightDp - heightDp) < 2f
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) theme.primary else theme.tintColor.copy(alpha = 0.25f))
                        .clickable {
                            viewModel.triggerKeyFeedback(HapticKeyKind.MODIFIER)
                            viewModel.setKeyHeight(heightDp)
                        }
                        .padding(vertical = 10.dp)
                        .testTag("setup_size_${label.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) theme.onPrimary else theme.textPrimary
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Key Height", style = MaterialTheme.typography.bodyMedium, color = theme.textPrimary)
            Text("${prefs.keyHeightDp.roundToInt()} dp", style = MaterialTheme.typography.labelLarge, color = theme.primary)
        }
        Slider(
            value = prefs.keyHeightDp,
            onValueChange = { viewModel.setKeyHeight(it) },
            valueRange = 38f..56f,
            colors = SliderDefaults.colors(
                thumbColor = theme.primary,
                activeTrackColor = theme.primary,
                inactiveTrackColor = theme.textSecondary.copy(alpha = 0.22f)
            )
        )
    }

    // Live height preview
    InteractiveKeyPreviewStrip(
        letters = listOf("A", "S", "D", "F", "G"),
        keyHeight = prefs.keyHeightDp.dp,
        cornerRadius = prefs.cornerRadiusDp.dp,
        tintStrength = prefs.tintStrength,
        onKeyTap = { viewModel.triggerKeyFeedback(HapticKeyKind.CHAR) }
    )

    // Feel toggles + Premium Haptics
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(theme.surfaceElevated)
            .border(0.75.dp, hairline, RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Vibration, null, tint = theme.primary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Haptics & Pop-up", style = MaterialTheme.typography.titleMedium, color = theme.textPrimary)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HapticProfile.entries.forEach { profile ->
                val selected = prefs.hapticProfile == profile
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) theme.primary else theme.tintColor.copy(alpha = 0.22f))
                        .clickable { viewModel.setHapticProfile(profile) }
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = profile.displayName,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) theme.onPrimary else theme.textPrimary
                    )
                }
            }
        }
        if (prefs.hapticProfile != HapticProfile.OFF) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Haptic Strength", style = MaterialTheme.typography.bodyMedium, color = theme.textPrimary)
                Text("${(prefs.hapticStrength * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge, color = theme.primary)
            }
            Slider(
                value = prefs.hapticStrength,
                onValueChange = { viewModel.setHapticStrength(it) },
                onValueChangeFinished = { viewModel.previewHaptic() },
                valueRange = 0.2f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = theme.primary,
                    activeTrackColor = theme.primary,
                    inactiveTrackColor = theme.textSecondary.copy(alpha = 0.22f)
                )
            )
        }

        SetupToggleRow(
            title = "Key Press Pop-up Bubble",
            subtitle = "Show floating letter above tapped keys",
            checked = prefs.keyPopupEnabled,
            onCheckedChange = { viewModel.setKeyPopupEnabled(it) },
            testTag = "setup_toggle_popup"
        )
        SetupToggleRow(
            title = "Key Sounds",
            subtitle = "Off by default for silent, ultra-low latency typing",
            checked = prefs.soundEnabled,
            onCheckedChange = { viewModel.setSoundEnabled(it) },
            testTag = "setup_toggle_sound"
        )
    }
}

@Composable
private fun ActivateKeyboardStep(
    imeStatus: ImeStatus,
    onEnableClick: () -> Unit,
    onSwitchClick: () -> Unit
) {
    val theme = LocalGlossTheme.current

    val hairline = theme.textSecondary.copy(alpha = if (theme.isLight) 0.14f else 0.16f)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(
            imageVector = if (imeStatus.isSelected) Icons.Filled.CheckCircle else Icons.Filled.SwapHoriz,
            contentDescription = null,
            tint = if (imeStatus.isSelected) theme.success else theme.primary,
            modifier = Modifier.size(34.dp)
        )
        Text(
            text = if (imeStatus.isSelected) "You're all set!" else "Activate GlossKey",
            style = MaterialTheme.typography.headlineMedium,
            color = theme.textPrimary
        )
        Text(
            text = "Enable GlossKey in Android Settings and select it as your default keyboard — or finish now to test it inside the app.",
            style = MaterialTheme.typography.bodyMedium,
            color = theme.textSecondary
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(theme.surfaceElevated)
            .border(0.75.dp, hairline, RoundedCornerShape(18.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (imeStatus.isEnabled) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(theme.success.copy(alpha = 0.14f))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.CheckCircle, null, tint = theme.success, modifier = Modifier.size(20.dp))
                Text("Step 1: GlossKey Enabled", style = MaterialTheme.typography.labelLarge, color = theme.success)
            }
        } else {
            Button(
                onClick = onEnableClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = theme.primary,
                    contentColor = theme.onPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("setup_enable_ime_button")
            ) {
                Icon(Icons.Filled.Settings, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("1. Enable GlossKey in Settings")
            }
        }

        if (imeStatus.isSelected) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(theme.success.copy(alpha = 0.14f))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.CheckCircle, null, tint = theme.success, modifier = Modifier.size(20.dp))
                Text("Step 2: Active Default Keyboard", style = MaterialTheme.typography.labelLarge, color = theme.success)
            }
        } else {
            OutlinedButton(
                onClick = onSwitchClick,
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (imeStatus.isEnabled) theme.primary else theme.textSecondary.copy(alpha = 0.35f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("setup_switch_ime_button")
            ) {
                Icon(
                    Icons.Filled.SwapHoriz,
                    null,
                    tint = if (imeStatus.isEnabled) theme.primary else theme.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "2. Switch Default Keyboard",
                    color = if (imeStatus.isEnabled) theme.textPrimary else theme.textSecondary
                )
            }
        }
    }
}

@Composable
private fun InteractiveKeyPreviewStrip(
    letters: List<String>,
    keyHeight: Dp,
    cornerRadius: Dp,
    tintStrength: Float,
    onKeyTap: () -> Unit
) {
    val theme = LocalGlossTheme.current
    val rimBrush = remember(theme) { Brush.linearGradient(listOf(theme.rimStart, theme.rimEnd)) }
    val density = LocalDensity.current
    val dipPx = remember(density) { with(density) { 2.6.dp.toPx() } }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .frostedGlassDeck(
                theme = theme,
                tintStrength = tintStrength,
                rimGlowEnabled = false,
                rimBrush = rimBrush
            )
            .padding(horizontal = 10.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "TAP KEYS TO FEEL PRESS & HAPTICS",
            style = MaterialTheme.typography.labelSmall,
            color = theme.textSecondary
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            letters.forEach { ch ->
                var pressed by remember { mutableStateOf(false) }
                val p by animateFloatAsState(
                    targetValue = if (pressed) 1f else 0f,
                    animationSpec = if (pressed) tween(42) else spring(dampingRatio = 0.68f, stiffness = 920f),
                    label = "previewPress_$ch"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(keyHeight)
                        .graphicsLayer {
                            scaleX = 1f - 0.088f * p
                            scaleY = 1f - 0.105f * p
                            translationY = dipPx * p
                        }
                        .clip(RoundedCornerShape(cornerRadius))
                        .background(
                            Brush.verticalGradient(listOf(theme.keyTop, theme.keyBottom))
                        )
                        .then(
                            if (theme.isPlainMatte) Modifier
                            else Modifier.border(1.dp, theme.keyBorder, RoundedCornerShape(cornerRadius))
                        )
                        .pointerInput(ch) {
                            detectTapGestures(
                                onPress = {
                                    pressed = true
                                    tryAwaitRelease()
                                    pressed = false
                                },
                                onTap = { onKeyTap() }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = ch,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = theme.textPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingThemeCard(
    spec: GlossThemeSpec,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(138.dp)
            .clip(RoundedCornerShape(16.dp))
            .drawBehind {
                if (spec.isPlainMatte) {
                    drawRect(spec.keyboardDeckBottom)
                } else {
                    drawRect(Brush.verticalGradient(listOf(spec.keyboardDeckTop, spec.keyboardDeckBottom)))
                    val orbAlpha1 = 0.40f
                    val orbAlpha2 = 0.32f
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(spec.ambientOrb1.copy(alpha = orbAlpha1), Color.Transparent),
                            center = Offset(size.width * 0.25f, size.height * 0.18f),
                            radius = size.width * 0.55f
                        ),
                        radius = size.width * 0.55f,
                        center = Offset(size.width * 0.25f, size.height * 0.18f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(spec.ambientOrb2.copy(alpha = orbAlpha2), Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.78f),
                            radius = size.width * 0.55f
                        ),
                        radius = size.width * 0.55f,
                        center = Offset(size.width * 0.85f, size.height * 0.78f)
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
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp)
            .testTag("setup_theme_${spec.id.id}"),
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
                Icon(Icons.Filled.Check, null, tint = spec.primary, modifier = Modifier.size(16.dp))
            }
        }
        Text(
            text = spec.id.displayName,
            style = MaterialTheme.typography.labelLarge,
            color = spec.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PrivacyBulletRow(
    icon: ImageVector,
    title: String,
    body: String
) {
    val theme = LocalGlossTheme.current
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(theme.primary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = theme.primary, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = theme.textPrimary)
            Text(body, style = MaterialTheme.typography.bodySmall, color = theme.textSecondary)
        }
    }
}

@Composable
private fun SetupToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val theme = LocalGlossTheme.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = theme.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = theme.textSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = theme.onPrimary,
                checkedTrackColor = theme.primary
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
fun PrivacyPolicyDialog(
    onDismiss: () -> Unit
) {
    val theme = LocalGlossTheme.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.surfaceElevated,
        title = {
            Text(
                text = "GlossKey Privacy Policy",
                style = MaterialTheme.typography.titleLarge,
                color = theme.textPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PolicySection(
                    heading = "1. Local-First Typing",
                    body = "GlossKey never uploads or logs your keystrokes, passwords, or messages. Word suggestions, grammar checks, autocorrect, and custom fonts run locally on your device."
                )
                PolicySection(
                    heading = "2. On-Device Typing Style Analysis",
                    body = "To personalize your middle suggestion slot, GlossKey locally analyzes words you frequently type along with 2-word and 3-word phrase patterns (bigrams and trigrams). Sensitive tokens like numbers, emails, URLs, and known typos are excluded. This profile stays strictly on your device and can be viewed or cleared anytime in Studio under Auto-Correct."
                )
                PolicySection(
                    heading = "3. Optional Cloud Clipboard",
                    body = "Guest Mode stores clipboard items strictly in local app storage. Only if you sign in with Google are clips you explicitly save synced to your private Firestore account."
                )
                PolicySection(
                    heading = "4. Voice Typing",
                    body = "Microphone permission is requested only when you tap the voice icon and is handled directly by your device's built-in Speech Recognition service."
                )
                PolicySection(
                    heading = "5. Your Control",
                    body = "You can reset your learned typing style, turn Auto-Correct on or off, delete local or cloud clips, sign out of Google, disable sounds or haptics, or switch keyboards anytime."
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = theme.primary, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

@Composable
private fun PolicySection(heading: String, body: String) {
    val theme = LocalGlossTheme.current
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(heading, style = MaterialTheme.typography.labelLarge, color = theme.textPrimary)
        Text(body, style = MaterialTheme.typography.bodySmall, color = theme.textSecondary)
    }
}
