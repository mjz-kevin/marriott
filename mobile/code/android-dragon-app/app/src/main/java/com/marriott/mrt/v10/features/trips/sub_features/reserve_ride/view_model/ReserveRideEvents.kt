package com.marriott.mrt.v10.features.trips.sub_features.reserve_ride.view_model

sealed class ReserveRideEvents {
    data object NavigateBack : ReserveRideEvents()
    data class NavigateToUberApp(val deepLink: String) : ReserveRideEvents()
}
