package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items

import androidx.compose.runtime.Composable
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.GroupReservationHotelDividerView
import com.marriott.mrt.v10.ui.common.compose.GenericComposeItem

/**
 * A static divider used to separate event details and available hotels on the group reservations landing page.
 */
class GroupReservationLandingDividerViewItem : GenericComposeItem<Unit> {

    @Composable
    override fun Content(processIntent: (Unit) -> Unit) {
        GroupReservationHotelDividerView()
    }
}
