package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model

import com.marriott.components.generic_adapter.GenericItem

interface GuestExperienceNestedState {
    val category: GuestExperienceCategory
    val isLoadComplete: Boolean
    fun getItems(): List<GenericItem>
}

enum class GuestExperienceCategory {
    STAY_INFO,
    DINING_AND_ACTIVITIES,
    TRAVEL_INFO
}
