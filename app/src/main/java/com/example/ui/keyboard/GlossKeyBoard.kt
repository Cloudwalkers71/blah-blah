package com.example.ui.keyboard

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardHide
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.SentimentSatisfied
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.KeyboardPreferences
import com.example.data.SupportedLanguage
import com.example.engine.GestureTypingMatcher
import com.example.engine.HapticKeyKind
import com.example.engine.KeyActionType
import com.example.engine.KeySpec
import com.example.engine.KeyboardLayouts
import com.example.engine.KeyboardPage
import com.example.engine.VoiceState
import com.example.ui.theme.GlossThemeSpec
import com.example.ui.theme.LocalGlossTheme
import com.example.ui.theme.NotoSansDevanagariFontFamily
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private const val DISPLAY_RIPPLE_DURATION_NS = 680_000_000L

private class DisplayRipple(
    val id: Long,
    val origin: Offset,
    var startNanos: Long,
    val color: Color,
    val secondaryColor: Color,
    val isAccent: Boolean
)

private class OffsetHolder(var value: Offset = Offset.Unspecified)
private class CoordsHolder(var value: LayoutCoordinates? = null)
private class JobHolder(var value: Job? = null)

/**
 * Fluidic translucent aurora glass deck modifier. Renders drifting ambient light blobs
 * behind the keyboard glass so tinted dark & light themes shimmer organically through
 * transparent keycaps and borders.
 */
internal fun Modifier.frostedGlassDeck(
    theme: GlossThemeSpec,
    tintStrength: Float,
    rimGlowEnabled: Boolean,
    rimBrush: Brush,
    deckOpacity: Float = 1f,
    auroraPhase: Float = 0f,
    topCornerRadiusDp: Float = 0f,
    auroraPhaseState: State<Float>? = null
): Modifier = drawBehind {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return@drawBehind
    val op = deckOpacity.coerceIn(0.10f, 1f)
    val phase = auroraPhaseState?.value ?: auroraPhase
    val rad = phase * 2f * PI.toFloat()
    val topR = topCornerRadiusDp.dp.toPx().coerceAtMost(minOf(w * 0.5f, h * 0.5f))

    val sheetPath = if (topR > 0.5f) {
        Path().apply {
            addRoundRect(
                RoundRect(
                    left = 0f,
                    top = 0f,
                    right = w,
                    bottom = h,
                    topLeftCornerRadius = CornerRadius(topR, topR),
                    topRightCornerRadius = CornerRadius(topR, topR),
                    bottomRightCornerRadius = CornerRadius.Zero,
                    bottomLeftCornerRadius = CornerRadius.Zero
                )
            )
        }
    } else null

    val drawDeckContents: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit = {
        // Base translucent fill scaled by deck opacity across all themes
        if (theme.isPlainMatte) {
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to theme.keyboardDeckTop.copy(alpha = op * 0.88f),
                        0.52f to lerp(theme.keyboardDeckTop, theme.keyboardDeckBottom, 0.55f).copy(alpha = op * 0.90f),
                        1.0f to theme.keyboardDeckBottom.copy(alpha = op * 0.93f)
                    )
                )
            )
            // Soft frosted neutral smoke sheen (no neon color orbs or hard edges)
            val frostR = (w * 0.62f).coerceAtLeast(1f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.085f * op),
                        theme.ambientOrb1.copy(alpha = 0.14f * op),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.34f, h * 0.06f),
                    radius = frostR
                ),
                radius = frostR,
                center = Offset(w * 0.34f, h * 0.06f)
            )
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color.White.copy(alpha = 0.09f * op.coerceAtLeast(0.35f)),
                        0.28f to Color.White.copy(alpha = 0.025f * op.coerceAtLeast(0.35f)),
                        1.0f to Color.Transparent
                    )
                )
            )
        } else {
            val midColor = lerp(theme.keyboardDeckTop, theme.keyboardDeckBottom, if (theme.isLight) 0.48f else 0.44f)
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to theme.keyboardDeckTop.copy(alpha = op * (if (theme.isLight) 0.88f else 0.92f)),
                        0.46f to midColor.copy(alpha = op * (if (theme.isLight) 0.92f else 0.96f)),
                        1.0f to theme.keyboardDeckBottom.copy(alpha = op)
                    )
                )
            )

            // Fluidic multi-orb bokeh glow so blurred glass refracts light cleanly in ALL themes
            val orbScale = (if (theme.isLight) 0.86f else 0.82f) * op

            // Top-left luminous bokeh orb
            val orb1Center = Offset(
                w * (0.24f + 0.06f * sin(rad)),
                h * (0.04f + 0.05f * cos(rad * 0.85f))
            )
            val orb1Radius = (w * (if (theme.isLight) 0.58f else 0.54f)).coerceAtLeast(1f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        theme.ambientOrb1.copy(alpha = (if (theme.isLight) 0.34f else 0.72f) * orbScale),
                        theme.ambientOrb1.copy(alpha = (if (theme.isLight) 0.14f else 0.32f) * orbScale),
                        theme.ambientOrb1.copy(alpha = 0f)
                    ),
                    center = orb1Center,
                    radius = orb1Radius
                ),
                radius = orb1Radius,
                center = orb1Center
            )

            // Mid-left warm highlight orb
            val orb2Center = Offset(
                w * (0.12f + 0.06f * cos(rad + 1.4f)),
                h * (0.44f + 0.06f * sin(rad * 0.95f))
            )
            val orb2Radius = (w * (if (theme.isLight) 0.46f else 0.38f)).coerceAtLeast(1f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        theme.ambientOrb2.copy(alpha = (if (theme.isLight) 0.36f else 0.52f) * orbScale),
                        theme.ambientOrb2.copy(alpha = (if (theme.isLight) 0.14f else 0.16f) * orbScale),
                        theme.ambientOrb2.copy(alpha = 0f)
                    ),
                    center = orb2Center,
                    radius = orb2Radius
                ),
                radius = orb2Radius,
                center = orb2Center
            )

            // Right-center depth aurora orb
            val orb3Center = Offset(
                w * (0.76f - 0.10f * sin(rad * 0.8f + 2.7f)),
                h * (0.48f + 0.10f * cos(rad + 1.1f))
            )
            val orb3Radius = (w * 0.62f).coerceAtLeast(1f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        theme.ambientOrb3.copy(alpha = (if (theme.isLight) 0.34f else 0.46f) * orbScale),
                        theme.ambientOrb3.copy(alpha = 0f)
                    ),
                    center = orb3Center,
                    radius = orb3Radius
                ),
                radius = orb3Radius,
                center = orb3Center
            )

            // Adjustable theme tint wash
            val washAlpha = tintStrength.coerceIn(0f, 1f) * (if (theme.isLight) 0.32f else 0.15f) * op
            if (washAlpha > 0.005f) {
                drawRect(color = theme.tintColor.copy(alpha = washAlpha))
            }

            // Glossy glass surface glaze (smooth specular top dome + subtle lower glass bounce across all themes)
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color.White.copy(alpha = (if (theme.isLight) 0.36f else 0.14f) * op.coerceAtLeast(0.35f)),
                        0.22f to Color.White.copy(alpha = (if (theme.isLight) 0.12f else 0.04f) * op.coerceAtLeast(0.35f)),
                        0.65f to Color.Transparent,
                        1.0f to theme.rimEnd.copy(alpha = (if (theme.isLight) 0.14f else 0.07f) * op.coerceAtLeast(0.35f))
                    )
                )
            )
        }
    }

    if (sheetPath != null) {
        clipPath(sheetPath) { drawDeckContents() }

        // Only draw a subtle top edge accent if the user explicitly turns on Edge Rim Glow in Studio
        if (rimGlowEnabled && !theme.isPlainMatte) {
            val borderStrokeW = 1.2.dp.toPx()
            val half = borderStrokeW * 0.5f
            val rimPath = Path().apply {
                moveTo(half, h)
                lineTo(half, topR)
                arcTo(
                    rect = androidx.compose.ui.geometry.Rect(half, half, half + topR * 2f, half + topR * 2f),
                    startAngleDegrees = 180f,
                    sweepAngleDegrees = 90f,
                    forceMoveTo = false
                )
                lineTo(w - topR - half, half)
                arcTo(
                    rect = androidx.compose.ui.geometry.Rect(w - topR * 2f - half, half, w - half, half + topR * 2f),
                    startAngleDegrees = 270f,
                    sweepAngleDegrees = 90f,
                    forceMoveTo = false
                )
                lineTo(w - half, h)
            }
            drawPath(
                path = rimPath,
                brush = rimBrush,
                style = Stroke(width = borderStrokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    } else {
        drawDeckContents()
        // Crisp luminous top edge for embedded mini previews
        if (theme.isPlainMatte) {
            // Plain matte dark mode: no top edge lighting
        } else if (rimGlowEnabled) {
            drawLine(
                brush = rimBrush,
                start = Offset(0f, 0.75f),
                end = Offset(w, 0.75f),
                strokeWidth = 2.2f
            )
        } else {
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        theme.keyBorder.copy(alpha = (if (theme.isLight) 0.72f else 0.48f) * op.coerceAtLeast(0.45f)),
                        Color.Transparent
                    )
                ),
                start = Offset(0f, 0.5f),
                end = Offset(w, 0.5f),
                strokeWidth = 1.4f
            )
        }
    }
}

/**
 * Shared GlossKey liquid-glass keyboard surface with fluidic aurora backdrop,
 * animated 4-sided glossy keycap borders, tap-origin liquid ripple waves,
 * neighboring key magnetic proximity dip, and spring pop-up previews.
 */
@Composable
fun GlossKeyBoard(
    prefs: KeyboardPreferences,
    fontFamily: FontFamily,
    suggestions: List<String>,
    voiceState: VoiceState,
    voiceRms: Float,
    showEmojiDrawer: Boolean,
    showVoiceOverlay: Boolean,
    onCommitText: (String) -> Unit,
    onBackspace: () -> Unit,
    onDeleteWord: () -> Unit,
    onEnter: () -> Unit,
    onMoveCursor: (Int) -> Unit,
    onSuggestionSelected: (String) -> Unit,
    onCycleLanguage: () -> Unit,
    onToggleDevanagariScript: () -> Unit,
    onToggleEmoji: () -> Unit,
    onEmojiSelected: (String) -> Unit,
    onStartVoice: () -> Unit,
    onStopVoice: () -> Unit,
    onPasteClipboard: () -> Unit,
    onKeyFeedback: (HapticKeyKind) -> Unit,
    isTypingWord: Boolean = false,
    isSearchAction: Boolean = false,
    isVisible: Boolean = true,
    visibilityTrigger: Int = 0,
    onDismissKeyboard: (() -> Unit)? = null,
    onCycleTheme: () -> Unit = {},
    onOpenStudio: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val theme = LocalGlossTheme.current
    val activeLang = remember(prefs.activeLanguageCode) {
        SupportedLanguage.fromCode(prefs.activeLanguageCode)
    }

    var page by remember(activeLang, prefs.devanagariScriptMode) {
        mutableStateOf(
            if (activeLang.isDevanagari && prefs.devanagariScriptMode) KeyboardPage.DEVANAGARI
            else KeyboardPage.ALPHA
        )
    }
    var isShifted by remember { mutableStateOf(false) }
    var activeAltPopup by remember { mutableStateOf<KeySpec?>(null) }
    var gestureCandidates by remember { mutableStateOf<List<String>>(emptyList()) }
    var showToolsMenu by remember { mutableStateOf(false) }

    // Read auroraPhase strictly inside drawBehind lambda (zero idle recompositions per second)
    val auroraPhaseState: State<Float>? = if (!prefs.ecoModeEnabled && !theme.isPlainMatte) {
        val infinite = rememberInfiniteTransition(label = "fluidicKeyboard")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "auroraPhase"
        )
    } else {
        null
    }

    val boardDensity = LocalDensity.current
    val boardScope = rememberCoroutineScope()

    // Fluidic pop-up & slide-down sheet presence (0f = tucked below screen, 1f = settled)
    val sheetPresence = remember { Animatable(if (prefs.ecoModeEnabled) 1f else 0f) }
    val entranceSheen = remember { Animatable(0f) }
    // Independent spring tracks for staggered line-by-line entrance (0 = toolbar, 1..5 = key rows)
    val lineAnims = remember { List(6) { Animatable(if (prefs.ecoModeEnabled) 1f else 0f) } }
    var isDismissing by remember { mutableStateOf(false) }

    LaunchedEffect(isVisible, visibilityTrigger, prefs.ecoModeEnabled) {
        if (prefs.ecoModeEnabled) {
            isDismissing = false
            sheetPresence.snapTo(if (isVisible) 1f else 0f)
            entranceSheen.snapTo(0f)
            lineAnims.forEach { it.snapTo(if (isVisible) 1f else 0f) }
            return@LaunchedEffect
        }
        if (isVisible) {
            isDismissing = false
            sheetPresence.snapTo(0f)
            lineAnims.forEach { it.snapTo(0f) }

            // Ultra-silky razor light blade gliding smoothly top-to-bottom across the frosted deck
            launch {
                entranceSheen.snapTo(0f)
                entranceSheen.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 680,
                        easing = CubicBezierEasing(0.16f, 1.0f, 0.30f, 1.0f)
                    )
                )
            }

            // Silky fluidic cascade: toolbar first, then rows 1..5 gliding seamlessly with gentle settling
            val lineDelays = longArrayOf(0L, 26L, 50L, 74L, 100L, 126L)
            lineAnims.forEachIndexed { idx, anim ->
                val delayMs = lineDelays.getOrElse(idx) { idx * 26L }
                val stiffness = (365f - idx * 12f).coerceAtLeast(300f)
                val damping = if (idx == 0) 0.82f else 0.79f
                launch {
                    if (delayMs > 0L) delay(delayMs)
                    anim.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(dampingRatio = damping, stiffness = stiffness)
                    )
                }
            }

            // Smooth outer frosted glass deck rise cradling the cascading lines
            sheetPresence.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.84f, stiffness = 360f)
            )
        } else {
            // Reverse fluidic tuck-down: bottom lines fold first
            lineAnims.forEachIndexed { idx, anim ->
                val revIdx = (lineAnims.lastIndex - idx).coerceAtLeast(0)
                launch {
                    if (revIdx > 0) delay(revIdx * 18L)
                    anim.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 165, easing = FastOutSlowInEasing)
                    )
                }
            }
            sheetPresence.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 210, easing = FastOutSlowInEasing)
            )
        }
    }

    // Full-display multi-ring typing ripple engine (zero idle frame cost, zero recomposition per frame)
    val boardRootOriginHolder = remember { OffsetHolder(Offset.Zero) }
    val activeRipples = remember { mutableStateListOf<DisplayRipple>() }
    var rippleFrameNanos by remember { mutableLongStateOf(0L) }
    var nextRippleId by remember { mutableLongStateOf(1L) }

    val ripplesEnabled = prefs.typingRipplesEnabled && !prefs.ecoModeEnabled
    val hasActiveRipples = activeRipples.isNotEmpty()
    LaunchedEffect(hasActiveRipples, ripplesEnabled) {
        if (!ripplesEnabled) {
            if (activeRipples.isNotEmpty()) activeRipples.clear()
            return@LaunchedEffect
        }
        if (!hasActiveRipples) return@LaunchedEffect
        while (activeRipples.isNotEmpty()) {
            withFrameNanos { frameTime ->
                rippleFrameNanos = frameTime
                for (i in activeRipples.lastIndex downTo 0) {
                    val rp = activeRipples[i]
                    if (rp.startNanos < 0L) {
                        rp.startNanos = frameTime
                    } else if (frameTime - rp.startNanos > DISPLAY_RIPPLE_DURATION_NS) {
                        activeRipples.removeAt(i)
                    }
                }
            }
        }
    }

    val spawnDisplayRipple: (Offset, Color, Color, Boolean) -> Unit = remember(ripplesEnabled) {
        { localOrigin, tint, secondaryTint, isAccent ->
            if (ripplesEnabled) {
                if (activeRipples.size >= 4) {
                    activeRipples.removeAt(0)
                }
                activeRipples.add(
                    DisplayRipple(
                        id = nextRippleId++,
                        origin = localOrigin,
                        startNanos = -1L,
                        color = tint,
                        secondaryColor = secondaryTint,
                        isAccent = isAccent
                    )
                )
            }
        }
    }

    val slideDistancePx = remember(boardDensity) { with(boardDensity) { 42.dp.toPx() } }
    val rowEnterOffsetPx = remember(boardDensity) { with(boardDensity) { 19.dp.toPx() } }

    val triggerDismissWithAnimation: (() -> Unit)? = onDismissKeyboard?.let { dismiss ->
        {
            if (!isDismissing) {
                isDismissing = true
                boardScope.launch {
                    if (!prefs.ecoModeEnabled) {
                        lineAnims.forEachIndexed { idx, anim ->
                            val revIdx = (lineAnims.lastIndex - idx).coerceAtLeast(0)
                            launch {
                                if (revIdx > 0) delay(revIdx * 16L)
                                anim.animateTo(
                                    targetValue = 0f,
                                    animationSpec = tween(durationMillis = 155, easing = FastOutSlowInEasing)
                                )
                            }
                        }
                        sheetPresence.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(durationMillis = 210, easing = FastOutSlowInEasing)
                        )
                    }
                    dismiss()
                    isDismissing = false
                }
            }
        }
    }

    val activeFontFamily = if (page == KeyboardPage.DEVANAGARI) NotoSansDevanagariFontFamily else fontFamily
    val rimBrush = remember(theme) {
        Brush.linearGradient(listOf(theme.rimStart, theme.rimEnd))
    }

    val barSuggestions = if (gestureCandidates.isNotEmpty()) gestureCandidates else suggestions
    val showSuggestionStrip = (gestureCandidates.isNotEmpty() || isTypingWord || !showToolsMenu) &&
        barSuggestions.isNotEmpty()

    val sheetShape = remember { RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                boardRootOriginHolder.value = coords.positionInRoot()
            }
            .graphicsLayer {
                val p = sheetPresence.value
                val pScale = p.coerceIn(0f, 1.08f)
                translationY = (1f - p) * slideDistancePx
                transformOrigin = TransformOrigin(0.5f, 1f)
                scaleX = 0.962f + 0.038f * pScale
                scaleY = 0.935f + 0.065f * pScale
                alpha = (p * 1.45f).coerceIn(0f, 1f)
            }
            .clip(sheetShape)
    ) {
        // 1. Hardware-blurred glossy aurora backdrop supporting ALL 6 themes (bounded blur for 144Hz GPU speed)
        Box(
            modifier = Modifier
                .matchParentSize()
                .then(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !prefs.ecoModeEnabled) {
                        Modifier.blur(radius = 20.dp, edgeTreatment = BlurredEdgeTreatment.Rectangle)
                    } else Modifier
                )
                .frostedGlassDeck(
                    theme = theme,
                    tintStrength = prefs.tintStrength,
                    rimGlowEnabled = false,
                    rimBrush = rimBrush,
                    deckOpacity = prefs.keyboardOpacity,
                    topCornerRadiusDp = 0f,
                    auroraPhaseState = auroraPhaseState
                )
        )

        // 2. Cached glossy glass surface sheen + blurred-glow typing ripples strictly BEHIND keycaps
        Spacer(
            modifier = Modifier
                .matchParentSize()
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val op = prefs.keyboardOpacity.coerceIn(0.15f, 1f)
                    val g = prefs.glossIntensity
                    val sheenBrush = if (theme.isPlainMatte) {
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.White.copy(alpha = 0.08f * g * op.coerceAtLeast(0.4f)),
                                0.24f to Color.White.copy(alpha = 0.025f * g * op.coerceAtLeast(0.4f)),
                                0.72f to Color.Transparent,
                                1.0f to Color.Black.copy(alpha = 0.14f * op.coerceAtLeast(0.4f))
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.White.copy(alpha = (if (theme.isLight) 0.36f else 0.16f) * g * op.coerceAtLeast(0.4f)),
                                0.18f to Color.White.copy(alpha = (if (theme.isLight) 0.14f else 0.05f) * g * op.coerceAtLeast(0.4f)),
                                0.56f to theme.tintColor.copy(alpha = (if (theme.isLight) 0.08f else 0.10f) * op.coerceAtLeast(0.35f)),
                                1.0f to theme.rimEnd.copy(alpha = (if (theme.isLight) 0.14f else 0.09f) * g * op.coerceAtLeast(0.4f))
                            )
                        )
                    }
                    val topArcBrush = if (!theme.isPlainMatte) {
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = (if (theme.isLight) 0.65f else 0.32f) * g * op.coerceAtLeast(0.45f)),
                                Color.Transparent
                            )
                        )
                    } else null
                    val topArcY = 1.dp.toPx()
                    val topArcStroke = 1.25.dp.toPx()
                    val maxR = hypot(w, h).coerceAtLeast(1f) * 0.78f

                    onDrawBehind {
                        if (w <= 0f || h <= 0f) return@onDrawBehind
                        drawRect(brush = sheenBrush)
                        if (topArcBrush != null) {
                            drawLine(
                                brush = topArcBrush,
                                start = Offset(w * 0.08f, topArcY),
                                end = Offset(w * 0.92f, topArcY),
                                strokeWidth = topArcStroke
                            )
                        }

                        // Liquid-glass optical ripples gliding across the frosted backdrop behind keycaps
                        val now = rippleFrameNanos
                        if (ripplesEnabled && activeRipples.isNotEmpty()) {
                for (i in activeRipples.indices) {
                    val rp = activeRipples[i]
                    if (rp.startNanos < 0L) continue
                    val rawT = ((now - rp.startNanos).toFloat() / DISPLAY_RIPPLE_DURATION_NS).coerceIn(0f, 1f)
                    val inv = 1f - rawT
                    val inv2 = inv * inv
                    val eased = 1f - inv2 * inv2
                    val radius = (maxR * (0.045f + 0.955f * eased)).coerceAtLeast(4f)
                    // Smooth optical envelope: silky fast rise in first 8%, graceful fade out
                    val attack = (rawT / 0.08f).coerceIn(0f, 1f)
                    val fade = attack * inv2 * (0.45f + 0.55f * inv)
                    val accentMul = if (rp.isAccent) 1.18f else 1f
                    val prismBlend = lerp(rp.color, rp.secondaryColor, 0.35f + 0.40f * rawT)
                    val crestTint = lerp(Color.White, prismBlend, if (theme.isLight) 0.42f else 0.24f)

                    // 1. Silky feathered radial caustic wash & chromatic refraction band (zero hard edges)
                    val washBase = fade * (if (theme.isLight) 0.24f else 0.21f) * accentMul
                    drawCircle(
                        brush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0.0f to rp.color.copy(alpha = (washBase * 0.14f * inv).coerceIn(0f, 1f)),
                                0.48f to rp.color.copy(alpha = (washBase * 0.08f).coerceIn(0f, 1f)),
                                0.74f to prismBlend.copy(alpha = (washBase * 0.46f).coerceIn(0f, 1f)),
                                0.88f to crestTint.copy(alpha = (washBase * 0.95f).coerceIn(0f, 1f)),
                                0.95f to rp.secondaryColor.copy(alpha = (washBase * 0.36f).coerceIn(0f, 1f)),
                                1.0f to Color.Transparent
                            ),
                            center = rp.origin,
                            radius = radius
                        ),
                        radius = radius,
                        center = rp.origin
                    )

                    // 2. Optical crest ring + directional glass specular arcs (upper light & lower caustic)
                    val crestR = radius * 0.885f
                    if (crestR > 4f) {
                        val ringAlpha = fade * (if (theme.isLight) 0.22f else 0.18f) * accentMul
                        drawCircle(
                            color = crestTint.copy(alpha = ringAlpha.coerceIn(0f, 1f)),
                            radius = crestR,
                            center = rp.origin,
                            style = Stroke(width = (1.15.dp.toPx() * (0.4f + 0.6f * inv)).coerceAtLeast(0.6.dp.toPx()))
                        )

                        val arcTopLeft = Offset(rp.origin.x - crestR, rp.origin.y - crestR)
                        val arcSize = Size(crestR * 2f, crestR * 2f)
                        val specAlpha = (fade * (if (theme.isLight) 0.44f else 0.38f) * accentMul).coerceIn(0f, 1f)
                        val causticStroke = (1.75.dp.toPx() * (0.38f + 0.62f * inv)).coerceAtLeast(0.75.dp.toPx())
                        // Primary upper-left lens highlight
                        drawArc(
                            color = Color.White.copy(alpha = specAlpha),
                            startAngle = -152f + rawT * 18f,
                            sweepAngle = 112f,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = Stroke(width = causticStroke, cap = StrokeCap.Round)
                        )
                        // Subtle chromatic opposite refraction arc
                        drawArc(
                            color = lerp(Color.White, rp.secondaryColor, 0.55f).copy(alpha = (specAlpha * 0.62f).coerceIn(0f, 1f)),
                            startAngle = 28f + rawT * 18f,
                            sweepAngle = 84f,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = Stroke(width = (causticStroke * 0.78f).coerceAtLeast(0.6.dp.toPx()), cap = StrokeCap.Round)
                        )
                    }

                    // 3. Soft trailing harmonic echo wave
                    if (rawT > 0.14f) {
                        val echoT = ((rawT - 0.14f) / 0.86f).coerceIn(0f, 1f)
                        val echoInv = 1f - echoT
                        val echoEased = 1f - echoInv * echoInv * echoInv
                        val echoR = (maxR * 0.68f * (0.04f + 0.96f * echoEased)).coerceAtLeast(4f)
                        val echoFade = (echoT / 0.12f).coerceIn(0f, 1f) * echoInv * echoInv
                        val echoAlpha = (echoFade * (if (theme.isLight) 0.15f else 0.13f)).coerceIn(0f, 1f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colorStops = arrayOf(
                                    0.65f to Color.Transparent,
                                    0.88f to rp.secondaryColor.copy(alpha = echoAlpha),
                                    0.95f to Color.White.copy(alpha = echoAlpha * 0.75f),
                                    1.0f to Color.Transparent
                                ),
                                center = rp.origin,
                                radius = echoR
                            ),
                            radius = echoR,
                            center = rp.origin
                        )
                    }
                }
                        }
                    }
                }
        )

        // 3. Responsive foreground interactive toolbar, staggered rows, and drawers
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            val availWidth = maxWidth
            val isCompactPhone = availWidth < 360.dp
            val isWideScreen = availWidth > 540.dp
            val responsiveHorizPad = if (isCompactPhone) 4.dp else if (isWideScreen) 10.dp else 6.dp
            val responsiveKeyGap = if (isCompactPhone) 4.dp else if (isWideScreen) 6.dp else 5.dp
            val responsiveRowGap = if (isCompactPhone) 5.5.dp else 6.5.dp
            val responsiveMiddleInset = if (isWideScreen) 22.dp else if (isCompactPhone) 10.dp else 14.dp
            val responsiveKeyHeight = when {
                isWideScreen -> (prefs.keyHeightDp * 1.05f).coerceAtMost(56f)
                isCompactPhone -> (prefs.keyHeightDp * 0.94f).coerceAtLeast(38f)
                else -> prefs.keyHeightDp
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(top = 8.dp, bottom = 12.dp)
            ) {
        // Minimalist Frosted Toolbar: leads the staggered pop-up cascade (line 0)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 8.dp)
                .graphicsLayer {
                    if (!prefs.ecoModeEnabled) {
                        val lp = lineAnims[0].value
                        translationY = (1f - lp) * (rowEnterOffsetPx * 0.85f)
                        transformOrigin = TransformOrigin(0.5f, 0.85f)
                        val sX = 0.94f + 0.06f * lp.coerceIn(0f, 1.03f)
                        val sY = 0.90f + 0.10f * lp.coerceIn(0f, 1.04f)
                        scaleX = sX
                        scaleY = sY
                        alpha = (lp * 1.45f).coerceIn(0f, 1f)
                    }
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left Glossy Circle Grid Button (toggles predictions <-> tools menu)
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clickable {
                        onKeyFeedback(HapticKeyKind.MODIFIER)
                        if (gestureCandidates.isNotEmpty()) {
                            gestureCandidates = emptyList()
                            showToolsMenu = true
                        } else {
                            showToolsMenu = !showToolsMenu
                        }
                    }
                    .testTag("kb_toolbar_grid"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                theme.isPlainMatte -> if (showToolsMenu) theme.keyPressedTop else theme.specialKeyTop
                                showToolsMenu -> if (theme.isLight) theme.accentKeyBg else Color.White.copy(alpha = 0.24f)
                                else -> if (theme.isLight) theme.keyTop.copy(alpha = 0.88f) else Color.White.copy(alpha = 0.14f)
                            }
                        )
                        .then(
                            if (theme.isPlainMatte) Modifier
                            else Modifier.border(
                                width = 1.dp,
                                color = if (showToolsMenu && theme.isLight) theme.accentKeyBg
                                else if (theme.isLight) theme.keyBorder
                                else Color.White.copy(alpha = 0.72f),
                                shape = CircleShape
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.GridView,
                        contentDescription = stringResource(R.string.cd_toolbar_toggle),
                        tint = if (showToolsMenu && theme.isLight) theme.accentKeyContent
                        else if (theme.isLight) theme.primary else Color.White.copy(alpha = 0.94f),
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            AnimatedContent(
                targetState = showSuggestionStrip,
                transitionSpec = {
                    (fadeIn(tween(180)) + slideInVertically(tween(200)) { if (targetState) it / 3 else -it / 3 }) togetherWith
                        (fadeOut(tween(140)) + slideOutVertically(tween(160)) { if (targetState) -it / 3 else it / 3 })
                },
                modifier = Modifier.weight(1f),
                label = "toolbarCenter"
            ) { showSuggestions ->
                if (showSuggestions) {
                    val visibleSuggestions = barSuggestions.take(3)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        visibleSuggestions.forEachIndexed { idx, word ->
                            if (idx > 0 && !theme.isPlainMatte) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 1.dp, height = 22.dp)
                                        .background(
                                            if (theme.isLight) theme.textSecondary.copy(alpha = 0.34f)
                                            else Color.White.copy(alpha = 0.85f)
                                        )
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clickable {
                                        onKeyFeedback(HapticKeyKind.CONFIRM)
                                        gestureCandidates = emptyList()
                                        onSuggestionSelected(word)
                                    }
                                    .testTag("kb_suggestion_$idx"),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(30.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            when {
                                                theme.isPlainMatte -> Brush.verticalGradient(
                                                    listOf(
                                                        if (idx == 0) theme.keyTop else theme.specialKeyTop,
                                                        if (idx == 0) theme.keyBottom else theme.specialKeyBottom
                                                    )
                                                )
                                                theme.isLiquidDroplet -> Brush.verticalGradient(
                                                    listOf(
                                                        theme.keyTop.copy(alpha = if (idx == 0) 0.92f else 0.78f),
                                                        theme.keyBottom.copy(alpha = 0.88f)
                                                    )
                                                )
                                                theme.isLight -> Brush.verticalGradient(
                                                    listOf(
                                                        theme.keyTop.copy(alpha = if (idx == 0) 0.96f else 0.72f),
                                                        theme.keyTop.copy(alpha = if (idx == 0) 0.90f else 0.68f)
                                                    )
                                                )
                                                else -> Brush.verticalGradient(
                                                    listOf(
                                                        Color.White.copy(alpha = if (idx == 0) 0.13f else 0.08f),
                                                        Color.White.copy(alpha = if (idx == 0) 0.09f else 0.06f)
                                                    )
                                                )
                                            }
                                        )
                                        .then(
                                            if (theme.isPlainMatte) Modifier
                                            else Modifier.border(
                                                width = 0.9.dp,
                                                brush = when {
                                                    theme.isLiquidDroplet -> Brush.verticalGradient(
                                                        listOf(
                                                            Color.White.copy(alpha = 0.44f),
                                                            Color.White.copy(alpha = 0.14f),
                                                            theme.secondary.copy(alpha = if (idx == 0) 0.72f else 0.50f)
                                                        )
                                                    )
                                                    theme.isLight -> Brush.verticalGradient(
                                                        listOf(
                                                            if (idx == 0) theme.primary.copy(alpha = 0.45f) else theme.keyBorder,
                                                            if (idx == 0) theme.primary.copy(alpha = 0.35f) else theme.keyBorder
                                                        )
                                                    )
                                                    else -> Brush.verticalGradient(
                                                        listOf(
                                                            Color.White.copy(alpha = if (idx == 0) 0.56f else 0.48f),
                                                            Color.White.copy(alpha = if (idx == 0) 0.46f else 0.38f)
                                                        )
                                                    )
                                                },
                                                shape = RoundedCornerShape(50)
                                            )
                                        )
                                        .padding(horizontal = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = word,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = if (activeLang.isDevanagari) NotoSansDevanagariFontFamily else fontFamily,
                                            fontSize = 14.5.sp,
                                            fontWeight = if (idx == 0 && isTypingWord) FontWeight.Medium else FontWeight.Normal
                                        ),
                                        color = theme.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (activeLang.isDevanagari) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .height(32.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        when {
                                            theme.isPlainMatte -> theme.specialKeyTop
                                            theme.isLight -> theme.keyTop.copy(alpha = 0.85f)
                                            else -> Color.White.copy(alpha = 0.14f)
                                        }
                                    )
                                    .then(
                                        if (theme.isPlainMatte) Modifier
                                        else Modifier.border(
                                            0.9.dp,
                                            if (theme.isLight) theme.keyBorder else Color.White.copy(alpha = 0.46f),
                                            RoundedCornerShape(50)
                                        )
                                    )
                                    .clickable {
                                        onKeyFeedback(HapticKeyKind.MODIFIER)
                                        onToggleDevanagariScript()
                                    }
                                    .padding(horizontal = 10.dp)
                                    .testTag("kb_script_toggle"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (page == KeyboardPage.DEVANAGARI) "A" else "अ",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = theme.textPrimary
                                )
                            }
                        }
                    }
                } else {
                    val iconTint = theme.textPrimary.copy(alpha = if (theme.isLight) 0.80f else 0.90f)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                onKeyFeedback(HapticKeyKind.MODIFIER)
                                onPasteClipboard()
                            },
                            modifier = Modifier.testTag("kb_toolbar_clipboard")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentPaste,
                                contentDescription = stringResource(R.string.cd_clipboard_paste),
                                tint = iconTint,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                onKeyFeedback(HapticKeyKind.MODIFIER)
                                if (activeLang.isDevanagari) onToggleDevanagariScript()
                                else onCycleLanguage()
                            },
                            modifier = Modifier.testTag("kb_toolbar_translate")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Translate,
                                contentDescription = stringResource(R.string.cd_language_switch),
                                tint = iconTint,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                onKeyFeedback(HapticKeyKind.MODIFIER)
                                onCycleTheme()
                            },
                            modifier = Modifier.testTag("kb_toolbar_theme")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Palette,
                                contentDescription = stringResource(R.string.cd_theme_cycle),
                                tint = iconTint,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                onKeyFeedback(HapticKeyKind.MODIFIER)
                                onOpenStudio()
                            },
                            modifier = Modifier.testTag("kb_toolbar_settings")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = stringResource(R.string.cd_open_studio),
                                tint = iconTint,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                onKeyFeedback(HapticKeyKind.MODIFIER)
                                onToggleEmoji()
                            },
                            modifier = Modifier.testTag("kb_toolbar_emoji")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EmojiEmotions,
                                contentDescription = stringResource(R.string.cd_emoji_picker),
                                tint = if (showEmojiDrawer) theme.primary else iconTint,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        if (triggerDismissWithAnimation != null) {
                            IconButton(
                                onClick = {
                                    onKeyFeedback(HapticKeyKind.MODIFIER)
                                    triggerDismissWithAnimation()
                                },
                                modifier = Modifier.testTag("kb_toolbar_hide")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.KeyboardHide,
                                    contentDescription = "Hide keyboard",
                                    tint = iconTint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Right Glossy Circle Voice Mic Button
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clickable {
                        onKeyFeedback(HapticKeyKind.CONFIRM)
                        if (showVoiceOverlay) onStopVoice() else onStartVoice()
                    }
                    .testTag("kb_toolbar_mic"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                theme.isPlainMatte -> if (showVoiceOverlay) theme.keyPressedTop else theme.specialKeyTop
                                showVoiceOverlay -> if (theme.isLight) theme.accentKeyBg else Color.White.copy(alpha = 0.24f)
                                else -> if (theme.isLight) theme.keyTop.copy(alpha = 0.88f) else Color.White.copy(alpha = 0.12f)
                            }
                        )
                        .then(
                            if (theme.isPlainMatte) Modifier
                            else Modifier.border(
                                width = 1.dp,
                                color = if (showVoiceOverlay && theme.isLight) theme.accentKeyBg
                                else if (theme.isLight) theme.keyBorder
                                else Color.White.copy(alpha = 0.68f),
                                shape = CircleShape
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = stringResource(R.string.cd_voice_typing),
                        tint = if (showVoiceOverlay && theme.isLight) theme.accentKeyContent
                        else if (theme.isLight) theme.primary else Color.White.copy(alpha = 0.94f),
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        // Fluidic Body Transitions: Emoji / Voice / Key Grid
        val bodyMode = when {
            showEmojiDrawer -> 1
            showVoiceOverlay -> 2
            else -> 0
        }
        AnimatedContent(
            targetState = bodyMode,
            transitionSpec = {
                if (prefs.ecoModeEnabled) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    (fadeIn(tween(200)) + scaleIn(spring(dampingRatio = 0.82f, stiffness = 500f), initialScale = 0.96f)) togetherWith
                        (fadeOut(tween(150)) + scaleOut(tween(150), targetScale = 0.97f))
                }
            },
            label = "keyboardBodyMode"
        ) { mode ->
            when (mode) {
                1 -> EmojiDrawer(
                    recentEmojis = prefs.recentEmojis,
                    onEmojiSelected = { glyph ->
                        onKeyFeedback(HapticKeyKind.CHAR)
                        onEmojiSelected(glyph)
                    },
                    onBackspace = {
                        onKeyFeedback(HapticKeyKind.MODIFIER)
                        onBackspace()
                    },
                    onClose = onToggleEmoji
                )
                2 -> VoiceOverlay(
                    voiceState = voiceState,
                    rmsLevel = voiceRms,
                    language = activeLang,
                    ecoMode = prefs.ecoModeEnabled,
                    onRetry = onStartVoice,
                    onCancel = onStopVoice
                )
                else -> Column(modifier = Modifier.fillMaxWidth()) {
                    // Fluidic alternate popup row
                    AnimatedVisibility(
                        visible = activeAltPopup != null && activeAltPopup!!.alternates.isNotEmpty(),
                        enter = fadeIn(tween(140)) + expandVertically(spring(dampingRatio = 0.72f, stiffness = 620f)),
                        exit = fadeOut(tween(110)) + shrinkVertically(tween(110))
                    ) {
                        val popupSpec = activeAltPopup
                        if (popupSpec != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                theme.keyboardDeckTop.copy(alpha = 0.52f),
                                                theme.keyboardDeckBottom.copy(alpha = 0.44f)
                                            )
                                        )
                                    )
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                popupSpec.alternates.forEach { alt ->
                                    val out = if (isShifted) alt.uppercase() else alt
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(
                                                Brush.verticalGradient(listOf(theme.keyTop, theme.keyBottom))
                                            )
                                            .clickable {
                                                onKeyFeedback(HapticKeyKind.CHAR)
                                                onCommitText(out)
                                                if (isShifted) isShifted = false
                                                activeAltPopup = null
                                            }
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = out,
                                            color = theme.textPrimary,
                                            fontFamily = activeFontFamily,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Main Fluidic Liquid-Glass Key Matrix with Number Row & Layered Gesture Trail
                    val hasNumberRow = prefs.showNumberRow && (page == KeyboardPage.ALPHA || page == KeyboardPage.DEVANAGARI)
                    val rows = remember(page, prefs.showNumberRow) {
                        KeyboardLayouts.rowsFor(page, includeNumberRow = prefs.showNumberRow)
                    }
                    val trailPoints = remember { mutableStateListOf<Offset>() }
                    val reusablePath = remember { Path() }
                    var gridSize by remember { mutableStateOf(IntSize(1, 1)) }
                    val density = LocalDensity.current
                    val numberRowHeightDp = (responsiveKeyHeight * 0.88f).coerceAtLeast(36f)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onSizeChanged { gridSize = it }
                            .padding(horizontal = responsiveHorizPad, vertical = 4.dp)
                            .then(
                                if (prefs.gestureTypingEnabled && page == KeyboardPage.ALPHA) {
                                    Modifier.pointerInput(activeLang.code, prefs.gestureTypingEnabled, prefs.showNumberRow, responsiveKeyHeight) {
                                        val gestureMinY = if (hasNumberRow) with(density) { (numberRowHeightDp + 8f).dp.toPx() } else 0f
                                        val gestureSpanY = with(density) { (responsiveKeyHeight * 3f + 16f).dp.toPx() }
                                        val gestureMaxY = gestureMinY + gestureSpanY
                                        awaitPointerEventScope {
                                            while (true) {
                                                val initialEvent = awaitPointerEvent(PointerEventPass.Initial)
                                                val down = initialEvent.changes.firstOrNull { it.pressed && !it.previousPressed }
                                                    ?: continue
                                                if (down.position.y < gestureMinY || down.position.y > gestureMaxY) continue
                                                val startPos = down.position
                                                var movedFar = false
                                                trailPoints.clear()
                                                trailPoints.add(startPos)

                                                while (true) {
                                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                                    val ptr = event.changes.firstOrNull { it.id == down.id } ?: break
                                                    if (!ptr.pressed) break
                                                    val dist = (ptr.position - startPos).getDistance()
                                                    if (dist > 34f) {
                                                        movedFar = true
                                                        ptr.consume()
                                                        if (trailPoints.size < 64) {
                                                            val last = trailPoints.last()
                                                            if ((ptr.position - last).getDistance() > 7f) {
                                                                trailPoints.add(ptr.position)
                                                            }
                                                        }
                                                    }
                                                }

                                                if (movedFar && trailPoints.size >= 4) {
                                                    val w = gridSize.width.coerceAtLeast(1).toFloat()
                                                    val h = gestureSpanY.coerceAtLeast(1f)
                                                    val norm = trailPoints.map {
                                                        GestureTypingMatcher.NormPoint(
                                                            (it.x / w).coerceIn(0f, 1f),
                                                            ((it.y - gestureMinY) / h).coerceIn(0f, 1f)
                                                        )
                                                    }
                                                    val matches = GestureTypingMatcher.match(norm, activeLang.code)
                                                    if (matches.isNotEmpty()) {
                                                        gestureCandidates = matches
                                                        onKeyFeedback(HapticKeyKind.CONFIRM)
                                                        onSuggestionSelected(matches.first())
                                                    }
                                                }
                                                trailPoints.clear()
                                            }
                                        }
                                    }
                                } else Modifier
                            )
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(responsiveRowGap),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            rows.forEachIndexed { rowIndex, rowKeys ->
                                val isNumberRow = hasNumberRow && rowIndex == 0
                                val letterRowIdx = if (hasNumberRow) rowIndex - 1 else rowIndex
                                val sideInset = if (letterRowIdx == 1 && page != KeyboardPage.SYMBOLS && page != KeyboardPage.SYMBOLS_EXT) {
                                    responsiveMiddleInset
                                } else 0.dp
                                val rowHeight = if (isNumberRow) numberRowHeightDp.dp else responsiveKeyHeight.dp
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = sideInset)
                                        .graphicsLayer {
                                            if (!prefs.ecoModeEnabled) {
                                                val animIdx = (rowIndex + 1).coerceAtMost(lineAnims.lastIndex)
                                                val lp = lineAnims[animIdx].value
                                                translationY = (1f - lp) * rowEnterOffsetPx
                                                transformOrigin = TransformOrigin(0.5f, 0.85f)
                                                scaleX = 0.92f + 0.08f * lp.coerceIn(0f, 1.04f)
                                                scaleY = 0.88f + 0.12f * lp.coerceIn(0f, 1.05f)
                                                alpha = (lp * 1.5f).coerceIn(0f, 1f)
                                            }
                                        },
                                    horizontalArrangement = Arrangement.spacedBy(responsiveKeyGap),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    rowKeys.forEach { spec ->
                                        GlossKeyCap(
                                            spec = spec,
                                            isAlphaPage = page == KeyboardPage.ALPHA,
                                            isNumberRowKey = isNumberRow,
                                            isSearchAction = isSearchAction,
                                            isShifted = isShifted,
                                            activeLanguageCode = activeLang.code,
                                            activeLanguageLabel = activeLang.nativeName,
                                            prefs = prefs,
                                            fontFamily = activeFontFamily,
                                            rimBrush = rimBrush,
                                            boardRootOriginHolder = boardRootOriginHolder,
                                            modifier = Modifier
                                                .weight(spec.weight)
                                                .height(rowHeight),
                                            onPressDown = { rootTapOffset ->
                                                val localOrigin = rootTapOffset - boardRootOriginHolder.value
                                                val primaryRipple = if (spec.type == KeyActionType.ENTER) theme.accentKeyBg else theme.primary
                                                val secondaryRipple = if (spec.type == KeyActionType.ENTER) theme.rimEnd else theme.secondary
                                                spawnDisplayRipple(
                                                    localOrigin,
                                                    primaryRipple,
                                                    secondaryRipple,
                                                    spec.type == KeyActionType.ENTER || spec.type == KeyActionType.SPACE
                                                )
                                            },
                                            onTap = {
                                                activeAltPopup = null
                                                gestureCandidates = emptyList()
                                                val hapticKind = when (spec.type) {
                                                    KeyActionType.ENTER -> HapticKeyKind.CONFIRM
                                                    KeyActionType.CHAR -> HapticKeyKind.CHAR
                                                    else -> HapticKeyKind.MODIFIER
                                                }
                                                onKeyFeedback(hapticKind)
                                                when (spec.type) {
                                                    KeyActionType.CHAR -> {
                                                        val out = if (page == KeyboardPage.ALPHA && isShifted) {
                                                            spec.output.uppercase()
                                                        } else spec.output
                                                        onCommitText(out)
                                                        if (isShifted) isShifted = false
                                                    }
                                                    KeyActionType.SPACE -> onCommitText(" ")
                                                    KeyActionType.SHIFT -> isShifted = !isShifted
                                                    KeyActionType.BACKSPACE -> onBackspace()
                                                    KeyActionType.ENTER -> onEnter()
                                                    KeyActionType.SWITCH_SYMBOLS -> page = KeyboardPage.SYMBOLS
                                                    KeyActionType.SWITCH_EXTENDED -> page = KeyboardPage.SYMBOLS_EXT
                                                    KeyActionType.SWITCH_ALPHA -> page = if (activeLang.isDevanagari && prefs.devanagariScriptMode) {
                                                        KeyboardPage.DEVANAGARI
                                                    } else KeyboardPage.ALPHA
                                                    KeyActionType.LANGUAGE -> onCycleLanguage()
                                                    KeyActionType.EMOJI -> onToggleEmoji()
                                                }
                                            },
                                            onLongPress = {
                                                if (spec.alternates.isNotEmpty()) {
                                                    onKeyFeedback(HapticKeyKind.MODIFIER)
                                                    activeAltPopup = spec
                                                }
                                            },
                                            onBackspaceRepeat = { tickCount ->
                                                activeAltPopup = null
                                                gestureCandidates = emptyList()
                                                if (tickCount % 2 == 0) {
                                                    onKeyFeedback(HapticKeyKind.CHAR)
                                                }
                                                onBackspace()
                                            },
                                            onHorizontalDrag = { deltaPx ->
                                                if (spec.type == KeyActionType.SPACE) {
                                                    val stepPx = with(density) { 16.dp.toPx() }
                                                    if (abs(deltaPx) >= stepPx) {
                                                        onMoveCursor(if (deltaPx > 0) 1 else -1)
                                                        onKeyFeedback(HapticKeyKind.CHAR)
                                                        true
                                                    } else false
                                                } else if (spec.type == KeyActionType.BACKSPACE && deltaPx < -42f) {
                                                    onKeyFeedback(HapticKeyKind.CONFIRM)
                                                    onDeleteWord()
                                                    true
                                                } else false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Fluidic Luminous Gesture Ribbon Canvas
                        if (trailPoints.size > 1) {
                            Canvas(modifier = Modifier.matchParentSize()) {
                                reusablePath.reset()
                                reusablePath.moveTo(trailPoints.first().x, trailPoints.first().y)
                                for (i in 1 until trailPoints.size) {
                                    val prev = trailPoints[i - 1]
                                    val curr = trailPoints[i]
                                    reusablePath.quadraticTo(
                                        prev.x, prev.y,
                                        (prev.x + curr.x) * 0.5f,
                                        (prev.y + curr.y) * 0.5f
                                    )
                                }
                                drawPath(
                                    path = reusablePath,
                                    color = theme.trailColor.copy(alpha = 0.22f),
                                    style = Stroke(width = 24f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                                drawPath(
                                    path = reusablePath,
                                    brush = rimBrush,
                                    style = Stroke(width = 9f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                                drawPath(
                                    path = reusablePath,
                                    color = Color.White.copy(alpha = 0.85f),
                                    style = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }
                        }
                    }
                }
            }
        }
        }
        } // end BoxWithConstraints responsive wrapper

        // 4. Razor light animation gliding smoothly across frosted rows on pop-up
        if (!prefs.ecoModeEnabled) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val s = entranceSheen.value
                if (s > 0.008f && s < 0.992f) {
                    val w = size.width
                    val h = size.height
                    val env = sin(s * PI.toFloat())
                    val slant = h * 0.14f
                    val leadY = h * (-0.18f + 1.36f * s)
                    val trailH = h * 0.24f
                    val auraTint = if (theme.isPlainMatte) Color.White
                    else lerp(Color.White, theme.primary, if (theme.isLight) 0.28f else 0.24f)
                    val tailAlpha = if (theme.isPlainMatte) 0.08f else 0.14f

                    // Feathered optical trail following the razor blade
                    drawRect(
                        brush = Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Transparent,
                                0.68f to auraTint.copy(alpha = env * tailAlpha),
                                0.94f to Color.White.copy(alpha = env * (tailAlpha * 1.45f)),
                                1.0f to Color.Transparent
                            ),
                            startY = leadY - trailH,
                            endY = leadY + trailH * 0.28f
                        )
                    )

                    // Sweeping razor-thin specular light blade with tight glowing core
                    val headX = w * (0.10f + 0.80f * s)
                    val startPt = Offset(0f, leadY + slant * 0.42f)
                    val endPt = Offset(w, leadY - slant * 0.42f)
                    val haloBrush = Brush.linearGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            ((headX / w) - 0.36f).coerceIn(0.02f, 0.85f) to auraTint.copy(alpha = env * 0.18f),
                            (headX / w).coerceIn(0.08f, 0.92f) to Color.White.copy(alpha = env * (if (theme.isPlainMatte) 0.36f else 0.48f)),
                            ((headX / w) + 0.28f).coerceIn(0.15f, 0.98f) to auraTint.copy(alpha = env * 0.16f),
                            1.0f to Color.Transparent
                        ),
                        start = startPt,
                        end = endPt
                    )
                    // Outer soft bloom halo
                    drawLine(
                        brush = haloBrush,
                        start = startPt,
                        end = endPt,
                        strokeWidth = 9.dp.toPx(),
                        alpha = 0.42f,
                        cap = StrokeCap.Round
                    )
                    // Secondary crisp glass streak
                    drawLine(
                        brush = haloBrush,
                        start = startPt,
                        end = endPt,
                        strokeWidth = 2.8.dp.toPx(),
                        alpha = 0.72f,
                        cap = StrokeCap.Round
                    )
                    // Razor-sharp white specular core line
                    drawLine(
                        brush = Brush.linearGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Transparent,
                                ((headX / w) - 0.22f).coerceIn(0.02f, 0.86f) to Color.White.copy(alpha = env * 0.32f),
                                (headX / w).coerceIn(0.08f, 0.92f) to Color.White.copy(alpha = env * (if (theme.isPlainMatte) 0.78f else 0.92f)),
                                ((headX / w) + 0.20f).coerceIn(0.14f, 0.98f) to Color.White.copy(alpha = env * 0.28f),
                                1.0f to Color.Transparent
                            ),
                            start = startPt,
                            end = endPt
                        ),
                        start = startPt,
                        end = endPt,
                        strokeWidth = 1.05.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

@Composable
private fun GlossKeyCap(
    spec: KeySpec,
    isAlphaPage: Boolean,
    isNumberRowKey: Boolean,
    isSearchAction: Boolean,
    isShifted: Boolean,
    activeLanguageCode: String,
    activeLanguageLabel: String,
    prefs: KeyboardPreferences,
    fontFamily: FontFamily,
    rimBrush: Brush,
    boardRootOriginHolder: OffsetHolder,
    onPressDown: (Offset) -> Unit,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onBackspaceRepeat: (Int) -> Unit,
    onHorizontalDrag: (Float) -> Boolean,
    modifier: Modifier = Modifier
) {
    val theme = LocalGlossTheme.current
    val scope = rememberCoroutineScope()
    val tapOffsetHolder = remember { OffsetHolder() }
    val keyCoordsHolder = remember { CoordsHolder() }
    val pressJobHolder = remember { JobHolder() }
    val rippleJobHolder = remember { JobHolder() }
    val bubbleJobHolder = remember { JobHolder() }

    val pressAnim = remember { Animatable(0f) }
    val rippleProgress = remember { Animatable(1f) }
    val bubbleAnim = remember { Animatable(0f) }
    var showPopupBubble by remember { mutableStateOf(false) }

    val isSpecial = spec.type != KeyActionType.CHAR && spec.type != KeyActionType.SPACE
    val isShift = spec.type == KeyActionType.SHIFT
    val isEnter = spec.type == KeyActionType.ENTER
    val isWide = spec.type == KeyActionType.SPACE || spec.weight >= 1.35f
    val cornerDp = if (theme.isLiquidDroplet) {
        when (spec.type) {
            KeyActionType.SPACE, KeyActionType.ENTER, KeyActionType.SWITCH_SYMBOLS, KeyActionType.SWITCH_ALPHA -> 22.dp
            else -> prefs.cornerRadiusDp.coerceAtLeast(13f).dp
        }
    } else {
        prefs.cornerRadiusDp.dp
    }
    val keyShape = remember(cornerDp) { RoundedCornerShape(cornerDp) }
    val density = LocalDensity.current
    val inwardDipPx = remember(density) { with(density) { 2.4.dp.toPx() } }
    val swipeSlopPx = remember(density) { with(density) { 12.dp.toPx() } }
    val shadowOffsetY = remember(density) { with(density) { 1.8.dp.toPx() } }
    val dropletLineStroke = remember(density) { with(density) { 1.6.dp.toPx() } }
    val dropletLineOffset = remember(density) { with(density) { 1.3.dp.toPx() } }
    val rimStrokePx = remember(density, isEnter, theme.isLiquidDroplet, prefs.rimGlowEnabled) {
        with(density) {
            when {
                theme.isLiquidDroplet && prefs.rimGlowEnabled -> 1.25.dp.toPx()
                theme.isLiquidDroplet -> 0.9.dp.toPx()
                isEnter -> 1.2.dp.toPx()
                else -> 1.05.dp.toPx()
            }
        }
    }

    val displayLabel = when {
        spec.type == KeyActionType.SPACE -> if (activeLanguageCode == "en") "" else activeLanguageLabel
        spec.type == KeyActionType.CHAR && isAlphaPage && isShifted -> spec.label.uppercase()
        else -> spec.label
    }

    val tintMix = (prefs.tintStrength * 0.14f).coerceIn(0f, 0.22f)
    val g = prefs.glossIntensity
    val reusableClipPath = remember { Path() }

    // Pre-cache all static keycap brushes so press/rebound frames allocate ZERO Brush objects
    val restingBrush = remember(theme, tintMix, isEnter, isShift, isShifted, isSpecial, spec.type) {
        if (theme.isPlainMatte) {
            val topColor = when {
                isEnter -> theme.accentKeyBg
                isShift && isShifted -> theme.accentKeyBg
                isSpecial || spec.type == KeyActionType.SPACE -> theme.specialKeyTop
                else -> theme.keyTop
            }
            val botColor = when {
                isEnter -> lerp(theme.accentKeyBg, Color.Black, 0.20f)
                isShift && isShifted -> lerp(theme.accentKeyBg, Color.Black, 0.16f)
                isSpecial || spec.type == KeyActionType.SPACE -> theme.specialKeyBottom
                else -> theme.keyBottom
            }
            Brush.verticalGradient(listOf(topColor, botColor))
        } else {
            val topFill = lerp(theme.keyTop, theme.tintColor, tintMix)
            val botFill = lerp(theme.keyBottom, theme.tintColor, tintMix * 1.1f)
            when {
                isEnter -> Brush.verticalGradient(
                    listOf(lerp(theme.accentKeyBg, Color.White, 0.16f), theme.accentKeyBg)
                )
                isShift && isShifted -> Brush.verticalGradient(
                    listOf(
                        lerp(theme.accentKeyBg, Color.White, 0.16f),
                        lerp(theme.primary, theme.accentKeyBg, 0.35f)
                    )
                )
                isSpecial || spec.type == KeyActionType.SPACE -> Brush.verticalGradient(
                    listOf(
                        lerp(theme.specialKeyTop, theme.tintColor, tintMix),
                        lerp(theme.specialKeyBottom, theme.tintColor, tintMix * 1.1f)
                    )
                )
                else -> Brush.verticalGradient(listOf(topFill, botFill))
            }
        }
    }
    val pressedBrush = remember(theme, isEnter) {
        if (theme.isPlainMatte) {
            Brush.verticalGradient(listOf(theme.keyPressedTop, theme.keyPressedBottom))
        } else {
            Brush.verticalGradient(
                listOf(
                    if (isEnter) lerp(theme.accentKeyBg, Color.Black, 0.08f) else theme.keyPressedTop,
                    if (isEnter) lerp(theme.primary, Color.Black, 0.12f) else theme.keyPressedBottom
                )
            )
        }
    }
    val surfaceSheenBrush = remember(theme, g) {
        when {
            theme.isPlainMatte -> Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color.White.copy(alpha = 0.14f * g),
                    0.30f to Color.White.copy(alpha = 0.04f * g),
                    0.68f to Color.Transparent,
                    1.0f to Color.Black.copy(alpha = 0.14f)
                )
            )
            theme.isLiquidDroplet -> Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color.White.copy(alpha = 0.28f * g),
                    0.22f to Color.White.copy(alpha = 0.07f * g),
                    0.62f to Color.Black.copy(alpha = 0.16f),
                    0.88f to theme.secondary.copy(alpha = 0.14f * g),
                    1.0f to theme.secondary.copy(alpha = 0.34f * g)
                )
            )
            theme.isLight -> Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to theme.sheenColor.copy(alpha = 0.34f * g),
                    0.48f to Color.Transparent,
                    1.0f to theme.sheenColor.copy(alpha = 0.22f * g)
                )
            )
            else -> null
        }
    }
    val dropletLineBrush = remember(theme, g) {
        if (theme.isLiquidDroplet) {
            Brush.horizontalGradient(
                listOf(
                    Color.Transparent,
                    theme.secondary.copy(alpha = 0.56f * g),
                    Color.White.copy(alpha = 0.68f * g),
                    theme.secondary.copy(alpha = 0.56f * g),
                    Color.Transparent
                )
            )
        } else null
    }
    val dropletRimBrush = remember(theme) {
        if (theme.isLiquidDroplet) {
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color.White.copy(alpha = 0.46f),
                    0.35f to Color.White.copy(alpha = 0.14f),
                    0.75f to theme.primary.copy(alpha = 0.30f),
                    1.0f to theme.secondary.copy(alpha = 0.72f)
                )
            )
        } else null
    }

    val currentOnPressDown by rememberUpdatedState(onPressDown)
    val currentOnTap by rememberUpdatedState(onTap)
    val currentOnLongPress by rememberUpdatedState(onLongPress)
    val currentOnBackspaceRepeat by rememberUpdatedState(onBackspaceRepeat)
    val currentOnHorizontalDrag by rememberUpdatedState(onHorizontalDrag)

    Box(
        modifier = modifier
            .onGloballyPositioned { coords -> keyCoordsHolder.value = coords }
            .graphicsLayer {
                val p = pressAnim.value
                val scaleDeltaX = if (isWide) 0.040f else 0.082f
                val scaleDeltaY = if (isWide) 0.072f else 0.098f
                scaleX = 1f - scaleDeltaX * p
                scaleY = 1f - scaleDeltaY * p
                translationY = inwardDipPx * p
            }
            .drawBehind {
                val crPx = cornerDp.toPx()
                val cr = CornerRadius(crPx, crPx)
                val rectSize = Size(size.width, size.height)
                val p = pressAnim.value
                val rp = rippleProgress.value
                val tapOffset = tapOffsetHolder.value

                // 1. Soft contact shadow matching white mode depth (skipped in plain dark mode)
                if (!theme.isPlainMatte && p < 0.98f) {
                    drawRoundRect(
                        color = theme.keyShadow.copy(alpha = theme.keyShadow.alpha * (1f - p)),
                        topLeft = Offset(0f, shadowOffsetY * (1f - p)),
                        size = rectSize,
                        cornerRadius = cr
                    )
                }

                // 2. Cached keycap body fill (zero allocations per animation frame)
                drawRoundRect(brush = restingBrush, cornerRadius = cr)
                if (p > 0.02f) {
                    drawRoundRect(brush = pressedBrush, alpha = p, cornerRadius = cr)
                }

                // 3. Curved 3D glass cushion shading / Frosted dark gloss / Liquid water-droplet meniscus + tap ripple
                reusableClipPath.reset()
                reusableClipPath.addRoundRect(RoundRect(0f, 0f, size.width, size.height, cr))
                clipPath(reusableClipPath) {
                    if (surfaceSheenBrush != null) {
                        val sheenAlpha = if (theme.isLiquidDroplet) 1f - 0.24f * p else 1f - 0.30f * p
                        drawRect(brush = surfaceSheenBrush, alpha = sheenAlpha)
                        if (dropletLineBrush != null) {
                            drawLine(
                                brush = dropletLineBrush,
                                start = Offset(size.width * 0.12f, size.height - dropletLineOffset),
                                end = Offset(size.width * 0.88f, size.height - dropletLineOffset),
                                strokeWidth = dropletLineStroke
                            )
                        }
                    } else {
                        val innerLens = Brush.radialGradient(
                            colorStops = arrayOf(
                                0.0f to Color.White.copy(alpha = 0.11f * g),
                                0.58f to Color.Transparent,
                                1.0f to Color.Black.copy(alpha = 0.14f)
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.38f),
                            radius = maxOf(size.width, size.height) * 0.72f
                        )
                        drawRect(brush = innerLens, alpha = 1f - 0.30f * p)
                    }

                    // Crystalline liquid-glass tap shimmer inside the pressed keycap
                    if (!theme.isPlainMatte && prefs.typingRipplesEnabled && !prefs.ecoModeEnabled && rp < 0.99f && tapOffset != Offset.Unspecified) {
                        val invRp = 1f - rp
                        val easedRp = 1f - invRp * invRp * invRp
                        val maxR = maxOf(size.width, size.height) * 1.18f
                        val r = maxR * (0.12f + 0.88f * easedRp)
                        val waveAlpha = invRp * invRp * (if (theme.isLight) 0.24f else 0.28f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.White.copy(alpha = waveAlpha * 0.85f),
                                    0.45f to lerp(Color.White, theme.primary, 0.45f).copy(alpha = waveAlpha * 0.55f),
                                    0.78f to theme.secondary.copy(alpha = waveAlpha * 0.24f),
                                    1.0f to Color.Transparent
                                ),
                                center = tapOffset,
                                radius = r.coerceAtLeast(1f)
                            ),
                            radius = r.coerceAtLeast(1f),
                            center = tapOffset
                        )
                    }
                }

                // 4. Liquid droplet meniscus edge or optional accent rim glow (strictly off in Dark Mode)
                if (!theme.isPlainMatte) {
                    if (theme.isLiquidDroplet && dropletRimBrush != null) {
                        drawRoundRect(
                            brush = if (prefs.rimGlowEnabled) rimBrush else dropletRimBrush,
                            cornerRadius = cr,
                            style = Stroke(width = rimStrokePx)
                        )
                    } else if (prefs.rimGlowEnabled) {
                        drawRoundRect(
                            brush = rimBrush,
                            cornerRadius = cr,
                            style = Stroke(width = rimStrokePx)
                        )
                    }
                }
            }
            .clip(keyShape)
            .pointerInput(spec.type, spec.alternates.isNotEmpty(), prefs.typingRipplesEnabled, prefs.ecoModeEnabled, prefs.keyPopupEnabled) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val offset = down.position
                    tapOffsetHolder.value = offset

                    // Ultra-fast 144Hz press-down with zero keycap recomposition
                    pressJobHolder.value?.cancel()
                    if (prefs.ecoModeEnabled) {
                        pressJobHolder.value = scope.launch { pressAnim.snapTo(1f) }
                    } else {
                        pressJobHolder.value = scope.launch {
                            pressAnim.animateTo(1f, tween(durationMillis = 12, easing = FastOutSlowInEasing))
                        }
                    }

                    if (prefs.keyPopupEnabled && spec.type == KeyActionType.CHAR && !prefs.ecoModeEnabled) {
                        showPopupBubble = true
                        bubbleJobHolder.value?.cancel()
                        bubbleJobHolder.value = scope.launch {
                            bubbleAnim.animateTo(1f, spring(dampingRatio = 0.66f, stiffness = 1050f))
                        }
                    }

                    val rootTap = keyCoordsHolder.value?.takeIf { it.isAttached }?.localToRoot(offset)
                        ?: boardRootOriginHolder.value
                    currentOnPressDown(rootTap)
                    if (prefs.typingRipplesEnabled && !prefs.ecoModeEnabled) {
                        rippleJobHolder.value?.cancel()
                        rippleJobHolder.value = scope.launch {
                            rippleProgress.snapTo(0f)
                            rippleProgress.animateTo(
                                1f,
                                tween(270, easing = CubicBezierEasing(0.18f, 0.90f, 0.28f, 1f))
                            )
                        }
                    }

                    var repeatFired = false
                    var longPressFired = false
                    var draggedAction = false
                    var dragAccum = 0f
                    var lastX = down.position.x

                    val holdJob: Job? = when {
                        spec.type == KeyActionType.BACKSPACE -> scope.launch {
                            delay(230L)
                            var tick = 0
                            while (isActive && !draggedAction) {
                                repeatFired = true
                                currentOnBackspaceRepeat(tick)
                                tick += 1
                                val interval = when {
                                    tick >= 12 -> 22L
                                    tick >= 5 -> 30L
                                    else -> 44L
                                }
                                delay(interval)
                            }
                        }
                        spec.alternates.isNotEmpty() -> scope.launch {
                            delay(360L)
                            if (isActive && !draggedAction) {
                                longPressFired = true
                                currentOnLongPress()
                            }
                        }
                        else -> null
                    }

                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val ptr = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (ptr.isConsumed) {
                                break
                            }
                            if (!ptr.pressed) {
                                if (!repeatFired && !longPressFired && !draggedAction) {
                                    currentOnTap()
                                }
                                break
                            }

                            val dx = ptr.position.x - lastX
                            lastX = ptr.position.x
                            val totalMoved = (ptr.position - offset).getDistance()

                            if (spec.type == KeyActionType.SPACE || spec.type == KeyActionType.BACKSPACE) {
                                dragAccum += dx
                                if (abs(ptr.position.x - offset.x) > swipeSlopPx && currentOnHorizontalDrag(dragAccum)) {
                                    draggedAction = true
                                    holdJob?.cancel()
                                    dragAccum = 0f
                                    ptr.consume()
                                }
                            } else if (totalMoved > swipeSlopPx * 2.2f) {
                                holdJob?.cancel()
                            }
                        }
                    } finally {
                        holdJob?.cancel()
                        pressJobHolder.value?.cancel()
                        if (prefs.ecoModeEnabled) {
                            pressJobHolder.value = scope.launch { pressAnim.snapTo(0f) }
                        } else {
                            pressJobHolder.value = scope.launch {
                                pressAnim.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 980f))
                            }
                        }
                        if (prefs.keyPopupEnabled && spec.type == KeyActionType.CHAR && !prefs.ecoModeEnabled) {
                            bubbleJobHolder.value?.cancel()
                            bubbleJobHolder.value = scope.launch {
                                bubbleAnim.animateTo(0f, tween(durationMillis = 85, easing = FastOutSlowInEasing))
                                showPopupBubble = false
                            }
                        }
                    }
                }
            }
            .testTag("key_${spec.type.name.lowercase()}_${spec.label}"),
        contentAlignment = Alignment.Center
    ) {
        if (prefs.showNumericHints && !prefs.showNumberRow && spec.hint != null) {
            Text(
                text = spec.hint,
                fontSize = 9.sp,
                color = theme.textSecondary.copy(alpha = 0.72f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 2.dp, end = 4.dp)
            )
        }

        when (spec.type) {
            KeyActionType.BACKSPACE -> Icon(
                imageVector = Icons.AutoMirrored.Outlined.Backspace,
                contentDescription = stringResource(R.string.cd_backspace),
                tint = theme.textPrimary,
                modifier = Modifier.size(22.dp)
            )
            KeyActionType.SHIFT -> {
                val shiftTint = theme.textPrimary
                Canvas(modifier = Modifier.size(23.dp)) {
                    val w = size.width
                    val h = size.height
                    val path = Path().apply {
                        moveTo(w * 0.50f, h * 0.14f)
                        lineTo(w * 0.88f, h * 0.53f)
                        lineTo(w * 0.68f, h * 0.53f)
                        lineTo(w * 0.68f, h * 0.84f)
                        lineTo(w * 0.32f, h * 0.84f)
                        lineTo(w * 0.32f, h * 0.53f)
                        lineTo(w * 0.12f, h * 0.53f)
                        close()
                    }
                    if (isShifted) {
                        drawPath(path = path, color = shiftTint, style = Fill)
                    } else {
                        drawPath(
                            path = path,
                            color = shiftTint,
                            style = Stroke(width = 2.1.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }
            }
            KeyActionType.ENTER -> Icon(
                imageVector = if (isSearchAction) Icons.Filled.Search else Icons.AutoMirrored.Filled.KeyboardReturn,
                contentDescription = stringResource(R.string.cd_enter),
                tint = theme.accentKeyContent,
                modifier = Modifier.size(24.dp)
            )
            KeyActionType.LANGUAGE -> Icon(
                imageVector = Icons.Filled.Language,
                contentDescription = stringResource(R.string.cd_language_switch),
                tint = theme.textPrimary.copy(alpha = 0.96f),
                modifier = Modifier.size(22.dp)
            )
            KeyActionType.EMOJI -> {
                if (spec.alternates.contains(",")) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SentimentSatisfied,
                            contentDescription = stringResource(R.string.cd_emoji_picker),
                            tint = theme.textPrimary.copy(alpha = 0.95f),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = ",",
                            fontFamily = fontFamily,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Normal,
                            lineHeight = 14.sp,
                            color = theme.textPrimary,
                            modifier = Modifier.offset(y = (-2).dp)
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Outlined.SentimentSatisfied,
                        contentDescription = stringResource(R.string.cd_emoji_picker),
                        tint = theme.textPrimary.copy(alpha = 0.94f),
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
            KeyActionType.SPACE -> if (displayLabel.isNotEmpty()) {
                Text(
                    text = displayLabel,
                    fontFamily = fontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = theme.textPrimary.copy(alpha = 0.42f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            else -> Text(
                text = displayLabel,
                fontFamily = fontFamily,
                fontSize = when {
                    isSpecial -> 13.5.sp
                    spec.label == "." -> 22.sp
                    isNumberRowKey -> 21.sp
                    else -> 19.5.sp
                },
                fontWeight = if (isSpecial) FontWeight.Medium else FontWeight.Normal,
                color = theme.textPrimary,
                maxLines = 1
            )
        }

        // Fluidic Spring Key Pop-up Bubble (reads bubbleAnim strictly in layout/graphicsLayer phase)
        if (showPopupBubble && prefs.keyPopupEnabled && spec.type == KeyActionType.CHAR && !prefs.ecoModeEnabled) {
            val popupBrush = remember(theme) {
                if (theme.isPlainMatte) {
                    Brush.verticalGradient(
                        listOf(theme.keyPressedTop.copy(alpha = 0.90f), theme.keyPressedBottom.copy(alpha = 0.90f))
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(
                            lerp(theme.keyTop, Color.White, if (theme.isLight) 0.10f else 0.16f)
                                .copy(alpha = (if (theme.isLight) 0.74f else 0.48f)),
                            theme.keyBottom.copy(alpha = (if (theme.isLight) 0.62f else 0.34f))
                        )
                    )
                }
            }
            Box(
                modifier = Modifier
                    .offset { IntOffset(0, (-54f * bubbleAnim.value - 6f).dp.roundToPx()) }
                    .graphicsLayer {
                        val b = bubbleAnim.value
                        alpha = b.coerceIn(0f, 1f)
                        scaleX = 0.70f + 0.30f * b
                        scaleY = 0.70f + 0.30f * b
                    }
                    .size(width = 48.dp, height = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(popupBrush)
                    .then(
                        if (prefs.rimGlowEnabled && !theme.isPlainMatte) {
                            Modifier.border(
                                width = 1.dp,
                                color = theme.accentKeyBg.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(10.dp)
                            )
                        } else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = displayLabel,
                    fontFamily = fontFamily,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Medium,
                    color = theme.textPrimary
                )
            }
        }
    }
}
