package com.marriott.mrt.v10.features.trips.sub_features.hotel_bill_unavailable.view_model

/**
 * View Model events for hotel bill unavailable events
 */
sealed class HotelBillUnavailableEvents {
    object NavigateBack : HotelBillUnavailableEvents()
    data class NavigateToDialer(val phoneNumber: String) : HotelBillUnavailableEvents()
}
