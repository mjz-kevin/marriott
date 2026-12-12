package com.marriott.mrt.v10.features.booking.common

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.R

/**
 * Enum class to define the supported Room Preferences.
 *
 * @param requestCode the unique identifier for add ons
 * @param dttRequestCode the unique identifier for add ons in DTT
 * @param textResId the title text resource of the room preference
 * @param iconResId the icon resource to show for the room preference
 */
enum class RoomPreferences(
        val requestCode: String,
        val dttRequestCode: String?,
        @StringRes val textResId: Int = Int.MIN_VALUE,
        @DrawableRes val iconResId: Int = Int.MIN_VALUE
) {
    EXTRA_TOWELS(
            requestCode = "E6",
            dttRequestCode = "ET",
            textResId = R.string.EDIT_ROOM_PREFERENCES_EXTRA_TOWELS,
            iconResId = R.drawable.ic_extra_towels_10
    ),
    EARLY_CHECK_IN(
            requestCode = "E1",
            dttRequestCode = "EC",
            textResId = R.string.EDIT_ROOM_PREFERENCES_EARLY_CHECK_IN,
            iconResId = R.drawable.ic_early_check_in_10
    ),
    REFRIGERATOR(
            requestCode = "R4",
            dttRequestCode = "RF",
            textResId = R.string.EDIT_ROOM_PREFERENCES_REFRIGERATOR,
            iconResId = R.drawable.ic_kitchen_10
    ),

    @Deprecated("APP-41395: Retire with eAPI")
    CRIB_OR_PACK_PLAY(
            requestCode = "C2",
            dttRequestCode = "CR",
            textResId = R.string.EDIT_ROOM_PREFERENCES_CRIB_OR_PACK_AND_PLAY,
            iconResId = R.drawable.ic_rollaway_crib_10
    ),

    @Deprecated("APP-41395: Retire with eAPI")
    ROLLAWAY_BED(
            requestCode = "R1",
            dttRequestCode = "RB",
            textResId = R.string.EDIT_ROOM_PREFERENCES_ROLLAWAY_BED,
            iconResId = R.drawable.ic_rollaway_bed_or_cot_10
    ),

    @Deprecated("APP-41395: Retire with eAPI")
    REQUEST_UPGRADE(
            requestCode = "U1",
            dttRequestCode = null,
            textResId = R.string.EDIT_ROOM_PREFERENCES_REQUEST_UPGRADE,
            iconResId = R.drawable.ic_upgrade_requested_left_10
    ),

    @Deprecated("APP-41395: Retire with eAPI")
    PETS_IN_ROOM(
            requestCode = "P8",
            dttRequestCode = null,
            textResId = R.string.EDIT_ROOM_PREFERENCES_PET_OR_PETS_IN_ROOM,
            iconResId = R.drawable.ic_pet_friendly_10
    ),

    @Deprecated("APP-41395: Retire with eAPI")
    OTA_BOOKING(
            requestCode = "O9",
            dttRequestCode = null,
            textResId = R.string.EDIT_ROOM_PREFERENCES_OTA_BOOKING,
            iconResId = R.drawable.ic_tag_10
    ),

    @Deprecated("APP-41395: Retire with eAPI")
    TWIN_BED(
            requestCode = "T8",
            dttRequestCode = null,
            textResId = R.string.EDIT_ROOM_PREFERENCES_TWIN_BEDS,
            iconResId = R.drawable.ic_bed_10
    ),
    FEATHER_FREE_ROOM(
            requestCode = "B5",
            dttRequestCode = "FF",
            textResId = R.string.EDIT_ROOM_PREFERENCES_FEATHER_FREE_ROOM,
            iconResId = R.drawable.ic_feather_free_10
    ),
    EXTRA_FEATHER_PILLOW(
            requestCode = "V9",
            dttRequestCode = "EP",
            textResId = R.string.EDIT_ROOM_PREFERENCES_EXTRA_FEATHER_PILLOWS
    ),
    EXTRA_FOAM_PILLOW(
            requestCode = "Y2",
            dttRequestCode = "EF",
            textResId = R.string.EDIT_ROOM_PREFERENCES_EXTRA_FOAM_PILLOWS
    ),
    FOAM_PILLOW_REQUESTED(
            requestCode = "F2",
            dttRequestCode = "FP",
            textResId = R.string.EDIT_ROOM_PREFERENCES_FOAM_PILLOWS
    );

    companion object {
        private val idMap = values().associateBy(RoomPreferences::requestCode)
        private val dttIdMap = values().associateBy(RoomPreferences::dttRequestCode)
        private val combinedMap = idMap + dttIdMap
        fun byId(id: String): RoomPreferences? = combinedMap[id]

        private val textResMap = values().associateBy(RoomPreferences::textResId)
        fun byTextRes(textResId: Int): RoomPreferences? = textResMap[textResId]
    }
}

enum class RoomPreferenceCategory(val id: String?, @StringRes val titleRes: Int) {
    HOUSEKEEPING("housekeeping", R.string.EDIT_ROOM_PREFERENCES_HOUSEKEEPING),
    ACCESSIBILITY("accessibility", R.string.EDIT_ROOM_PREFERENCES_ACCESSIBILITY),
    FLOOR("floor", R.string.EDIT_ROOM_PREFERENCES_FLOOR_LOCATION),
    BED("bed", R.string.EDIT_ROOM_PREFERENCES_BED_TYPE),
    SMOKING("smoking", R.string.EDIT_ROOM_PREFERENCES_ROOM_TYPE),
    PILLOW("pillow", R.string.EDIT_ROOM_PREFERENCES_PILLOW_TYPE),
    FEATHER("feather", R.string.EDIT_ROOM_PREFERENCES_FEATHER_FREE_ROOM),

    // Preferences to be displayed under Other
    OTHER("other", R.string.EDIT_ROOM_PREFERENCES_OTHER_PREFERENCES_SECTION_TITLE),
    EXTRA_TOWELS("toiletry", R.string.EDIT_ROOM_PREFERENCES_EXTRA_TOWELS),
    REFRIGERATOR("amenity", R.string.EDIT_ROOM_PREFERENCES_REFRIGERATOR);

    companion object {
        private val codeMap = values().associateBy(RoomPreferenceCategory::id)
        private val textResMap = values().associateBy(RoomPreferenceCategory::titleRes)

        fun byCategoryCode(code: String?): RoomPreferenceCategory = codeMap[code] ?: OTHER
        fun byTitleRes(@StringRes titleRes: Int): RoomPreferenceCategory? = textResMap[titleRes]
    }
}

enum class ImportantPreferenceType(val code: String) {
    BED_TYPE("BT"),
    ROOM_TYPE("SM"),
    NP_TYPE("NP")
}
