package com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

data class SettingsRoomPreferencesState(
        val sectionList: List<SettingsRoomPreferencesSection> = emptyList(),
        val isPreferenceSaving: Boolean = false,
        val shouldEnableButton: Boolean = false
)

data class SettingsRoomPreferencesSection(
        @StringRes val headerResId: Int,
        val items: List<SettingsRoomPreferencesTileItem>
)

sealed interface SettingsRoomPreferencesTileItem {
    val labelResId: Int

    data class BooleanTileItem(@StringRes override val labelResId: Int, val checked: Boolean, @DrawableRes val iconResId: Int, val useToggle: Boolean = false): SettingsRoomPreferencesTileItem
    data class PickerTileItem(@StringRes override val labelResId: Int, val body: String): SettingsRoomPreferencesTileItem
}