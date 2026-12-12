package com.marriott.mrt.v10.features.loyalty.account_hub.wallet.viewmodel

import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.model.WalletDetailIntent
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.model.WalletMoreBottomSheetItem
import javax.inject.Inject

class WalletDetailAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
    BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Wallet Detail"

    fun trackMoreOptionsClick() = trackClick(action = "More Options CTA")

    fun trackMoreOptionsItemClick(item: WalletMoreBottomSheetItem) =
        trackClick(
            section = "More Options",
            action = when (item) {
                WalletMoreBottomSheetItem.Redeem -> "Redeem Points CTA"
                WalletMoreBottomSheetItem.Earn -> "Earn Points CTA"
                WalletMoreBottomSheetItem.Buy -> "Buy Points CTA"
                WalletMoreBottomSheetItem.Gift -> "Buy and Gift Points CTA"
                WalletMoreBottomSheetItem.Transfer -> "Transfer Points CTA"
                WalletMoreBottomSheetItem.Multiply -> "Multiply Points CTA"
                WalletMoreBottomSheetItem.Donate -> "Donate Points CTA"
            },
        )

    fun trackMemberCardClick() = trackCardCarouselItemClick("Member Card")

    fun trackQrCodeClick() = trackCardCarouselItemClick("QR Code CTA")

    private fun trackCardCarouselItemClick(action: String) =
        trackClick(
            section = "Card Carousel",
            action = action,
        )

    fun trackKeyActionListItemClick(action: WalletDetailIntent.KeyActions) =
        trackClick(
            section = "Key Action List",
            action = when (action) {
                WalletDetailIntent.KeyActions.OnActivitiesClick -> "Account Activities CTA"
                WalletDetailIntent.KeyActions.OnGiftCardsClick -> "" // todo gift card
                WalletDetailIntent.KeyActions.OnPaymentsClick -> "Payment Methods CTA"
                WalletDetailIntent.KeyActions.OnRewardsClick -> "Awards CTA"
            },
        )
}
