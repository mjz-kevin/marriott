package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_partners.view_model

import com.marriott.components.generic_adapter.GenericItem

data class EarnRedeemPartnerState(
        val isUserLinked: Boolean = false,
        val partnerItems: List<GenericItem> = emptyList(),
)
