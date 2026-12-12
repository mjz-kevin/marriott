package com.marriott.mrt.v10.features.booking.sub_features.traveling_with_pets_info.view_model

sealed class TravelingWithPetsInfoEvents {
    object NavigateBack : TravelingWithPetsInfoEvents()
    data class NavigateToWebView(val url: String) : TravelingWithPetsInfoEvents()
}
