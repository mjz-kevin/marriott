package com.marriott.mrt.v10.features.trips.sub_features.my_requests.view_model

import com.marriott.mrt.v10.features.trips.common.adapter_model.ServiceRequestItem

data class MyRequestsState(
        val myRequestsItem: List<ServiceRequestItem> = emptyList()
)
