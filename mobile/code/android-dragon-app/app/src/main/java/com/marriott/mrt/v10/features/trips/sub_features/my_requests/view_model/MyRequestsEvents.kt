package com.marriott.mrt.v10.features.trips.sub_features.my_requests.view_model

sealed class MyRequestsEvents {
    object NavigateBack : MyRequestsEvents()
    data class NavigateToChat(val tripId: String) : MyRequestsEvents()
}
