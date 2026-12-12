package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.added_card_result.view_model

sealed interface AddedGiftCardResultIntent {
    data object OnConfirmClick : AddedGiftCardResultIntent
}
