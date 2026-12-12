package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.entry

sealed class GroupReservationEntryEvents {
    data object NavigateBackEvent : GroupReservationEntryEvents()
    data class OpenLink(val deeplink: String) : GroupReservationEntryEvents()
}
