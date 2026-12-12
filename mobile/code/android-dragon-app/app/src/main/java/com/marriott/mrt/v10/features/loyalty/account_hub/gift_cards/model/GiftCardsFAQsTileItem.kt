package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model

/**
 * Data class representing a single FAQ tile item in the Gift Cards FAQ section.
 * Migrated from XML (loyalty_list_item_gift_card_faq_tile_10.xml) to Jetpack Compose.
 *
 * @property question The FAQ question text.
 * @property answer The FAQ answer text, revealed on expand.
 * @property showDivider Whether to show a bottom divider after this item.
 */
data class GiftCardsFAQsTileItem(
    val question: String,
    val answer: String,
    val showDivider: Boolean = true
)
