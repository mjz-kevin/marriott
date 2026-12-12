package com.marriott.components.view_extensions

import android.content.res.Resources
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.icu.text.BreakIterator
import android.text.Html
import android.text.Spannable
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.ImageSpan
import android.text.style.TextAppearanceSpan
import android.text.style.UnderlineSpan
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.TextView
import android.widget.TextView.AUTO_SIZE_TEXT_TYPE_NONE
import androidx.annotation.ColorRes
import androidx.annotation.DimenRes
import androidx.annotation.DrawableRes
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.annotation.StyleRes
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.doOnNextLayout
import androidx.core.widget.TextViewCompat
import androidx.databinding.BindingAdapter
import com.marriott.components.accessibility.LinkAccessibilityHelper
import com.marriott.components.html.HtmlImageGetter
import com.marriott.components.hyperlink.HyperlinkAction
import com.marriott.components.hyperlink.HyperlinkItem
import com.marriott.components.hyperlink.HyperlinkUtils
import com.marriott.components.spannable.replaceImageSpanWithCenterAlignedImageSpan
import com.marriott.mrt.core.extensions.convertHtmlString
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.isLessThanOrEqual
import com.marriott.mrt.core.logging.TLogger
import java.text.NumberFormat
import java.util.Locale
import java.util.regex.Pattern
import kotlin.math.min

/**
 * Extension/Binding function that will set a view to Gone if the text provided to it is empty
 *
 * @param bodyText - text to be used in determining visibility
 */
@BindingAdapter("textWithVisibility")
fun TextView.setTextWithVisibility(bodyText: String?) {
    if (bodyText.isNullOrEmpty()) {
        visibility = View.GONE
    } else {
        visibility = View.VISIBLE
        text = bodyText
    }
}

/**
 * Extension/Binding function that will set a view to Gone if the text resource ID provided to it is empty
 *
 * @param textResId - text resource ID to be used in determining visibility
 */
@BindingAdapter("textResIdWithVisibility")
fun TextView.setTextResIdWithVisibility(@StringRes textResId: Int?) {
    if (textResId == null || textResId == 0 || textResId == Resources.ID_NULL) {
        visibility = View.GONE
    } else {
        visibility = View.VISIBLE
        text = context.getString(textResId)
    }
}

/**
 * Extension/Binding function that will fade in or out the view based on if the text resource ID is empty or a new string.
 *
 * @param textResId - text resource ID to be used in determining visibility
 * @param fadeOut - the fade out duration (ms) defaults to 200ms
 * @param fadeIn - the fade in duration (ms) defaults to 200ms
 * @param fadeInDelay - the delay duration (ms) between fading out and in, defaults to 50ms
 */
@BindingAdapter(
        value = ["textResIdWithAnimation", "textFadeOutDuration", "textFadeInDuration", "textFadeInDelay"],
        requireAll = false
)
fun TextView.setTextResIdWithAnimation(
        @StringRes textResId: Int?,
        fadeOut: Int?,
        fadeIn: Int?,
        fadeInDelay: Int?
) {
    val fadeOutDuration = fadeOut.getOrDefault(200)
    val fadeInDuration = fadeIn.getOrDefault(200)
    val fadeInDelayDuration = fadeInDelay.getOrDefault(50)

    if (textResId == null || textResId == 0) {
        //Fade out
        if (fadeOutDuration > 0) {
            fadeView(0f, fadeOutDuration) {
                visibility = View.GONE
            }
        } else {
            setTextResIdWithVisibility(textResId)
        }
    } else {
        val newString = context.getString(textResId)
        if (visibility == View.VISIBLE && text != newString && fadeOutDuration > 0) {
            //Fade out then in
            fadeView(0f, fadeOutDuration) {
                text = newString
                fadeView(1f, fadeInDuration, fadeInDelayDuration)
            }
        } else if (visibility == View.GONE || visibility == View.INVISIBLE) {
            //Fade in only
            alpha = 0f
            visibility = View.VISIBLE
            text = newString
            fadeView(1f, fadeInDuration, fadeInDelayDuration)
        }
    }
}

/**
 * Extension/Binding function that overrides the default TextView set of text. This ensures that
 * if a bad resource id is passed into it that a crash doesn't occur.
 *
 * @param stringResourceId - String Resource to attempt to load and show.
 */
@BindingAdapter("android:text")
fun TextView.setTextFromResourceId(@StringRes stringResourceId: Int) {
    if (stringResourceId == 0 || stringResourceId == Int.MIN_VALUE) {
        return
    }
    try {
        setText(stringResourceId)
    } catch (e: Resources.NotFoundException) {
        TLogger.e("TextView", e.message)
    }
}

/**
 * Extension/Binding function that takes in a String resource that converts
 * the string with HTML into a Spanned so the text can be displayed with
 * the intended formatting.
 *
 * @param stringResourceId - String Resource to show.
 */
@BindingAdapter("htmlText")
fun TextView.setHtmlTextFromResourceId(@StringRes stringResourceId: Int?) {
    if (stringResourceId == null || stringResourceId == 0 || stringResourceId == Int.MIN_VALUE) {
        return
    }
    try {
        this.setHtmlText(context.getString(stringResourceId), Html.FROM_HTML_MODE_COMPACT, "")
    } catch (e: Resources.NotFoundException) {
        TLogger.e(
                "_TextView.setHtmlTextFromResourceId()",
                "Failed to find resource for: $stringResourceId"
        )
    }
}

/**
 * Extension/Binding function that takes in a String resource that converts
 * the string with HTML into a Spanned so the text can be displayed with
 * the intended formatting.
 *
 * @param textLabel - String to show.
 * @param htmlFlag - The flag indicating the HTML rendering mode. Default value is Html.FROM_HTML_MODE_COMPACT
 */
@BindingAdapter(value = ["htmlText", "htmlFlag", "htmlBaseUrl"], requireAll = false)
fun TextView.setHtmlText(textLabel: String?, htmlFlag: Int?, htmlBaseUrl: String?) {
    textLabel?.let {
        val imageGetter = HtmlImageGetter(this.resources, this)
        val spanned = it.convertHtmlString(
                htmlFlag = htmlFlag ?: Html.FROM_HTML_MODE_COMPACT,
                htmlBaseUrl = htmlBaseUrl.orEmpty(),
                imageGetter = imageGetter
        )

        text = SpannableString(spanned).replaceImageSpanWithCenterAlignedImageSpan()
        this.enableAccessibleClickableSpanSupport()
    }
}

/**
 * Extension function to dynamically detect embedded HTML links from Spannable
 * and generate separately clickable / focusable views to support for TalkBack.
 */
fun TextView.enableAccessibleClickableSpanSupport() {
    ViewCompat.enableAccessibleClickableSpanSupport(this)
    this.movementMethod = LinkMovementMethod.getInstance()
    ViewCompat.setAccessibilityDelegate(
            this,
            LinkAccessibilityHelper(this, this.id.toString())
    )
}

/**
 * Extension/Binding function that will set a view to Gone if the string res or
 * text provided is null/empty
 *
 * @param stringWithVisibility - The String resource with the placeholder in it
 * @param stringResIdWithVisibility - The value you want to set to the PlaceHolder.
 */
@BindingAdapter(
        value = ["stringResIdWithVisibility", "stringWithVisibility"],
        requireAll = false,
)
fun TextView.setTextOrResIdWithVisibility(
        @StringRes stringResIdWithVisibility: Int? = 0,
        stringWithVisibility: String? = null,
) {
    if (stringResIdWithVisibility != null && stringResIdWithVisibility != 0) {
        visibility = View.VISIBLE
        setText(stringResIdWithVisibility)
    } else if (!stringWithVisibility.isNullOrEmpty()) {
        visibility = View.VISIBLE
        text = stringWithVisibility
    } else {
        visibility = View.GONE
    }
}

/**
 * Extension/Binding function that takes in a String Resource that has placeholders in it and
 * replaces the placeholders with the placeholder value here. This is very useful for setting resources
 * from your viewModel and having the TextView format it here.
 *
 * @param stringResourceId - The String resource with the placeholder in it
 * @param placeholderValue - The value you want to set to the PlaceHolder.
 */
@BindingAdapter("stringResourceId", "placeholderValue")
fun TextView.setTextWithPlaceholderValue(
        @StringRes stringResourceId: Int,
        placeholderValue: String?
) {
    if (stringResourceId == 0 || stringResourceId == Int.MIN_VALUE) {
        return
    }

    placeholderValue?.let {
        text = String.format(context.getString(stringResourceId, placeholderValue))
    }
}

/**
 * Extension/Binding function that takes in a String Resource that optionally has placeholder in it and
 * replaces the placeholders with the placeholder value here. In the event that placeholder is null,
 * the original stringResourceId is returned.
 *
 * @param stringResourceId - The string resource with the placeholder in it
 * @param optionalPlaceholderValue - The value you want to set to the place holder, or null.
 */
@BindingAdapter("stringResourceId", "optionalPlaceholderValue")
fun TextView.setTextWithOptionalPlaceholderValue(
        @StringRes stringResourceId: Int,
        optionalPlaceholderValue: String?
) {
    if (stringResourceId == 0 || stringResourceId == Int.MIN_VALUE) {
        return
    }

    optionalPlaceholderValue?.let {
        text = String.format(context.getString(stringResourceId, optionalPlaceholderValue))
    } ?: run {
        text = context.getString(stringResourceId)
    }
}

/**
 * Extension/Binding function that takes in a String Resource that has placeholders in it and
 * replaces the placeholders with the placeholder value here. This is very useful for setting resources
 * from your viewModel and having the TextView format it here. If the placeholderValue is null then
 * it will set the view visibility to Gone.
 *
 * @param stringResourceId - The String resource with the placeholder in it
 * @param placeholderValueWithVisibility - The value you want to set to the PlaceHolder, if not null.
 */
@BindingAdapter("stringResourceId", "placeholderValueWithVisibility")
fun TextView.setTextWithPlaceholderValueWithVisibility(
        @StringRes stringResourceId: Int,
        placeholderValueWithVisibility: String?
) {
    when {
        stringResourceId == 0 -> visibility = View.GONE
        stringResourceId == Int.MIN_VALUE -> visibility = View.GONE
        placeholderValueWithVisibility == null -> visibility = View.GONE
        else -> {
            text =
                    String.format(
                            context.getString(stringResourceId, placeholderValueWithVisibility)
                    )
            visibility = View.VISIBLE
        }
    }
}

/**
 * Extension/Binding function that takes in a List of String Resources that has
 * placeholders in it and
 * replaces the placeholders with the placeholder value here. This is very useful for setting resources
 * from your viewModel and having the TextView format it here.
 *
 * @param stringResourceId - The String resource with the placeholder in it
 * @param placeholderValues - The value(s) you want to set to the PlaceHolder.
 */
@BindingAdapter("stringResourceId", "placeholderValues")
fun TextView.setTextWithPlaceholderValues(
        @StringRes stringResourceId: Int,
        placeholderValues: List<String>?
) {
    if (stringResourceId == 0 || stringResourceId == Int.MIN_VALUE) {
        return
    }

    placeholderValues?.let {
        text = String.format(
                context.getString(
                        stringResourceId,
                        *placeholderValues.toTypedArray()
                )
        )
    }
}

/**
 * Extension/Binding function that returns the string necessary for
 * grammatically correct pluralization of the given resource ID for the given quantity.
 * If the quantity is null, sets visibility to gone.
 *
 * @param pluralsResourceId - The String plurals resource Id
 * @param placeholderQuantityWithVisibility - The number used to get the correct string.
 */
@BindingAdapter("pluralsResourceId", "placeholderQuantityWithVisibility")
fun TextView.setPluralsTextWithPlaceholderValues(
        @PluralsRes pluralsResourceId: Int,
        placeholderQuantityWithVisibility: Int?
) {
    when {
        pluralsResourceId == 0 -> visibility = View.GONE
        pluralsResourceId == Int.MIN_VALUE -> visibility = View.GONE
        placeholderQuantityWithVisibility == null -> visibility = View.GONE
        else -> {
            text = context.resources.getQuantityString(
                    pluralsResourceId, placeholderQuantityWithVisibility,
                    placeholderQuantityWithVisibility
            )
            visibility = View.VISIBLE
        }
    }
}

/**
 * Extension/Binding function that returns the string necessary for
 * grammatically correct pluralization of the given resource ID for the given quantity.
 *
 * @param stringResourceId - The String resource Id
 * @param quantity - The number used to get the correct string.
 */
@BindingAdapter("stringResourceId", "quantity")
fun TextView.setTextWithPlurals(
        @PluralsRes stringResourceId: Int,
        quantity: Int
) {
    if (stringResourceId == 0) {
        return
    }
    text =
            context.resources.getQuantityString(
                    stringResourceId, quantity, quantity
            )

}

/**
 * Extension Function that sets the provided style if its valid.
 * Does nothing otherwise
 *
 * @param styleRes - Style Resource Id
 */
@BindingAdapter("android:textAppearance")
fun TextView.setTextStyleIfValid(@StyleRes styleRes: Int) {
    if (styleRes == Int.MIN_VALUE || styleRes == 0) {
        return
    }
    try {
        TextViewCompat.setTextAppearance(this, styleRes)
    } catch (e: Resources.NotFoundException) {
        // do nothing
    }
}

/**
 * Extension Function that sets the color to the TextView text if the color is valid resource
 * Does nothing otherwise.
 *
 * @param colorRes - The color resrouce to load
 */
@BindingAdapter("android:textColor")
fun TextView.setTextColorIfValid(@ColorRes colorRes: Int) {
    if (colorRes == Int.MIN_VALUE || colorRes == 0) {
        return
    }
    try {
        setTextColor(ContextCompat.getColor(context, colorRes))
    } catch (e: Resources.NotFoundException) {
        // do nothing
    }
}

/**
 * Extension function that sets the drawableStart on the TextView given a resource ID.
 *
 * @param iconResId icon resource ID
 */
@BindingAdapter("drawableStart")
fun TextView.setDrawableStart(@DrawableRes iconResId: Int?) {
    if (iconResId == null || iconResId == Int.MIN_VALUE || iconResId == 0) {
        setCompoundDrawablesRelativeWithIntrinsicBounds(
                null,
                compoundDrawablesRelative[1],
                compoundDrawablesRelative[2],
                compoundDrawablesRelative[3]
        )
        return
    }
    try {
        setCompoundDrawablesRelativeWithIntrinsicBounds(
                ContextCompat.getDrawable(context, iconResId),
                compoundDrawablesRelative[1],
                compoundDrawablesRelative[2],
                compoundDrawablesRelative[3]
        )
    } catch (e: Resources.NotFoundException) {
        // do nothing
    }
}

/**
 * Extension function that sets the drawableEnd on the TextView given a resource ID.
 *
 * @param drawableEndIconRes icon resource ID
 */
@BindingAdapter("drawableEndIconRes")
fun TextView.setDrawableEndIconRes(@DrawableRes drawableEndIconRes: Int?) {
    if (drawableEndIconRes == null || drawableEndIconRes == Int.MIN_VALUE || drawableEndIconRes == 0) {
        setCompoundDrawablesRelativeWithIntrinsicBounds(
                compoundDrawablesRelative[0],
                compoundDrawablesRelative[1],
                null,
                compoundDrawablesRelative[3]
        )
        return
    }
    try {
        setCompoundDrawablesRelativeWithIntrinsicBounds(
                compoundDrawablesRelative[0],
                compoundDrawablesRelative[1],
                ContextCompat.getDrawable(context, drawableEndIconRes),
                compoundDrawablesRelative[3]
        )
    } catch (e: Resources.NotFoundException) {
        // do nothing
    }
}

/**
 * Extension function that applies the color filter to the Right Drawable of the TexView
 *
 * @param colorRes = The color resource
 */
@BindingAdapter("drawableRightColor")
fun TextView.setColorFilterForDrawableRight(@ColorRes colorRes: Int) {
    if (colorRes == Int.MIN_VALUE || colorRes == 0) {
        return
    }
    try {
        compoundDrawablesRelative[2].colorFilter =
                PorterDuffColorFilter(
                        context.getColor(colorRes),
                        PorterDuff.Mode.SRC_IN
                )
    } catch (e: Resources.NotFoundException) {
        // do nothing
    }
}

/**
 * Extension/Binding function that will set nights and points value
 *
 * @param stringResourceId - String resource id
 * @param pluralResourceId - plural resource id
 * @param quantity - The number used to get the correct string.
 * @param quantityTwo - String value to get the formatted string text
 */
@BindingAdapter("pluralResourceId", "stringResourceId", "quantity", "quantityTwo")
fun TextView.setFormattedStringValue(
        @PluralsRes pluralResourceId: Int,
        @StringRes stringResourceId: Int,
        quantity: Int,
        quantityTwo: String?
) {
    if (pluralResourceId == 0 || stringResourceId == 0) {
        return
    }
    var firstText = ""
    if (quantity > 0) {
        firstText =
                context.resources.getQuantityString(pluralResourceId, quantity, quantity)
                        .plus(" • ")
    }
    var secondText = String.format(context.getString(stringResourceId, quantityTwo))

    text = firstText.plus(secondText)
}

/**
 * Extension/Binding function that will format a number and use it with a plural string resource
 *
 * @param pluralStringResourceId plural String resource id that will display the formatted number.
 * This resource must have a string placeholder (%s) for the number.
 * @param number number value that will be formatted
 */
@BindingAdapter("pluralStringResourceId", "number")
fun TextView.setFormattedPluralNumber(
        @PluralsRes pluralStringResourceId: Int,
        number: Int
) {
    val formattedNumber = NumberFormat.getInstance(Locale.getDefault()).format(number)
    text = context.resources.getQuantityString(pluralStringResourceId, number, formattedNumber)
}

/**
 * Extension/Binding function that will add or remove an underline to the entire TextView
 *
 * @param underline true to add an underline, false to remove it
 */
@BindingAdapter("underline")
fun TextView.underline(underline: Boolean) {
    if (underline) {
        // add underline
        paintFlags = paintFlags or Paint.UNDERLINE_TEXT_FLAG
    } else {
        // remove underline if it exists
        if (paintFlags and Paint.UNDERLINE_TEXT_FLAG > 0) {
            paintFlags = paintFlags and Paint.UNDERLINE_TEXT_FLAG.inv()
        }
    }
}

/**
 * Extension/Binding function that will add a strikethrough the entire TextView
 *
 * @param strikeThrough true to add a strikethrough, false to remove it
 */
@BindingAdapter("strikeThrough")
fun TextView.strikeThrough(strikeThrough: Boolean) {
    if (strikeThrough) {
        // add strikethrough
        paintFlags = paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
    } else if (paintFlags and Paint.STRIKE_THRU_TEXT_FLAG > 0) {
        // remove strikethrough if it exists
        paintFlags = paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
    }
}

/**
 * Extension/Binding function that creates compound textview with drawable at end position
 * of the string resource.
 *
 * @param stringRes Input string where drawable gets attached.
 * @param drawableEnd Drawable resource to add at the string end.
 * @param drawableTint Color tint for the drawable resource.
 * @param drawableAlignment vertical alignment for the drawable resource.
 */
@BindingAdapter(
        value = ["stringRes", "drawableEnd", "drawableTint", "drawableAlignment"],
        requireAll = false
)
fun TextView.setInlineIconAtTextEnd(
        stringRes: String?,
        @DrawableRes drawableEnd: Int?,
        @ColorRes drawableTint: Int?,
        drawableAlignment: Int = ImageSpan.ALIGN_BOTTOM,
) {
    if (drawableEnd != null) {
        val iconDrawable = ContextCompat.getDrawable(context, drawableEnd)
        iconDrawable?.let { drawable ->
            drawableTint?.let { drawable.setTint(ContextCompat.getColor(context, it)) }
            drawable.setBounds(0, 0, textSize.toInt(), textSize.toInt())

            val spannable = SpannableStringBuilder("${stringRes.orEmpty()}  ")
            spannable.setSpan(
                    ImageSpan(drawable, drawableAlignment),
                    spannable.length - 1,
                    spannable.length,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            text = spannable
        }
    } else {
        text = stringRes.orEmpty()
    }
}

/**
 * Extension/Binding function that set text with multiple hyperlinks
 *
 * @param linkContent Full text content.
 * @param linkList Hyperlinked content collections.
 * @param onHyperlinkClick Hyperlink click event.
 */
@BindingAdapter(
        value = ["linkContent", "linkList", "onHyperlinkClick"],
        requireAll = false,
)
fun TextView.setTextWithMultipleHyperlink(
        linkContent: String?,
        linkList: List<HyperlinkItem>?,
        onHyperlinkClick: HyperlinkAction?
) {
    var termsSpannableString = SpannableString(linkContent.orEmpty())
    linkList?.forEach {
        termsSpannableString = HyperlinkUtils.buildLinkSpannableString(
                termsSpannableString,
                linkText = it.linkText,
                linkColor = ContextCompat.getColor(context, it.linkColor),
                linkPosition = it.linkPosition,
                click = {
                    onHyperlinkClick?.onHyperlinkClick(it.linkUrl)
                },
                customStyle = it.customStyle,
                context = context
        )
    }
    text = termsSpannableString
    enableAccessibleClickableSpanSupport()
}

/**
 * Set the max lines of the text view based on min of either the word count or [lines].
 *
 * @param stringResourceId string resource id
 * @param lines # of lines
 */
@BindingAdapter(value = ["textDynamicMaxLine", "lines"], requireAll = false)
fun TextView.setTextWithDynamicMaxLines(@StringRes stringResourceId: Int?, lines: Int?) {
    if (stringResourceId == null || stringResourceId.isLessThanOrEqual(0) == true) {
        return
    }

    val string = context.getString(stringResourceId)
    setTextWithDynamicMaxLines(string, lines)
}

/**
 * Set the max lines of the text view based on min of either the word count or [lines].
 *
 * @param stringResource string resource id
 * @param lines # of lines
 */
@BindingAdapter(value = ["textDynamicMaxLine", "lines"], requireAll = false)
fun TextView.setTextWithDynamicMaxLines(stringResource: String?, lines: Int?) {
    if (stringResource.isNullOrBlank()) {
        return
    }

    val iterator = BreakIterator.getWordInstance(Locale.getDefault())
    iterator.setText(stringResource)
    var wordCount = 0

    val spacesAndPunctuation = Pattern.compile("[\\p{P} \\t\\n\\r]")
    var start = iterator.first()
    var end = iterator.next()
    while (end != BreakIterator.DONE) {
        val wordFound = stringResource.substring(start, end)
        if (!spacesAndPunctuation.matcher(wordFound).matches()) {
            //only add the word count if its not a space/punctuation
            wordCount++
        }

        start = end
        end = iterator.next()
    }

    maxLines = min(wordCount, lines ?: Integer.MAX_VALUE)
    text = stringResource
}

/**
 * Extension/Binding function for creating spannable text with two styles.
 * Useful for highlighting specific part of text view.
 *
 * @param highlightStyleRes highlight text style resource id
 * @param highlightTextIndices index pair of the highlight portion
 * @param bodyStyleRes body style resource id
 * @param bodyText body string resource
 */
@BindingAdapter(
        value = ["highlightStyleRes", "highlightTextIndices", "bodyStyleRes", "bodyText"],
        requireAll = true
)
fun TextView.setInlineHighlightTextStyle(
        @StyleRes highlightStyleRes: Int,
        highlightTextIndices: Pair<Int, Int>?,
        @StyleRes bodyStyleRes: Int,
        bodyText: String?
) {
    bodyText?.let {
        val spannable = SpannableStringBuilder(bodyText)
        if (highlightTextIndices != null) {
            spannable.setSpan(
                    TextAppearanceSpan(context, bodyStyleRes),
                    0,
                    bodyText.length,
                    Spannable.SPAN_EXCLUSIVE_INCLUSIVE
            )
            try {
                spannable.setSpan(
                        TextAppearanceSpan(context, highlightStyleRes),
                        highlightTextIndices.first,
                        highlightTextIndices.second,
                        Spannable.SPAN_EXCLUSIVE_INCLUSIVE
                )
            } catch (e: Exception) {
                TLogger.e("TextView", e.message)
            }
        }
        text = spannable
    }
}

/**
 * Extension/Binding function for creating spannable text that underlines a
 * a portion of the text. Note that onClick handling should be set on the entire TextView,
 * as ClickableSpan isn't currently detected by TalkBack.
 *
 * @param underlinedTextResId - portion of the string to underline
 * @param textResId - whole text
 */
@BindingAdapter(value = ["underlinedTextResId", "textResId"])
fun TextView.setUnderlinedText(@StringRes underlinedTextResId: Int, @StringRes textResId: Int) {
    val visitSiteString = context.getString(underlinedTextResId)
    val spannableString = SpannableString(context.getString(textResId))
    val startPos = spannableString.indexOf(visitSiteString)
    val endPos = startPos + visitSiteString.length
    if (startPos != -1) {
        // If the underlinedTextResId is sub-string of  textResId, then display underline
        //underlinedTextResId. Else display the textResId without underline.
        spannableString.setSpan(UnderlineSpan(), startPos, endPos, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }
    text = spannableString
}

/**
 * Extension/Binding function for turning a boolean into text alignment center
 *
 * @param isCenter = nullable boolean, if false or null the text alignment will not be centered
 */
@BindingAdapter("textAlignmentCenter")
fun TextView.setTextAlignmentCenter(isCenter: Boolean?) {
    textAlignment = if (isCenter == true) {
        View.TEXT_ALIGNMENT_CENTER
    } else {
        View.TEXT_ALIGNMENT_INHERIT
    }
}

/**
 * Formats text by removing a divider string and setting a new line. E.g. Loyalty stats exist on the
 *  welcome bar and include the yearly nights as well as points, this method removes the dot
 *   separating those two points of data if the text is wrapped to a new line. It also forces the
 *   line break at the correct spot
 *   https://marriott.invisionapp.com/console/share/V6U28KF3RD4/685657915
 *
 * @param label containing the string to removed if the text is wrapped to two lines
 * @param textToRemove divider string to remove and insert the new line
 */
@BindingAdapter(value = ["textToDivideAndFormat", "dividerTextToRemove"])
fun TextView.setDividedTextWithLineCount(label: String?, textToRemove: String) {
    label.let {
        visibility = View.INVISIBLE
        doOnNextLayout {
            if (lineCount == 2) {
                text = text.toString().replace(textToRemove, "\n")
            }
        }
        text = label
        visibility = View.VISIBLE
    }
}

/**
 * Extension/Binding function for turning a boolean into text gravity
 *
 * @param isCenter = nullable boolean, if false or null the text gravity will not be centered
 */
@BindingAdapter("gravityCenter")
fun TextView.setGravityCenter(isCenter: Boolean) {
    gravity = if (isCenter) {
        Gravity.CENTER
    } else {
        Gravity.START
    }
}

/**
 * Binding function to dynamically set the maxlines attribute dependant
 * on the [fontScale]
 *
 * @param maxLines - desired maxlines
 * @param fontScale - fontscale threshold to change to [scaledMaxlines]
 * @param scaledMaxlines - new max line value to use based on [fontScale]
 */
@BindingAdapter("maxLines", "fontScale", "scaledMaxlines")
fun TextView.setMaxLinesByScale(maxLines: Int, fontScale: Float, scaledMaxlines: Int) {
    val scale = resources.configuration.fontScale

    this.maxLines = when {
        maxLines <= 0 -> 1
        scale >= fontScale && maxLines > 1 -> scaledMaxlines
        else -> maxLines
    }
}

/**
 * Extension function that sets the background drawable for TextView
 *
 * @param bgDrawableResId icon resource ID
 */
@BindingAdapter("backgroundDrawable")
fun TextView.setBackgroundDrawable(@DrawableRes bgDrawableResId: Int) {
    try {
        if (bgDrawableResId != Resources.ID_NULL) {
            val drawable = ContextCompat.getDrawable(context, bgDrawableResId)
            drawable?.let {
                it.setBounds(0, 0, textSize.toInt(), textSize.toInt())
                this.background = it
            }
        }
    } catch (exception: Exception) {
        TLogger.d("_TextView", exception.localizedMessage)
    }
}

@BindingAdapter("textSizeRes")
fun TextView.setTextSizeRes(@DimenRes dimenRes: Int?) {
    if (dimenRes == null || dimenRes == 0) return

    runCatching {
        context.resources.getDimension(dimenRes)
    }.onSuccess {
        setAutoSizeTextTypeWithDefaults(AUTO_SIZE_TEXT_TYPE_NONE)
        setTextSize(TypedValue.COMPLEX_UNIT_PX, it)
    }
}
