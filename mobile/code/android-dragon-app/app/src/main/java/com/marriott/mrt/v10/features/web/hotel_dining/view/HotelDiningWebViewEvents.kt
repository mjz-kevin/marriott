package com.marriott.mrt.v10.features.web.hotel_dining.view

sealed class HotelDiningWebViewEvents {
    data class DisplayErrorMessage(val message: String) : HotelDiningWebViewEvents()
}
