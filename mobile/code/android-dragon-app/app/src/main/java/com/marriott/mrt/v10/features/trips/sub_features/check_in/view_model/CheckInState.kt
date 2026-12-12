package com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model

import com.marriott.components.generic_adapter.GenericItem

data class CheckInState(
        val checkInItemList: List<GenericItem> = emptyList(),
        val propertyImageUrl: String? = "",
)
