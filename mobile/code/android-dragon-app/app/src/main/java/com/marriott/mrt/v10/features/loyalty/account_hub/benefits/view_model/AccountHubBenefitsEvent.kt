package com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model

import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubBenefitsTileItem

sealed class AccountHubBenefitsEvent {

    data object OnBackClicked : AccountHubBenefitsEvent()
    data class NavigateToPartnerBenefitsBottomSheet(
            val benefit: AccountHubBenefitsTileItem
    ) : AccountHubBenefitsEvent()

    data class NavigateToCoBrandWebView(val url: String) : AccountHubBenefitsEvent()
}
