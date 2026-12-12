package com.marriott.mrt.v10.features.trips.sub_features.home.view_model

import com.marriott.mrt.R
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.adapter_model.TripsTabItem

data class TripState(
        val tripsListItems: List<TripsTabItem>,
        val newChat: Boolean = false,
        val chatContentDescription: String = "",
        val tabTitle: List<Int> = listOf(
                // Current: Includes Active, upcoming and future reservations
                R.string.TRIPS_PAGE_CURRENT_RESERVATIONS_SEGMENT_CONTROL_TITLE,
                // Past: Includes all completed and points earning reservations.
                R.string.ALL_RESERVATIONS_PAGE_PAST_RESERVATIONS_SEGMENT_CONTROL_TITLE,
                // Cancelled: Includes all Cancelled Reservations.
                R.string.ALL_RESERVATIONS_PAGE_CANCELLED_RESERVATIONS_SEGMENT_CONTROL_TITLE,
        )
)
