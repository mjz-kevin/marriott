package com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model

import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.HeaderTile

data class AccountHubEarningsTileItem(
        val pointsText: String = "",
        val propertyName: String = "",
        val imageUrl: String = "",
        val propertyCode: String,
        val brandCode: String,
        val earnSummaryInfo: String
) : HeaderTile
