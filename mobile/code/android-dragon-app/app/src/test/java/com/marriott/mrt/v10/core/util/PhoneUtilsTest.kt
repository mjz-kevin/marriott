package com.marriott.mrt.v10.core.util

import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.util.PhoneUtils.cnMaskPhoneNumberWithPrefix
import com.marriott.mrt.v10.core.util.PhoneUtils.formatChinesePhoneNumber
import com.marriott.mrt.v10.core.util.PhoneUtils.isChinesePhoneNumber
import com.marriott.mrt.v10.core.util.PhoneUtils.reformatPhoneNumberWithExtension
import org.junit.Test

class PhoneUtilsTest : MarriottBaseTest() {

    @Test
    fun `formatPhoneNumber - null`() {
        val test = null
        val result = PhoneUtils.formatPhoneNumber(test)
        result isEqualTo null
    }

    @Test
    fun `formatPhoneNumber - blank`() {
        val test = ""
        val result = PhoneUtils.formatPhoneNumber(test)
        result isEqualTo test
    }

    @Test
    fun `reformatPhoneNumberWithExtension with extension`() {
        //"+91 20 66411111; ext= 64" -> "+91 20 66411111,64"
        val test = "+91 20 66411111; ext= 64"
        val result = test.reformatPhoneNumberWithExtension()
        result isEqualTo "+91 20 66411111,64"
    }

    @Test
    fun `reformatPhoneNumberWithExtension with no extension`() {
        //+91 020 9545572295; ext= NA" -> "+91 020 9545572295"
        val test = "+91 020 9545572295; ext= NA"
        val result = test.reformatPhoneNumberWithExtension()
        result isEqualTo "+91 020 9545572295"
    }

    @Test
    fun `isChinesePhoneNumber length of characters is shorter than 11 - false`() {
        "1340000".isChinesePhoneNumber().isFalse()
    }

    @Test
    fun `isChinesePhoneNumber length of characters is longer than 11 - true`() {
        "134000000000".isChinesePhoneNumber().isTrue()
    }

    @Test
    fun `isChinesePhoneNumber length of characters is 11 - true`() {
        "13400000000".isChinesePhoneNumber().isTrue()
    }

    @Test
    fun `isChinesePhoneNumber string is email - false`() {
        "username@email.com".isChinesePhoneNumber().isFalse()
    }

    @Test
    fun `formatChinesePhoneNumber the string start without 86 - append 86 to the front of string`() {
        val result = "138012345678".formatChinesePhoneNumber()

        result.length isEqualTo 13
        result.startsWith("86").isTrue()
    }

    @Test
    fun `cnMaskPhoneNumberWithPrefix the length of phone is less 13`() {
        val result = cnMaskPhoneNumberWithPrefix("18200001111")
        result isEqualTo "18200001111"
    }

    @Test
    fun `cnMaskPhoneNumberWithPrefix the length of phone is more 13`() {
        val result = cnMaskPhoneNumberWithPrefix("88818200001111")
        result isEqualTo "88818200001111"
    }

    @Test
    fun `cnMaskPhoneNumberWithPrefix the length of phone is equal 13`() {
        val result = cnMaskPhoneNumberWithPrefix("8618200001111")
        result isEqualTo "(•••)182-••••-1111"
    }

    @Test
    fun `formatChinesePhoneNumber the string start with 86 - return the original text`() {
        val mockInputText = "8613801234567"

        val result = mockInputText.formatChinesePhoneNumber()

        result isEqualTo mockInputText
    }
}
