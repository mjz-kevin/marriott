package com.marriott.mrt.bonvoy_components.utils

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator

/**
 * Utility class to handle Haptic
 */
object HapticUtils {

    /**
     * This method performs the haptic effect based on the haptic type.
     * Default effect will be VibrationEffect.EFFECT_CLICK, but if User's attention
     * For Action Buttons, VibrationEffect.EFFECT_DOUBLE_CLICK will be triggered
     */
    fun performHapticFeedback(context: Context, hapticType: HapticType = HapticType.HAPTIC_TYPE_DEFAULT) {
        val vibrator = context.getSystemService(Vibrator::class.java)
        val vibrationEffect =
                when (hapticType) {
                    HapticType.HAPTIC_TYPE_ACTION ->
                        VibrationEffect.EFFECT_DOUBLE_CLICK

                    else ->
                        VibrationEffect.EFFECT_CLICK
                }
        vibrator.vibrate(VibrationEffect.createPredefined(vibrationEffect))
    }

}

enum class HapticType {
    HAPTIC_TYPE_DEFAULT,
    HAPTIC_TYPE_ACTION
}
