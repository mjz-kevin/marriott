package com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.view_model

sealed class EarnSummaryEvents {
    data object NavigateBackEvent : EarnSummaryEvents()
    data object NavigateToAccountActivity : EarnSummaryEvents()
    data class NavigateToBenefits(val levelCode: String) : EarnSummaryEvents()
    data class NavigateToCoBrandWebView(val url: String) : EarnSummaryEvents()
    data class NavigateToWebView(val url: String) : EarnSummaryEvents()
}
