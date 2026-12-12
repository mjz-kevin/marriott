package com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model

import androidx.annotation.StringRes

sealed class RoomPreferencesIntent {
    data object OnBackClicked : RoomPreferencesIntent()
    data object OnSaveClicked : RoomPreferencesIntent()
    data class OnPickerClicked(
        @StringRes val labelResId: Int,
        val bodyText: String,
    ) : RoomPreferencesIntent()

    data class OnToggleChanged(
        @StringRes val labelResId: Int,
        val isChecked: Boolean,
    ) : RoomPreferencesIntent()

    data class OnCheckboxClicked(
        @StringRes val labelResId: Int,
        val isChecked: Boolean,
    ) : RoomPreferencesIntent()

    data class OnHousekeepingSelected(
        @StringRes val labelResId: Int,
    ) : RoomPreferencesIntent()
}
