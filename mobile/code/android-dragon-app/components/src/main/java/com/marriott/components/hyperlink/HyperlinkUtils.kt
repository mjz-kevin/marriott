package com.marriott.components.hyperlink

import android.content.Context
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.text.style.TextAppearanceSpan
import android.view.View
import java.util.regex.Matcher
import java.util.regex.Pattern

object HyperlinkUtils {

    /**
     * build link spannable string
     *
     * @param content Full text content.
     * @param linkText Hyperlinked content.
     * @param linkColor Hyperlink color.
     * @param linkPosition Hyperlink position, For example, if there are three matching positions in the entire text,
     *                     which position should be highlighted?. default value is first position. if the value is -1,
     *                     the all text be found will be highlighted.
     * @param click Hyperlink click event.
     */
    fun buildLinkSpannableString(
            content: SpannableString,
            linkText: String,
            linkColor: Int,
            linkPosition: Int,
            click: () -> Unit,
            customStyle: Int = 0,
            context: Context? = null
    ): SpannableString {
        val pattern: Pattern = Pattern.compile(linkText, Pattern.CASE_INSENSITIVE)
        val matcher: Matcher = pattern.matcher(content.toString())
        var position = 0
        while (matcher.find()) {
            position++
            var highlighted = false
            if (linkPosition == -1 || linkPosition == position) {
                highlighted = true
            }
            if (!highlighted) continue

            val start = matcher.start()
            val end = matcher.end()
            val clickableSpan: ClickableSpan = object : ClickableSpan() {
                override fun onClick(textView: View) {
                    click.invoke()
                }

                override fun updateDrawState(ds: TextPaint) {
                    super.updateDrawState(ds)
                    ds.isUnderlineText = false
                }
            }
            content.setSpan(
                    clickableSpan,
                    start,
                    end,
                    Spanned.SPAN_INCLUSIVE_INCLUSIVE
            )
            content.setSpan(
                    ForegroundColorSpan(linkColor),
                    start,
                    end,
                    Spanned.SPAN_INCLUSIVE_INCLUSIVE
            )
            if (customStyle != 0 && context != null) {
                content.setSpan(
                        TextAppearanceSpan(context, customStyle),
                        start,
                        end,
                        Spanned.SPAN_INCLUSIVE_INCLUSIVE
                )
            }
        }
        return content
    }
}
