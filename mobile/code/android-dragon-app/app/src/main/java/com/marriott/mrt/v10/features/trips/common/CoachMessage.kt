package com.marriott.mrt.v10.features.trips.common

import androidx.annotation.IdRes
import androidx.annotation.StringRes
import com.marriott.mrt.R

/**
 * The message shown in the coach mark.
 *
 * @param anchorId - the res id of where the coach mark should anchor
 * @param title - title of the coach mark
 * @param body - the body of the message
 * @param button - the
 */
data class CoachMessage(
        @IdRes val anchorId: Int,
        @StringRes val title: Int,
        @StringRes val body: Int,
        @StringRes val button: Int = R.string.GENERAL_OK_BUTTON
)

/**
 * An interface for attaching coach marks to generic items.
 */
interface Coachable {
    val message: CoachMessage?
}
