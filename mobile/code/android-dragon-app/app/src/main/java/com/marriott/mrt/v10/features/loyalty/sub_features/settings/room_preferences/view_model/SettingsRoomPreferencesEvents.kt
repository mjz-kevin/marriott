package com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.utils.RoomSubPreferencesModel

sealed class SettingsRoomPreferencesEvents {
    data object NavigateBack : SettingsRoomPreferencesEvents()
    data class NavigateEditRoomPreference(
            @StringRes val titleRes: Int,
            val selectedId: String?,
            val addOns: MutableList<RoomSubPreferencesModel>
    ) : SettingsRoomPreferencesEvents()

    data class SavingSuccess(val successMsg: String) : SettingsRoomPreferencesEvents()
    data class SavingError(val errorMsg: String?) : SettingsRoomPreferencesEvents()

}
