package com.marriott.mrt.v10.features.common.launch_ads.view_model

import com.marriott.mrt.v10.features.common.launch_ads.view_model.LaunchScreenAdsViewState.LayoutTemplate.FULL_SCREEN_LEFT_ALIGN

data class LaunchScreenAdsViewState(
        val layoutHint: LayoutTemplate = FULL_SCREEN_LEFT_ALIGN,
        val imageUrl: String? = "",
        val countDownText: String = "",
        val ctaText: String = "",
        val headlineText: String = "",
        val bodyText: String = "",
        val destinationUrl: String = "",
        val showAdsLabel: Boolean = true,
        val bonvoyLogo: Boolean = false,
        val logoUrl: String? = null,
        val darkModeLogoUrl: String? = null
) {
    enum class LayoutTemplate(val alias: String) {
        FULL_SCREEN_LEFT_ALIGN("left"),
        FULL_SCREEN_CENTER_ALIGN("center"),
        LOGO("logo");

        companion object {
            fun from(alias: String?, default: LayoutTemplate = FULL_SCREEN_LEFT_ALIGN) =
                enumValues<LayoutTemplate>().firstOrNull { it.alias.equals(alias, true) } ?: default
        }
    }
}
