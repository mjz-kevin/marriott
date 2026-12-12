package com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory
import com.marriott.mrt.v10.features.booking.common.RoomPreferences

data class RoomPreferencesState(
    val roomItems: List<GenericItem> = emptyList(),
    val sections: List<RoomPreferencesSection> = emptyList(),
    val isSaveButtonLoading: Boolean = false,
)

data class RoomPreferencesSection(
    @StringRes val headerResId: Int,
    val items: List<RoomPreferencesUiItem>,
)

sealed interface RoomPreferencesUiItem {
    val id: String

    @get:StringRes
    val headerResId: Int

    data class ToggleItem(
        override val id: String,
        @StringRes override val headerResId: Int,
        @StringRes val labelResId: Int,
        @DrawableRes val iconResId: Int,
        val isChecked: Boolean,
    ) : RoomPreferencesUiItem

    data class PickerItem(
        override val id: String,
        @StringRes override val headerResId: Int,
        @StringRes val labelResId: Int,
        val bodyText: String,
    ) : RoomPreferencesUiItem

    data class CheckboxItem(
        override val id: String,
        @StringRes override val headerResId: Int,
        val category: RoomPreferenceCategory,
        val roomPreference: RoomPreferences,
        @StringRes val labelResId: Int,
        @DrawableRes val iconResId: Int?,
        val isChecked: Boolean,
        val isEnabled: Boolean,
    ) : RoomPreferencesUiItem

    data class RadioItem(
        override val id: String,
        @StringRes override val headerResId: Int,
        @StringRes val labelResId: Int,
        @StringRes val descriptionResId: Int,
        @StringRes val secondaryDescriptionResId: Int? = null,
        val isSelected: Boolean,
        val isDividerVisible: Boolean = false,
        val isAcceptOption: Boolean,
    ) : RoomPreferencesUiItem

    data class ShortStayMessageItem(
        override val id: String = "housekeeping_short_stay",
        @StringRes override val headerResId: Int,
        @StringRes val messageResId: Int,
    ) : RoomPreferencesUiItem
}
