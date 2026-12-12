package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.attractions.view_model

import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.AmenitiesExpandableItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.AmenitiesState

data class HotelAttractionsState(
        val expandableItems: List<AmenitiesExpandableItem>? = null
): AmenitiesState