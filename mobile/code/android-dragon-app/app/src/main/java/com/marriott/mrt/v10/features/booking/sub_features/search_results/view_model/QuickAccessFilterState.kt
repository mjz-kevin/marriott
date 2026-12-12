package com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model

import com.marriott.mrt.v10.core.persistence.models.filter.Amenity

data class QuickAccessFilterState(
    val amenity: Amenity,
    val isChecked: Boolean
)
