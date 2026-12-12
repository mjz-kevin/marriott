package com.marriott.mrt.v10.features.trips.sub_features.service_requests.view_model

sealed class ServiceRequestEvents {
    object NavigateBack : ServiceRequestEvents()
    object NavigateToMyRequests : ServiceRequestEvents()
    data class NavigateToServiceOptions(val categoryId: String) : ServiceRequestEvents()
    data class NavigateToPhoneCall(val phoneNumber: String) : ServiceRequestEvents()
}
