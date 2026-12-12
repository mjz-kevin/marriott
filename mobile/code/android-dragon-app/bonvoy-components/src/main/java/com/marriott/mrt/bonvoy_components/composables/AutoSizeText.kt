package com.marriott.mrt.bonvoy_components.composables

import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit

/**
 * An extension of the out of the box [Text] component from Android. The parameters defined here
 * should match in order and functionality with the [Text] parameters. The only addition is the inclusion
 * of the [AutoSizeTextConstraint] parameter which is used to select whether we want to constraint
 * the text by width or height. Default is width.
 *
 * The AutSizeText component should only be used where necessary as it comes with performance costs.
 */
@Composable
fun AutoSizeText(
        text: String,
        modifier: Modifier = Modifier,
        color: Color = Color.Unspecified,
        fontSize: TextUnit = TextUnit.Unspecified,
        fontStyle: FontStyle? = null,
        fontWeight: FontWeight? = null,
        fontFamily: FontFamily? = null,
        letterSpacing: TextUnit = TextUnit.Unspecified,
        textDecoration: TextDecoration? = null,
        textAlign: TextAlign? = null,
        lineHeight: TextUnit = TextUnit.Unspecified,
        overflow: TextOverflow = TextOverflow.Clip,
        softWrap: Boolean = true,
        maxLines: Int = Int.MAX_VALUE,
        minLines: Int = 1,
        inlineContent: Map<String, InlineTextContent> = mapOf(),
        onTextLayout: (TextLayoutResult) -> Unit = {},
        style: TextStyle = LocalTextStyle.current,
        constraint: AutoSizeTextConstraint = AutoSizeTextConstraint.Width(),
) {
    AutoSizeText(
            text = AnnotatedString(text),
            modifier = modifier,
            color = color,
            fontSize = fontSize,
            fontStyle = fontStyle,
            fontWeight = fontWeight,
            fontFamily = fontFamily,
            letterSpacing = letterSpacing,
            textDecoration = textDecoration,
            textAlign = textAlign,
            lineHeight = lineHeight,
            overflow = overflow,
            softWrap = softWrap,
            maxLines = maxLines,
            minLines = minLines,
            inlineContent = inlineContent,
            onTextLayout = onTextLayout,
            style = style,
            constraint = constraint
    )
}

/**
 * An extension of the out of the box [Text] component from Android. The parameters defined here
 * should match in order and functionality with the [Text] parameters. The only addition is the inclusion
 * of the [AutoSizeTextConstraint] parameter which is used to select whether we want to constraint
 * the text by width or height. Default is width.
 *
 * The AutSizeText component should only be used where necessary as it comes with performance costs.
 *
 * Note, this is the same as the other AutoSizeText function above but with an annotated String instead of a string for text.
 */
@Composable
fun AutoSizeText(
        text: AnnotatedString,
        modifier: Modifier = Modifier,
        color: Color = Color.Unspecified,
        fontSize: TextUnit = TextUnit.Unspecified,
        fontStyle: FontStyle? = null,
        fontWeight: FontWeight? = null,
        fontFamily: FontFamily? = null,
        letterSpacing: TextUnit = TextUnit.Unspecified,
        textDecoration: TextDecoration? = null,
        textAlign: TextAlign? = null,
        lineHeight: TextUnit = TextUnit.Unspecified,
        overflow: TextOverflow = TextOverflow.Clip,
        softWrap: Boolean = true,
        maxLines: Int = Int.MAX_VALUE,
        minLines: Int = 1,
        inlineContent: Map<String, InlineTextContent> = mapOf(),
        onTextLayout: (TextLayoutResult) -> Unit = {},
        style: TextStyle = LocalTextStyle.current,
        constraint: AutoSizeTextConstraint = AutoSizeTextConstraint.Width(),
) {
    /**
     * If we are constraining by the width then the softwrap must be off. If by height, we can use
     * what is provided by the caller.
     */
    val _softWrap = if (constraint is AutoSizeTextConstraint.Width) {
        false
    } else {
        softWrap
    }

    /**
     * We will use the font either from the caller if provided, otherwise use the font size from the Style.
     */
    var scaledFontSize by remember {
        mutableStateOf(
                //if a custom font size is defined lets be to to take that into account
                if (fontSize != TextUnit.Unspecified) {
                    fontSize
                } else {
                    style.fontSize
                }
        )
    }

    /**
     * When this becomes ready to draw, it will show up on the screen via the draw content function in the
     * drawWithContent modifier.
     */
    var readyToDraw by remember { mutableStateOf(false) }

    Text(
            modifier = modifier.drawWithContent {
                if (readyToDraw) drawContent()
            },
            text = text,
            color = color,
            fontSize = scaledFontSize,
            fontStyle = fontStyle,
            fontWeight = fontWeight,
            fontFamily = fontFamily,
            letterSpacing = letterSpacing,
            textDecoration = textDecoration,
            textAlign = textAlign,
            lineHeight = lineHeight,
            overflow = overflow,
            softWrap = _softWrap,
            maxLines = maxLines,
            minLines = minLines,
            inlineContent = inlineContent,
            style = style,
            onTextLayout = { result ->
                fun constrain() {
                    //reduce by 10% at a time until a size is reached or the min size is found.
                    val reducedSize = scaledFontSize * 0.9f
                    if (constraint.min != TextUnit.Unspecified && reducedSize <= constraint.min) {
                        scaledFontSize = constraint.min
                        readyToDraw = true
                    } else {
                        scaledFontSize = reducedSize
                    }
                }

                //Check if we are overflowing on height or width depending on constraint.
                when (constraint) {
                    is AutoSizeTextConstraint.Height -> {
                        if (result.didOverflowHeight) {
                            constrain()
                        } else {
                            readyToDraw = true
                        }
                    }

                    is AutoSizeTextConstraint.Width -> {
                        if (result.didOverflowWidth) {
                            constrain()
                        } else {
                            readyToDraw = true
                        }
                    }
                }

                /**
                 * Upon Text being ready to layout call any textLayout functions provided by
                 * upper caller.
                 */
                if (readyToDraw) {
                    onTextLayout(result)
                }
            }
    )
}

/**
 * Size Constraint for the [AutoSizeTextConstraint]. This tells the AutoTextSize component to determine
 * whether it should prioritize height or width when re-sizing its content.
 *
 * @param min - defines the min size the text can be. If unspecified it will shrink until it fits.
 */
sealed class AutoSizeTextConstraint(open val min: TextUnit = TextUnit.Unspecified) {

    /**
     * Primarily works with a max line of 1.  Text will be scaled to fit the width without regard to the height.
     */
    data class Width(override val min: TextUnit = TextUnit.Unspecified) : AutoSizeTextConstraint(min)

    /**
     * Can be used in combo with Max Lines or Max height on a view. This is handy if
     * you want to constrain to a number of lines and want to shrink to that or if you have
     * a defined gap/height to fill that your text can fill but not exceed.
     */
    data class Height(override val min: TextUnit = TextUnit.Unspecified) : AutoSizeTextConstraint(min)
}
