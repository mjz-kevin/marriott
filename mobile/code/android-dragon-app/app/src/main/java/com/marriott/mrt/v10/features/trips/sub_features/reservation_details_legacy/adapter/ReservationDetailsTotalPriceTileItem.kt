package com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * This class displays the total/average rate text and rate amount
 * for the Reservation Details Screen
 */
data class ReservationDetailsTotalPriceTileItem(
        val description: String = "",
        val amount: String = "",
        val isDividerVisible: Boolean = false
) : GenericItem() {
    override fun getLayoutId() = R.layout.trips_item_res_details_total_price_tile_10
}
