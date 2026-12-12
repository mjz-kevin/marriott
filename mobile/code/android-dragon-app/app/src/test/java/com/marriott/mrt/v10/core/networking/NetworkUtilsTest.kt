package com.marriott.mrt.v10.core.networking

import com.marriott.mrt.core_test.MarriottBaseTest
import junit.framework.TestCase.assertEquals
import org.junit.Test

class NetworkUtilsTest : MarriottBaseTest() {

    private val basicToken = "Basic 123abc"

    @Test
    fun `Get authorization basic token - basic header`() {
        val result = NetworkUtils.getAuthorizationBasicToken(basicToken, false)
        assertEquals(result, basicToken)
    }

    @Test
    fun `Get authorization basic token - basic and bearer header`() {
        val result = NetworkUtils.getAuthorizationBasicToken("$basicToken, Bearer 456def", true)
        assertEquals(result, basicToken)
    }

    @Test
    fun `Get authorization basic token - bearer header`() {
        val result = NetworkUtils.getAuthorizationBasicToken("Bearer", true)
        assertEquals(result, null)
    }

    @Test
    fun `Get authorization basic token - invalid header`() {
        val result = NetworkUtils.getAuthorizationBasicToken("Basic, Bearer 456def", true)
        assertEquals(result, null)
    }
}
