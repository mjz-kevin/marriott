package com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.edit_room_preferences.view_model

import androidx.annotation.StringRes

data class EditSettingsRoomPreferencesState(
        @StringRes val titleRes: Int,
        val list: List<String> = emptyList(),
        val selectedItem: String? = null
)
