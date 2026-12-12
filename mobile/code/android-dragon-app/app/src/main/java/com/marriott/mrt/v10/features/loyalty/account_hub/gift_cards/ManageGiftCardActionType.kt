package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards

import androidx.annotation.Keep

/**
 * Enum to represent all action types that can be requested for a specific card.
 */
@Keep
enum class ManageGiftCardActionType {
    /**
     * Permanently deactivates the card
     */
    CANCEL,

    /**
     * Temporarily disables the card from being used
     */
    HOLD,

    /**
     * Flags the card as fraudulent
     */
    REPORT,

    /**
     * Re-enables a previously held card
     */
    RESTORE
}
