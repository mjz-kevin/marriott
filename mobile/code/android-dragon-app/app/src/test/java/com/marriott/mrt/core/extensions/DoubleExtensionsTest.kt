package com.marriott.mrt.core.extensions

import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import org.junit.Test

class DoubleExtensionsTest : MarriottBaseTest() {

    @Test
    fun `getOrDefault - null`() {
        val default = 10.0
        val test: Double? = null
        val result = test.getOrDefault(default)
        result isEqualTo default
    }

    @Test
    fun `getOrDefault - null default null`() {
        val default: Double? = null
        val test: Double? = null
        val result = test.getOrDefault(default)
        result isEqualTo 0.0
    }

    @Test
    fun `getOrDefault - not null`() {
        val default = 10.0
        val test = 12.0
        val result = test.getOrDefault(default)
        result isEqualTo test
    }

    @Test
    fun `isGreaterThan - other null`() {
        val other = null
        val test = 10.0
        val result = test.isGreaterThan(other)
        result isEqualTo null
    }

    @Test
    fun `isGreaterThan - this null`() {
        val other = 10.0
        val test = null
        val result = test.isGreaterThan(other)
        result isEqualTo null
    }

    @Test
    fun `isGreaterThan - this greater`() {
        val other = 8.0
        val test = 10.0
        val result = test.isGreaterThan(other)
        result isEqualTo true
    }

    @Test
    fun `isGreaterThan - other greater`() {
        val other = 12.0
        val test = 10.0
        val result = test.isGreaterThan(other)
        result isEqualTo false
    }

    @Test
    fun `isGreaterThanOrEqual - other null`() {
        val other = null
        val test = 10.0
        val result = test.isGreaterThanOrEqual(other)
        result isEqualTo null
    }

    @Test
    fun `isGreaterThanOrEqual - this null`() {
        val other = 10.0
        val test = null
        val result = test.isGreaterThanOrEqual(other)
        result isEqualTo null
    }

    @Test
    fun `isGreaterThanOrEqual - this greater`() {
        val other = 8.0
        val test = 10.0
        val result = test.isGreaterThanOrEqual(other)
        result isEqualTo true
    }

    @Test
    fun `isGreaterThanOrEqual - other greater`() {
        val other = 12.0
        val test = 10.0
        val result = test.isGreaterThanOrEqual(other)
        result isEqualTo false
    }

    @Test
    fun `isGreaterThanOrEqual - equal`() {
        val other = 10.0
        val test = 10.0
        val result = test.isGreaterThanOrEqual(other)
        result isEqualTo true
    }

    @Test
    fun `isLessThan - other null`() {
        val other = null
        val test = 10.0
        val result = test.isLessThan(other)
        result isEqualTo null
    }

    @Test
    fun `isLessThan - this null`() {
        val other = 10.0
        val test = null
        val result = test.isLessThan(other)
        result isEqualTo null
    }

    @Test
    fun `isLessThan - this greater`() {
        val other = 10.0
        val test = 12.0
        val result = test.isLessThan(other)
        result isEqualTo false
    }

    @Test
    fun `isLessThan - other greater`() {
        val other = 10.0
        val test = 8.0
        val result = test.isLessThan(other)
        result isEqualTo true
    }

    @Test
    fun `isLessThanOrEqual - other null`() {
        val other = null
        val test = 10.0
        val result = test.isLessThanOrEqual(other)
        result isEqualTo null
    }

    @Test
    fun `isLessThanOrEqual - this null`() {
        val other = 10.0
        val test = null
        val result = test.isLessThanOrEqual(other)
        result isEqualTo null
    }

    @Test
    fun `isLessThanOrEqual - this greater`() {
        val other = 10.0
        val test = 12.0
        val result = test.isLessThanOrEqual(other)
        result isEqualTo false
    }

    @Test
    fun `isLessThanOrEqual - other greater`() {
        val other = 10.0
        val test = 8.0
        val result = test.isLessThanOrEqual(other)
        result isEqualTo true
    }

    @Test
    fun `isLessThanOrEqual - equal`() {
        val other = 10.0
        val test = 10.0
        val result = test.isLessThanOrEqual(other)
        result isEqualTo true
    }

    @Test
    fun `getIntWithDecimalPlaces - null`() {
        val decimals = 2
        val test = null
        val result = test.getIntWithDecimalPlaces(decimals)
        result isEqualTo null
    }

    @Test
    fun `getIntWithDecimalPlaces - single digit`() {
        val decimals = 2
        val test = 1.0
        val result = test.getIntWithDecimalPlaces(decimals)
        result isEqualTo 100
    }

    @Test
    fun `getIntWithDecimalPlaces - multi digit`() {
        val decimals = 2
        val test = 1.23
        val result = test.getIntWithDecimalPlaces(decimals)
        result isEqualTo 123
    }

    @Test
    fun `plus - that null`() {
        val that = null
        val test = 10.0
        val result = test.plus(that)
        result isEqualTo test
    }

    @Test
    fun `plus - this null`() {
        val that = 10.0
        val test = null
        val result = test.plus(that)
        result isEqualTo that
    }

    @Test
    fun `plus - both non-null`() {
        val that = 5.0
        val test = 10.0
        val result = test.plus(that)
        result isEqualTo 15.0
    }

    @Test
    fun `zeroOrNegativeToNull - negative`() {
        val test = -10.0
        val result = test.zeroOrNegativeToNull()
        result isEqualTo null
    }

    @Test
    fun `zeroOrNegativeToNull - 0`() {
        val test = 0.0
        val result = test.zeroOrNegativeToNull()
        result isEqualTo null
    }

    @Test
    fun `zeroOrNegativeToNull - positive`() {
        val test = 10.0
        val result = test.zeroOrNegativeToNull()
        result isEqualTo test
    }

    @Test
    fun `round - 2 decimals from 3 up`() {
        val test = 1.237
        val result = test.round(2)
        result isEqualTo 1.24
    }

    @Test
    fun `round - 2 decimals from 3 down`() {
        val test = 1.234
        val result = test.round(2)
        result isEqualTo 1.23
    }
}
