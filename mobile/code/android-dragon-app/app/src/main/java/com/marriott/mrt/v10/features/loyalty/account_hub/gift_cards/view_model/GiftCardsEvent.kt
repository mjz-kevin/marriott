package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view_model

import com.marriott.mrt.v10.core.persistence.models.gift_cards.NewGiftCardModel

sealed class GiftCardsEvent {
    data object OnBackClicked : GiftCardsEvent()
    data object NavigateToAddCard : GiftCardsEvent()
    data class NavigateToGiftCardDetailsPage(val giftCardNumber: String) : GiftCardsEvent()
    data class NavigateToWebView(val url: String) : GiftCardsEvent()
    data object NavigateToSetupEmail : GiftCardsEvent()
    data class NavigateToGiftCardFulfillmentFragment(val newGiftCard: NewGiftCardModel) : GiftCardsEvent()
}
