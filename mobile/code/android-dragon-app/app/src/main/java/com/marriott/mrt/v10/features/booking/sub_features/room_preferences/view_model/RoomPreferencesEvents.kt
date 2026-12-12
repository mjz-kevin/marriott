package com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn

sealed class RoomPreferencesEvents {
    data object NavigateBack : RoomPreferencesEvents()
    data class NavigateToRoomSubPreferences(
            @StringRes val titleRes: Int,
            val addOns: List<RoomAddOn>,
            val selectedId: String?,
            val disabledId: String?,
            val roomNumber: Int
    ) : RoomPreferencesEvents()

    data class DisplayErrorMessage(val errorMsg: String, val navigateBack: Boolean = false) :
        RoomPreferencesEvents()
}
