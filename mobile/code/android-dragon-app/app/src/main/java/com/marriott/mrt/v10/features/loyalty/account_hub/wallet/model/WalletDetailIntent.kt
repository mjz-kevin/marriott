package com.marriott.mrt.v10.features.loyalty.account_hub.wallet.model

sealed interface WalletDetailIntent {
    data object OnNavigateBackClick : WalletDetailIntent
    data object OnMemberCardClick : WalletDetailIntent
    data object OnShowQrCodeClick : WalletDetailIntent
    data class OnRedemptionGiftCardClick(val item: WalletGiftCardItem) : WalletDetailIntent
    data class OnNavigateToGiftCardDetails(val item: WalletGiftCardItem) : WalletDetailIntent
    data class OnNavigateToWeb(val url: String) : WalletDetailIntent
    data class OnMoreButtonSheetItemClick(val item: WalletMoreBottomSheetItem) : WalletDetailIntent
    data object OnMoreOptionsClick : WalletDetailIntent

    sealed interface KeyActions : WalletDetailIntent {
        data object OnRewardsClick : KeyActions
        data object OnGiftCardsClick : KeyActions
        data object OnPaymentsClick : KeyActions
        data object OnActivitiesClick : KeyActions
    }
}
