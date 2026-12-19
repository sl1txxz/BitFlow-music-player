package com.example.ui.theme

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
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
