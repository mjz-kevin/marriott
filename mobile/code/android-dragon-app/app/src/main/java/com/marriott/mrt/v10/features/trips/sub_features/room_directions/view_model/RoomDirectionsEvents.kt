package com.marriott.mrt.v10.features.trips.sub_features.room_directions.view_model

/**
 * View Model events for room directions.
 */
sealed class RoomDirectionsEvents {
    object NavigateBack : RoomDirectionsEvents()
    object DisplayErrorMessage : RoomDirectionsEvents()
}
