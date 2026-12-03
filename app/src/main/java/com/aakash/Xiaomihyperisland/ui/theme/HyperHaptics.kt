package com.aakash.Xiaomihyperisland.ui.theme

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

@Immutable
class HyperHaptics(
    val enabled: Boolean,
    private val view: View?,
    private val composeHaptics: HapticFeedback?
) {
    /** Crisp subtle tap for buttons, cards, chips, and navigation tabs. */
    fun tap() {
        if (!enabled) return
        val v = view
        if (v != null && v.isHapticFeedbackEnabled) {
            val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                HapticFeedbackConstants.CLOCK_TICK
            } else {
                HapticFeedbackConstants.KEYBOARD_TAP
            }
            if (v.performHapticFeedback(constant)) return
        }
        composeHaptics?.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    /** Tactile tick for switches, toggles, segmented controls, and step changes. */
    fun toggle(checked: Boolean = true) {
        if (!enabled) return
        val v = view
        if (v != null && v.isHapticFeedbackEnabled) {
            val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                if (checked) HapticFeedbackConstants.TOGGLE_ON else HapticFeedbackConstants.TOGGLE_OFF
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                HapticFeedbackConstants.CONTEXT_CLICK
            } else {
                HapticFeedbackConstants.KEYBOARD_TAP
            }
            if (v.performHapticFeedback(constant)) return
        }
        composeHaptics?.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    /** Positive confirmation pulse for saving settings or completing actions. */
    fun confirm() {
        if (!enabled) return
        val v = view
        if (v != null && v.isHapticFeedbackEnabled) {
            val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                HapticFeedbackConstants.CONFIRM
            } else {
                HapticFeedbackConstants.KEYBOARD_TAP
            }
            if (v.performHapticFeedback(constant)) return
        }
        composeHaptics?.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    /** Tactile tick when crossing slider steps or integer increments. */
    fun sliderTick() {
        if (!enabled) return
        val v = view
        if (v != null && v.isHapticFeedbackEnabled) {
            val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                HapticFeedbackConstants.CLOCK_TICK
            } else {
                HapticFeedbackConstants.KEYBOARD_TAP
            }
            if (v.performHapticFeedback(constant)) return
        }
        composeHaptics?.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    /** Stronger feedback for long-presses or destructive actions. */
    fun longPress() {
        if (!enabled) return
        val v = view
        if (v != null && v.isHapticFeedbackEnabled) {
            if (v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)) return
        }
        composeHaptics?.performHapticFeedback(HapticFeedbackType.LongPress)
    }
}

val LocalHapticsEnabled = staticCompositionLocalOf { true }

val LocalHyperHaptics = staticCompositionLocalOf {
    HyperHaptics(enabled = true, view = null, composeHaptics = null)
}

@Composable
fun rememberHyperHaptics(enabled: Boolean = LocalHapticsEnabled.current): HyperHaptics {
    val view = LocalView.current
    val composeHaptics = LocalHapticFeedback.current
    return remember(enabled, view, composeHaptics) {
        HyperHaptics(enabled = enabled, view = view, composeHaptics = composeHaptics)
    }
}
