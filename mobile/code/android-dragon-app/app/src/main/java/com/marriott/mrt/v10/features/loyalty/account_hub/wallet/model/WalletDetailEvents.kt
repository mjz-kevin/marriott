package com.marriott.mrt.v10.features.loyalty.account_hub.wallet.model

import com.marriott.mrt.v10.core.persistence.models.gift_cards.NewGiftCardModel

sealed interface WalletDetailEvents {
    data object OnNavigateBackClick : WalletDetailEvents
    data class OpenWeb(val url: String) : WalletDetailEvents
    data object OnShowQrCodeClick : WalletDetailEvents
    data object OnActivitiesClick : WalletDetailEvents
    data object OnPaymentsClick : WalletDetailEvents
    data object OnRewardsClick : WalletDetailEvents
    data object OnGiftCardsClick : WalletDetailEvents
    data class NavigateToGiftCardDetails(val giftCardNumber: String, val autoRedeem: Boolean) : WalletDetailEvents
    data class NavigateToGiftCardFulfillmentFragment(val newGiftCard: NewGiftCardModel) : WalletDetailEvents
}
