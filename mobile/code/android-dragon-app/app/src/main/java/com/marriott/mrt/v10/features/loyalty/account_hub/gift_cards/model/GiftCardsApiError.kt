package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model

/**
 * Data class representing a transaction history error tile in the Gift Cards details page.
 * Migrated from XML (loyalty_list_item_gift_card_transaction_history_error_tile_10.xml) to Jetpack Compose.
 *
 * Displays a centered error message with a retry button when fetching transaction history fails.
 *
 * @property errorMessage String resource ID for the primary error message (e.g., "We're having trouble getting this information.").
 * @property buttonLabel String resource ID for the retry button label (e.g., "Retry").
 */
data class GiftCardsApiError(
    val errorMessage: String = "",
    val buttonLabel: String = ""
)
