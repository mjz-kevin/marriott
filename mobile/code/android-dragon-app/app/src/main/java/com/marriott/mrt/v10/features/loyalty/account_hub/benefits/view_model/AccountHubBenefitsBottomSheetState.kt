package com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model

import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubBenefitsTileItem

data class AccountHubBenefitsBottomSheetState(
        val title: String? = null,
        val item: AccountHubBenefitsTileItem? = null,
        val isCtaLoading: Boolean = false
)