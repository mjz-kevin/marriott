package com.marriott.mrt.v10.features.booking.sub_features.room_filter.view_model

/**
 * ViewState for the Room Filters screen available off of Room List.
 * @param filterItems list of available checkboxes to display
 */
data class RoomFilterState(
    val filterItems: List<RoomFilterItem> = emptyList(),
)

data class RoomFilterItem(
    val id: String,
    val label: String,
    val subheading: String?,
    val isChecked: Boolean,
)
