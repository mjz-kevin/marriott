package com.marriott.mrt.core.extensions

import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import org.junit.Test

class BooleanExtensionsTest : MarriottBaseTest() {

    @Test
    fun `getOrDefault - null`() {
        val test: Boolean? = null
        val result = test.getOrDefault(true)
        result isEqualTo true
    }

    @Test
    fun `getOrDefault - null default null`() {
        val test: Boolean? = null
        val result = test.getOrDefault()
        result isEqualTo false
    }

    @Test
    fun `getOrDefault - not null`() {
        val test = true
        val result = test.getOrDefault()
        result isEqualTo true
    }

    @Test
    fun `getOrTrue - null`() {
        val test: Boolean? = null
        val result = test.getOrTrue()
        result isEqualTo true
    }

    @Test
    fun `getOrTrue - true`() {
        val test = true
        val result = test.getOrTrue()
        result isEqualTo true
    }

    @Test
    fun `getOrTrue - false`() {
        val test = false
        val result = test.getOrTrue()
        result isEqualTo false
    }

    @Test
    fun `getOrFalse - null`() {
        val test: Boolean? = null
        val result = test.getOrFalse()
        result isEqualTo false
    }

    @Test
    fun `getOrFalse - true`() {
        val test = true
        val result = test.getOrFalse()
        result isEqualTo true
    }

    @Test
    fun `getOrFalse - false`() {
        val test = false
        val result = test.getOrFalse()
        result isEqualTo false
    }

    @Test
    fun `toBinary - true`() {
        val test = true
        val result = test.toBinary()
        result isEqualTo 1
    }

    @Test
    fun `toBinary - false`() {
        val test = false
        val result = test.toBinary()
        result isEqualTo 0
    }
}
