package com.example.ui.theme

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView

/**
 * User-configurable Material 3 Expressive spring intensity.
 */
enum class AnimationIntensity(
    val label: String,
    val dampingOffset: Float,
    val stiffnessMultiplier: Float
) {
    CALM(
        label = "Calm",
        dampingOffset = 0.22f,
        stiffnessMultiplier = 0.84f
    ),
    BALANCED(
        label = "Balanced",
        dampingOffset = 0f,
        stiffnessMultiplier = 1.0f
    ),
    EXTRA_BOUNCY(
        label = "Extra Bouncy",
        dampingOffset = -0.11f,
        stiffnessMultiplier = 1.14f
    );

    fun resolveDamping(baseDamping: Float): Float =
        (baseDamping + dampingOffset).coerceIn(0.38f, 0.96f)

    fun resolveStiffness(baseStiffness: Float): Float =
        (baseStiffness * stiffnessMultiplier).coerceIn(180f, 1200f)
}

/**
 * Strength levels for coordinated Material 3 Expressive haptic feedback.
 */
enum class HapticStrength(val label: String) {
    LIGHT("Light"),
    MEDIUM("Medium"),
    STRONG("Strong")
}

enum class EchoXHapticAction {
    TAB_SWITCH,
    PLAY_PAUSE,
    TRACK_SKIP,
    CONTROL_TOGGLE,
    LYRIC_TAP,
    SWIPE_TRIGGER,
    PREVIEW
}

@Immutable
class EchoXHaptics(
    val enabled: Boolean,
    val strength: HapticStrength,
    private val view: View? = null,
    private val fallback: HapticFeedback? = null
) {
    fun perform(action: EchoXHapticAction) {
        if (!enabled) return
        val constant = resolveHapticConstant(action, strength)
        val localView = view
        val performedByView = if (localView != null && constant != null) {
            runCatching {
                localView.performHapticFeedback(
                    constant,
                    HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
                )
            }.getOrDefault(false)
        } else {
            false
        }
        if (!performedByView) {
            val type = when {
                strength == HapticStrength.STRONG &&
                    (action == EchoXHapticAction.TRACK_SKIP ||
                        action == EchoXHapticAction.SWIPE_TRIGGER ||
                        action == EchoXHapticAction.PLAY_PAUSE) -> HapticFeedbackType.LongPress
                else -> HapticFeedbackType.TextHandleMove
            }
            fallback?.performHapticFeedback(type)
        }
    }

    private fun resolveHapticConstant(
        action: EchoXHapticAction,
        strength: HapticStrength
    ): Int? {
        val segmentTick = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            HapticFeedbackConstants.SEGMENT_TICK
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        val confirm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.VIRTUAL_KEY
        }
        val contextClick = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            HapticFeedbackConstants.CONTEXT_CLICK
        } else {
            HapticFeedbackConstants.VIRTUAL_KEY
        }
        val gestureStart = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.GESTURE_START
        } else {
            HapticFeedbackConstants.VIRTUAL_KEY
        }
        val reject = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.REJECT
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }

        return when (strength) {
            HapticStrength.LIGHT -> when (action) {
                EchoXHapticAction.TAB_SWITCH,
                EchoXHapticAction.LYRIC_TAP,
                EchoXHapticAction.CONTROL_TOGGLE -> segmentTick
                EchoXHapticAction.PLAY_PAUSE,
                EchoXHapticAction.TRACK_SKIP,
                EchoXHapticAction.SWIPE_TRIGGER,
                EchoXHapticAction.PREVIEW -> HapticFeedbackConstants.CLOCK_TICK
            }
            HapticStrength.MEDIUM -> when (action) {
                EchoXHapticAction.TAB_SWITCH,
                EchoXHapticAction.LYRIC_TAP -> segmentTick
                EchoXHapticAction.CONTROL_TOGGLE -> contextClick
                EchoXHapticAction.PLAY_PAUSE,
                EchoXHapticAction.PREVIEW -> confirm
                EchoXHapticAction.TRACK_SKIP,
                EchoXHapticAction.SWIPE_TRIGGER -> gestureStart
            }
            HapticStrength.STRONG -> when (action) {
                EchoXHapticAction.TAB_SWITCH,
                EchoXHapticAction.LYRIC_TAP -> contextClick
                EchoXHapticAction.CONTROL_TOGGLE -> confirm
                EchoXHapticAction.PLAY_PAUSE,
                EchoXHapticAction.PREVIEW -> HapticFeedbackConstants.LONG_PRESS
                EchoXHapticAction.TRACK_SKIP,
                EchoXHapticAction.SWIPE_TRIGGER -> reject
            }
        }
    }
}

val LocalAnimationIntensity = staticCompositionLocalOf { AnimationIntensity.BALANCED }

val LocalEchoXHaptics = staticCompositionLocalOf {
    EchoXHaptics(enabled = true, strength = HapticStrength.MEDIUM)
}

@Composable
fun rememberEchoXHaptics(
    enabled: Boolean,
    strength: HapticStrength
): EchoXHaptics {
    val view = LocalView.current
    val fallback = LocalHapticFeedback.current
    return remember(enabled, strength, view, fallback) {
        EchoXHaptics(
            enabled = enabled,
            strength = strength,
            view = view,
            fallback = fallback
        )
    }
}

/**
 * Deferred ambient floating & glow pulse state for Now Playing artwork.
 * Lambdas are read strictly inside `Modifier.graphicsLayer {}` so animations run
 * purely in the draw/layer phase with zero recompositions per frame.
 */
@Immutable
class AmbientArtworkMotion(
    val offsetYDp: () -> Float = { 0f },
    val rotationDeg: () -> Float = { 0f },
    val glowScale: () -> Float = { 1f },
    val glowAlphaMul: () -> Float = { 1f }
)

@Composable
fun rememberAmbientArtworkMotion(
    enabled: Boolean,
    isPlaying: Boolean,
    reducedMotion: Boolean
): AmbientArtworkMotion {
    val intensity = LocalAnimationIntensity.current
    val active = enabled && isPlaying && !reducedMotion

    val floatWeightState: State<Float> = animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = ExpressiveMotion.snappySpatialSpec(reducedMotion),
        label = "ambientMotionWeight"
    )

    val ampMul = when (intensity) {
        AnimationIntensity.CALM -> 0.55f
        AnimationIntensity.BALANCED -> 1.0f
        AnimationIntensity.EXTRA_BOUNCY -> 1.35f
    }
    val ampState = rememberUpdatedState(ampMul)

    val infiniteTransition = rememberInfiniteTransition(label = "ambientArtworkFloat")
    val driftState: State<Float> = if (active) {
        infiniteTransition.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "artworkDriftY"
        )
    } else {
        rememberUpdatedState(0f)
    }
    val tiltState: State<Float> = if (active) {
        infiniteTransition.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "artworkTilt"
        )
    } else {
        rememberUpdatedState(0f)
    }
    val glowState: State<Float> = if (active) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "artworkGlowPulse"
        )
    } else {
        rememberUpdatedState(0f)
    }

    return remember(floatWeightState, driftState, tiltState, glowState, ampState) {
        AmbientArtworkMotion(
            offsetYDp = { driftState.value * 6.5f * floatWeightState.value * ampState.value },
            rotationDeg = { tiltState.value * 1.15f * floatWeightState.value * ampState.value },
            glowScale = { 1f + (glowState.value * 0.14f * floatWeightState.value * ampState.value) },
            glowAlphaMul = { 0.88f + (glowState.value * 0.24f * floatWeightState.value) }
        )
    }
}
