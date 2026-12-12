package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.new_card_nudge.view_model

data class GiftCardFulfillmentState(
    val giftCardAmount: String = "",
    val giftCardCurrency: String = "",
    val giftCardExpiry: String = "",
    val receivedFrom: String = "",
    val receivedGiftCardMessage: String = "",
)
