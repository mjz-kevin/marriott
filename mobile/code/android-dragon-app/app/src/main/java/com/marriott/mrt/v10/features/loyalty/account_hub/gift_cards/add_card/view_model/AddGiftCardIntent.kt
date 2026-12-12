package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.add_card.view_model

sealed interface AddGiftCardIntent {
    data object OnCancelClick : AddGiftCardIntent
    data class OnCardNumberEdit(val digitsInput: String) : AddGiftCardIntent
    data class OnCardPinEdit(val digitsInput: String) : AddGiftCardIntent
    data object OnAddCardButtonClick : AddGiftCardIntent
}
