package com.marriott.mrt.v10.features.booking.adapter_model

import com.marriott.mrt.R
import kotlinx.parcelize.Parcelize

/**
 * The "BookingTotalPriceTileItem"  displays the total/average rate text and rate amount.
 * Also displays the original price, styled with strikethrough, if specified.
 * To be used in Rate Variation, Review Reservation, and Reservation Details screens.
 */
@Parcelize
data class BookingTotalPriceTileItem(
        val description: String,
        val pointsBeforeDiscount: String? = null,
        val pointsBeforeDiscountContentDescription: String? = null,
        val amount: String,
        val isDividerVisible: Boolean = false
) : ParcelableGenericItem() {
    override fun getLayoutId() = R.layout.list_item_booking_total_price_tile_10
}
