package com.marriott.mrt.bonvoy_components.composables

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.toUpperCase
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyStaticTextStyles
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.brandColorOverrides
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.brand.brandColor

/**
 * Custom Text composable that can handle Marriott text styles.
 *
 * Special cases:
 * - Passing in any size other than SMALL when type is PRICE, will use the textPriceActive style
 * - Passing in any size other than SMALL when type is PRICE_CURRENCY, will use the textPriceCurrencyActive style
 * - Passing in any size other than SMALL when type is PRICE_CURRENCY_CN, will use the textPriceCurrencyActiveCN style
 * - [Text.Type.ERROR], [Text.Type.WARNING], and [Text.Type.PRICE_SAVINGS] DO NOT support [Text.ColorType.INVERSE] and [Text.ColorType.ALTERNATE]
 * - [Text.Type.OVERLINE], [Text.Type.FORM_HINT], [Text.Type.FORM_LABEL], and [Text.Type.LABEL] use the alternative colors by default and the default colors when [Text.ColorType.ALTERNATE] is used.
 *
 * @param text - string resource id of the text to be displayed
 * @param type - the [Text.Type] to be used
 * @param textSize - the [Text.Size] of the font
 * @param modifier - the Modifier to be applied to this layout node
 * @param colorType - determines the color of the text. [Text.ColorType.ALTERNATE] will use the alternative colors, [Text.ColorType.INVERSE] will switch light and dark colors.
 * @param textAlign - the alignment of the text within the lines of the paragraph. See [TextStyle.textAlign]
 * @param autoSizeTextConstraint - uses AutoSizeText if not null
 * @param maxLines - An optional maximum number of lines for the text to span, wrapping if
 *  necessary. If the text exceeds the given number of lines, it will be truncated according to
 *  [overflow] and [softWrap]. It is required that 1 <= [minLines] <= [maxLines].
 * @param overflow how visual overflow should be handled.
 * @param textDecoration the decorations to paint on the text (e.g., an underline).
 *  See [TextStyle.textDecoration].
 * @param inlineEndIcon optional composable to append to the end of the text (not the Text layout)
 */
@Composable
fun Text(
        @StringRes text: Int,
        type: Text.Type,
        textSize: Text.Size,
        modifier: Modifier = Modifier,
        colorType: Text.ColorType = Text.ColorType.DEFAULT,
        textAlign: TextAlign? = null,
        autoSizeTextConstraint: AutoSizeTextConstraint? = null,
        maxLines: Int = Int.MAX_VALUE,
        minLines: Int = 1,
        overflow: TextOverflow = TextOverflow.Clip,
        textDecoration: TextDecoration? = null,
        brandCode: String? = null,
        shadow: Shadow? = null,
        onTextLayout: ((TextLayoutResult) -> Unit)? = null,
        inlineEndIcon: @Composable (() -> Unit)? = null
) {
    Text(
            text = AnnotatedString(stringResource(text)),
            type = type,
            textSize = textSize,
            modifier = modifier,
            colorType = colorType,
            textAlign = textAlign,
            autoSizeTextConstraint = autoSizeTextConstraint,
            maxLines = maxLines,
            minLines = minLines,
            overflow = overflow,
            textDecoration = textDecoration,
            brandCode = brandCode,
            shadow = shadow,
            onTextLayout = onTextLayout,
            inlineEndIcon = inlineEndIcon

    )
}

/**
 * Custom Text composable that can handle Marriott text styles.
 *
 * Special cases:
 * - Passing in any size other than SMALL when type is PRICE, will use the textPriceActive style
 * - Passing in any size other than SMALL when type is PRICE_CURRENCY, will use the textPriceCurrencyActive style
 * - Passing in any size other than SMALL when type is PRICE_CURRENCY_CN, will use the textPriceCurrencyActiveCN style
 * - [Text.Type.ERROR], [Text.Type.WARNING], and [Text.Type.PRICE_SAVINGS] DO NOT support [Text.ColorType.INVERSE] and [Text.ColorType.ALTERNATE]
 * - [Text.Type.OVERLINE], [Text.Type.FORM_HINT], [Text.Type.FORM_LABEL], and [Text.Type.LABEL] use the alternative colors by default and the default colors when [Text.ColorType.ALTERNATE] is used.
 *
 * @param text - the text to be displayed
 * @param type - the [Text.Type] to be used
 * @param textSize - the [Text.Size] of the font
 * @param modifier - the Modifier to be applied to this layout node
 * @param colorType - determines the color of the text. [Text.ColorType.ALTERNATE] will use the alternative colors, [Text.ColorType.INVERSE] will switch light and dark colors.
 * @param textAlign - the alignment of the text within the lines of the paragraph. See [TextStyle.textAlign]
 * @param autoSizeTextConstraint - uses AutoSizeText if not null
 * @param maxLines - An optional maximum number of lines for the text to span, wrapping if
 *  necessary. If the text exceeds the given number of lines, it will be truncated according to
 *  [overflow] and [softWrap]. It is required that 1 <= [minLines] <= [maxLines].
 * @param overflow how visual overflow should be handled.
 * @param textDecoration the decorations to paint on the text (e.g., an underline).
 *  See [TextStyle.textDecoration].
 * @param inlineEndIcon optional composable to append to the end of the text (not the Text layout)
 */
@Composable
fun Text(
        text: String,
        type: Text.Type,
        textSize: Text.Size,
        modifier: Modifier = Modifier,
        colorType: Text.ColorType = Text.ColorType.DEFAULT,
        textAlign: TextAlign? = null,
        autoSizeTextConstraint: AutoSizeTextConstraint? = null,
        maxLines: Int = Int.MAX_VALUE,
        minLines: Int = 1,
        overflow: TextOverflow = TextOverflow.Clip,
        textDecoration: TextDecoration? = null,
        brandCode: String? = null,
        inlineEndIcon: @Composable (() -> Unit)? = null,
        shadow: Shadow? = null,
        onTextLayout: ((TextLayoutResult) -> Unit)? = null
) {
    Text(
            text = AnnotatedString(text),
            type = type,
            textSize = textSize,
            modifier = modifier,
            colorType = colorType,
            textAlign = textAlign,
            autoSizeTextConstraint = autoSizeTextConstraint,
            maxLines = maxLines,
            minLines = minLines,
            overflow = overflow,
            textDecoration = textDecoration,
            brandCode = brandCode,
            inlineEndIcon = inlineEndIcon,
            shadow = shadow,
            onTextLayout = onTextLayout
    )
}

/**
 * Custom Text composable that can handle Marriott text styles.
 *
 * Special cases:
 * - Passing in any size other than SMALL when type is PRICE, will use the textPriceActive style
 * - Passing in any size other than SMALL when type is PRICE_CURRENCY, will use the textPriceCurrencyActive style
 * - Passing in any size other than SMALL when type is PRICE_CURRENCY_CN, will use the textPriceCurrencyActiveCN style
 * - [Text.Type.ERROR], [Text.Type.WARNING], and [Text.Type.PRICE_SAVINGS] DO NOT support [Text.ColorType.INVERSE] and [Text.ColorType.ALTERNATE]
 * - [Text.Type.OVERLINE], [Text.Type.FORM_HINT], [Text.Type.FORM_LABEL], and [Text.Type.LABEL] use the alternative colors by default and the default colors when [Text.ColorType.ALTERNATE] is used.
 *
 * @param text - the text to be displayed
 * @param type - the [Text.Type] to be used
 * @param textSize - the [Text.Size] of the font
 * @param modifier - the Modifier to be applied to this layout node
 * @param colorType - determines the color of the text. [Text.ColorType.ALTERNATE] will use the alternative colors, [Text.ColorType.INVERSE] will switch light and dark colors.
 * @param textAlign - the alignment of the text within the lines of the paragraph. See [TextStyle.textAlign]
 * @param autoSizeTextConstraint - uses AutoSizeText if not null
 * @param maxLines - An optional maximum number of lines for the text to span, wrapping if
 *  necessary. If the text exceeds the given number of lines, it will be truncated according to
 *  [overflow] and [softWrap]. It is required that 1 <= [minLines] <= [maxLines].
 * @param overflow how visual overflow should be handled.
 * @param textDecoration the decorations to paint on the text (e.g., an underline).
 *  See [TextStyle.textDecoration].
 * @param inlineEndIcon optional composable to append to the end of the text (not the Text layout)
 */
@Composable
fun Text(
        text: AnnotatedString,
        type: Text.Type,
        textSize: Text.Size,
        modifier: Modifier = Modifier,
        colorType: Text.ColorType = Text.ColorType.DEFAULT,
        textAlign: TextAlign? = null,
        autoSizeTextConstraint: AutoSizeTextConstraint? = null,
        maxLines: Int = Int.MAX_VALUE,
        minLines: Int = 1,
        overflow: TextOverflow = TextOverflow.Clip,
        textDecoration: TextDecoration? = null,
        brandCode: String? = null,
        inlineEndIcon: @Composable (() -> Unit)? = null,
        shadow: Shadow? = null,
        onTextLayout: ((TextLayoutResult) -> Unit)? = null
) {
    var finalText = if (type == Text.Type.OVERLINE) {
        text.toUpperCase()
    } else {
        text
    }

    @Composable
    fun createText(style: TextStyle) {
        val adjustedStyle = shadow?.let {
            style.copy(shadow = it)
        } ?: style
        val inlineContent = mutableMapOf<String, InlineTextContent>()
        inlineEndIcon?.let {
            inlineContent.put("endIcon",
                              InlineTextContent(
                                      Placeholder(
                                              adjustedStyle.fontSize, adjustedStyle.fontSize,
                                              placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                                      )
                              ) {
                                  inlineEndIcon()
                              })
            finalText = buildAnnotatedString {
                append(finalText)
                append(" ")
                appendInlineContent("endIcon", "[icon]")
            }
        }

        if (autoSizeTextConstraint != null) {
            AutoSizeText(
                    finalText, modifier, style = adjustedStyle, maxLines = maxLines,
                    constraint = autoSizeTextConstraint,
                    overflow = overflow,
                    textDecoration = textDecoration,
                    onTextLayout = onTextLayout ?: {},
                    inlineContent = inlineContent
            )
        } else {
            androidx.compose.material3.Text(
                    finalText,
                    modifier,
                    style = adjustedStyle,
                    maxLines = maxLines,
                    minLines = minLines,
                    overflow = overflow,
                    textDecoration = textDecoration,
                    textAlign = textAlign,
                    onTextLayout = onTextLayout ?: {},
                    inlineContent = inlineContent
            )
        }
    }

    val color = brandCode?.let { BonvoyTheme.brandColor(it).textLink } ?: brandColorOverrides.text
    ?: if (type == Text.Type.ERROR) {
        if (BonvoyTheme.darkTheme) {
            StaticBonvoyColors.error_text_dark
        } else {
            StaticBonvoyColors.error_text_light
        }
    } else if (type == Text.Type.WARNING) {
        if (BonvoyTheme.darkTheme) {
            StaticBonvoyColors.attention_text_dark
        } else {
            StaticBonvoyColors.attention_text_dark
        }
    } else if (type == Text.Type.PRICE_SAVINGS) {
        if (BonvoyTheme.darkTheme) {
            StaticBonvoyColors.success_text_dark
        } else {
            StaticBonvoyColors.success_text_dark
        }
    } else if (type == Text.Type.LABEL_OVERLAY) {
        if (BonvoyTheme.darkTheme) {
            StaticBonvoyColors.default_text_light
        } else {
            StaticBonvoyColors.default_text_dark
        }
    } else if (type in listOf(
                Text.Type.OVERLINE, Text.Type.FORM_HINT, Text.Type.FORM_LABEL, Text.Type.LABEL
        )
    ) {
        when (colorType) {
            Text.ColorType.DEFAULT -> colors.alternateText

            Text.ColorType.ALTERNATE -> colors.defaultText

            Text.ColorType.INVERSE -> if (BonvoyTheme.darkTheme) {
                StaticBonvoyColors.alternate_text_light
            } else {
                StaticBonvoyColors.alternate_text_dark
            }

            is Text.ColorType.CUSTOM -> colorType.color
        }
    } else {
        when (colorType) {
            Text.ColorType.DEFAULT -> colors.defaultText

            Text.ColorType.ALTERNATE -> colors.alternateText

            Text.ColorType.INVERSE -> if (BonvoyTheme.darkTheme) {
                StaticBonvoyColors.default_text_light
            } else {
                StaticBonvoyColors.default_text_dark
            }

            is Text.ColorType.CUSTOM -> colorType.color
        }
    }

    return when (type) {
        Text.Type.TITLE -> when (textSize) {
            Text.Size.SMALL -> createText(BonvoyStaticTextStyles.textTitleSmall(color))
            else -> throw UnsupportedOperationException()
        }

        Text.Type.SUB_TITLE -> when (textSize) {
            Text.Size.SMALL -> createText(BonvoyStaticTextStyles.textSubTitleSmall(color))
            Text.Size.MEDIUM -> createText(BonvoyStaticTextStyles.textSubTitleMedium(color))
            Text.Size.LARGE -> createText(BonvoyStaticTextStyles.textSubTitleLarge(color))
            Text.Size.X_LARGE -> createText(BonvoyStaticTextStyles.textSubTitleXLarge(color))
            else -> throw UnsupportedOperationException()
        }

        Text.Type.BODY -> when (textSize) {
            Text.Size.XX_SMALL -> createText(BonvoyStaticTextStyles.textBodyXXSmall(color))
            Text.Size.X_SMALL -> createText(BonvoyStaticTextStyles.textBodyXSmall(color))
            Text.Size.SMALL -> createText(BonvoyStaticTextStyles.textBodySmall(color))
            Text.Size.MEDIUM -> createText(BonvoyStaticTextStyles.textBodyMedium(color))
            Text.Size.LARGE -> createText(BonvoyStaticTextStyles.textBodyLarge(color))
            else -> throw UnsupportedOperationException()
        }

        Text.Type.LABEL -> when (textSize) {
            Text.Size.X_SMALL -> createText(BonvoyStaticTextStyles.textLabelXSmall(color))
            Text.Size.SMALL -> createText(BonvoyStaticTextStyles.textLabelSmall(color))
            else -> throw UnsupportedOperationException()
        }

        Text.Type.FORM_LABEL -> createText(BonvoyStaticTextStyles.textFormLabel(color))
        Text.Type.FORM_INPUT -> when (textSize) {
            Text.Size.LARGE -> createText(BonvoyStaticTextStyles.textFormInputLarge(color))
            Text.Size.X_LARGE -> createText(BonvoyStaticTextStyles.textFormInputXLarge(color))
            else -> throw UnsupportedOperationException()
        }

        Text.Type.FORM_HINT -> when (textSize) {
            Text.Size.LARGE -> createText(BonvoyStaticTextStyles.textFormHintLarge(color))
            Text.Size.X_LARGE -> createText(BonvoyStaticTextStyles.textFormHintXLarge(color))
            else -> throw UnsupportedOperationException()
        }

        Text.Type.ERROR -> when (textSize) {
            Text.Size.XX_SMALL -> createText(BonvoyStaticTextStyles.textErrorXXSmall(color))
            Text.Size.X_SMALL -> createText(BonvoyStaticTextStyles.textErrorXSmall(color))
            Text.Size.SMALL -> createText(BonvoyStaticTextStyles.textErrorSmall(color))
            else -> throw UnsupportedOperationException()
        }

        Text.Type.WARNING -> when (textSize) {
            Text.Size.X_SMALL -> createText(BonvoyStaticTextStyles.textWarningXSmall(color))
            Text.Size.SMALL -> createText(BonvoyStaticTextStyles.textWarningSmall(color))
            else -> throw UnsupportedOperationException()
        }

        Text.Type.OVERLINE -> createText(BonvoyStaticTextStyles.textOverline(color))
        Text.Type.BUTTON -> when (textSize) {
            Text.Size.X_SMALL -> createText(BonvoyStaticTextStyles.textButtonXSmall(color))
            Text.Size.SMALL -> createText(BonvoyStaticTextStyles.textButtonSmall(color))
            Text.Size.LARGE -> createText(BonvoyStaticTextStyles.textButtonLarge(color))
            else -> throw UnsupportedOperationException()
        }

        Text.Type.BUTTON_NAV_BAR -> createText(BonvoyStaticTextStyles.textButtonNavBar(color))
        Text.Type.NUMERIC -> when (textSize) {
            Text.Size.SMALL -> createText(BonvoyStaticTextStyles.textNumericSmall(color))
            Text.Size.LARGE -> createText(BonvoyStaticTextStyles.textNumericLarge(color))
            else -> throw UnsupportedOperationException()
        }

        Text.Type.PRICE -> when (textSize) {
            Text.Size.SMALL -> createText(BonvoyStaticTextStyles.textPriceSmall(color))
            else -> createText(BonvoyStaticTextStyles.textPriceActive(color))
        }

        Text.Type.PRICE_CURRENCY -> when (textSize) {
            Text.Size.SMALL -> createText(BonvoyStaticTextStyles.textPriceCurrencySmallEN(color))
            else -> createText(BonvoyStaticTextStyles.textPriceCurrencyActiveEN(color))
        }

        Text.Type.PRICE_CURRENCY_CN -> when (textSize) {
            Text.Size.SMALL -> createText(BonvoyStaticTextStyles.textPriceCurrencySmallCN(color))
            else -> createText(BonvoyStaticTextStyles.textPriceCurrencyActiveCN(color))
        }

        Text.Type.PRICE_SAVINGS -> when (textSize) {
            Text.Size.SMALL -> createText(BonvoyStaticTextStyles.textPriceSavingsSmall(color))
            Text.Size.MEDIUM -> createText(BonvoyStaticTextStyles.textPriceSavingsMedium(color))
            Text.Size.LARGE -> createText(BonvoyStaticTextStyles.textPriceSavingsLarge(color))
            Text.Size.X_LARGE -> createText(BonvoyStaticTextStyles.textPriceSavingsXLarge(color))
            else -> throw UnsupportedOperationException()
        }

        Text.Type.LABEL_OVERLAY -> createText(BonvoyStaticTextStyles.textBodyXSmall())
    }
}

interface Text {
    enum class Type {
        TITLE,
        SUB_TITLE,
        BODY,
        LABEL,
        LABEL_OVERLAY,// unique for Android to support text overlays
        FORM_LABEL,
        FORM_INPUT,
        FORM_HINT,
        ERROR,
        WARNING,
        OVERLINE,
        BUTTON,
        BUTTON_NAV_BAR,
        NUMERIC,
        PRICE,
        PRICE_CURRENCY, // EN
        PRICE_CURRENCY_CN,
        PRICE_SAVINGS
    }

    // If Type is Price, then only SMALL works, and the rest of Size type will be Active
    enum class Size {
        XX_SMALL,
        X_SMALL,
        SMALL,
        MEDIUM,
        LARGE,
        X_LARGE
    }

    sealed class ColorType {
        data object DEFAULT : ColorType()
        data object ALTERNATE : ColorType()
        data object INVERSE : ColorType()
        data class CUSTOM(val color: Color) : ColorType()
    }
}


@Composable
fun LabelOverlay(
        text: String,
        modifier: Modifier = Modifier,
        iconStart: Painter? = null,
        iconContentDescription: String? = null,
        iconPadding: Dp = BonvoyTheme.generalDimens.space_small
) {
    LabelOverlay(
            AnnotatedString(text),
            modifier,
            iconStart,
            iconContentDescription,
            iconPadding
    )
}

@Composable
fun LabelOverlay(
        text: AnnotatedString,
        modifier: Modifier = Modifier,
        iconStart: Painter? = null,
        iconContentDescription: String? = null,
        iconPadding: Dp = BonvoyTheme.generalDimens.space_small
) {
    Row(
            modifier
                .background(
                    StaticBonvoyColors.overlay_solid,
                    RoundedCornerShape(BonvoyTheme.generalDimens.border_radius_m)
                )
                .padding(BonvoyTheme.generalDimens.space_medium),
            verticalAlignment = Alignment.CenterVertically
    ) {
        iconStart?.let {
            Image(
                    it,
                    iconContentDescription,
                    colorFilter = ColorFilter.tint(
                            StaticBonvoyColors.base_20
                    ),
                    modifier = Modifier
                        .padding(end = iconPadding)
                        .size(BonvoyTheme.generalDimens.space_demi_large)
            )
        }
        Text(
                text, type = Text.Type.BODY, textSize = Text.Size.X_SMALL,
                colorType = if (BonvoyTheme.darkTheme) Text.ColorType.DEFAULT else Text.ColorType.INVERSE
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
internal fun TextPreviewDark() {
    TextPreviewLight()
}

@Preview
@Composable
internal fun TextPreviewLight() {
    BonvoyTheme {
        Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = colors.contentBackground)
                    .verticalScroll(rememberScrollState())
        ) {
            TextPreview()
        }
    }
}

@Composable
internal fun TextPreview() {
    Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
    ) {
        Text("Title Small", Text.Type.TITLE, Text.Size.SMALL)
        Text("SubTitle Small", Text.Type.SUB_TITLE, Text.Size.SMALL)
        Text(
                "SubTitle Small Alternate", Text.Type.SUB_TITLE, Text.Size.SMALL,
                colorType = Text.ColorType.ALTERNATE
        )
        Text("SubTitle Medium", Text.Type.SUB_TITLE, Text.Size.MEDIUM)
        Text(
                "SubTitle Medium Alternate", Text.Type.SUB_TITLE, Text.Size.MEDIUM,
                colorType = Text.ColorType.ALTERNATE
        )
        Text("SubTitle Large", Text.Type.SUB_TITLE, Text.Size.LARGE)
        Text(
                "SubTitle Large Alternate", Text.Type.SUB_TITLE, Text.Size.LARGE,
                colorType = Text.ColorType.ALTERNATE
        )
        Text("SubTitle XLarge", Text.Type.SUB_TITLE, Text.Size.X_LARGE)
        Text(
                "SubTitle XLarge Alternate", Text.Type.SUB_TITLE, Text.Size.X_LARGE,
                colorType = Text.ColorType.ALTERNATE
        )
        Text("Body XSmall", Text.Type.BODY, Text.Size.X_SMALL, inlineEndIcon = { Icon(painterResource(
                id = R.drawable.ic_alert), null, tint = colors.iconAction)
        })
        Text(
                "Body XSmall Alternate", Text.Type.BODY, Text.Size.X_SMALL,
                colorType = Text.ColorType.ALTERNATE
        )
        Text("Body Small", Text.Type.BODY, Text.Size.SMALL)
        Text(
                "Body Small Alternate", Text.Type.BODY, Text.Size.SMALL,
                colorType = Text.ColorType.ALTERNATE
        )
        Text("Body Medium", Text.Type.BODY, Text.Size.MEDIUM)
        Text(
                "Body Medium Alternate", Text.Type.BODY, Text.Size.MEDIUM,
                colorType = Text.ColorType.ALTERNATE
        )
        Text("Body Large", Text.Type.BODY, Text.Size.LARGE)
        Text(
                "Body Large Alternate", Text.Type.BODY, Text.Size.LARGE,
                colorType = Text.ColorType.ALTERNATE
        )
        Text("Label XSmall", Text.Type.LABEL, Text.Size.X_SMALL)
        Text(
                "Label XSmall Alternate", Text.Type.LABEL, Text.Size.X_SMALL,
                colorType = Text.ColorType.ALTERNATE
        )
        Text("Label Small", Text.Type.LABEL, Text.Size.SMALL)
        Text(
                "Label Small Alternate", Text.Type.LABEL, Text.Size.SMALL,
                colorType = Text.ColorType.ALTERNATE
        )
        Text("Form Label", Text.Type.FORM_LABEL, Text.Size.MEDIUM)
        Text("Form Input Large", Text.Type.FORM_INPUT, Text.Size.LARGE)
        Text("Form Input XLarge", Text.Type.FORM_INPUT, Text.Size.X_LARGE)
        Text("Form Hint Large", Text.Type.FORM_HINT, Text.Size.LARGE)
        Text("Form Hint XLarge", Text.Type.FORM_HINT, Text.Size.X_LARGE)
        Text("Error XSmall", Text.Type.ERROR, Text.Size.X_SMALL)
        Text("Error Small", Text.Type.ERROR, Text.Size.SMALL)
        Text("Warning XSmall", Text.Type.WARNING, Text.Size.X_SMALL)
        Text("Warning Small", Text.Type.WARNING, Text.Size.SMALL)
        Text(
                "Overline Alternate", Text.Type.OVERLINE, Text.Size.MEDIUM,
                colorType = Text.ColorType.ALTERNATE
        )
        Text("Overline", Text.Type.OVERLINE, Text.Size.MEDIUM)
        LabelOverlay("Recently Viewed")
        Text("123", Text.Type.NUMERIC, Text.Size.SMALL)
        Text("123", Text.Type.NUMERIC, Text.Size.LARGE)
        Text("$123.00", Text.Type.PRICE, Text.Size.MEDIUM)
        Text("USD", Text.Type.PRICE_CURRENCY, Text.Size.MEDIUM)
        Text("$123.00", Text.Type.PRICE, Text.Size.SMALL)
        Text("USD", Text.Type.PRICE_CURRENCY, Text.Size.SMALL)
        Text("3晚含税总价", Text.Type.PRICE_CURRENCY_CN, Text.Size.MEDIUM)
        Text("3晚含税总价", Text.Type.PRICE_CURRENCY_CN, Text.Size.SMALL)
        Text("$123.00", Text.Type.PRICE_SAVINGS, Text.Size.SMALL)
        Text("$123.00", Text.Type.PRICE_SAVINGS, Text.Size.MEDIUM)
        Text("$123.00", Text.Type.PRICE_SAVINGS, Text.Size.LARGE)
        Text("$123.00", Text.Type.PRICE_SAVINGS, Text.Size.X_LARGE)
    }
}