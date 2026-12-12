package com.marriott.mrt.v10.features.booking.sub_features.home.view_model

/**
 * To handle the events related to between BookingFragment and BookingViewModel
 */
sealed class BookingEvents {
    data object NavigateToWishListPrompt : BookingEvents()
    data class NavigateToSearchLocation(
            val isMGPLocationSearchRedesignEnabled: Boolean,
            val isSearchBarAnimationEnabled: Boolean
    ) : BookingEvents()
    data object NavigateToHome : BookingEvents()
    data class NavigateToSearchOptions(val isMGPYourSearchEnabled: Boolean) : BookingEvents()
    data object NavigateToSearchCalendar : BookingEvents()
    data object NavigateToRoomList : BookingEvents()
    data object NavigateToReviewReservation : BookingEvents()
    data class DisplayFullScreenProgressLoader(val isVisible: Boolean) : BookingEvents()
    data class NavigateToSearchResults(val requireLocation: Boolean) : BookingEvents()
    data class NavigateToHotelDetails(val propertyCode: String) : BookingEvents()
    data class NavigateToEventDetails(val eventId: String, val eventType: String) : BookingEvents()
    data class NavigateToOfferDetails(val offerId: String, val pageName: String) : BookingEvents()
    data class NavigateToWeb(val url: String, val title: String? = null) : BookingEvents()
    data class NavigateToShare(
            val text: String,
            val pageName: String,
            val propertyCode: String,
            val emailSubject: String
    ) : BookingEvents()
    data class DisplayMessage(val message: String) : BookingEvents()
    data class DisplayErrorMessage(val errorMessage: String) : BookingEvents()
    data class DisplayConfirmationMessage(
            val defaultWishList: String,
            val propertyId: String,
            val primaryImageUrl: String
    ) : BookingEvents()
}
