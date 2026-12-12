package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.add_card.view_model

sealed class AddGiftCardEvent {
    data object OnCancelClick : AddGiftCardEvent()
    data class OnAddGiftCardSuccess(
        val giftCardAmount: String,
        val giftCardCurrency: String,
        val giftCardExpiry: String
    ) : AddGiftCardEvent()
}
