package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.ui.common.views.MHeroPropertyItem

data class GuestExperienceState(
        var status: Status = Status.NONE,
        val propertyName: String? = null,
        val heroItem: MHeroPropertyItem,
        val itemList: List<GenericItem> = emptyList(),
        val hasTripUpdate: Boolean = false,
        val isLoading: Boolean = false,
        val isToolbarVisible: Boolean = false,
)
