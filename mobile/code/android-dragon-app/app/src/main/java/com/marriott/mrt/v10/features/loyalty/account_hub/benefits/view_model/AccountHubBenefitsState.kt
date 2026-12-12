package com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model

import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubBenefitsTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandLoyaltyOfferItem

data class AccountHubBenefitsState(
    val headerItems: List<AccountHubBenefitsCarouselListItem> = emptyList(),
    val startPos: Int = -1,
    val benefitsItems: List<AccountHubBenefitsTileItem>? = null,
    val benefitsMboxItems: List<CoBrandLoyaltyOfferItem>? = null,
    val isUserSignedIn: Boolean = false,
)
