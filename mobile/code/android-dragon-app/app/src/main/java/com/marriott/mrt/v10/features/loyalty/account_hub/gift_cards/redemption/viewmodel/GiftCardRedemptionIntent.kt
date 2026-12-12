package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.redemption.viewmodel

/**
 * Represents user intents/actions for gift card redemption bottom sheet
 */
sealed interface GiftCardRedemptionIntent {
    data object OnContinueClick : GiftCardRedemptionIntent
    data class OnDontShowAgainToggled(val checked: Boolean) : GiftCardRedemptionIntent
}
