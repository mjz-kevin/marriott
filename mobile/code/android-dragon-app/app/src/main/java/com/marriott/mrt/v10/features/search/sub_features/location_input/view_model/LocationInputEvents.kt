package com.marriott.mrt.v10.features.search.sub_features.location_input.view_model

/**
 * To handle the events between locationInputDialogFragment and LocationInputViewModel
 */
sealed class LocationInputEvents {
    data object NavigateBack : LocationInputEvents()
    data object OnCancelSearch : LocationInputEvents()
    data object NavigateToMapView : LocationInputEvents()
    data object NavigateToRoomList : LocationInputEvents()
    data object NavigateToReviewReservation : LocationInputEvents()
    data class NavigateToSearchOptions(val isMGPYourSearchEnabled: Boolean) : LocationInputEvents()
    data object NavigateToCalendar : LocationInputEvents()
    data class NavigateToHotelDetails(val propertyCode: String) : LocationInputEvents()
    data class NavigateToEventDetails(val eventId: String) : LocationInputEvents()
    data object RequestLocationPermission : LocationInputEvents()
    data object LocationDisabledError : LocationInputEvents()
    data object LocationPermissionError : LocationInputEvents()
    data class DisplayErrorMessage(val errorMessage: String, val navigateBack: Boolean = false) : LocationInputEvents()
    data class DisplayFullScreenProgressLoader(val isVisible: Boolean) : LocationInputEvents()
    data object NavigateToSearchResults : LocationInputEvents()

    /**
     * A recent search entry was tapped. The dialog closes without touching the booking: the
     * landing screen restores the criteria of the recent search identified by [recentSearchId]
     * from its own source of truth, then runs the search.
     */
    data class NavigateBackWithRecentSearch(val recentSearchId: String) : LocationInputEvents()

    data class ShowLocationRationaleDialog(
            val titleRes: Int,
            val contentRes: Int,
            val buttonRes: Int
    ) : LocationInputEvents()
    data object NavigateToConfirmationDeletionSearchHistoryPage : LocationInputEvents()
}
