package com.marriott.mrt.core.extensions

import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import org.junit.Test

class StringExtensionsTest : MarriottBaseTest() {

    @Test
    fun `getOrDefault null and default null`() {
        val test: String? = null
        val result = test.getOrDefault(null)
        result isEqualTo ""
    }

    @Test
    fun `getOrDefault null and default not null`() {
        val default = "default"
        val test: String? = null
        val result = test.getOrDefault(default)
        result isEqualTo default
    }

    @Test
    fun `getOrDefault not null`() {
        val test: String = "test"
        val result = test.getOrDefault()
        result isEqualTo test
    }

    @Test
    fun `orNull emptyString`() {
        val test = ""
        val result = test.orNull()
        result isEqualTo null
    }

    @Test
    fun `orNull non-Empty`() {
        val test = "test"
        val result = test.orNull()
        result isEqualTo test
    }

    @Test
    fun `removeWhiteSpace - Removed`() {
        val test = "with white space"
        val result = test.removeWhitespace()
        result isEqualTo "withwhitespace"
    }

    @Test
    fun `toNumericDigitsOnly - Removed`() {
        val test = "1with2white 3space 4"
        val result = test.toNumericDigitsOnly()
        result isEqualTo "1234"
    }

    @Test
    fun `isNumeric - true`() {
        val test = "1234"
        val result = test.isNumeric()
        result.isTrue()
    }

    @Test
    fun `isNumeric - false`() {
        val test = "1234f"
        val result = test.isNumeric()
        result.isFalse()
    }

    @Test
    fun `separateEachCharacter - separated`() {
        val test = "1234"
        val result = test.separateEachCharacter()
        result isEqualTo "1 2 3 4"
    }

    @Test
    fun `titleCase - updated`() {
        val test = "this is a title"
        val result = test.titleCase()
        result isEqualTo "This Is A Title"
    }

    @Test
    fun `titleCase - not updated`() {
        val test = "This Is A Title"
        val result = test.titleCase()
        result isEqualTo test
    }

    @Test
    fun `titleCase - empty`() {
        val test = ""
        val result = test.titleCase()
        result isEqualTo ""
    }

    @Test
    fun `titleCase - single word`() {
        val test = "test"
        val result = test.titleCase()
        result isEqualTo "Test"
    }

    @Test
    fun `getEnumValue - CurrencyType`() {
        val test = "USD"
        val result = test.getEnumValue<CurrencyType>()
        result isEqualTo CurrencyType.USD
    }

    @Test
    fun `getEnumValue - CurrencyType no match`() {
        val test = "FAKE"
        val result = test.getEnumValue<CurrencyType>()
        result isEqualTo null
    }

    @Test
    fun `areAnyEmpty - false`() {
        val result = areAnyEmpty("test", "test2", "test 3")
        result.isFalse()
    }

    @Test
    fun `areAnyEmpty - true`() {
        val result = areAnyEmpty("test", "", "test 3")
        result.isTrue()
    }

    @Test
    fun `extractUrl - empty text`() {
        val test = ""
        val result = test.extractUrl()
        result isEqualTo null
    }

    @Test
    fun `extractUrl - no URL`() {
        val test = "A long text with no url but has various other parts like http or a domain. com or :// but not as a url "
        val result = test.extractUrl()
        result isEqualTo null
    }

    @Test
    fun `extractUrl - with URL that is partial`() {
        val url = "domain.com"
        val test = "A long text with no url but has various other parts like http or a $url or :// but not as a url "
        val result = test.extractUrl()
        result isEqualTo url
    }

    @Test
    fun `extractUrl - URL present`() {
        val url = "https://www.test.com"
        val test = "A long text with a url hidden inside like $url but more text is around it  "
        val result = test.extractUrl()
        result isEqualTo url
    }

    @Test
    fun `toBooleanIgnoreCase - lowercase`() {
        val result = "true".toBooleanIgnoreCase()
        result.isTrue()
    }

    @Test
    fun `toBooleanIgnoreCase - camel case`() {
        val result = "tRuE".toBooleanIgnoreCase()
        result.isTrue()
    }

    @Test
    fun `toBooleanIgnoreCase - uppercase`() {
        val result = "TRUE".toBooleanIgnoreCase()
        result.isTrue()
    }

    @Test
    fun `toBooleanIgnoreCase - not true or false word`() {
        val result = "somethingelse".toBooleanIgnoreCase()
        result.isFalse()
    }

    @Test
    fun `toBooleanStrictOrNullIgnoreCase - lowercase`() {
        val result = "true".toBooleanStrictOrNullIgnoreCase()
        result.isTrue()
    }

    @Test
    fun `toBooleanStrictOrNullIgnoreCase - camel case`() {
        val result = "tRuE".toBooleanStrictOrNullIgnoreCase()
        result.isTrue()
    }

    @Test
    fun `toBooleanStrictOrNullIgnoreCase - uppercase`() {
        val result = "TRUE".toBooleanStrictOrNullIgnoreCase()
        result.isTrue()
    }

    @Test
    fun `toBooleanStrictOrNullIgnoreCase - not true or false word`() {
        val result = "somethingelse".toBooleanStrictOrNullIgnoreCase()
        result isEqualTo null
    }

    @Test
    fun `ifNullOrEmpty - null`() {
        val fallback = "fallback"
        val test: String? = null
        val result = test.ifNullOrEmpty { fallback }
        result isEqualTo fallback
    }

    @Test
    fun `ifNullOrEmpty - empty`() {
        val fallback = "fallback"
        val test = ""
        val result = test.ifNullOrEmpty { fallback }
        result isEqualTo fallback
    }

    @Test
    fun `ifNullOrEmpty - not null or empty`() {
        val fallback = "fallback"
        val test = "test"
        val result = test.ifNullOrEmpty { fallback }
        result isEqualTo test
    }
}
