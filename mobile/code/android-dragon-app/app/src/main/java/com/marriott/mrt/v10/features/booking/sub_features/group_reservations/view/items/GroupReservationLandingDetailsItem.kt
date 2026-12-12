package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items

import androidx.compose.runtime.Composable
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationEventLink
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.GroupReservationEventDetails
import com.marriott.mrt.v10.ui.common.compose.GenericComposeItem

/**
 * Represents a view containing details for a group reservation event.
 *
 * @param eventId - the unique identifier of the event
 * @param eventName - the name of the event
 * @param eventStartDate - the start date of the event
 * @param eventDescription - the description text for the event
 * @param primaryEventLink - one of two potential external links associated with the event
 * @param secondaryEventLink - two of two potential external links associated with the event
 */
data class GroupReservationLandingDetailsItem(
    val eventId: String,
    val eventName: String,
    val eventStartDate: String? = null,
    val eventDescription: String? = null,
    val primaryEventLink: GroupReservationEventLink? = null,
    val secondaryEventLink: GroupReservationEventLink? = null,
    val onLinkClicked: (url: String) -> Unit,
) : GenericComposeItem<Unit> {

    @Composable
    override fun Content(processIntent: (Unit) -> Unit) {
        GroupReservationEventDetails(item = this)
    }
}
