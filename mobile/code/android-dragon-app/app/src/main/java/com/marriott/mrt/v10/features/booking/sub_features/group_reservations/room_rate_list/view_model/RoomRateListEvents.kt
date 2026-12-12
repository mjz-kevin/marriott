package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view_model

/**
 * To handle the events related to between RoomRatesFragment and RoomRatesViewModel.
 */
sealed class RoomRateListEvents {
    data object NavigateToStudioRes : RoomRateListEvents()
    data object NavigateBack : RoomRateListEvents()
    data object NavigateToHotelDetails : RoomRateListEvents()
    data object NavigateToRoomDetails : RoomRateListEvents()
    data object NavigateToReviewReservationPage : RoomRateListEvents()
    data object NavigateToRateDetails : RoomRateListEvents()
    data object DisplayContinueWithoutPetsDialog : RoomRateListEvents()
    data class NavigateToCustomBrandInfo(val brandCode: String, val pageName: String) : RoomRateListEvents()
    data object NavigateToCalendar : RoomRateListEvents()
    data class NavigateToRoomsAndGuests(val isMGPSearchModalsEnabled: Boolean) : RoomRateListEvents()
    data class DisplayError(val message: String, val navigateBack: Boolean) : RoomRateListEvents()

    data class DisplayMessage(val message: String) : RoomRateListEvents()

    data class NavigateToFeeDetails(val propertyCode: String) : RoomRateListEvents()
    data class DisplayFullScreenProgressLoader(val isVisible: Boolean) : RoomRateListEvents()
    data class DisplayErrorMessage(val stringResId: Int, val navigateBack: Boolean = false) : RoomRateListEvents()
    data class NavigateToPhotoFragment(val category: String?, val imageUrl: String) : RoomRateListEvents()
}
