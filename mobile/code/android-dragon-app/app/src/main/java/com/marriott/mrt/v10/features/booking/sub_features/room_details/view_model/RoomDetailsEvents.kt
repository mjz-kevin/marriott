package com.marriott.mrt.v10.features.booking.sub_features.room_details.view_model

/**
 * To handle the events related to between RoomDetailsFragment and RoomDetailsViewModel.
 */
sealed class RoomDetailsEvents {
    object NavigateBack : RoomDetailsEvents()
    object DisplayErrorMessage : RoomDetailsEvents()
}
