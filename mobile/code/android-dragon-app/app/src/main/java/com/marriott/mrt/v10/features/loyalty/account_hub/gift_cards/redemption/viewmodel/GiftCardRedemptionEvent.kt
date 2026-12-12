package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.redemption.viewmodel

/**
 * Represents one-time events for gift card redemption bottom sheet
 */
sealed class GiftCardRedemptionEvent {
    data object OnContinueClicked : GiftCardRedemptionEvent()
}
