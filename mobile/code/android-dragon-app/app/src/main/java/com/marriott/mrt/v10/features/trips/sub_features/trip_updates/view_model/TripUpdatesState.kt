package com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model

data class TripUpdatesState(
        val propertyName: String? = null,
        val brandCode: String? = null,
        val listItems: List<TripUpdateItem> = emptyList(),
        val loading: Boolean = true,
        val hotelMessages: String? = null,
        val isHotelMessagesVisible: Boolean = false,
)
