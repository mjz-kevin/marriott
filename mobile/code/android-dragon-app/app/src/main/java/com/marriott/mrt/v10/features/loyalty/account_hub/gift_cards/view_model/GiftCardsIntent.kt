package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view_model

sealed interface GiftCardsIntent {
    data object OnNavigateBackClick : GiftCardsIntent
    data class OnNavigateToWeb(val url: String) : GiftCardsIntent
    data class OnGiftCardClick(val cardNumber: String) : GiftCardsIntent
    data class OnAddGiftCardClick(val isIcon: Boolean = false) : GiftCardsIntent
    data object OnSetupEmailClick : GiftCardsIntent
    data object OnPurchaseGiftCardClick : GiftCardsIntent
    data object OnFAQHeaderClick : GiftCardsIntent
    data class OnFAQTileClick(val question: String) : GiftCardsIntent
    data object OnRetryButtonClick : GiftCardsIntent
    data object OnToggleUnavailableCards : GiftCardsIntent
}
