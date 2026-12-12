package com.marriott.mrt.v10.core.util

import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import org.junit.Test

class EmailUtilsTest : MarriottBaseTest() {

    @Test
    fun `get masked emails`() {
        val testEmail = "testEmail@gmail.com"
        val result = EmailUtils.getMaskedEmail(testEmail)

        result isEqualTo "te...@gmail.com"
    }
}
