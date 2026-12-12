package com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view_model

/**
 * To handle the events related to between RoomsAndGuestsFragment and RoomsAndGuestsViewModel
 */
sealed class RoomsAndGuestsEvents {
    object OnApplyClicked : RoomsAndGuestsEvents()
    object OnCancelClicked : RoomsAndGuestsEvents()
    object DisplayChildAgesNotSelected : RoomsAndGuestsEvents()
    object NavigateTravelingWithPetsInfo : RoomsAndGuestsEvents()
    object NavigateToRoomList : RoomsAndGuestsEvents()
}
