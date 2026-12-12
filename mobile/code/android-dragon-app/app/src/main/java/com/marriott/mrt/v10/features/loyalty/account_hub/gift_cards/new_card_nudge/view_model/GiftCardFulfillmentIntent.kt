package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.new_card_nudge.view_model

sealed interface GiftCardFulfillmentIntent {
    data object OnConfirmClick : GiftCardFulfillmentIntent
}
