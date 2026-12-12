package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items

import androidx.compose.runtime.Composable
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.GroupReservationGroupedHotelsHeaderView
import com.marriott.mrt.v10.ui.common.compose.GenericComposeItem

data class GroupReservationGroupedHotelsHeaderItem(val title: String) : GenericComposeItem<Unit> {

    @Composable
    override fun Content(processIntent: (Unit) -> Unit) {
        GroupReservationGroupedHotelsHeaderView(text = title)
    }

    override fun key(index: Int) = title
}
