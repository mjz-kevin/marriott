package com.marriott.mrt.v10.features.trips.sub_features.sonder_prearrival.view_model

sealed class TripsSonderPreArrivalBottomSheetEvents {
    data object NavigateBack : TripsSonderPreArrivalBottomSheetEvents()
    data class NavigateToWeb(val url: String) : TripsSonderPreArrivalBottomSheetEvents()
}
