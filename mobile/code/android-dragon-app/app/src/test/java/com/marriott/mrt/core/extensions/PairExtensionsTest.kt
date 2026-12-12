package com.marriott.mrt.core.extensions

import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isTrue
import org.junit.Test

class PairExtensionsTest : MarriottBaseTest() {

    @Test
    fun `containsEither - no match in first or second no ignore case`() {
        val test = Pair("first", "second")
        val result = test.containsEither("FIRST")
        result.isFalse()
    }

    @Test
    fun `containsEither - match in first`() {
        val test = Pair("first", "second")
        val result = test.containsEither("first")
        result.isTrue()
    }

    @Test
    fun `containsEither - match in second`() {
        val test = Pair("first", "second")
        val result = test.containsEither("second")
        result.isTrue()
    }

    @Test
    fun `containsEither - match in second ignore case`() {
        val test = Pair("first", "second")
        val result = test.containsEither("SECOND", ignoreCase = true)
        result.isTrue()
    }
}
