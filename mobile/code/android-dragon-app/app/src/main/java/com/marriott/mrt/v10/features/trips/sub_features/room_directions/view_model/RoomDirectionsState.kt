package com.marriott.mrt.v10.features.trips.sub_features.room_directions.view_model

data class RoomDirectionsState(
        val roomNumber: String = "",
        val roomDirections: String = "",
        val isLoading: Boolean = true,
        val isRoomNumberHidden: Boolean = false
)
