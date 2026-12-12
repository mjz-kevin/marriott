package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model

sealed class HotelAmenitiesEvents {
    object NavigateBack : HotelAmenitiesEvents()
    object DisplayErrorMessage : HotelAmenitiesEvents()
    data class NavigateToDialer(val phoneNumber: String) : HotelAmenitiesEvents()
    data class NavigateToWebView(val url: String) : HotelAmenitiesEvents()
    data class NavigateToAmenityDetails(
            val brandCode: String,
            val propertyCode: String,
            val id: String,
            val originPageName: String?
    ) : HotelAmenitiesEvents()
}
