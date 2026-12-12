package com.marriott.mrt.bonvoy_components.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.em
import com.marriott.mrt.bonvoy_components.R

/**
 * General Font Family to be used globally.
 */
val bonvoyFontFamily = FontFamily(
        Font(R.font.swiss721bt_regular, FontWeight.Normal),
        Font(R.font.swiss721bt_medium, FontWeight.Medium),
        Font(R.font.swiss721bt_bold_condensed, FontWeight.Bold),
)

val bonvoyFontFamilyCn = FontFamily(
        Font(R.font.notosans_sc_regular, FontWeight.Normal),
        Font(R.font.notosans_sc_medium, FontWeight.Medium)
)

private val defaultColorLight = StaticBonvoyColors.default_text_light
private val alternateColorLight = StaticBonvoyColors.alternate_text_light
private val defaultColorDark = StaticBonvoyColors.default_text_dark
private val alternateColorDark = StaticBonvoyColors.alternate_text_dark

@Immutable
data class BonvoyTextStyles(
        val textTitleSmall: TextStyle = BonvoyStaticTextStyles.textTitleSmall(),
        val textSubTitleSmall: TextStyle = BonvoyStaticTextStyles.textSubTitleSmall(),
        val textSubTitleSmallAlt: TextStyle = BonvoyStaticTextStyles.textSubTitleSmall(alternateColorLight),
        val textSubTitleMedium: TextStyle = BonvoyStaticTextStyles.textSubTitleMedium(),
        val textSubTitleMediumAlt: TextStyle = BonvoyStaticTextStyles.textSubTitleMedium(alternateColorLight),
        val textSubTitleLarge: TextStyle = BonvoyStaticTextStyles.textSubTitleLarge(),
        val textSubtitleLargeAlt: TextStyle = BonvoyStaticTextStyles.textSubTitleLarge(alternateColorLight),
        val textSubTitleXLarge: TextStyle = BonvoyStaticTextStyles.textSubTitleXLarge(),
        val textSubTitleXLargeAlt: TextStyle = BonvoyStaticTextStyles.textSubTitleXLarge(alternateColorLight),
        val textBodyXSmall: TextStyle = BonvoyStaticTextStyles.textBodyXSmall(),
        val textBodyXSmallAlt: TextStyle = BonvoyStaticTextStyles.textBodyXSmall(alternateColorLight),
        val textBodyXSmallInverse: TextStyle = BonvoyStaticTextStyles.textBodyXSmall(defaultColorDark),
        val textBodySmall: TextStyle = BonvoyStaticTextStyles.textBodySmall(),
        val textBodySmallAlt: TextStyle = BonvoyStaticTextStyles.textBodySmall(alternateColorLight),
        val textBodyMedium: TextStyle = BonvoyStaticTextStyles.textBodyMedium(),
        val textBodyMediumAlt: TextStyle = BonvoyStaticTextStyles.textBodyMedium(alternateColorLight),
        val textBodyLarge: TextStyle = BonvoyStaticTextStyles.textBodyLarge(),
        val textBodyLargeAlt: TextStyle = BonvoyStaticTextStyles.textBodyLarge(alternateColorLight),
        val textLabelXSmall: TextStyle = BonvoyStaticTextStyles.textLabelXSmall(),
        val textLabelXSmallAlt: TextStyle = BonvoyStaticTextStyles.textLabelXSmall(defaultColorLight),
        val textLabelSmall: TextStyle = BonvoyStaticTextStyles.textLabelSmall(),
        val textLabelSmallAlt: TextStyle = BonvoyStaticTextStyles.textLabelSmall(defaultColorLight),
        val textFormLabel: TextStyle = BonvoyStaticTextStyles.textFormLabel(),
        val textFormInputLarge: TextStyle = BonvoyStaticTextStyles.textFormInputLarge(),
        val textFormInputXLarge: TextStyle = BonvoyStaticTextStyles.textFormInputXLarge(),
        val textFormHintLarge: TextStyle = BonvoyStaticTextStyles.textFormHintLarge(),
        val textFormHintXLarge: TextStyle = BonvoyStaticTextStyles.textFormHintXLarge(),
        val textErrorXSmall: TextStyle = BonvoyStaticTextStyles.textErrorXSmall(),
        val textErrorSmall: TextStyle = BonvoyStaticTextStyles.textErrorSmall(),
        val textWarningXSmall: TextStyle = BonvoyStaticTextStyles.textWarningXSmall(),
        val textWarningSmall: TextStyle = BonvoyStaticTextStyles.textWarningSmall(),
        val textOverLine: TextStyle = BonvoyStaticTextStyles.textOverline(),
        val textOverLineAlt: TextStyle = BonvoyStaticTextStyles.textOverline(alternateColorLight),
        val textButtonXSmall: TextStyle = BonvoyStaticTextStyles.textButtonXSmall(),
        val textButtonXSmallAlt: TextStyle = BonvoyStaticTextStyles.textButtonXSmall(alternateColorLight),
        val textButtonXSmallInverse: TextStyle = BonvoyStaticTextStyles.textButtonXSmall(defaultColorDark),
        val textButtonSmall: TextStyle = BonvoyStaticTextStyles.textButtonSmall(),
        val textButtonSmallAlt: TextStyle = BonvoyStaticTextStyles.textButtonSmall(alternateColorLight),
        val textButtonSmallInverse: TextStyle = BonvoyStaticTextStyles.textButtonSmall(defaultColorDark),
        val textButtonLarge: TextStyle = BonvoyStaticTextStyles.textButtonLarge(),
        val textButtonLargeInverse: TextStyle = BonvoyStaticTextStyles.textButtonLarge(defaultColorDark),
        val textNumericSmall: TextStyle = BonvoyStaticTextStyles.textNumericSmall(),
        val textNumericBold: TextStyle = BonvoyStaticTextStyles.textNumericMediumBold(),
        val textNumericLarge: TextStyle = BonvoyStaticTextStyles.textNumericLarge(),
        val textPriceActive: TextStyle = BonvoyStaticTextStyles.textPriceActive(),
        val textPriceSmall: TextStyle = BonvoyStaticTextStyles.textPriceSmall(),
        val textPriceCurrencyActiveEN: TextStyle = BonvoyStaticTextStyles.textPriceCurrencyActiveEN(),
        val textPriceCurrencySmallEN: TextStyle = BonvoyStaticTextStyles.textPriceCurrencySmallEN(),
        val textPriceSavingMedium: TextStyle = BonvoyStaticTextStyles.textPriceSavingsMedium(),
        val textPriceSavingLarge: TextStyle = BonvoyStaticTextStyles.textPriceSavingsLarge(),
        val textPriceSavingXLarge: TextStyle = BonvoyStaticTextStyles.textPriceSavingsXLarge()
)

internal val BONVOY_TEXT_LIGHT by lazy { BonvoyTextStyles() }

internal val BONVOY_TEXT_DARK by lazy {
    BonvoyTextStyles(
            textTitleSmall = BonvoyStaticTextStyles.textTitleSmall(defaultColorDark),
            textSubTitleSmall = BonvoyStaticTextStyles.textSubTitleSmall(defaultColorDark),
            textSubTitleSmallAlt = BonvoyStaticTextStyles.textSubTitleSmall(alternateColorDark),
            textSubTitleMedium = BonvoyStaticTextStyles.textSubTitleMedium(defaultColorDark),
            textSubTitleMediumAlt = BonvoyStaticTextStyles.textSubTitleMedium(alternateColorDark),
            textSubTitleLarge = BonvoyStaticTextStyles.textSubTitleLarge(defaultColorDark),
            textSubtitleLargeAlt = BonvoyStaticTextStyles.textSubTitleLarge(alternateColorDark),
            textSubTitleXLarge = BonvoyStaticTextStyles.textSubTitleXLarge(defaultColorDark),
            textSubTitleXLargeAlt = BonvoyStaticTextStyles.textSubTitleXLarge(alternateColorDark),
            textBodyXSmall = BonvoyStaticTextStyles.textBodyXSmall(defaultColorDark),
            textBodyXSmallAlt = BonvoyStaticTextStyles.textBodyXSmall(alternateColorDark),
            textBodyXSmallInverse = BonvoyStaticTextStyles.textBodyXSmall(),
            textBodySmall = BonvoyStaticTextStyles.textBodySmall(defaultColorDark),
            textBodySmallAlt = BonvoyStaticTextStyles.textBodySmall(alternateColorDark),
            textBodyMedium = BonvoyStaticTextStyles.textBodyMedium(defaultColorDark),
            textBodyMediumAlt = BonvoyStaticTextStyles.textBodyMedium(alternateColorDark),
            textBodyLarge = BonvoyStaticTextStyles.textBodyLarge(defaultColorDark),
            textBodyLargeAlt = BonvoyStaticTextStyles.textBodyLarge(alternateColorDark),
            textLabelXSmall = BonvoyStaticTextStyles.textLabelXSmall(alternateColorDark),
            textLabelXSmallAlt = BonvoyStaticTextStyles.textLabelXSmall(defaultColorDark),
            textLabelSmall = BonvoyStaticTextStyles.textLabelSmall(alternateColorDark),
            textLabelSmallAlt = BonvoyStaticTextStyles.textLabelSmall(defaultColorDark),
            textFormLabel = BonvoyStaticTextStyles.textFormLabel(alternateColorDark),
            textFormInputLarge = BonvoyStaticTextStyles.textFormInputLarge(defaultColorDark),
            textFormInputXLarge = BonvoyStaticTextStyles.textFormInputXLarge(defaultColorDark),
            textFormHintLarge = BonvoyStaticTextStyles.textFormHintLarge(alternateColorDark),
            textFormHintXLarge = BonvoyStaticTextStyles.textFormHintXLarge(alternateColorDark),
            textErrorXSmall = BonvoyStaticTextStyles.textErrorXSmall(StaticBonvoyColors.error_text_dark),
            textErrorSmall = BonvoyStaticTextStyles.textErrorSmall(StaticBonvoyColors.error_text_dark),
            textWarningXSmall = BonvoyStaticTextStyles.textWarningXSmall(StaticBonvoyColors.attention_text_dark),
            textWarningSmall = BonvoyStaticTextStyles.textWarningSmall(StaticBonvoyColors.attention_text_dark),
            textOverLine = BonvoyStaticTextStyles.textOverline(alternateColorDark),
            textOverLineAlt = BonvoyStaticTextStyles.textOverline(alternateColorDark),
            textButtonXSmall = BonvoyStaticTextStyles.textButtonXSmall(defaultColorDark),
            textButtonXSmallAlt = BonvoyStaticTextStyles.textButtonXSmall(alternateColorDark),
            textButtonXSmallInverse = BonvoyStaticTextStyles.textButtonXSmall(),
            textButtonSmall = BonvoyStaticTextStyles.textButtonSmall(defaultColorDark),
            textButtonSmallAlt = BonvoyStaticTextStyles.textButtonSmall(alternateColorDark),
            textButtonSmallInverse = BonvoyStaticTextStyles.textButtonSmall(),
            textButtonLarge = BonvoyStaticTextStyles.textButtonLarge(defaultColorDark),
            textButtonLargeInverse = BonvoyStaticTextStyles.textButtonLarge(),
            textNumericSmall = BonvoyStaticTextStyles.textNumericSmall(defaultColorDark),
            textNumericBold = BonvoyStaticTextStyles.textNumericMediumBold(defaultColorDark),
            textNumericLarge = BonvoyStaticTextStyles.textNumericLarge(defaultColorDark),
            textPriceActive = BonvoyStaticTextStyles.textPriceActive(defaultColorDark),
            textPriceSmall = BonvoyStaticTextStyles.textPriceSmall(defaultColorDark),
            textPriceCurrencyActiveEN = BonvoyStaticTextStyles.textPriceCurrencyActiveEN(defaultColorDark),
            textPriceCurrencySmallEN = BonvoyStaticTextStyles.textPriceCurrencySmallEN(defaultColorDark),
            textPriceSavingMedium = BonvoyStaticTextStyles.textPriceSavingsMedium(StaticBonvoyColors.success_text_dark),
            textPriceSavingLarge = BonvoyStaticTextStyles.textPriceSavingsLarge(StaticBonvoyColors.success_text_dark),
            textPriceSavingXLarge = BonvoyStaticTextStyles.textPriceSavingsXLarge(StaticBonvoyColors.success_text_dark)
    )
}

object BonvoyStaticTextStyles {

    fun textTitleSmall(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_title_small,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Medium,
            lineHeight = StaticTextDimens.LINE_HEIGHT_TITLE_SMALL.em,
    )

    fun textSubTitleSmall(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_subtitle_small,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Medium,
            lineHeight = StaticTextDimens.LINE_HEIGHT_SUBTITLE_SMALL.em,
    )

    fun textSubTitleMedium(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_subtitle_medium,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Medium,
            lineHeight = StaticTextDimens.LINE_HEIGHT_SUBTITLE_MEDIUM.em,
    )

    fun textSubTitleLarge(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_subtitle_large,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Medium,
            lineHeight = StaticTextDimens.LINE_HEIGHT_SUBTITLE_LARGE.em,
    )

    fun textSubTitleXLarge(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_subtitle_x_large,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Medium,
            lineHeight = StaticTextDimens.LINE_HEIGHT_SUBTITLE_X_LARGE.em,
    )

    fun textBodyXXSmall(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_body_xx_small,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Normal,
            lineHeight = StaticTextDimens.LINE_HEIGHT_BODY_XX_SMALL.em,
    )

    fun textBodyXSmall(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_body_x_small,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Normal,
            lineHeight = StaticTextDimens.LINE_HEIGHT_BODY_X_SMALL.em,
    )

    fun textBodySmall(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_body_small,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Normal,
            lineHeight = StaticTextDimens.LINE_HEIGHT_BODY_SMALL.em,
    )

    fun textBodyMedium(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_body_medium,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Normal,
            lineHeight = StaticTextDimens.LINE_HEIGHT_BODY_MEDIUM.em,
    )

    fun textBodyLarge(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_body_large,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Normal,
            lineHeight = StaticTextDimens.LINE_HEIGHT_BODY_LARGE.em,
    )

    fun textLabelXSmall(color: Color = StaticBonvoyColors.alternate_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_label_x_small,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Medium,
            lineHeight = StaticTextDimens.LINE_HEIGHT_LABEL_X_SMALL.em,
    )

    fun textLabelSmall(color: Color = StaticBonvoyColors.alternate_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_label_small,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Medium,
            lineHeight = StaticTextDimens.LINE_HEIGHT_LABEL_SMALL.em,
    )

    fun textFormLabel(color: Color = StaticBonvoyColors.alternate_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_form_label,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Normal,
            lineHeight = StaticTextDimens.LINE_HEIGHT_FORM_LABEL.em,
    )

    fun textFormInputLarge(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_form_input_large,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Normal,
            lineHeight = StaticTextDimens.LINE_HEIGHT_FORM_INPUT_LARGE.em,
    )

    fun textFormInputXLarge(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_form_input_x_large,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Normal,
            lineHeight = StaticTextDimens.LINE_HEIGHT_FORM_INPUT_X_LARGE.em,
    )

    /**
     * Checked with designer, textFormHintLarge removed from figma design for it is the same style as textFormInputLarge.
     * Keep here for back compatibility.
     * See: https://www.figma.com/design/krMl3o9ok1UYZ7ff2vtWhU/GC-System?node-id=1-307&p=f&t=SCpd84txeWHJWYdH-0
     */
    fun textFormHintLarge(color: Color = StaticBonvoyColors.alternate_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_form_hint_large,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Normal,
            lineHeight = StaticTextDimens.LINE_HEIGHT_FORM_HINT_LARGE.em,
    )

    /**
     * Checked with designer, textFormHintXLarge removed from figma design for it is the same style as textFormInputXLarge.
     * Keep here for back compatibility.
     * See: https://www.figma.com/design/krMl3o9ok1UYZ7ff2vtWhU/GC-System?node-id=1-307&p=f&t=SCpd84txeWHJWYdH-0
     */
    fun textFormHintXLarge(color: Color = StaticBonvoyColors.alternate_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_form_hint_x_large,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Normal,
            lineHeight = StaticTextDimens.LINE_HEIGHT_FORM_HINT_X_LARGE.em,
    )

    /**
     * Checked with designer, choose the value below for compatibility.
     */
    @Deprecated("No such token found in Figma design sheet")
    fun textErrorXXSmall(color: Color = StaticBonvoyColors.error_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_error_xx_small,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Normal,
            lineHeight = StaticTextDimens.LINE_HEIGHT_ERROR_XX_SMALL.em,
    )

    fun textErrorXSmall(color: Color = StaticBonvoyColors.error_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_error_x_small,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Normal,
            lineHeight = StaticTextDimens.LINE_HEIGHT_ERROR_X_SMALL.em,
    )

    fun textErrorSmall(color: Color = StaticBonvoyColors.error_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_error_small,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Normal,
            lineHeight = StaticTextDimens.LINE_HEIGHT_ERROR_SMALL.em,
    )

    fun textWarningXSmall(color: Color = StaticBonvoyColors.attention_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_warning_x_small,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Normal,
            lineHeight = StaticTextDimens.LINE_HEIGHT_WARNING_X_SMALL.em,
    )

    fun textWarningSmall(color: Color = StaticBonvoyColors.attention_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_warning_small,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Normal,
            lineHeight = StaticTextDimens.LINE_HEIGHT_WARNING_SMALL.em,
    )

    fun textOverline(color: Color = StaticBonvoyColors.alternate_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_overline,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Medium,
            lineHeight = StaticTextDimens.LINE_HEIGHT_OVERLINE.em,
            letterSpacing = TextUnit(StaticTextDimens.letter_spacing_overline, TextUnitType.Em)
    )

    //"No such token found in Figma design sheet"
    fun textButtonXSmall(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_button_x_small,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Medium,
            lineHeight = StaticTextDimens.LINE_HEIGHT_BUTTON_X_SMALL.em,
    )

    fun textButtonSmall(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_button_small,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Medium,
            lineHeight = StaticTextDimens.LINE_HEIGHT_BUTTON_SMALL.em,
    )

    fun textButtonMedium(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_button_medium,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Medium,
            lineHeight = StaticTextDimens.LINE_HEIGHT_BUTTON_MEDIUM.em,
    )

    fun textButtonLarge(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_button_large,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Medium,
            lineHeight = StaticTextDimens.LINE_HEIGHT_BUTTON_LARGE.em,
    )

    fun textButtonNavBar(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_button_nav_bar,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Medium,
            lineHeight = StaticTextDimens.LINE_HEIGHT_BUTTON_NAV_BAR.em,
    )

    fun textNumericXSmall(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_numeric_x_small,
            fontFamily = bonvoyFontFamily,
            fontWeight = FontWeight.Bold,
    )

    fun textNumericSmall(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_numeric_small,
            fontFamily = bonvoyFontFamily,
            fontWeight = FontWeight.Medium,
            letterSpacing = TextUnit(StaticTextDimens.letter_spacing_numeric_small, TextUnitType.Em),
    )

    fun textNumericMediumBold(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
        color = color,
        fontSize = StaticTextDimens.text_size_numeric_medium,
        fontFamily = bonvoyFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = TextUnit(StaticTextDimens.letter_spacing_numeric_medium, TextUnitType.Em),
    )

    fun textNumericLarge(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_numeric_large,
            fontFamily = bonvoyFontFamily,
            fontWeight = FontWeight.Bold,
            letterSpacing = TextUnit(StaticTextDimens.letter_spacing_numeric_large, TextUnitType.Em),
    )

    fun textPriceActive(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_price_active,
            fontFamily = bonvoyFontFamily,
            fontWeight = FontWeight.Medium,
    )

    fun textPriceSmall(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_price_small,
            fontFamily = bonvoyFontFamily,
            fontWeight = FontWeight.Medium,
    )

    fun textPriceCurrencyActiveEN(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_currency_active_en,
            fontFamily = bonvoyFontFamily,
            fontWeight = FontWeight.Medium,
    )

    fun textPriceCurrencySmallEN(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_currency_small_en,
            fontFamily = bonvoyFontFamily,
            fontWeight = FontWeight.Medium,
    )

    fun textPriceCurrencyActiveCN(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_currency_active_cn,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Medium,
    )

    fun textPriceCurrencySmallCN(color: Color = StaticBonvoyColors.default_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_currency_small_cn,
            fontFamily = bonvoyFontFamilyCn,
            fontWeight = FontWeight.Medium,
    )

    fun textPriceSavingsSmall(color: Color = StaticBonvoyColors.success_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_price_saving_small,
            fontFamily = bonvoyFontFamily,
            fontWeight = FontWeight.Medium,
    )

    fun textPriceSavingsMedium(color: Color = StaticBonvoyColors.success_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_price_saving_medium,
            fontFamily = bonvoyFontFamily,
            fontWeight = FontWeight.Medium,
    )

    fun textPriceSavingsLarge(color: Color = StaticBonvoyColors.success_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_price_saving_large,
            fontFamily = bonvoyFontFamily,
            fontWeight = FontWeight.Medium,
    )

    fun textPriceSavingsXLarge(color: Color = StaticBonvoyColors.success_text_light) = TextStyle(
            color = color,
            fontSize = StaticTextDimens.text_size_price_saving_x_large,
            fontFamily = bonvoyFontFamily,
            fontWeight = FontWeight.Medium,
    )
}
