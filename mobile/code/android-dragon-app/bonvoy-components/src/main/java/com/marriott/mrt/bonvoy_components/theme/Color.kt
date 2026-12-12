package com.marriott.mrt.bonvoy_components.theme

import androidx.compose.ui.graphics.Color

/**
 * Colors found in the Bonvoy Colors are the color roles.
 * Only place colors in this data class if there changes to it when it
 * shifts between light and dark mode.
 *
 * Default Data is light mode.
 */
data class BonvoyColors(
        val baseBackground: Color = StaticBonvoyColors.base_background_light,
        val baseBackgroundInverse: Color = StaticBonvoyColors.base_10,
        val contentBackground: Color = StaticBonvoyColors.content_background_light,
        val contentBackgroundInverse: Color = StaticBonvoyColors.base_10,
        val cardBackground: Color = StaticBonvoyColors.card_background_light,
        val navBackground: Color = StaticBonvoyColors.nav_background_light,
        val headerBackground: Color = StaticBonvoyColors.header_background_light,
        val headerBackgroundInverse: Color = StaticBonvoyColors.base_10,
        val actionBackground: Color = StaticBonvoyColors.action_background_light,
        val actionBackgroundInverse: Color = StaticBonvoyColors.base_20,
        val actionSecondary: Color = StaticBonvoyColors.action_secondary_light,
        val actionTertiary: Color = StaticBonvoyColors.action_tertiary_light,
        val actionDisabled: Color = StaticBonvoyColors.action_disabled_light,
        val actionDisabledAlternate: Color = StaticBonvoyColors.action_disabled_alternate_light,
        val actionButtonGroup: Color = StaticBonvoyColors.action_button_group_light,
        val actionBorder: Color = StaticBonvoyColors.action_border_light,
        val actionBorderInverse: Color = StaticBonvoyColors.base_20,
        val actionBorderDisabled: Color = StaticBonvoyColors.action_border_disabled_light,
        val actionBackgroundMember: Color = StaticBonvoyColors.action_background_member_light,
        val actionBackgroundSilver: Color = StaticBonvoyColors.action_background_silver_light,
        val actionBackgroundGold: Color = StaticBonvoyColors.action_background_gold_light,
        val actionBackgroundPlatinum: Color = StaticBonvoyColors.action_background_platinum_light,
        val actionBackgroundTitanium: Color = StaticBonvoyColors.action_background_titanium_light,
        val actionBackgroundAmbassador: Color = StaticBonvoyColors.action_background_ambassador_light,
        val timePickerBackgroundSolid: Color = baseBackground,
        val messageBackground: Color = StaticBonvoyColors.message_background_light,
        val messageBackgroundError: Color = StaticBonvoyColors.alert_10,
        val brandContent: Color = StaticBonvoyColors.base_20,
        val brandAction: Color = StaticBonvoyColors.brand_action_light,
        val brandActionReverse: Color = StaticBonvoyColors.brand_action_dark,
        val iconDefault: Color = StaticBonvoyColors.icon_default_light,
        val iconDefaultInverse: Color = StaticBonvoyColors.base_20,
        val iconAlt: Color = StaticBonvoyColors.icon_alt_light,
        val iconAltInverse: Color = StaticBonvoyColors.neutral_35,
        val iconDecorative: Color = StaticBonvoyColors.icon_decorative_light,
        val iconDecorativeInverse: Color = StaticBonvoyColors.accent_10,
        val iconAction: Color = StaticBonvoyColors.icon_action_light,
        val iconActionInverse: Color = StaticBonvoyColors.base_20,
        val iconActionReverse: Color = StaticBonvoyColors.icon_action_dark,
        val iconActionAlt: Color = StaticBonvoyColors.icon_action_alt_light,
        val iconActionAltInverse: Color = StaticBonvoyColors.icon_action_alt_inverse,
        val iconActionSuccess: Color = StaticBonvoyColors.icon_action_success_light,
        val iconActionSuccessInverse: Color = StaticBonvoyColors.alert_55,
        val iconDisabled: Color = StaticBonvoyColors.icon_disabled_light,
        val iconDisabledInverse: Color = StaticBonvoyColors.neutral_35,
        val iconBasic: Color = StaticBonvoyColors.icon_basic_light,
        val iconSilver: Color = StaticBonvoyColors.icon_silver_light,
        val iconGold: Color = StaticBonvoyColors.icon_gold_light,
        val iconPlatinum: Color = StaticBonvoyColors.icon_platinum_light,
        val iconTitanium: Color = StaticBonvoyColors.icon_titanium_light,
        val iconAmbassador: Color = StaticBonvoyColors.icon_ambassador_light,
        val separator: Color = StaticBonvoyColors.separator_light,
        val separatorInverse: Color = StaticBonvoyColors.neutral_40,
        val divider: Color = StaticBonvoyColors.divider_light,
        val dividerInverse: Color = StaticBonvoyColors.base_20,
        val dividerAlternate: Color = StaticBonvoyColors.neutral_30,
        val knob: Color = StaticBonvoyColors.knob_light,
        val knobInverse: Color = StaticBonvoyColors.neutral_50,
        val textField: Color = StaticBonvoyColors.text_field_light,
        val textFieldInverse: Color = StaticBonvoyColors.neutral_30,
        val textFieldUnderline: Color = StaticBonvoyColors.alternate_text_light,
        val textFieldUnderlineFocused: Color = StaticBonvoyColors.default_text_light,
        val defaultText: Color = StaticBonvoyColors.default_text_light,
        val defaultTextInverse: Color = StaticBonvoyColors.default_text_inverse,
        val defaultTextReverse: Color = StaticBonvoyColors.default_text_reverse_light,
        val alternateText: Color = StaticBonvoyColors.alternate_text_light,
        val alternateTextInverse: Color = StaticBonvoyColors.alternate_text_inverse,
        val errorText: Color = StaticBonvoyColors.error_text_light,
        val attentionText: Color = StaticBonvoyColors.attention_text_light,
        val attentionTextReverse: Color = StaticBonvoyColors.attention_text_dark,
        val successText: Color = StaticBonvoyColors.success_text_light,
        val navDisabledText: Color = StaticBonvoyColors.nav_disabled_text_light,
        val toastButtonText: Color = StaticBonvoyColors.toast_button_text_light,
        val cardBorderDefault: Color = StaticBonvoyColors.card_border_default_light,
        val borderDefault: Color = StaticBonvoyColors.border_default_light,
        val borderAlternate: Color = StaticBonvoyColors.border_alternate_light,
        val borderFormField: Color = StaticBonvoyColors.border_form_field_light,
        val messageBorderError: Color = StaticBonvoyColors.message_border_error_light,
        val messageBorderWarning: Color = StaticBonvoyColors.message_border_warning_light,
        val tooltipContainer: Color = StaticBonvoyColors.tooltip_container_light,
        val tooltipContainerAlt: Color = StaticBonvoyColors.tooltip_container_light_alt,
        val progressBarGradient: Color = StaticBonvoyColors.progress_bar_gradient_light,
        val shadow01: Color = StaticBonvoyColors.shadow_01_light,
        val shadow02: Color = StaticBonvoyColors.shadow_02_light,
        val shadow03: Color = StaticBonvoyColors.shadow_03,
        val shadow04: Color = StaticBonvoyColors.shadow_04_light,
        val shadow05: Color = StaticBonvoyColors.shadow_05,
        val checkboxUnchecked: Color = StaticBonvoyColors.checkbox_unchecked_light,
        val skeletonBackground: Color = StaticBonvoyColors.skeleton_background_light,
        val skeletonShimmer: Color = StaticBonvoyColors.skeleton_shimmer_light,
        val overlaySolid: Color = StaticBonvoyColors.overlay_solid,
        val overlayBlur: Color = StaticBonvoyColors.overlay_blur,
        val shimmerColor: Color = StaticBonvoyColors.shimmer_color_light,
        val indicatorDefaultColor: Color = StaticBonvoyColors.indicator_default_color_light,
        val indicatorSelectedColor: Color = StaticBonvoyColors.indicator_selected_color_light,
        val indicatorNewItemBackgroundLight: Color = StaticBonvoyColors.indicator_new_item_background_light,
        val defaultBorderColor: Color = StaticBonvoyColors.transparent_10,
        val cnyCalendarPickerBackground: Color = StaticBonvoyColors.transparent,
        val bonvoyWhite: Color = StaticBonvoyColors.bonvoy_white_light,
        val surfaceContainer: Color = StaticBonvoyColors.surface_container_light,
        val accentWhite: Color = StaticBonvoyColors.accent_white_light,
        val accentMediumCoral: Color = StaticBonvoyColors.accent_medium_coral_light,
        val accentGreen: Color = StaticBonvoyColors.accent_green_light,
        val accentBlue: Color = StaticBonvoyColors.accent_blue_light,
        val accentYellow: Color = StaticBonvoyColors.accent_yellow_light,
)

val BONVOY_LIGHT by lazy {
    BonvoyColors()
}

val BONVOY_DARK by lazy {
    BonvoyColors(
            baseBackground = StaticBonvoyColors.base_background_dark,
            baseBackgroundInverse = StaticBonvoyColors.base_10,
            contentBackground = StaticBonvoyColors.content_background_dark,
            contentBackgroundInverse = StaticBonvoyColors.base_10,
            cardBackground = StaticBonvoyColors.card_background_dark,
            navBackground = StaticBonvoyColors.nav_background_dark,
            headerBackground = StaticBonvoyColors.header_background_dark,
            headerBackgroundInverse = StaticBonvoyColors.base_10,
            actionBackground = StaticBonvoyColors.action_background_dark,
            actionBackgroundInverse = StaticBonvoyColors.base_10,
            actionSecondary = StaticBonvoyColors.action_secondary_dark,
            actionTertiary = StaticBonvoyColors.action_tertiary_dark,
            actionDisabled = StaticBonvoyColors.action_disabled_dark,
            actionDisabledAlternate = StaticBonvoyColors.action_disabled_alternate_dark,
            actionButtonGroup = StaticBonvoyColors.action_button_group_dark,
            actionBorder = StaticBonvoyColors.action_border_dark,
            actionBorderDisabled = StaticBonvoyColors.action_border_disabled_dark,
            actionBackgroundMember = StaticBonvoyColors.action_background_member_dark,
            actionBackgroundSilver = StaticBonvoyColors.action_background_silver_dark,
            actionBackgroundGold = StaticBonvoyColors.action_background_gold_dark,
            actionBackgroundPlatinum = StaticBonvoyColors.action_background_platinum_dark,
            actionBackgroundTitanium = StaticBonvoyColors.action_background_titanium_dark,
            actionBackgroundAmbassador = StaticBonvoyColors.action_background_ambassador_dark,
            messageBackground = StaticBonvoyColors.message_background_dark,
            messageBackgroundError = StaticBonvoyColors.alert_10,
            brandContent = StaticBonvoyColors.base_20,
            brandAction = StaticBonvoyColors.brand_action_dark,
            brandActionReverse = StaticBonvoyColors.brand_action_light,
            iconDefault = StaticBonvoyColors.icon_default_dark,
            iconDefaultInverse = StaticBonvoyColors.base_20,
            iconAlt = StaticBonvoyColors.icon_alt_dark,
            iconAltInverse = StaticBonvoyColors.neutral_35,
            iconDecorative = StaticBonvoyColors.icon_decorative_dark,
            iconDecorativeInverse = StaticBonvoyColors.accent_10,
            iconAction = StaticBonvoyColors.icon_action_dark,
            iconActionInverse = StaticBonvoyColors.base_20,
            iconActionReverse = StaticBonvoyColors.icon_action_light,
            iconActionAlt = StaticBonvoyColors.icon_action_alt_dark,
            iconActionAltInverse = StaticBonvoyColors.icon_action_alt_inverse,
            iconActionSuccess = StaticBonvoyColors.icon_action_success_dark,
            iconActionSuccessInverse = StaticBonvoyColors.alert_55,
            iconDisabled = StaticBonvoyColors.icon_disabled_dark,
            iconDisabledInverse = StaticBonvoyColors.neutral_35,
            iconBasic = StaticBonvoyColors.icon_basic_dark,
            iconSilver = StaticBonvoyColors.icon_silver_dark,
            iconGold = StaticBonvoyColors.icon_gold_dark,
            iconPlatinum = StaticBonvoyColors.icon_platinum_dark,
            iconTitanium = StaticBonvoyColors.icon_titanium_dark,
            iconAmbassador = StaticBonvoyColors.icon_ambassador_dark,
            separator = StaticBonvoyColors.separator_dark,
            separatorInverse = StaticBonvoyColors.neutral_40,
            divider = StaticBonvoyColors.divider_dark,
            dividerInverse = StaticBonvoyColors.base_20,
            dividerAlternate = StaticBonvoyColors.neutral_30,
            knob = StaticBonvoyColors.knob_dark,
            knobInverse = StaticBonvoyColors.neutral_50,
            textField = StaticBonvoyColors.text_field_dark,
            textFieldInverse = StaticBonvoyColors.neutral_30,
            textFieldUnderline = StaticBonvoyColors.alternate_text_dark,
            textFieldUnderlineFocused = StaticBonvoyColors.default_text_dark,
            defaultText = StaticBonvoyColors.default_text_dark,
            defaultTextInverse = StaticBonvoyColors.default_text_inverse,
            defaultTextReverse = StaticBonvoyColors.default_text_reverse_dark,
            alternateText = StaticBonvoyColors.alternate_text_dark,
            alternateTextInverse = StaticBonvoyColors.alternate_text_inverse,
            errorText = StaticBonvoyColors.error_text_dark,
            attentionText = StaticBonvoyColors.attention_text_dark,
            attentionTextReverse = StaticBonvoyColors.attention_text_light,
            successText = StaticBonvoyColors.success_text_dark,
            navDisabledText = StaticBonvoyColors.nav_disabled_text_dark,
            toastButtonText = StaticBonvoyColors.toast_button_text_dark,
            cardBorderDefault = StaticBonvoyColors.card_border_default_dark,
            borderDefault = StaticBonvoyColors.border_default_dark,
            borderAlternate = StaticBonvoyColors.border_alternate_dark,
            borderFormField = StaticBonvoyColors.border_form_field_dark,
            messageBorderError = StaticBonvoyColors.message_border_error_dark,
            messageBorderWarning = StaticBonvoyColors.message_border_warning_dark,
            tooltipContainer = StaticBonvoyColors.tooltip_container_dark,
            tooltipContainerAlt = StaticBonvoyColors.tooltip_container_dark,
            progressBarGradient = StaticBonvoyColors.progress_bar_gradient_dark,
            shadow01 = StaticBonvoyColors.shadow_01_dark,
            shadow02 = StaticBonvoyColors.shadow_02_dark,
            shadow03 = StaticBonvoyColors.shadow_03,
            shadow04 = StaticBonvoyColors.shadow_04_dark,
            shadow05 = StaticBonvoyColors.shadow_05,
            checkboxUnchecked = StaticBonvoyColors.checkbox_unchecked_dark,
            skeletonBackground = StaticBonvoyColors.skeleton_background_dark,
            skeletonShimmer = StaticBonvoyColors.skeleton_shimmer_dark,
            overlaySolid = StaticBonvoyColors.overlay_solid_inverse,
            shimmerColor = StaticBonvoyColors.shimmer_color_dark,
            indicatorDefaultColor = StaticBonvoyColors.indicator_default_color_dark,
            indicatorSelectedColor = StaticBonvoyColors.indicator_selected_color_dark,
            indicatorNewItemBackgroundLight = StaticBonvoyColors.indicator_new_item_background_dark,
            defaultBorderColor = StaticBonvoyColors.transparent_10,
            bonvoyWhite = StaticBonvoyColors.bonvoy_white_dark,
            surfaceContainer = StaticBonvoyColors.surface_container_dark,
            accentWhite = StaticBonvoyColors.accent_white_dark,
            accentMediumCoral = StaticBonvoyColors.accent_medium_coral_dark,
            accentGreen = StaticBonvoyColors.accent_green_dark,
            accentBlue = StaticBonvoyColors.accent_blue_dark,
            accentYellow = StaticBonvoyColors.accent_yellow_dark,
    )
}

/**
 * Bonvoy colors that are static. Place colors here when you are
 * defining the raw color resource or don't want the color associate
 * with the definition to shift between light and dark mode.
 *
 * Often times colors placed here are used as references in the data class colors.
 */
object StaticBonvoyColors {
    val base_10 = Color(0xFF1C1C1C)
    val base_20 = Color(0xFFFFFFFF)
    val accent_10 = Color(0xFFFF8D6B)
    val accent_20 = Color(0xFFB94600)
    val neutral_10 = Color(0xFFF8F8F8)
    val neutral_20 = Color(0xFFEEEEEE)
    val neutral_30 = Color(0xFFC4C4C4)
    val neutral_40 = Color(0xFF707070)
    val neutral_50 = Color(0xFF303030)
    val neutral_00 = Color(0xFF000000)
    val neutral_35 = Color(0xFF999999)
    val neutral_45 = Color(0xFF3F3F3F)
    val neutral_55 = Color(0xFF1E1E1E)
    val alert_10 = Color(0xFFD0021B)
    val alert_20 = Color(0xFFFFFFFF)
    val alert_30 = Color(0xFFD0021B)
    val alert_35 = Color(0xFFFF6868)
    val alert_40 = Color(0xFFB94600)
    val alert_45 = Color(0xFFFF8D6B)
    val alert_50 = Color(0xFF477D00)
    val alert_55 = Color(0xFF6CB120)

    val shadow_01_light = Color(0x40000000)
    val shadow_01_dark = Color(0xCC000000)
    val shadow_02_light = Color(0x12000000)
    val shadow_02_dark = Color(0xE6000000)
    val shadow_03 = Color(0xBF000000)
    val shadow_04_light = Color(0x59000000)
    val shadow_04_dark = Color(0xE6000000)
    val shadow_05 = Color(0x0f000000)

    val gradient_0 = Color(0x00000000)
    val gradient_50 = Color(0x80000000)
    val gradient_54 = Color(0x8A000000)
    val gradient_55 = Color(0x73000000)

    val transparent_20 = Color(0X33FFFFFF)

    // Accent
    val bonvoy_white_light = Color(0xFFF9F6F4)
    val bonvoy_white_dark = Color(0xFF464646)

    // M3 colorSurfaceContainer — XML AutoComplete / ListPopup dropdown panel
    val surface_container_light = Color(0xFFF3EDF7)
    val surface_container_dark = Color(0xFF211F26)

    val base_background_light = neutral_10
    val base_background_inverse = base_10
    val base_background_dark = neutral_55
    val content_background_light = base_20
    val content_background_inverse = base_10
    val content_background_dark = neutral_50
    val card_background_light = base_20
    val card_background_dark = neutral_50
    val nav_background_light = base_20
    val nav_background_dark = neutral_50
    val header_background_light = base_20
    val header_background_inverse = base_10
    val header_background_dark = neutral_50
    val action_background_light = base_10
    val action_background_inverse = base_20
    val action_background_dark = base_20
    val action_secondary_light = neutral_30
    val action_secondary_dark = neutral_40
    val action_tertiary_light = neutral_20
    val action_tertiary_dark = neutral_45
    val action_disabled_light = neutral_30
    val action_disabled_dark = neutral_40
    val action_disabled_alternate_light = neutral_40
    val action_disabled_alternate_dark = neutral_35
    val action_button_group_light = base_20
    val action_button_group_dark = base_10
    val action_border_light = base_10
    val action_border_dark = base_20
    val action_border_disabled_light = neutral_30
    val action_border_disabled_dark = neutral_40
    val action_background_member_light = RawLoyaltyColors.action_background_member_light
    val action_background_member_dark = RawLoyaltyColors.action_background_member_dark
    val action_background_silver_light = RawLoyaltyColors.action_background_silver_light
    val action_background_silver_dark = RawLoyaltyColors.action_background_silver_dark
    val action_background_gold_light = RawLoyaltyColors.action_background_gold_light
    val action_background_gold_dark = RawLoyaltyColors.action_background_gold_dark
    val action_background_platinum_light = RawLoyaltyColors.action_background_platinum_light
    val action_background_platinum_dark = RawLoyaltyColors.action_background_platinum_dark
    val action_background_titanium_light = RawLoyaltyColors.action_background_titanium_light
    val action_background_titanium_dark = RawLoyaltyColors.action_background_titanium_dark
    val action_background_ambassador_light = RawLoyaltyColors.action_background_ambassador_light
    val action_background_ambassador_dark = RawLoyaltyColors.action_background_ambassador_dark
    val message_background_light = base_10
    val message_background_dark = base_20
    val message_background_error = alert_10
    val brand_content = base_20
    val brand_action_light = base_10
    val brand_action_dark = base_20
    val icon_default_light = base_10
    val icon_default_inverse = base_20
    val icon_default_dark = base_20
    val icon_alt_light = neutral_40
    val icon_alt_inverse = neutral_35
    val icon_alt_dark = neutral_35
    val icon_decorative_light = accent_10
    val icon_decorative_inverse = accent_10
    val icon_decorative_dark = accent_10
    val icon_action_light = base_10
    val icon_action_inverse = base_20
    val icon_action_dark = base_20
    val icon_action_alt_light = accent_20
    val icon_action_alt_inverse = accent_10
    val icon_action_alt_dark = accent_10
    val icon_action_success_light = alert_50
    val icon_action_success_inverse = alert_55
    val icon_action_success_dark = alert_55
    val icon_disabled_light = neutral_30
    val icon_disabled_inverse = neutral_35
    val icon_disabled_dark = neutral_35
    val icon_basic_light = RawLoyaltyColors.member_solid
    val icon_basic_dark = RawLoyaltyColors.member_light
    val icon_silver_light = RawLoyaltyColors.silver_solid
    val icon_silver_dark = RawLoyaltyColors.silver_light
    val icon_gold_light = RawLoyaltyColors.gold_solid
    val icon_gold_dark = RawLoyaltyColors.gold_light
    val icon_platinum_light = RawLoyaltyColors.platinum_solid
    val icon_platinum_dark = RawLoyaltyColors.platinum_light
    val icon_titanium_light = RawLoyaltyColors.titanium_solid
    val icon_titanium_dark = RawLoyaltyColors.titanium_solid_alt
    val icon_ambassador_light = RawLoyaltyColors.ambassador_solid
    val icon_ambassador_dark = RawLoyaltyColors.ambassador_light
    val separator_light = neutral_40
    val separator_inverse = neutral_40
    val separator_dark = neutral_40
    val divider_light = neutral_20
    val divider_inverse = base_20
    val divider_dark = neutral_45
    val knob_light = neutral_20
    val knob_inverse = neutral_50
    val knob_dark = base_20
    val text_field_light = neutral_30
    val text_field_inverse = neutral_30
    val text_field_dark = neutral_30
    val default_text_light = base_10
    val default_text_dark = base_20
    val default_text_inverse = base_20
    val default_text_reverse_light = base_20
    val default_text_reverse_dark = base_10
    val alternate_text_light = neutral_40
    val alternate_text_dark = neutral_35
    val alternate_text_inverse = neutral_35
    val error_text_light = alert_30
    val error_text_dark = alert_35
    val attention_text_light = alert_40
    val attention_text_dark = alert_45
    val success_text_light = alert_50
    val success_text_dark = alert_55
    val nav_disabled_text_light = neutral_30
    val nav_disabled_text_dark = neutral_35
    val toast_button_text_light = alert_45
    val toast_button_text_dark = alert_40
    val card_border_default_light = neutral_20
    val card_border_default_dark = neutral_45
    val border_default_light = neutral_30
    val border_default_dark = neutral_40
    val border_form_field_light = neutral_40
    val border_form_field_dark = neutral_40
    val border_alternate_light = neutral_30
    val border_alternate_dark = neutral_35
    val message_border_error_light = alert_10
    val message_border_error_dark = alert_35
    val message_border_warning_light = alert_40
    val message_border_warning_dark = alert_45
    val overlay_solid = Color(0xA6000000)
    val overlay_blur = Color(0x73000000)
    val overlay_solid_inverse = Color(0x40FFFFFF)
    val tooltip_container_light = neutral_10
    val tooltip_container_light_alt = Color(0xFFF3EDF7)
    val tooltip_container_dark = neutral_45
    val progress_bar_gradient_light = neutral_20
    val progress_bar_gradient_dark = neutral_45
    val checkbox_unchecked_light = neutral_40
    val checkbox_unchecked_dark = base_20
    val skeleton_background_light = neutral_20
    val skeleton_background_dark = neutral_45
    val skeleton_shimmer_light = base_20
    val skeleton_shimmer_dark = neutral_40
    val member_card_qr_code_border = Color(0x33FFFFFF)
    val nrp_icon_background = Color(0xFF656B71)
    val shimmer_color_light = Color.White.copy(.8f)
    val shimmer_color_dark = Color.White.copy(.04f)
    val indicator_default_color_light = Color(0xB2282828)
    val indicator_default_color_dark = Color(0xB2D7D7D7)
    val indicator_selected_color_light = Color(0xFF282828)
    val indicator_selected_color_dark = Color(0xFFD7D7D7)
    val indicator_new_item_background_light = Color(0xFFF9F6F4)
    val indicator_new_item_background_dark = Color(0xFF464646)
    val accent_medium_coral_light = Color(0xFFFFB995)
    val accent_medium_coral_dark = Color(0xFF503A2F)
    val accent_green_light = Color(0xFFCFE0D2)
    val accent_green_dark = Color(0xFF475549)
    val accent_blue_light = Color(0xFFCEDCDF)
    val accent_blue_dark = Color(0xFF324B50)
    val accent_yellow_light = Color(0xFFFFDAA0)
    val accent_yellow_dark = Color(0xFF665232)
    val accent_white_light = indicator_new_item_background_light
    val accent_white_dark = indicator_new_item_background_dark
    val merchandising_card_view_number_item = Color(0xBFFFFFFF)
    val transparent = Color.Transparent
    val transparent_10 = Color(0x1A000000)
}

/**
 * Bonvoy Loyalty colors that are static. Place colors here when you are
 * defining the raw color resource or don't want the color associate
 * with the definition to shift between light and dark mode.
 *
 * Often times colors placed here are used as references in the data class colors.
 */
object RawLoyaltyColors {
    val member_solid = Color(0xFFB94600)
    val member_solid_alt = Color(0xFFF8F8F8)
    val member_light = Color(0xFFFF965F)
    val member_middle = Color(0xFFC05721)
    val member_dark = Color(0xFFA4451D)
    val silver_solid = Color(0xFF707488)
    val silver_light = Color(0xFF99A3CF)
    val silver_middle = Color(0xFF70758D)
    val silver_dark = Color(0xFF575B6E)
    val gold_solid = Color(0xFF8C6F49)
    val gold_light = Color(0xFFDFB47D)
    val gold_middle = Color(0xFF87673E)
    val gold_dark = Color(0xFF6F4818)
    val platinum_solid = Color(0xFF5E5F61)
    val platinum_light = Color(0xFFA9A5A5)
    val platinum_middle = Color(0xFF606267)
    val platinum_dark = Color(0xFF43454A)
    val titanium_solid = Color(0xFF554749)
    val titanium_solid_alt = Color(0xFF8D7474)
    val titanium_light = Color(0xFF635154)
    val titanium_middle = Color(0xFF431E2E)
    val titanium_dark = Color(0xFF29141D)
    val ambassador_solid = Color(0xFF231C19)
    val ambassador_light = Color(0xFF7D7C83)
    val ambassador_middle = Color(0xFF3C3B3F)
    val ambassador_dark = Color(0xFF1D1E20)
    val action_background_member_light = Color(0xFFA4451D)
    val action_background_member_dark = Color(0xFFCE652F)
    val action_background_silver_light = Color(0xFF575B6E)
    val action_background_silver_dark = Color(0xFF7E85A5)
    val action_background_gold_light = Color(0xFF6F4818)
    val action_background_gold_dark = Color(0xFF85643B)
    val action_background_platinum_light = Color(0xFF43454A)
    val action_background_platinum_dark = Color(0xFF73757A)
    val action_background_titanium_light = Color(0xFF29141D)
    val action_background_titanium_dark = Color(0xFF55303E)
    val action_background_ambassador_light = Color(0xFF1D1E20)
    val action_background_ambassador_dark = Color(0xFF4D4E50)
}

object StaticBonvoyGradientColors {
    val gradient_default = listOf(
            StaticBonvoyColors.neutral_00.copy(alpha = 0f),
            StaticBonvoyColors.neutral_00.copy(alpha = 0.54f)
    )
    val gradient_home = listOf(
            StaticBonvoyColors.neutral_00.copy(alpha = 0f),
            StaticBonvoyColors.neutral_00.copy(alpha = 0.55f),
            StaticBonvoyColors.neutral_00.copy(alpha = 0.55f)
    )
}
