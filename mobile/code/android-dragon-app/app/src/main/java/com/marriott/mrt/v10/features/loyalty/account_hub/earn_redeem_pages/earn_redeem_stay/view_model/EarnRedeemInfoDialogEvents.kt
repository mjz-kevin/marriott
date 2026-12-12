package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_stay.view_model

sealed class EarnRedeemInfoDialogEvents {
    data object OnCloseClicked : EarnRedeemInfoDialogEvents()
    data class NavigateToWeb(val url: String) : EarnRedeemInfoDialogEvents()
}
