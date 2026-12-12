package com.marriott.mrt.v10.features.loyalty.sub_features.settings.cn_privacy_statement_summary.view_model

import com.marriott.mrt.v10.features.loyalty.sub_features.settings.cn_privacy_statement_summary.view.CnPrivacySummaryItem

data class CnPrivacySummaryViewState(
        val bulletList: List<CnPrivacySummaryItem> = emptyList()
)
