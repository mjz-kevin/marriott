package com.marriott.mrt.bonvoy_components.extension

import android.content.Context
import android.telephony.PhoneNumberUtils
import android.telephony.TelephonyManager
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.slot
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test

class StringTest {
    @Test
    fun linkifyPhoneNumbers() {
        val context = mockk<Context>()
        val telephonyManager = mockk<TelephonyManager>()
        every { context.getSystemService(TelephonyManager::class.java) } returns telephonyManager
        every { telephonyManager.simCountryIso } returns "us"

        mockkStatic(PhoneNumberUtils::class)
        val slot = slot<String>()
        every { PhoneNumberUtils.normalizeNumber(capture(slot)) } answers {
            slot.captured
        }

        var result =
                "Some random characters with a phone number 1-234-567-8901 and a second number (987) 654 3210"
                        .linkifyPhoneNumbers(context)
        assertThat(result.text).isEqualTo("Some random characters with a phone number 1-234-567-8901 and a second number (987) 654 3210")
        assertThat(result.spanStyles).hasSize(2)
        assertThat(result.spanStyles[0].start).isEqualTo(43)
        assertThat(result.spanStyles[0].end).isEqualTo(57)
        assertThat(result.spanStyles[1].start).isEqualTo(78)
        assertThat(result.spanStyles[1].end).isEqualTo(92)

        result =
                "Some random characters with a phone number 1-234-567-8901 and a second number (987) 654 3210 and then some more text"
                        .linkifyPhoneNumbers(context)
        assertThat(result.text).isEqualTo("Some random characters with a phone number 1-234-567-8901 and a second number (987) 654 3210 and then some more text")
        assertThat(result.spanStyles).hasSize(2)
        assertThat(result.spanStyles[0].start).isEqualTo(43)
        assertThat(result.spanStyles[0].end).isEqualTo(57)
        assertThat(result.spanStyles[1].start).isEqualTo(78)
        assertThat(result.spanStyles[1].end).isEqualTo(92)

        result = "1-234-567-8901".linkifyPhoneNumbers(context)
        assertThat(result.text).isEqualTo("1-234-567-8901")
        assertThat(result.spanStyles).hasSize(1)
        assertThat(result.spanStyles[0].start).isEqualTo(0)
        assertThat(result.spanStyles[0].end).isEqualTo(14)
    }
}