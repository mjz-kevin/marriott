package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.amenities.view_model

import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.AmenitiesExpandableItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.AmenitiesState

data class HotelAmenitiesState(
        val expandableItems: List<AmenitiesExpandableItem>? = null,
        val showRetryErrorMessage: Boolean = false
): AmenitiesState  {
    val isLoading: Boolean
        get() = !showRetryErrorMessage && expandableItems == null
}