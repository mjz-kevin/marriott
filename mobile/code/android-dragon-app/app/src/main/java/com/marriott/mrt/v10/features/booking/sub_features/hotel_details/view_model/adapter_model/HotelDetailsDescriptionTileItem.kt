package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.adapter_model

/**
 * A tile that displays hotel's descriptions with a summary header, and
 * expandable textview of the description.
 */
data class HotelDetailsDescriptionTileItem(
        val header: String,
        val description: String,
        val brandCode: String,
)
