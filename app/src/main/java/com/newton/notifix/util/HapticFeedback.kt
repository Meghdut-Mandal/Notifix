package com.newton.notifix.util

import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.HapticFeedbackConstants
import androidx.compose.ui.platform.LocalView
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/**
 * Utility for haptic feedback on user actions
 */
object HapticFeedback {
    
    @Composable
    fun performHapticFeedback(type: HapticType = HapticType.Standard) {
        val view = LocalView.current
        val context = LocalContext.current
        
        when (type) {
            HapticType.Light -> view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            HapticType.Medium -> view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            HapticType.Heavy -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val vibrator = context.getSystemService(Vibrator::class.java)
                    vibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK))
                } else {
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                }
            }
            HapticType.Success -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val vibrator = context.getSystemService(Vibrator::class.java)
                    val pattern = longArrayOf(0, 50, 50, 50)
                    vibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
                } else {
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                }
            }
            HapticType.Standard -> view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
    }
    
    fun performHapticFeedback(view: android.view.View, type: HapticType = HapticType.Standard) {
        val context = view.context
        
        when (type) {
            HapticType.Light -> view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            HapticType.Medium -> view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            HapticType.Heavy -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val vibrator = context.getSystemService(Vibrator::class.java)
                    vibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK))
                } else {
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                }
            }
            HapticType.Success -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val vibrator = context.getSystemService(Vibrator::class.java)
                    val pattern = longArrayOf(0, 50, 50, 50)
                    vibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
                } else {
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                }
            }
            HapticType.Standard -> view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
    }
}

enum class HapticType {
    Light,
    Medium,
    Heavy,
    Success,
    Standard
}

