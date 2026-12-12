package com.marriott.mrt.core.extensions

import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isNotEqualTo
import com.marriott.mrt.core_test.isTrue
import org.junit.Test

class ListExtensionsTest : MarriottBaseTest() {

    @Test
    fun `getOrEmpty - null content`() {
        val test: List<String?> = listOf(null, null, null)
        val result = test.getOrEmpty()
        result.isEmpty().isTrue()
    }

    @Test
    fun `getOrEmpty - null list`() {
        val test: List<String?>? = null
        val result = test.getOrEmpty()
        result.isEmpty().isTrue()
    }

    @Test
    fun `getOrEmpty non-null list and content`() {
        val test: List<String?> = listOf("null")
        val result = test.getOrEmpty()
        result.isEmpty().isFalse()
    }

    @Test
    fun `emptyToNull - empty list`() {
        val test: List<String> = listOf()
        val result = test.emptyToNull()
        result isEqualTo null
    }

    @Test
    fun `emptyToNull - non-empty list`() {
        val test: List<String> = listOf("test", "test2")
        val result = test.emptyToNull()
        result isNotEqualTo null
    }

    @Test
    fun `contains - string present case ignored`() {
        val test: List<String> = listOf("TEST", "TesT2", "test3")
        val result = test.contains("test2", ignoreCase = true)
        result.isTrue()
    }

    @Test
    fun `contains - string present case not ignored`() {
        val test: List<String> = listOf("TEST", "TesT2", "test3")
        val result = test.contains("TesT2", ignoreCase = false)
        result.isTrue()
    }

    @Test
    fun `contains - not present`() {
        val test: List<String> = listOf("TEST", "TesT2", "test3")
        val result = test.contains("adfad", ignoreCase = true)
        result.isFalse()
    }

    @Test
    fun `contains - not present case not ignored`() {
        val test: List<String> = listOf("TEST", "TesT2", "test3")
        val result = test.contains("test2", ignoreCase = false)
        result.isFalse()
    }

    @Test
    fun `allEqual - true`() {
        val test: List<String> = listOf("TEST", "TEST", "TEST")
        val result = test.allEqual()
        result.isTrue()
    }

    @Test
    fun `allEqual - false`() {
        val test: List<String> = listOf("TEST", "TEST", "TEST2")
        val result = test.allEqual()
        result.isFalse()
    }

    @Test
    fun `replace - not Found`() {
        val test: List<String> = listOf("TEST1", "TEST2", "TEST3")
        val result = test.replace(old = "TEST4", "TEST5")
        result isEqualTo test
    }

    @Test
    fun `replace - item found`() {
        val test: List<String> = listOf("TEST1", "TEST2", "TEST3")
        val result = test.replace(old = "TEST2", "TEST5")
        result isNotEqualTo test
    }
}
