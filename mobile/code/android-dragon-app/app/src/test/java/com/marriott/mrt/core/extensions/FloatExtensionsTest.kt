package com.marriott.mrt.core.extensions

import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import org.junit.Test

class FloatExtensionsTest : MarriottBaseTest() {

    @Test
    fun `getOrDefault - null`() {
        val default = 10f
        val test: Float? = null
        val result = test.getOrDefault(default)
        result isEqualTo default
    }

    @Test
    fun `getOrDefault - null default null`() {
        val default = null
        val test: Float? = null
        val result = test.getOrDefault(default)
        result isEqualTo 0f
    }

    @Test
    fun `getOrDefault - not null`() {
        val default = 10f
        val test = 12F
        val result = test.getOrDefault(default)
        result isEqualTo test
    }

    @Test
    fun `nullOrNegativeToZero - null`() {
        val test: Float? = null
        val result = test.nullOrNegativeToZero()
        result isEqualTo 0F
    }

    @Test
    fun `nullOrNegativeToZero - negative`() {
        val test = -1F
        val result = test.nullOrNegativeToZero()
        result isEqualTo 0F
    }

    @Test
    fun `nullOrNegativeToZero - 0`() {
        val test = 0f
        val result = test.nullOrNegativeToZero()
        result isEqualTo 0F
    }

    @Test
    fun `nullOrNegativeToZero - positive`() {
        val test = 10f
        val result = test.nullOrNegativeToZero()
        result isEqualTo test
    }

    @Test
    fun `zeroOrNegativeToNull - 0`() {
        val test = 0f
        val result = test.zeroOrNegativeToNull()
        result isEqualTo null
    }

    @Test
    fun `zeroOrNegativeToNull - negative`() {
        val test = -1f
        val result = test.zeroOrNegativeToNull()
        result isEqualTo null
    }

    @Test
    fun `zeroOrNegativeToNull - positive`() {
        val test = 10f
        val result = test.zeroOrNegativeToNull()
        result isEqualTo test
    }
}
