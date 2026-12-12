package com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model

sealed class CheckInEvents {
    data object NavigateBack : CheckInEvents()
}
