package com.marriott.mrt.v10.features.booking.sub_features.room_sub_preferences.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.v10.features.booking.sub_features.room_sub_preferences.view_model.adapter_model.RoomSubPreferencesRadioTileItem

data class RoomSubPreferencesState(
        @StringRes val titleRes: Int? = null,
        val subPreferencesList: List<RoomSubPreferencesRadioTileItem> = emptyList()
)
