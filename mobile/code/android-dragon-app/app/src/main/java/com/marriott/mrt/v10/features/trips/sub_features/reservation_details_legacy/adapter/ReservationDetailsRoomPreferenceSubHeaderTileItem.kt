package com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * This tile item is a row item that contains an icon, label and header for guaranteed preferences
 * in Review Reservation Screen.
 */
data class ReservationDetailsRoomPreferenceSubHeaderTileItem(
        val text: String
) : GenericItem() {
    override fun getLayoutId() = R.layout.list_item_room_details_preferences_sub_header_tile_10
}
