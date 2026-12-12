package com.marriott.mrt.v10.features.trips.sub_features.home.view_model

import com.marriott.mrt.v10.features.trips.common.CurrentTripAction

/**
 * Generalized events sent back by the TripsTabs (Current, Past, Cancelled) that is observed
 * by the controlling view model [TripsViewModel].
 */
sealed interface TripsTabEvents {
    object OnUpdateComplete : TripsTabEvents
    object OnBookTripClicked : TripsTabEvents
    data class OnBookAgainClicked(val propertyCode: String) : TripsTabEvents
    data class OnErrorEncountered(val error: String) : TripsTabEvents
}

/**
 * Current Trips tab specific events sent to the [TripsViewModel] for handling.
 * Extends the [TripsTabEvents] so the tab can send both the generalized
 * events as well as these specific events that occur on the Current tab.
 */
sealed class CurrentTripsTabEvents : TripsTabEvents {
    object ScrollToShowMessageTile : CurrentTripsTabEvents()
    object OnActiveTripMissingClicked : CurrentTripsTabEvents()
    object OnClickMissingUpcomingTripInfo : CurrentTripsTabEvents()
    data class OnSharedKeyHotelDetailsClicked(val propertyCode: String) : CurrentTripsTabEvents()
    data class OnSharedKeyShowIdInfoClicked(val brandCode: String) : CurrentTripsTabEvents()
    data class ChatWithFrontDeskClicked(val confirmationNumber: String) : CurrentTripsTabEvents()
    data class OnClickTripAlerts(val confirmationNumber: String) : CurrentTripsTabEvents()
    data class CurrentTripItemClicked(val confirmationNumber: String) : CurrentTripsTabEvents()
    data class ServiceRequestsClicked(val confirmationNumber: String) : CurrentTripsTabEvents()
    data class CheckInClicked(val confirmationNumber: String) : CurrentTripsTabEvents()
    data class UnlockDoorClicked(val confirmationNumber: String) : CurrentTripsTabEvents()
    data class CheckOutClicked(val confirmationNumber: String) : CurrentTripsTabEvents()
    data class OnSonderCurrentStayClicked(val url: String) : CurrentTripsTabEvents()
    data class OnSonderUpcomingStayClicked(val confirmationNumber: String) : CurrentTripsTabEvents()
    data class OnSharedKeyClicked(
            val confirmationNumber: String,
            val sharedKeyToken: String
    ) : CurrentTripsTabEvents()

    //TODO: Delete this when trip alerts ff goes live
    data class OnTripActionClicked(
            val tripAction: CurrentTripAction,
            val confirmationNumber: String
    ) : CurrentTripsTabEvents()
}

/**
 * Past Trips tab specific events sent to the [TripsViewModel] for handling.
 * Extends the [TripsTabEvents] so the tab can send both the generalized
 * events as well as these specific events that occur on the Past tab.
 */
sealed class PastTripsTabEvents : TripsTabEvents {
    object OnClickMissingPastStayInfo : PastTripsTabEvents()
    data class HotelBillClicked(
            val startDate: String,
            val endDate: String,
            val propertyCode: String
    ) : PastTripsTabEvents()

    data class HotelBillUnavailable(
            val propertyName: String,
            val phoneNumber: String,
            val brandCode: String,
            val endDate: String
    ) : PastTripsTabEvents()

    data class PropertyClicked(val propertyCode: String) : PastTripsTabEvents()

    data class NavigateToCreateWishList(val propertyCode: String) : PastTripsTabEvents()
    data class DisplayConfirmationMessage(
            val defaultWishList: String,
            val propertyId: String,
    ) : PastTripsTabEvents()
}
