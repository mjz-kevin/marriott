package com.marriott.mrt.v10.features.home.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel

/**
 * Used to determine the type of Trip card to surface on the Home screen.
 *
 * The user can have multiple trips that are ACTIVE so in order to determine
 * which trip to surface on the Home screen, trip type is checked in order of [priority]
 * as depicted in the flow:
 * https://confluence.marriott.com/pages/viewpage.action?pageId=184873359&preview=/184873359/200977316/Screen%20Shot%202020-10-09%20at%202.52.06%20PM.png
 * The most recent active trip with Mobile Key will always take priority, follow by check-in eligibility
 * and so on. If nothing matches, the hero without the trip card will be shown.
 *
 * @param priority - the priority to show this trip type
 * @param detailMatcher - the predicate used to determine the trip type
 * @param titleTextResId - the title res to show for the type
 * @param stayIconResId - the icon res for the button
 *
 */
enum class HomeTripType(
        val priority: Int,
        val detailMatcher: (TripDetailsModel, Boolean) -> Boolean,
        @StringRes val titleTextResId: Int,
        @DrawableRes val stayIconResId: Int,
) {
    MOBILE_KEY(
            priority = 1,
            detailMatcher = { details, isKeyDownloaded ->
                details.mobileKeySupported && details.roomDetails.mobileKeyStatus == MobileKeyStatus.KEY_READY &&
                        isKeyDownloaded
            },
            titleTextResId = R.string.HOME_MOBILE_KEY_TITLE,
            stayIconResId = R.drawable.ic_mobile_key_10,
    ),
    CHECK_IN_ELIGIBLE(
            priority = 2,
            detailMatcher = { details, _ ->
                details.status == Status.CHECK_IN_ELIGIBLE &&
                        details.stayStatus != StayStatus.PHYSICAL_CHECKED_IN
            },
            titleTextResId = R.string.HOME_CHECK_IN_TITLE,
            stayIconResId = R.drawable.ic_check_in_10,
    ),
    CHECK_OUT_ELIGIBLE(
            priority = 3,
            detailMatcher = { details, _ ->
                details.status == Status.CHECK_OUT_ELIGIBLE
            },
            titleTextResId = R.string.HOME_CHECK_OUT_TITLE,
            stayIconResId = R.drawable.ic_check_out_10,
    ),
    NONE_OR_CHECKED_IN(
            priority = 4,
            detailMatcher = { details, _ ->
                details.status == Status.NONE || details.status == Status.CHECK_IN_MODIFIABLE ||
                        details.stayStatus == StayStatus.PHYSICAL_CHECKED_IN
            },
            titleTextResId = R.string.STAY_CHECK_IN_HOTEL_DIRECTIONS_BASELINE_BODY_LINK,
            stayIconResId = R.drawable.ic_directions_10,
    )
}
