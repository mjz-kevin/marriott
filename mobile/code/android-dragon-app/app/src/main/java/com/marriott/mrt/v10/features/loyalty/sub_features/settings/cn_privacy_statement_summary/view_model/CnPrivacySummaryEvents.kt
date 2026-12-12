package com.marriott.mrt.v10.features.loyalty.sub_features.settings.cn_privacy_statement_summary.view_model

sealed class CnPrivacySummaryEvents {
    data object NavigateBack : CnPrivacySummaryEvents()
    data class NavigateToCnPrivacySummaryWeb(val url: String) : CnPrivacySummaryEvents()
    data class NavigateToCnPrivacySummaryEmail(val email: String) : CnPrivacySummaryEvents()
}
