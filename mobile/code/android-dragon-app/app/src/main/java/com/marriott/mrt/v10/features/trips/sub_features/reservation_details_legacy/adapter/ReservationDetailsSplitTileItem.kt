package com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 *  This class consists of a date text and rate text for Rate Items in Reservation Details
 */
data class ReservationDetailsSplitTileItem(
        val date: String = "",
        val rate: String = "",
        val isDividerVisible: Boolean = false
) : GenericItem() {
    override fun getLayoutId() = R.layout.trips_item_res_details_rate_tile_10
}
