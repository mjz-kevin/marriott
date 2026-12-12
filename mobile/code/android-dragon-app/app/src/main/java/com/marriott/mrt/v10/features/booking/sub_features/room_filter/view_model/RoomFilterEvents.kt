package com.marriott.mrt.v10.features.booking.sub_features.room_filter.view_model

/**
 * Events for the Room Filters screen
 */
sealed class RoomFilterEvents {
    data object NavigateBack : RoomFilterEvents()
    data class ApplyFilters(val selectedFilters: List<String>) : RoomFilterEvents()
}
