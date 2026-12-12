package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model

data class GiftCardRedemptionStatusInfoItem(
    val fullCardNumber: String?,
    val pin: String?,
    val isLoading: Boolean = false
)
