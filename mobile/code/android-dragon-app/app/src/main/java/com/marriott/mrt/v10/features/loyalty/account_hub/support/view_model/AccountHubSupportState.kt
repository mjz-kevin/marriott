package com.marriott.mrt.v10.features.loyalty.account_hub.support.view_model

import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.AmbassadorSupportInfo

data class AccountHubSupportState(
        val ambassadorSupportInfo: AmbassadorSupportInfo? = null,
        val supportItems: List<AccountHubSupportTileItem> = emptyList(),
)
