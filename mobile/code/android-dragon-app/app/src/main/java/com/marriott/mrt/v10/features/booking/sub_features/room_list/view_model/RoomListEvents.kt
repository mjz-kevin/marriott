package com.marriott.mrt.v10.features.booking.sub_features.room_list.view_model

import com.marriott.mrt.v10.core.persistence.models.room_product.RoomAttribute

/**
 * To handle the events related to between RoomRatesFragment and RoomRatesViewModel.
 */
sealed class RoomListEvents {
    data object NavigateToStudioRes : RoomListEvents()
    data object NavigateBack : RoomListEvents()
    data object NavigateToHotelDetails : RoomListEvents()
    data object NavigateToRoomDetails : RoomListEvents()
    data object NavigateToRateListPage : RoomListEvents()
    data object DisplayContinueWithoutPetsDialog : RoomListEvents()
    data class NavigateToCustomBrandInfo(val brandCode: String, val pageName: String) : RoomListEvents()
    data object NavigateToCalendar : RoomListEvents()
    data object NavigateToFlexCalendar : RoomListEvents()
    data class NavigateToRoomsAndGuests(val isMGPSearchModalsEnabled: Boolean) : RoomListEvents()
    data class NavigateToSpecialRates(val isMGPSearchModalsEnabled: Boolean) : RoomListEvents()
    data class DisplayError(val message: String, val navigateBack: Boolean) : RoomListEvents()
    data class NavigateToFilters(
            val attributes: List<RoomAttribute>,
            val selectedFilters: List<String>
    ) : RoomListEvents()

    data class DisplayMessage(val message: String) : RoomListEvents()

    data class NavigateToFeeDetails(val propertyCode: String) : RoomListEvents()
    data class DisplayFullScreenProgressLoader(val isVisible: Boolean) : RoomListEvents()
    data class DisplayErrorMessage(val stringResId: Int, val navigateBack: Boolean = false) :
        RoomListEvents()
}
