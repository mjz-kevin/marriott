package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model

/**
 * Gift Cards-specific wrapper for a horizontal standard card tile, used in the shop section.
 * Migrated from XML (list_item_horizontal_standard_card_item_tile_10.xml) to Jetpack Compose.
 *
 * @property title The title string (e.g., hotel name).
 * @property subTitle The subtitle string (e.g., points/stay).
 */
data class GiftCardsPurchaseGiftCard(
    val title: String?,
    val subTitle: String? = null
)
