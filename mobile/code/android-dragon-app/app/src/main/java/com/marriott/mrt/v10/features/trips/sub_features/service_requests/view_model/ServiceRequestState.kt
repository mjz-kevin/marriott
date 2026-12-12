package com.marriott.mrt.v10.features.trips.sub_features.service_requests.view_model

import com.marriott.mrt.v10.features.trips.common.adapter_model.ServiceRequestItem

data class ServiceRequestState(
        val serviceRequestItems: List<ServiceRequestItem> = emptyList()
)
