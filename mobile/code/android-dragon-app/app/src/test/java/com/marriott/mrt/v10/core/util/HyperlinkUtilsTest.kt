package com.marriott.mrt.v10.core.util

import android.graphics.Color
import android.text.SpannableString
import com.marriott.components.hyperlink.HyperlinkUtils
import com.marriott.mrt.core_test.MarriottBaseTest
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import org.junit.Test

class HyperlinkUtilsTest : MarriottBaseTest() {

    @Test
    fun `buildLinkSpannableString linkText cannot be found`() {
        val content = "I am a good boy and I am yong."

        val spannableString = mockk<SpannableString>()

        every { spannableString.toString() } returns content
        every { spannableString.setSpan(any(), any(), any(), any()) } just runs

        val linkText = "AAA"
        val linkColor: Int = Color.RED
        val linkPosition = 1

        HyperlinkUtils.buildLinkSpannableString(
                content = spannableString,
                linkText = linkText,
                linkColor = linkColor,
                linkPosition = linkPosition,
                click = {}
        )

        verify(exactly = 0) { spannableString.setSpan(any(), any(), any(), any()) }
    }

    @Test
    fun `buildLinkSpannableString linkPosition is 1`() {
        val content = "I am a good boy and I am yong."

        val spannableString = mockk<SpannableString>()

        every { spannableString.toString() } returns content
        every { spannableString.setSpan(any(), any(), any(), any()) } just runs

        val linkText = "am"
        val linkColor: Int = Color.RED
        val linkPosition = 1

        HyperlinkUtils.buildLinkSpannableString(
                content = spannableString,
                linkText = linkText,
                linkColor = linkColor,
                linkPosition = linkPosition,
                click = {}
        )

        verify { spannableString.setSpan(any(), 2, 4, any()) }
        verify(exactly = 0) { spannableString.setSpan(any(), 22, 24, any()) }
    }

    @Test
    fun `buildLinkSpannableString linkPosition is 2`() {
        val content = "I am a good boy and I am yong."

        val spannableString = mockk<SpannableString>()

        every { spannableString.toString() } returns content
        every { spannableString.setSpan(any(), any(), any(), any()) } just runs

        val linkText = "am"
        val linkColor: Int = Color.RED
        val linkPosition = 2

        HyperlinkUtils.buildLinkSpannableString(
                content = spannableString,
                linkText = linkText,
                linkColor = linkColor,
                linkPosition = linkPosition,
                click = {}
        )

        verify { spannableString.setSpan(any(), 22, 24, any()) }
        verify(exactly = 0) { spannableString.setSpan(any(), 2, 4, any()) }

    }

    @Test
    fun `buildLinkSpannableString linkPosition is -1`() {
        val content = "I am a good boy and I am yong."

        val spannableString = mockk<SpannableString>()

        every { spannableString.toString() } returns content
        every { spannableString.setSpan(any(), any(), any(), any()) } just runs

        val linkText = "am"
        val linkColor: Int = Color.RED
        val linkPosition = -1

        HyperlinkUtils.buildLinkSpannableString(
                content = spannableString,
                linkText = linkText,
                linkColor = linkColor,
                linkPosition = linkPosition,
                click = {}
        )

        verify { spannableString.setSpan(any(), 2, 4, any()) }
        verify { spannableString.setSpan(any(), 22, 24, any()) }
    }

}
