package com.marriott.mrt.v10.core.util

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import io.mockk.every
import io.mockk.mockk
import org.junit.Test
import java.util.Locale

class LengthUtilsTest : MarriottBaseTest() {
    private val contentResolver = mockk<MRTContentResolver>()

    @Test
    fun `Formatted Distance null`() {
        val distance = null
        val result = LengthUtils.formattedDistanceString(distance, contentResolver)
        result isEqualTo null
    }

    @Test
    fun `Formatted Distance KM`() {
        val defaultLocale = Locale.getDefault()
        Locale.setDefault(Locale.UK)
        val distance = 1000.0
        every {
            contentResolver.getString(R.string.PROPERTY_RESULTS_KILOMETERS)
        } returns "km"

        val result = LengthUtils.formattedDistanceString(distance, contentResolver)
        result isEqualTo "1.0 km"

        Locale.setDefault(defaultLocale)

    }

    @Test
    fun `Formatted Distance Miles`() {
        val defaultLocale = Locale.getDefault()
        Locale.setDefault(Locale.US)
        val distance = 1000.0
        every {
            contentResolver.getString(R.string.PROPERTY_RESULTS_MILES)
        } returns "mi"

        val result = LengthUtils.formattedDistanceString(distance, contentResolver)
        result isEqualTo "0.6 mi"

        Locale.setDefault(defaultLocale)
    }

    @Test
    fun `metersToLocale Distance - KM`() {
        val defaultLocale = Locale.getDefault()
        Locale.setDefault(Locale.UK)
        val distance = 1000.0

        val result = LengthUtils.metersToLocaleDistance(distance)
        result isEqualTo 1.0

        Locale.setDefault(defaultLocale)
    }

    @Test
    fun `metersToLocale Distance - Miles`() {
        val defaultLocale = Locale.getDefault()
        Locale.setDefault(Locale.US)
        val distance = 1000.0

        val result = LengthUtils.metersToLocaleDistance(distance)
        result isEqualTo 0.621371204033494

        Locale.setDefault(defaultLocale)
    }
}
