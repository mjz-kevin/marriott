package com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view

import com.marriott.mrt.R
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory.ACCESSIBILITY
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory.FLOOR
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory.PILLOW
import com.marriott.mrt.v10.features.booking.common.RoomPreferences
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.RoomPreferencesSection
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.RoomPreferencesState
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.RoomPreferencesUiItem
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.adapter_model.RoomPreferencesAllRoomsTileActions
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.adapter_model.RoomPreferencesAllRoomsTileItem
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.adapter_model.RoomPreferencesRoomTileActions
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.adapter_model.RoomPreferencesRoomTileItem

internal object RoomPreferencesPreviewData {
    private val previewRoomActions = object : RoomPreferencesAllRoomsTileActions, RoomPreferencesRoomTileActions {
        override fun onAllRoomsButtonClicked() = Unit
        override fun onRoomTileClicked(roomNumber: Int) = Unit
    }

    val roomItemsAllRooms = listOf(
        RoomPreferencesAllRoomsTileItem(previewRoomActions, initialIsDisabled = false),
        RoomPreferencesRoomTileItem(1, initialEnabled = false, initialClickable = false, previewRoomActions),
        RoomPreferencesRoomTileItem(2, initialEnabled = false, initialClickable = false, previewRoomActions),
    )

    val roomItemsPerRoom = listOf(
        RoomPreferencesAllRoomsTileItem(previewRoomActions, initialIsDisabled = true),
        RoomPreferencesRoomTileItem(1, initialEnabled = false, initialClickable = true, previewRoomActions),
        RoomPreferencesRoomTileItem(2, initialEnabled = true, initialClickable = true, previewRoomActions),
    )

    val roomItemsRoom1Selected = listOf(
        RoomPreferencesAllRoomsTileItem(previewRoomActions, initialIsDisabled = true),
        RoomPreferencesRoomTileItem(1, initialEnabled = true, initialClickable = true, previewRoomActions),
        RoomPreferencesRoomTileItem(2, initialEnabled = false, initialClickable = true, previewRoomActions),
    )

    /** All Rooms + 3 rooms — matches MAX_NUM_ROOMS tab row (4 items). */
    val roomItemsMaxRooms = listOf(
        RoomPreferencesAllRoomsTileItem(previewRoomActions, initialIsDisabled = false),
        RoomPreferencesRoomTileItem(1, initialEnabled = false, initialClickable = false, previewRoomActions),
        RoomPreferencesRoomTileItem(2, initialEnabled = false, initialClickable = false, previewRoomActions),
        RoomPreferencesRoomTileItem(3, initialEnabled = false, initialClickable = false, previewRoomActions),
    )

    val toggleItem = RoomPreferencesUiItem.ToggleItem(
        id = "feather",
        headerResId = R.string.EDIT_ROOM_PREFERENCES_ROOM_OPTIONS_SECTION_TITLE,
        labelResId = R.string.EDIT_ROOM_PREFERENCES_FEATHER_FREE_ROOM,
        iconResId = R.drawable.ic_feather_free_10,
        isChecked = true,
    )

    val pickerItem = RoomPreferencesUiItem.PickerItem(
        id = "accessibility",
        headerResId = R.string.EDIT_ROOM_PREFERENCES_ROOM_OPTIONS_SECTION_TITLE,
        labelResId = ACCESSIBILITY.titleRes,
        bodyText = "No preference",
    )

    val floorPickerItem = RoomPreferencesUiItem.PickerItem(
        id = "floor",
        headerResId = R.string.EDIT_ROOM_PREFERENCES_ROOM_OPTIONS_SECTION_TITLE,
        labelResId = FLOOR.titleRes,
        bodyText = "High floor",
    )

    val pillowPickerItem = RoomPreferencesUiItem.PickerItem(
        id = "pillow",
        headerResId = R.string.EDIT_ROOM_PREFERENCES_OTHER_PREFERENCES_SECTION_TITLE,
        labelResId = PILLOW.titleRes,
        bodyText = "No preference",
    )

    val checkboxItem = RoomPreferencesUiItem.CheckboxItem(
        id = "towels",
        headerResId = R.string.EDIT_ROOM_PREFERENCES_OTHER_PREFERENCES_SECTION_TITLE,
        category = RoomPreferenceCategory.EXTRA_TOWELS,
        roomPreference = RoomPreferences.EXTRA_TOWELS,
        labelResId = RoomPreferences.EXTRA_TOWELS.textResId,
        iconResId = RoomPreferences.EXTRA_TOWELS.iconResId,
        isChecked = true,
        isEnabled = true,
    )

    val cribCheckboxItem = RoomPreferencesUiItem.CheckboxItem(
        id = "crib",
        headerResId = R.string.EDIT_ROOM_PREFERENCES_OTHER_PREFERENCES_SECTION_TITLE,
        category = RoomPreferenceCategory.OTHER,
        roomPreference = RoomPreferences.CRIB_OR_PACK_PLAY,
        labelResId = RoomPreferences.CRIB_OR_PACK_PLAY.textResId,
        iconResId = RoomPreferences.CRIB_OR_PACK_PLAY.iconResId,
        isChecked = true,
        isEnabled = true,
    )

    val rollawayCheckboxItem = RoomPreferencesUiItem.CheckboxItem(
        id = "rollaway",
        headerResId = R.string.EDIT_ROOM_PREFERENCES_OTHER_PREFERENCES_SECTION_TITLE,
        category = RoomPreferenceCategory.OTHER,
        roomPreference = RoomPreferences.ROLLAWAY_BED,
        labelResId = RoomPreferences.ROLLAWAY_BED.textResId,
        iconResId = RoomPreferences.ROLLAWAY_BED.iconResId,
        isChecked = false,
        isEnabled = false,
    )

    val petsCheckboxItem = RoomPreferencesUiItem.CheckboxItem(
        id = "pets",
        headerResId = R.string.EDIT_ROOM_PREFERENCES_OTHER_PREFERENCES_SECTION_TITLE,
        category = RoomPreferenceCategory.OTHER,
        roomPreference = RoomPreferences.PETS_IN_ROOM,
        labelResId = RoomPreferences.PETS_IN_ROOM.textResId,
        iconResId = RoomPreferences.PETS_IN_ROOM.iconResId,
        isChecked = false,
        isEnabled = true,
    )

    val otaCheckboxItem = RoomPreferencesUiItem.CheckboxItem(
        id = "ota",
        headerResId = R.string.EDIT_ROOM_PREFERENCES_OTHER_PREFERENCES_SECTION_TITLE,
        category = RoomPreferenceCategory.OTHER,
        roomPreference = RoomPreferences.OTA_BOOKING,
        labelResId = RoomPreferences.OTA_BOOKING.textResId,
        iconResId = RoomPreferences.OTA_BOOKING.iconResId,
        isChecked = false,
        isEnabled = true,
    )

    val twinBedCheckboxItem = RoomPreferencesUiItem.CheckboxItem(
        id = "twin_bed",
        headerResId = R.string.EDIT_ROOM_PREFERENCES_OTHER_PREFERENCES_SECTION_TITLE,
        category = RoomPreferenceCategory.OTHER,
        roomPreference = RoomPreferences.TWIN_BED,
        labelResId = RoomPreferences.TWIN_BED.textResId,
        iconResId = RoomPreferences.TWIN_BED.iconResId,
        isChecked = false,
        isEnabled = true,
    )

    val refrigeratorCheckboxItem = RoomPreferencesUiItem.CheckboxItem(
        id = "refrigerator",
        headerResId = R.string.EDIT_ROOM_PREFERENCES_OTHER_PREFERENCES_SECTION_TITLE,
        category = RoomPreferenceCategory.REFRIGERATOR,
        roomPreference = RoomPreferences.REFRIGERATOR,
        labelResId = RoomPreferences.REFRIGERATOR.textResId,
        iconResId = RoomPreferences.REFRIGERATOR.iconResId,
        isChecked = false,
        isEnabled = true,
    )

    val radioItem = RoomPreferencesUiItem.RadioItem(
        id = "housekeeping_accept",
        headerResId = R.string.EDIT_ROOM_PREFERENCES_HOUSEKEEPING,
        labelResId = R.string.HOUSEKEEPING_PREFERENCE_ACCEPT_ADD_ON_NAME,
        descriptionResId = R.string.HOUSEKEEPING_PREFERENCE_PROVIDE_BODY,
        isSelected = true,
        isDividerVisible = false,
        isAcceptOption = true,
    )

    val radioDeclineItem = RoomPreferencesUiItem.RadioItem(
        id = "housekeeping_decline",
        headerResId = R.string.EDIT_ROOM_PREFERENCES_HOUSEKEEPING,
        labelResId = R.string.HOUSEKEEPING_PREFERENCE_DECLINE_ADD_ON_NAME,
        descriptionResId = R.string.HOUSEKEEPING_PREFERENCE_DO_NOT_PROVIDE_BODY,
        secondaryDescriptionResId = R.string.HOUSEKEEPING_WEEKLY_TEXT,
        isSelected = false,
        isDividerVisible = true,
        isAcceptOption = false,
    )

    val shortStayMessageItem = RoomPreferencesUiItem.ShortStayMessageItem(
        headerResId = R.string.EDIT_ROOM_PREFERENCES_HOUSEKEEPING,
        messageResId = R.string.HOUSEKEEPING_PREFERENCE_NO_SCHEDULED_SERVICE_BODY,
    )

    private val housekeepingRadioSection = RoomPreferencesSection(
        headerResId = R.string.EDIT_ROOM_PREFERENCES_HOUSEKEEPING,
        items = listOf(radioItem, radioDeclineItem),
    )

    private val roomOptionsSection = RoomPreferencesSection(
        headerResId = R.string.EDIT_ROOM_PREFERENCES_ROOM_OPTIONS_SECTION_TITLE,
        items = listOf(toggleItem, pickerItem),
    )

    private val otherPreferencesSection = RoomPreferencesSection(
        headerResId = R.string.EDIT_ROOM_PREFERENCES_OTHER_PREFERENCES_SECTION_TITLE,
        items = listOf(cribCheckboxItem, checkboxItem),
    )

    /** Typical booking flow — HK radios only (short stay and radios are mutually exclusive). */
    val previewState = RoomPreferencesState(
        roomItems = roomItemsAllRooms,
        sections = listOf(
            housekeepingRadioSection,
            roomOptionsSection,
            otherPreferencesSection,
        ),
    )

    val shortStayPreviewState = RoomPreferencesState(
        roomItems = roomItemsAllRooms,
        sections = listOf(
            RoomPreferencesSection(
                headerResId = R.string.EDIT_ROOM_PREFERENCES_HOUSEKEEPING,
                items = listOf(shortStayMessageItem),
            ),
            roomOptionsSection,
            otherPreferencesSection,
        ),
    )

    val room1SelectedState = RoomPreferencesState(
        roomItems = roomItemsRoom1Selected,
        sections = listOf(
            housekeepingRadioSection,
            roomOptionsSection,
            otherPreferencesSection,
        ),
    )

    /**
     * Maximum preference rows (13) + max room tab row (4), matching ViewModel preferenceCategoryOrder.
     * HK: 2 radios | Room options: toggle + 2 pickers | Other: 5 OTHER checkboxes + towels + fridge + pillow
     */
    val fullPreviewState = RoomPreferencesState(
        roomItems = roomItemsMaxRooms,
        sections = listOf(
            housekeepingRadioSection,
            RoomPreferencesSection(
                headerResId = R.string.EDIT_ROOM_PREFERENCES_ROOM_OPTIONS_SECTION_TITLE,
                items = listOf(
                    toggleItem,
                    pickerItem.copy(bodyText = "无特别偏好"),
                    floorPickerItem.copy(bodyText = "高层"),
                ),
            ),
            RoomPreferencesSection(
                headerResId = R.string.EDIT_ROOM_PREFERENCES_OTHER_PREFERENCES_SECTION_TITLE,
                items = listOf(
                    cribCheckboxItem,
                    rollawayCheckboxItem,
                    petsCheckboxItem,
                    otaCheckboxItem,
                    twinBedCheckboxItem,
                    checkboxItem,
                    refrigeratorCheckboxItem,
                    pillowPickerItem.copy(bodyText = "无特别偏好"),
                ),
            ),
        ),
    )
}
