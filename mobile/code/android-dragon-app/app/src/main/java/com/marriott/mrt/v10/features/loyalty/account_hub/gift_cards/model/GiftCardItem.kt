package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model

data class GiftCardItem(
    val cardKey: String?,
    val status: GiftCardItemStatus,
    val balance: String?,
    val currency: String?,
    val expirationDate: String?,
    val serialNumber: String?
)

enum class GiftCardItemStatus(val sortOrder: Int) {
    ExpiringSoon(SORT_ORDER_FIRST),
    Available(SORT_ORDER_SECOND),
    Locked(SORT_ORDER_FIRST),
    NoBalance(SORT_ORDER_SECOND),
    Expired(SORT_ORDER_THIRD),
    ReportedLost(SORT_ORDER_FOURTH),
    Unknown(SORT_ORDER_FIRST)
}

private const val SORT_ORDER_FIRST = 0
private const val SORT_ORDER_SECOND = 1
private const val SORT_ORDER_THIRD = 2
private const val SORT_ORDER_FOURTH = 3

/**
 * Checks if the card is available (active)
 */
val GiftCardItem.isAvailable: Boolean
    get() = when (status) {
        GiftCardItemStatus.Available,
        GiftCardItemStatus.ExpiringSoon -> true
        else -> false
    }

/**
 * Checks if the card is unavailable
 */
val GiftCardItem.isUnavailable: Boolean
    get() = !isAvailable
