package com.example.engine

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.data.HapticProfile

enum class HapticKeyKind {
    CHAR,
    MODIFIER,
    CONFIRM
}

/**
 * Flagship-grade low-latency haptic engine.
 * Prefers hardware-calibrated linear actuator primitives (PRIMITIVE_TICK / CLICK / LOW_TICK / THUD)
 * on API 30+, predefined crisp clicks on API 29, and ultra-short micro-pulses on older devices.
 * Caches supported primitives once to avoid IPC/allocation overhead during rapid typing.
 */
class KeyHapticEngine(context: Context) {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.applicationContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.applicationContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    private val hasVibrator: Boolean = vibrator?.hasVibrator() == true
    private val hasAmplitudeControl: Boolean = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        hasVibrator && vibrator?.hasAmplitudeControl() == true
    } else false

    private val supportsTick: Boolean = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && hasVibrator) {
        vibrator?.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_TICK) == true
    } else false

    private val supportsClick: Boolean = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && hasVibrator) {
        vibrator?.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_CLICK) == true
    } else false

    private val supportsLowTick: Boolean = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && hasVibrator) {
        vibrator?.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_LOW_TICK) == true
    } else false

    private val supportsThud: Boolean = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && hasVibrator) {
        vibrator?.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_THUD) == true
    } else false

    // Cache pre-built effects keyed by config so fast typing causes zero allocations
    private var lastCacheKey: Int = 0
    private var cachedCharEffect: VibrationEffect? = null
    private var cachedModEffect: VibrationEffect? = null
    private var cachedConfirmEffect: VibrationEffect? = null

    fun tick(
        profile: HapticProfile,
        durationMs: Int,
        strength: Float = 0.72f,
        kind: HapticKeyKind = HapticKeyKind.CHAR
    ) {
        val vib = vibrator ?: return
        if (profile == HapticProfile.OFF || !hasVibrator) return

        val clampedStrength = strength.coerceIn(0.15f, 1f)
        val clampedMs = durationMs.coerceIn(5, 36)

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val key = (profile.ordinal * 10000) + (clampedMs * 100) + (clampedStrength * 99).toInt()
                if (key != lastCacheKey) {
                    cachedCharEffect = buildEffect(profile, clampedMs, clampedStrength, HapticKeyKind.CHAR)
                    cachedModEffect = buildEffect(profile, clampedMs, clampedStrength, HapticKeyKind.MODIFIER)
                    cachedConfirmEffect = buildEffect(profile, clampedMs, clampedStrength, HapticKeyKind.CONFIRM)
                    lastCacheKey = key
                }
                val effect = when (kind) {
                    HapticKeyKind.CHAR -> cachedCharEffect
                    HapticKeyKind.MODIFIER -> cachedModEffect
                    HapticKeyKind.CONFIRM -> cachedConfirmEffect
                } ?: return
                vib.vibrate(effect)
            } else {
                val legacyMs = when (kind) {
                    HapticKeyKind.CHAR -> (clampedMs * 0.7f).toLong().coerceAtLeast(4L)
                    HapticKeyKind.MODIFIER -> clampedMs.toLong()
                    HapticKeyKind.CONFIRM -> (clampedMs * 1.25f).toLong().coerceAtMost(36L)
                }
                @Suppress("DEPRECATION")
                vib.vibrate(legacyMs)
            }
        } catch (_: SecurityException) {
            // Safe no-op if OEM restricts background vibration
        }
    }

    private fun buildEffect(
        profile: HapticProfile,
        durationMs: Int,
        strength: Float,
        kind: HapticKeyKind
    ): VibrationEffect? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return null

        val kindBoost = when (kind) {
            HapticKeyKind.CHAR -> 0.85f
            HapticKeyKind.MODIFIER -> 1.0f
            HapticKeyKind.CONFIRM -> 1.15f
        }
        val profileScale = when (profile) {
            HapticProfile.SOFT -> 0.50f
            HapticProfile.CRISP -> 0.78f
            HapticProfile.HEAVY -> 1.0f
            HapticProfile.DOUBLE -> 0.72f
            HapticProfile.OFF -> return null
        }
        val scale = (strength * profileScale * kindBoost).coerceIn(0.18f, 1.0f)

        // 1. Best tier: Calibrated hardware actuator primitives (API 30+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            when (profile) {
                HapticProfile.CRISP -> {
                    if (kind == HapticKeyKind.CONFIRM && supportsClick) {
                        return VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, scale)
                            .compose()
                    }
                    if (supportsTick) {
                        val prim = if (kind == HapticKeyKind.MODIFIER && supportsClick) {
                            VibrationEffect.Composition.PRIMITIVE_CLICK
                        } else VibrationEffect.Composition.PRIMITIVE_TICK
                        return VibrationEffect.startComposition()
                            .addPrimitive(prim, scale)
                            .compose()
                    }
                }
                HapticProfile.SOFT -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && supportsLowTick) {
                        val prim = if (kind == HapticKeyKind.CONFIRM && supportsTick) {
                            VibrationEffect.Composition.PRIMITIVE_TICK
                        } else VibrationEffect.Composition.PRIMITIVE_LOW_TICK
                        return VibrationEffect.startComposition()
                            .addPrimitive(prim, scale)
                            .compose()
                    }
                    if (supportsTick) {
                        return VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, (scale * 0.8f).coerceAtLeast(0.18f))
                            .compose()
                    }
                }
                HapticProfile.HEAVY -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && kind == HapticKeyKind.CONFIRM && supportsThud) {
                        return VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, scale)
                            .compose()
                    }
                    if (supportsClick) {
                        return VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, scale)
                            .compose()
                    }
                }
                HapticProfile.DOUBLE -> {
                    if (supportsTick) {
                        val comp = VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, (scale * 0.75f).coerceAtLeast(0.18f))
                        if (supportsClick) {
                            comp.addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, scale, 18)
                        } else {
                            comp.addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, scale, 18)
                        }
                        return comp.compose()
                    }
                }
                HapticProfile.OFF -> return null
            }
        }

        // 2. Second tier: Predefined crisp OS haptic waveforms (API 29)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return when (profile) {
                HapticProfile.SOFT -> VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
                HapticProfile.CRISP -> VibrationEffect.createPredefined(
                    if (kind == HapticKeyKind.CONFIRM) VibrationEffect.EFFECT_CLICK else VibrationEffect.EFFECT_TICK
                )
                HapticProfile.HEAVY -> VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK)
                HapticProfile.DOUBLE -> VibrationEffect.createPredefined(VibrationEffect.EFFECT_DOUBLE_CLICK)
                HapticProfile.OFF -> null
            }
        }

        // 3. Fallback tier: Short crisp micro-pulses (API 26–28)
        val amp = if (hasAmplitudeControl) (scale * 255f).toInt().coerceIn(28, 255) else VibrationEffect.DEFAULT_AMPLITUDE
        val baseMs = when (profile) {
            HapticProfile.SOFT -> (durationMs * 0.65f).toLong().coerceIn(5L, 16L)
            HapticProfile.CRISP -> (durationMs * 0.8f).toLong().coerceIn(6L, 20L)
            HapticProfile.HEAVY -> durationMs.toLong().coerceIn(10L, 28L)
            HapticProfile.DOUBLE -> {
                val p1 = (durationMs * 0.45f).toLong().coerceIn(5L, 12L)
                val p2 = (durationMs * 0.55f).toLong().coerceIn(6L, 14L)
                return VibrationEffect.createWaveform(
                    longArrayOf(0L, p1, 18L, p2),
                    intArrayOf(0, (amp * 0.7f).toInt().coerceAtLeast(24), 0, amp),
                    -1
                )
            }
            HapticProfile.OFF -> return null
        }
        return VibrationEffect.createOneShot(baseMs, amp)
    }
}
