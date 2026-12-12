package com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.tooltip.view_model

/**
 * Handle the events callback between
 * `NightsDetailTooltipViewModel` & `NightsDetailTooltipFragment`
 */
sealed class NightsDetailTooltipEvent {
    object NavigateBack : NightsDetailTooltipEvent()
    data class NavigateToMissingStayFillForm(val url: String) : NightsDetailTooltipEvent()
}
