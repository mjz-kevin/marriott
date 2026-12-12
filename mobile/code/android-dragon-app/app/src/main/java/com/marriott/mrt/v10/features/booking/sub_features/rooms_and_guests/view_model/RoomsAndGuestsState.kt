package com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view_model

import com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view.adapter_model.ChildAgeTileItem

/**
 * State variables for the Rooms and Guests screen and dialog
 *
 * @param isRoomsVisible - whether the rooms section should be hidden due to modifying rooms not allowed on mobile
 * @param isChildrenStepperVisible - whether the children stepper should be hidden(i.e, user selected an adults only property)
 */
data class RoomsAndGuestsState(
        val numOfRooms: Int = 1,
        val totalNumOfGuests: Int = 1,
        val numOfAdults: Int = 1,
        val numOfChildren: Int = 0,
        val isRoomsStepperPlusEnabled: Boolean = true,
        val isRoomsStepperMinusEnabled: Boolean = false,
        val isAdultsStepperPlusEnabled: Boolean = true,
        val isAdultsStepperMinusEnabled: Boolean = false,
        val isChildrenStepperPlusEnabled: Boolean = true,
        val isChildrenStepperMinusEnabled: Boolean = false,
        val isPetsSelected: Boolean = false,
        val isPetsVisible: Boolean = false,
        val isRoomsVisible: Boolean = true,
        val isChildrenStepperVisible: Boolean = false,
        var rememberForFutureSearch: Boolean = false,
        val showPetsNotAllowedMessage: Boolean = false,
        val travelingWithPetsBodyText: String? = null,
        val childAgeItemList: List<ChildAgeTileItem> = emptyList()
)
