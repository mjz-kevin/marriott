package com.marriott.mrt.v10.core.util.upsell

import com.marriott.mrt.core_test.MarriottBaseTest
import kotlinx.coroutines.test.runTest
import org.junit.Test

class CoBrandUtilsTest : MarriottBaseTest() {

    @Test
    fun `given string input, when input has matching substring in the middle, then accurately return indices and string`() {
        runTest { // is it necessary to use a test scope?
            val result: Triple<Int, Int, String>? = CoBrandUtils.getFormatParams(
                    input = "12**test**789",
                    regex = "(\\*{2})(.*)+(\\*{2})".toRegex(),
                    stringMatch = "**",
                    stringReplacement = ""
            )

            assert(result != null)
            result?.let {
                assert(it.first == 2)
                assert(it.second == 6)
                assert(it.third.equals("12test789", true))
            }
        }
    }

    @Test
    fun `given string input, when input has matching substring at the end, then accurately return indices and string`() {
        val result: Triple<Int, Int, String>? = CoBrandUtils.getFormatParams(
                input = "Earn Bonus \$Points\$",
                regex = "(\\$)(.*)+(\\$)".toRegex(),
                stringMatch = "$",
                stringReplacement = ""
        )

        assert(result != null)
        result?.let {
            assert(it.first == 11)
            assert(it.second == 17)
            assert(it.third.equals("Earn Bonus Points", true))
        }
    }

    @Test
    fun `given string input, when input has matching substring at the beginning, then accurately return indices and string`() {
        val result: Triple<Int, Int, String>? = CoBrandUtils.getFormatParams(
                input = "^$100^ eGiftCard Bonus Available!",
                regex = "(\\^)(.*)+(\\^)".toRegex(),
                stringMatch = "^",
                stringReplacement = ""
        )

        assert(result != null)
        result?.let {
            assert(it.first == 0)
            assert(it.second == 4)
            assert(it.third.equals("$100 eGiftCard Bonus Available!", true))
        }
    }

    @Test
    fun `given string input, when input does not have substring that matches regex, then return null`() {
        val result: Triple<Int, Int, String>? = CoBrandUtils.getFormatParams(
                input = "Earn a Surprise Bonus!",
                regex = "(\\*)(.*)+(\\*)".toRegex()
        )

        assert(result == null)
    }

    @Test
    fun`given string input with matching regex, when no string match and replace replacement is specified, then return indices and original string input`() {
        val result: Triple<Int, Int, String>? = CoBrandUtils.getFormatParams(
                input = "Limited Time offer!",
                regex = "( )(.*)+( )".toRegex()
        )

        assert(result != null)
        result?.let {
            assert(it.first == 7)
            assert(it.second == 13)
            assert(it.third.equals("Limited Time offer!", true))
        }
    }

}
