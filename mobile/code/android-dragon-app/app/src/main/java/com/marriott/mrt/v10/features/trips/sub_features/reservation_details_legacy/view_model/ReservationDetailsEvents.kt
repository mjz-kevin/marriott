package com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.view_model

import com.marriott.mrt.v10.core.persistence.models.join.PrefillJoinUserInfo

@Deprecated("Use the ReservationDetailsEvents under the reservation_details package.")
sealed class ReservationDetailsEvents {
    data object NavigateBackEvent : ReservationDetailsEvents()
    data object NavigateToCancelledTripsTab : ReservationDetailsEvents()
    data class NavigateToMemberPrompt(val prefillJoinUserInfo: PrefillJoinUserInfo?) : ReservationDetailsEvents()
    data class NavigateToTrips(val message: String? = null) : ReservationDetailsEvents()
    data class NavigateToModifyBookingDialog(val confirmationNumber: String) :
        ReservationDetailsEvents()

    data class NavigateToModifyOrCancelGroupBookingDialog(val title: Int, val body: Int, val propertyPhoneNumber: String) :
        ReservationDetailsEvents()
    data class NavigateToModifyPayment(val confirmationNumber: String) : ReservationDetailsEvents()
    data class NavigateToRateDetailsDialog(val confirmationNumber: String) : ReservationDetailsEvents()
    data class NavigateToCoBrandWebView(val url: String) : ReservationDetailsEvents()
    data object NavigateToRoomList : ReservationDetailsEvents()
    data class NavigateToPetPolicyInfo(val propertyId: String) : ReservationDetailsEvents()
    data class NavigateToCancellationConfirmationDialog(
            val message: String,
            val title: String
    ) : ReservationDetailsEvents()

    data class NavigateToCancellationFeeDialog(val fee: Double, val currency: String) : ReservationDetailsEvents()
    data class NavigateToCancelSomeRoomsConfirmationDialog(val url: String) : ReservationDetailsEvents()
    data class DisplayErrorMessage(
            val isCancellationMessage: Boolean,
            val phoneNumber: String
    ) : ReservationDetailsEvents()

    data class NavigateToWeb(val url: String) : ReservationDetailsEvents()
    data class NavigateToNUARequest(val tripId: String) : ReservationDetailsEvents()
    data class DisplayToast(val message: String) : ReservationDetailsEvents()
    data class DisplayError(val message: String) : ReservationDetailsEvents()
    data class DisplayFullScreenProgressLoader(val isVisible: Boolean) : ReservationDetailsEvents()
    data class NavigateToPhoneCall(val phoneNumber: String) : ReservationDetailsEvents()
}
