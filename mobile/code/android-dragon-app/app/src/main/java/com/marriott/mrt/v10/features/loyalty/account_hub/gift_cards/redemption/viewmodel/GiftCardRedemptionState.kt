package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.redemption.viewmodel

/**
 * Represents the UI state for gift card redemption bottom sheet
 * @property dontShowAgain whether the user has checked "don't show again"
 */
data class GiftCardRedemptionState(
    val dontShowAgain: Boolean = false
)
