package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.R

/**
 * The Sonder highlight messages displayed on Guest Experience page.
 */
enum class SonderHighlightHubMessageType(
        @DrawableRes val iconRes: Int,
        @StringRes val titleRes: Int,
        @StringRes val bodyRes: Int,
        @StringRes val linkRes: Int,
) {
    /**
     * Upcoming stay message displayed from post-booking through the day before arrival.
     */
    UpcomingStay(
            iconRes = R.drawable.ic_alert_10,
            titleRes = R.string.GUEST_EXPERIENCE_SONDER_UPCOMING_STAY_TITLE,
            bodyRes = R.string.GUEST_EXPERIENCE_SONDER_UPCOMING_STAY_BODY,
            linkRes = R.string.GUEST_EXPERIENCE_SONDER_UPCOMING_STAY_LINK
    ),

    /**
     * Current stay message displayed from day of arrival through day of departure (inclusive).
     */
    CurrentStay(
            iconRes = R.drawable.ic_info_10,
            titleRes = R.string.GUEST_EXPERIENCE_SONDER_CURRENT_STAY_TITLE,
            bodyRes = R.string.GUEST_EXPERIENCE_SONDER_CURRENT_STAY_BODY,
            linkRes = R.string.GUEST_EXPERIENCE_SONDER_CURRENT_STAY_LINK
    )
}
