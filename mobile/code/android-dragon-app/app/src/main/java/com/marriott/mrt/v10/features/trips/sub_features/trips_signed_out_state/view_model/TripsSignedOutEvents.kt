package com.marriott.mrt.v10.features.trips.sub_features.trips_signed_out_state.view_model

sealed class TripsSignedOutEvents {
    object NavigateToSignIn : TripsSignedOutEvents()
    object NavigateToCreateAccount : TripsSignedOutEvents()
    object NavigateToLookUpReservation : TripsSignedOutEvents()
}
