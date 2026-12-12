package com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model

/**
 * View Model events for Trip Alerts events
 */
sealed class TripUpdatesEvents {
    object NavigateBack : TripUpdatesEvents()
    object NavigateToMobileKeyTutorial : TripUpdatesEvents()
    data class NavigateToSharedMobileKeys(val confirmationNumber: String) : TripUpdatesEvents()
    data class NavigateToNUAModify(val brandCode: String?) : TripUpdatesEvents()
    data class NavigateToNUARequest(val confirmationNumber: String, val isEdit: Boolean = false) : TripUpdatesEvents()
    data class DisplayFullScreenProgressLoader(val isVisible: Boolean) : TripUpdatesEvents()
    data class DisplayToast(val message: String) : TripUpdatesEvents()
    data class DisplayError(val message: String) : TripUpdatesEvents()
    data class DisplayHotelMessages(val message: String) : TripUpdatesEvents()
}
