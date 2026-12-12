package com.marriott.mrt.v10.core.util

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import com.marriott.mrt.core_test.MarriottBaseTest
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Test

class HapticUtilsTest : MarriottBaseTest() {

    private val context: Context = mockk()
    private val vibrator: Vibrator = mockk(relaxed = true)

    @Test
    fun `given haptic type of default, vibrate effect click`() {
        every { context.getSystemService(Vibrator::class.java) } returns vibrator
        HapticUtils.performHapticFeedback(context, HapticType.HAPTIC_TYPE_DEFAULT)
        verify { vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)) }
    }

    @Test
    fun `given haptic type of action, vibrate effect double click`() {
        every { context.getSystemService(Vibrator::class.java) } returns vibrator
        HapticUtils.performHapticFeedback(context, HapticType.HAPTIC_TYPE_DEFAULT)
        verify { vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_DOUBLE_CLICK)) }
    }
}
