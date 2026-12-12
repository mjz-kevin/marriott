package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items

import androidx.compose.runtime.Composable
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.GroupReservationEventError
import com.marriott.mrt.v10.ui.common.compose.GenericComposeItem

/**
 * Represents a view containing error information for an expired / otherwise problematic group event.
 *
 * @param errorTitle - the title of the error
 * @param errorDescription - the description of the error
 * @param buttonTitle - text for the CTA at the bottom of the view
 */
data class GroupReservationLandingErrorItem(
    val errorTitle: String,
    val errorDescription: String,
    val buttonTitle: String,
) : GenericComposeItem<Unit> {

    @Composable
    override fun Content(processIntent: (Unit) -> Unit) {
        GroupReservationEventError(item = this)
    }
}
