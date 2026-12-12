package com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view_model

sealed class BookingCalendarEvent {
    object NavigateUp : BookingCalendarEvent()
    object CancelSearch : BookingCalendarEvent()
    object SendDatesSelectedADAAnnouncement : BookingCalendarEvent()
    data object NavigateToLocation : BookingCalendarEvent()
    data object NavigateToFlexCalendar : BookingCalendarEvent()
    data class DisplayMessage(val message: String) : BookingCalendarEvent()
    data class DisplayErrorMessage(val message: String) : BookingCalendarEvent()
    data object NavigateToRoomList : BookingCalendarEvent()
    data object NavigateToSearchResults : BookingCalendarEvent()
    data class DialogCancellable(val isCancellable: Boolean) : BookingCalendarEvent()
}
