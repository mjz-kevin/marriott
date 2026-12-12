package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model

/**
 * Represents Gift Cards Transaction History Tile
 *
 * @property transactionDate transaction date
 * @property transactionStoreName vendor name
 * @property transactionAmount transaction amount
 * @property transactionSectionId unique section id assigned to each Tile item
 */
data class GiftCardTransactionHistory(
    val transactionDate: String = "",
    val transactionStoreName: String = "",
    val transactionAmount: String = "",
    val transactionSectionId: Int = 0
)
