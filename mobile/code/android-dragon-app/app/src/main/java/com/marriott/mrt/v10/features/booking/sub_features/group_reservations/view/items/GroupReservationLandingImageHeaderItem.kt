package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items

import androidx.compose.runtime.Composable
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationEventImage
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.GroupReservationEventImageHeader
import com.marriott.mrt.v10.ui.common.compose.GenericComposeItem

/**
 * Header view for the group reservations landing page.
 *
 * @param eventImages - a list of [GroupReservationEventImage] to be shown in an image carousel.
 */
data class GroupReservationLandingImageHeaderItem(
    val eventImages: List<GroupReservationEventImage> = emptyList(),
) : GenericComposeItem<Unit> {

    @Composable
    override fun Content(processIntent: (Unit) -> Unit) {
        GroupReservationEventImageHeader(item = this)
    }
}
