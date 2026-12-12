package com.marriott.mrt.v10.features.booking.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * The "RoomsAndRatesDetailsHeaderTile" tile item is a header item that displays the hotel name, a subheading, and a corresponding
 * description on the rate details, rate variation, and room details screens.
 */
data class RoomsAndRatesDetailsHeaderTileItem(
        val hotelName: String,
        val hotelInfoTextTitle: String? = null,
        val hotelInfoTextDescription: String? = null
) : GenericItem() {
    override fun getLayoutId() =
            R.layout.list_item_room_and_rate_details_header_tile_10
}
