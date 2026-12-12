package com.marriott.mrt.v10.features.trips.sub_features.home.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

/**
 * To handle the events related to between Trips Fragment and TripsViewModel.
 */
sealed class TripEvents {
    object ScrollToTop : TripEvents()
    object OnLoading : TripEvents()
    object OnUpdate : TripEvents()
    object NavigateToFindReservation : TripEvents()
    object NavigateToChatConversation : TripEvents()
    data class NavigateToPreArrivalSonderBottomSheet(val confirmationNumber: String) : TripEvents()
    data class NavigateToBookSearchLocation(val isMGPLocationSearchRedesignEnabled: Boolean) : TripEvents()
    data class NavigateToWebView(val url: String) : TripEvents()
    data class NavigateToHotelDetails(val propertyCode: String) : TripEvents()
    data class NavigateToCreateWishList(val propertyCode: String) : TripEvents()
    data class NavigateToCheckIn(
            val confirmationNumber: String,
            val pageName: String,
            val isRedesignEnabled: Boolean,
    ) : TripEvents()
    data class NavigateToCheckOut(val confirmationNumber: String) : TripEvents()
    data class NavigateToChatMessage(val confirmationNumber: String) : TripEvents()
    data class NavigateToGuestExperience(val confirmationNumber: String, val isFadeEnabled: Boolean) : TripEvents()
    data class NavigateToServiceRequests(val confirmationNumber: String) : TripEvents()
    data class NavigateToTripAlerts(val confirmationNumber: String) : TripEvents()
    data class NavigateToMobileKey(
            val confirmationNumber: String,
            val sharedKeyToken: String? = null,
            val shouldTriggerUnlock: Boolean = false
    ) : TripEvents()
    data class NavigateToShare(
        val message: String,
        val emailSubject: String,
        val analyticsPageName: String
    ) : TripEvents()
    data class NavigateToHotelBill(
            val startDate: String,
            val endDate: String,
            val propertyCode: String
    ) : TripEvents()

    data class NavigateToHotelBillUnavailable(
            val propertyName: String,
            val phoneNumber: String,
            val brandCode: String,
            val endDate: String
    ) : TripEvents()

    data class DisplayMessage(val message: String, val isAdded: Boolean) : TripEvents()
    data class DisplayErrorMessage(val errorMessage: String) : TripEvents()
    data class DisplayConfirmationMessage(
            val defaultWishList: String,
            val propertyId: String,
            val primaryImageUrl: String = ""
    ) : TripEvents()

    data class DisplayMessageModal(
            @StringRes val titleRes: Int,
            @StringRes val bodyRes: Int,
            val detailResList: List<Int>,
            @StringRes val buttonRes: Int
    ) : TripEvents()

    data class DisplayMessageModalWithButton(
            @StringRes val titleRes: Int,
            @StringRes val bodyRes: Int,
            val detailResList: List<Int>,
            @StringRes val buttonRes: Int
    ) : TripEvents()

    data class NavigateToActionDialog(
            @DrawableRes val icon: Int,
            @StringRes val title: Int,
            @StringRes val subtitle: Int,
            @StringRes val button: Int,
            val brandCode: String,
            val dialogId: String? = null,
    ) : TripEvents()

}
