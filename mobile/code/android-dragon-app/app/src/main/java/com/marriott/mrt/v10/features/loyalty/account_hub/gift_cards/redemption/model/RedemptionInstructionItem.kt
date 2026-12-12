package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.redemption.model

import androidx.annotation.DrawableRes

/**
 * Represents an instruction item for gift card redemption
 * @property iconResId the drawable resource ID for the instruction icon
 * @property title the instruction title
 * @property description the instruction description
 */
data class RedemptionInstructionItem(
    @DrawableRes val iconResId: Int,
    val title: String,
    val description: String
)
