package com.marriott.mrt.core.extensions

import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import org.junit.Test

class LongExtensionsTest : MarriottBaseTest() {

    @Test
    fun `getOrDefault - null`() {
        val default = 2L
        val test: Long? = null
        val result = test.getOrDefault(default)
        result isEqualTo default
    }

    @Test
    fun `getOrDefault - not null`() {
        val default = 2L
        val test = 10L
        val result = test.getOrDefault(default)
        result isEqualTo test
    }

    @Test
    fun `getOrDefault - not null default null`() {
        val test: Long? = null
        val result = test.getOrDefault()
        result isEqualTo 0L
    }
}
