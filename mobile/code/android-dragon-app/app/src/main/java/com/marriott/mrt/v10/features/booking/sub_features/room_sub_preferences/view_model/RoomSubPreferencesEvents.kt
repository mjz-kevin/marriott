package com.marriott.mrt.v10.features.booking.sub_features.room_sub_preferences.view_model

sealed class RoomSubPreferencesEvents {
    data class NavigateToRoomPreferences(
            val titleRes: Int?,
            val selectedAddOnId: String?
    ) : RoomSubPreferencesEvents()
}
