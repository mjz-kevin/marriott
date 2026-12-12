package com.marriott.mrt.core.extensions

import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import org.junit.Test

class IntExtensionsTest : MarriottBaseTest() {

    @Test
    fun `getOrDefault - null`() {
        val default = 10
        val test: Int? = null
        val result = test.getOrDefault(default)
        result isEqualTo default
    }

    @Test
    fun `getOrDefault - null default null`() {
        val default = null
        val test: Int? = null
        val result = test.getOrDefault(default)
        result isEqualTo 0
    }

    @Test
    fun `getOrDefault - not null`() {
        val default = 10
        val test = 12
        val result = test.getOrDefault(default)
        result isEqualTo test
    }

    @Test
    fun `isGreaterThan - other null`() {
        val other = null
        val test = 10
        val result = test.isGreaterThan(other)
        result isEqualTo null
    }

    @Test
    fun `isGreaterThan - this null`() {
        val other = 10
        val test = null
        val result = test.isGreaterThan(other)
        result isEqualTo null
    }

    @Test
    fun `isGreaterThan - this greater`() {
        val other = 8
        val test = 10
        val result = test.isGreaterThan(other)
        result isEqualTo true
    }

    @Test
    fun `isGreaterThan - other greater`() {
        val other = 12
        val test = 10
        val result = test.isGreaterThan(other)
        result isEqualTo false
    }

    @Test
    fun `isGreaterThanOrEqual - other null`() {
        val other = null
        val test = 10
        val result = test.isGreaterThanOrEqual(other)
        result isEqualTo null
    }

    @Test
    fun `isGreaterThanOrEqual - this null`() {
        val other = 10
        val test = null
        val result = test.isGreaterThanOrEqual(other)
        result isEqualTo null
    }

    @Test
    fun `isGreaterThanOrEqual - this greater`() {
        val other = 10
        val test = 12
        val result = test.isGreaterThanOrEqual(other)
        result isEqualTo true
    }

    @Test
    fun `isGreaterThanOrEqual - other greater`() {
        val other = 10
        val test = 8
        val result = test.isGreaterThanOrEqual(other)
        result isEqualTo false
        //Double?.isGreaterThanOrEqual(other: Double?): Boolean? = if (this != null && other != null) this >= other else null
    }

    @Test
    fun `isGreaterThanOrEqual - equal`() {
        val other = 10
        val test = 10
        val result = test.isGreaterThanOrEqual(other)
        result isEqualTo true
    }

    @Test
    fun `isLessThan - other null`() {
        val other = null
        val test = 10
        val result = test.isLessThan(other)
        result isEqualTo null
    }

    @Test
    fun `isLessThan - this null`() {
        val other = 10
        val test = null
        val result = test.isLessThan(other)
        result isEqualTo null
    }

    @Test
    fun `isLessThan - this greater`() {
        val other = 8
        val test = 10
        val result = test.isLessThan(other)
        result isEqualTo false
    }

    @Test
    fun `isLessThan - other greater`() {
        val other = 12
        val test = 10
        val result = test.isLessThan(other)
        result isEqualTo true
    }

    @Test
    fun `isLessThanOrEqual - other null`() {
        val other = null
        val test = 10
        val result = test.isLessThanOrEqual(other)
        result isEqualTo null
    }

    @Test
    fun `isLessThanOrEqual - this null`() {
        val other = 10
        val test = null
        val result = test.isLessThanOrEqual(other)
        result isEqualTo null
    }

    @Test
    fun `isLessThanOrEqual - this greater`() {
        val other = 8
        val test = 10
        val result = test.isLessThanOrEqual(other)
        result isEqualTo false
    }

    @Test
    fun `isLessThanOrEqual - other greater`() {
        val other = 12
        val test = 10
        val result = test.isLessThanOrEqual(other)
        result isEqualTo true
    }

    @Test
    fun `isLessThanOrEqual - equal`() {
        val other = 10
        val test = 10
        val result = test.isLessThanOrEqual(other)
        result isEqualTo true
    }

    @Test
    fun `isWithinRange - this null`() {
        val min = 1
        val max = 9
        val test = null
        val result = test.isWithinRange(min, max)
        result isEqualTo null
    }

    @Test
    fun `isWithinRange - min null`() {
        val min = null
        val max = 9
        val test = 7
        val result = test.isWithinRange(min, max)
        result isEqualTo null
    }

    @Test
    fun `isWithinRange - max null`() {
        val min = 1
        val max = null
        val test = 7
        val result = test.isWithinRange(min, max)
        result isEqualTo null
    }

    @Test
    fun `isWithinRange - within range`() {
        val min = 1
        val max = 9
        val test = 7
        val result = test.isWithinRange(min, max)
        result isEqualTo true
    }

    @Test
    fun `isWithinRange - equal to max`() {
        val min = 1
        val max = 9
        val test = 9
        val result = test.isWithinRange(min, max)
        result isEqualTo true
    }

    @Test
    fun `isWithinRange - equal to min`() {
        val min = 1
        val max = 9
        val test = 1
        val result = test.isWithinRange(min, max)
        result isEqualTo true
    }

    @Test
    fun `isWithinRange - outside range`() {
        val min = 1
        val max = 9
        val test = 12
        val result = test.isWithinRange(min, max)
        result isEqualTo false
    }

    @Test
    fun `zeroOrNegativeToNull - 0`() {
        val test = 0
        val result = test.zeroOrNegativeToNull()
        result isEqualTo null
    }

    @Test
    fun `zeroOrNegativeToNull - negative`() {
        val test = -1
        val result = test.zeroOrNegativeToNull()
        result isEqualTo null
    }

    @Test
    fun `zeroOrNegativeToNull - positive`() {
        val test = 1
        val result = test.zeroOrNegativeToNull()
        result isEqualTo test
    }
}
