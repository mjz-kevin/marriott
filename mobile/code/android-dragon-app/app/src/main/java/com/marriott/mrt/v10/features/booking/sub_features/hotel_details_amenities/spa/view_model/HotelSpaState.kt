package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.spa.view_model

import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.HotelAmenitiesCardTileItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.AmenitiesState

data class HotelSpaState(
        val headerToTileItemMap: Map<Int, List<HotelAmenitiesCardTileItem>>? = null // key is the header (as string resource id) that will be displayed above all items in the list
) : AmenitiesState