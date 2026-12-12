package com.marriott.mrt.v10.features.booking.sub_features.room_filter.view_model

import com.marriott.mrt.v10.core.persistence.models.room_product.RoomAttribute

sealed class RoomFilterIntent {
    data class Initialize(
        val filterOptions: List<RoomAttribute>,
        val selectedFilters: List<String>,
    ) : RoomFilterIntent()

    data object NavigateBack : RoomFilterIntent()
    data object ClearAll : RoomFilterIntent()
    data object ShowResults : RoomFilterIntent()
    data class ToggleFilter(val id: String) : RoomFilterIntent()
}
