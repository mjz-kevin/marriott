package com.marriott.mrt.v10.features.search.sub_features.flex.view_model

sealed class FlexBookingCalendarEvent {
    data object NavigateBack : FlexBookingCalendarEvent()
    data object SendDatesSelectedADAAnnouncement : FlexBookingCalendarEvent()
    data object DisplayRetryAlert : FlexBookingCalendarEvent()
    data object NavigateToRoomList : FlexBookingCalendarEvent()
    data class DisplayAlert(val message: String) : FlexBookingCalendarEvent()
    data class DisplayMessage(val message: String) : FlexBookingCalendarEvent()
    data class DisplayErrorMessage(val message: String) : FlexBookingCalendarEvent()
    data class DialogCancellable(val isCancellable: Boolean) : FlexBookingCalendarEvent()
}
