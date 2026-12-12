package com.marriott.mrt.v10.features.trips.common

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.R

/**
 * Enum class to define the different possible trip actions.
 */
enum class CurrentTripAction(
        @StringRes val textResId: Int,
        @DrawableRes val iconResId: Int = Int.MIN_VALUE,
) {
    ADD_TO_CALENDAR(
            textResId = R.string.STAY_ADD_TO_CALENDAR_BUTTON_TITLE,
            iconResId = R.drawable.ic_add_to_calendar_10,
    ),
    SHARE_TRIP(
            textResId = R.string.STAY_SHARE_TRIP_TITLE,
            iconResId = R.drawable.ic_share_10,
    ),
    SAVE_HOTEL(
            textResId = R.string.STAY_SAVE_HOTEL_LABEL,
            iconResId = R.drawable.ic_heart_10,
    ),
    REMOVE_SAVED_HOTEL(
            textResId = R.string.REMOVE_FROM_WISHLIST_TITLE,
            iconResId = R.drawable.ic_heart_filled_10,
    ),
    BOOK_AGAIN(
            textResId = R.string.STAY_BOOK_AGAIN_BUTTON_TITLE,
            iconResId = R.drawable.ic_bed_10,
    ),
    CHAT_FRONT_DESK(
            textResId = R.string.CHAT_WITH_US_TITLE,
            iconResId = R.drawable.ic_chat_with_us_10,
    ),
    CHECK_IN(
            textResId = R.string.STAY_CHECK_IN_TITLE,
            iconResId = R.drawable.ic_check_in_10
    ),
    CHECK_IN_EDIT(
            textResId = R.string.STAY_EDIT_CHECK_IN_BUTTON_TITLE,
            iconResId = R.drawable.ic_check_in_10,
    ),
    CHECK_OUT(
            textResId = R.string.CHECK_OUT_ACTION,
            iconResId = R.drawable.ic_check_out_10,
    ),
    CALL_PROPERTY(
            textResId = R.string.CALL_FRONT_DESK,
            iconResId = R.drawable.ic_call_10,
    ),
    HOUSEKEEPING(
            textResId = R.string.HOUSEKEEPING_TITLE,
            iconResId = R.drawable.ic_house_keeping_10,
    ),
    HOTEL_SHUTTLE(
            textResId = R.string.STAY_AIRPORT_SHUTTLE_CTA_BUTTON,
            iconResId = R.drawable.ic_shuttle_10,
    ),
    MOBILE_KEY(
            textResId = R.string.MOBILE_KEY_TITLE,
            iconResId = R.drawable.ic_mobile_key_10,
    ),
    MOBILE_DINING(
            textResId = R.string.STAY_MOBILE_DINING_ACTION_BUTTON_TITLE,
            iconResId = R.drawable.ic_dining_10,
    ),
    ROOM_DIRECTIONS(
            textResId = R.string.STAY_ROOM_DIRECTIONS_BUTTON_TITLE,
            iconResId = R.drawable.ic_room_ready_10,
    ),
    SERVICE_REQUEST(
            textResId = R.string.MAKE_A_REQUEST,
            iconResId = R.drawable.ic_concierge_service_10,
    ),
    MODIFY_RESERVATION(
            textResId = R.string.MODIFY_RESERVATION_BUTTON_TITLE,
            iconResId = R.drawable.ic_edit_dates_10,
    ),
    CANCEL_RESERVATION(
            textResId = R.string.CANCEL_RESERVATION_BUTTON_TITLE,
            iconResId = R.drawable.ic_delete_10,
    ),
    CANCEL_SOME_ROOMS(
            textResId = R.string.RESERVATION_CANCELLATION_PARTIAL_ROOMS,
            iconResId = R.drawable.ic_delete_10,
    )
}
