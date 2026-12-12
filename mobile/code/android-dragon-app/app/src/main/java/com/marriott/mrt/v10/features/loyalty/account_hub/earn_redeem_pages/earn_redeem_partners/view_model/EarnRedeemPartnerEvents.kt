package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_partners.view_model

sealed class EarnRedeemPartnerEvents {
    data object NavigateBack : EarnRedeemPartnerEvents()
    data class NavigateToWeb(val url: String) : EarnRedeemPartnerEvents()
}
