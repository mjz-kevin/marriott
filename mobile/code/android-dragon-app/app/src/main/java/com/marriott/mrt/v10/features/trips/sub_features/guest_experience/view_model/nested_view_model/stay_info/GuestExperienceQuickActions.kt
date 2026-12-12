package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.util.DateUtils.isToday
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.common.util.TripUtils

/**
 * Enum class to define the different possible trip actions.
 */
enum class GuestExperienceQuickActions(
        @StringRes val textResId: Int,
        @DrawableRes val iconResId: Int,
) {
    ADD_TO_CALENDAR(
            textResId = R.string.GUEST_EXPERIENCE_ADD_TO_CALENDAR_TITLE,
            iconResId = R.drawable.ic_add_to_calendar_10,
    ),
    MODIFY_RESERVATION(
            textResId = R.string.GUEST_EXPERIENCE_MODIFY_RESERVATION_TITLE,
            iconResId = R.drawable.ic_edit_10,
    ),
    GET_DIRECTIONS(
            textResId = R.string.GUEST_EXPERIENCE_GET_DIRECTIONS_TITLE,
            iconResId = R.drawable.ic_directions_10,
    ),
    REQUEST_SERVICES(
            textResId = R.string.GUEST_EXPERIENCE_REQUEST_SERVICES_TITLE,
            iconResId = R.drawable.ic_service_request_10,
    ),
    MESSAGE(
            textResId = R.string.GUEST_EXPERIENCE_MESSAGE_TITLE,
            iconResId = R.drawable.ic_chat_with_us_10,
    ),
    TRACK_SHUTTLE(
            textResId = R.string.GUEST_EXPERIENCE_TRACK_SHUTTLE_TITLE,
            iconResId = R.drawable.ic_shuttle_10,
    ),
    CALL(
            textResId = R.string.GUEST_EXPERIENCE_CALL_TITLE,
            iconResId = R.drawable.ic_call_10,
    ),
    ADD_TO_WISHLIST(
            textResId = R.string.GUEST_EXPERIENCE_ADD_TO_WISHLIST_TITLE,
            iconResId = R.drawable.ic_heart_10,
    ),
    SHARE(
            textResId = R.string.GUEST_EXPERIENCE_SHARE_TITLE,
            iconResId = R.drawable.ic_share_10,
    ),
    UNLOCK_DOOR(
            textResId = R.string.GUEST_EXPERIENCE_UNLOCK_DOOR_TITLE,
            iconResId = R.drawable.ic_mobile_key_10,
    ),
    ORDER_FOOD(
            textResId = R.string.GUEST_EXPERIENCE_ORDER_FOOD_TITLE,
            iconResId = R.drawable.ic_dining_10,
    ),
    RESERVE_RIDE(
            textResId = R.string.GUEST_EXPERIENCE_RESERVE_UBER_RIDE_TITLE,
            iconResId = R.drawable.ic_ride_share_10,
    ),
    CONTACT_SONDER(
            textResId = R.string.GUEST_EXPERIENCE_SONDER_CONTACT_TITLE,
            iconResId = R.drawable.ic_customer_support_10
    );

    companion object {
        private val dayOfArrivalQuickActions: List<GuestExperienceQuickActions> by lazy {
            listOf(
                    UNLOCK_DOOR,
                    GET_DIRECTIONS,
                    REQUEST_SERVICES,
                    MESSAGE,
                    ORDER_FOOD,
                    TRACK_SHUTTLE,
                    RESERVE_RIDE,
                    CONTACT_SONDER,
                    CALL,
                    ADD_TO_WISHLIST,
                    SHARE,
                    MODIFY_RESERVATION,
                    ADD_TO_CALENDAR
            )
        }

        private val checkInEligibleQuickActions: List<GuestExperienceQuickActions> by lazy {
            listOf(
                    GET_DIRECTIONS,
                    REQUEST_SERVICES,
                    MESSAGE,
                    TRACK_SHUTTLE,
                    RESERVE_RIDE,
                    CONTACT_SONDER,
                    CALL,
                    ADD_TO_WISHLIST,
                    SHARE,
                    MODIFY_RESERVATION,
                    ADD_TO_CALENDAR
            )
        }

        private val checkInModifiableQuickActions: List<GuestExperienceQuickActions> by lazy {
            listOf(
                    GET_DIRECTIONS,
                    REQUEST_SERVICES,
                    MESSAGE,
                    TRACK_SHUTTLE,
                    RESERVE_RIDE,
                    CONTACT_SONDER,
                    CALL,
                    ADD_TO_WISHLIST,
                    SHARE,
                    MODIFY_RESERVATION,
                    ADD_TO_CALENDAR
            )
        }

        private val checkoutEligibleQuickActions: List<GuestExperienceQuickActions> by lazy {
            listOf(
                    UNLOCK_DOOR,
                    TRACK_SHUTTLE,
                    RESERVE_RIDE,
                    REQUEST_SERVICES,
                    MESSAGE,
                    ORDER_FOOD,
                    CONTACT_SONDER,
                    CALL,
                    GET_DIRECTIONS,
                    ADD_TO_WISHLIST,
                    SHARE,
                    ADD_TO_CALENDAR
            )
        }

        private val checkedOutOrPhysicallyCheckedOutQuickActions: List<GuestExperienceQuickActions> by lazy {
            listOf(
                    UNLOCK_DOOR,
                    TRACK_SHUTTLE,
                    RESERVE_RIDE,
                    REQUEST_SERVICES,
                    MESSAGE,
                    ORDER_FOOD,
                    CONTACT_SONDER,
                    CALL,
                    GET_DIRECTIONS,
                    ADD_TO_WISHLIST,
                    SHARE,
                    ADD_TO_CALENDAR
            )
        }

        private val inStayQuickActions: List<GuestExperienceQuickActions> by lazy {
            listOf(
                    UNLOCK_DOOR,
                    REQUEST_SERVICES,
                    MESSAGE,
                    ORDER_FOOD,
                    TRACK_SHUTTLE,
                    RESERVE_RIDE,
                    CONTACT_SONDER,
                    CALL,
                    GET_DIRECTIONS,
                    ADD_TO_WISHLIST,
                    SHARE,
                    ADD_TO_CALENDAR
            )
        }

        private val preArrivalQuickActions: List<GuestExperienceQuickActions> by lazy {
            listOf(
                    CALL,
                    ADD_TO_CALENDAR,
                    GET_DIRECTIONS,
                    RESERVE_RIDE,
                    CONTACT_SONDER,
                    ADD_TO_WISHLIST,
                    SHARE,
                    MODIFY_RESERVATION
            )
        }

        /**
         * Returns the quick action lineup for trip status.
         * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/506726764/WIP+-+New+Guest+Experience+-+Header+CTA+Logic
         *
         * @param tripDetails the trip details.
         * @param startDate reservation start date.
         * @return list of trip actions based on the trip's status.
         */
        fun getDefaultQuickActionsForTripStatus(
                tripDetails: TripDetailsModel,
                startDate: String,
                endDate: String,
                dateResolver: MRTDateResolver
        ): List<GuestExperienceQuickActions> = when {
            dateResolver.genericDateParse(
                    startDate
            )?.isToday().getOrFalse() -> dayOfArrivalQuickActions

            tripDetails.status == Status.CHECK_IN_ELIGIBLE ->
                checkInEligibleQuickActions

            tripDetails.status == Status.CHECK_IN_MODIFIABLE ->
                checkInModifiableQuickActions

            tripDetails.status == Status.CHECK_OUT_ELIGIBLE ->
                checkoutEligibleQuickActions

            tripDetails.status == Status.CHECK_OUT_MODIFIABLE ||
                    tripDetails.stayStatus == StayStatus.PHYSICAL_CHECKED_OUT ->
                checkedOutOrPhysicallyCheckedOutQuickActions

            TripUtils.isInStay(startDate, endDate, dateResolver) ->
                inStayQuickActions

            else -> preArrivalQuickActions
        }
    }
}
