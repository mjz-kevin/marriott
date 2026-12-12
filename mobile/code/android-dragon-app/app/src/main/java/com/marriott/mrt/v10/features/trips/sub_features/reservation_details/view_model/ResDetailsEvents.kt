package com.marriott.mrt.v10.features.trips.sub_features.reservation_details.view_model

import com.marriott.mrt.v10.core.persistence.models.join.PrefillJoinUserInfo

sealed class ResDetailsEvents {
    data object NavigateBackEvent : ResDetailsEvents()
    data object LoadUpgradeOptionsWithViewScope : ResDetailsEvents()
    data class DisplayFullScreenProgressLoader(val isVisible: Boolean) : ResDetailsEvents()
    data class DisplaySummaryOfChargesMessageDialog(val tripId: String) : ResDetailsEvents()
    data class DisplayModifyBookingConfirmationDialog(val message: String) : ResDetailsEvents()

    data class DisplayToast(val message: String, val isError: Boolean = false) :
        ResDetailsEvents()

    data class DisplayErrorMessage(
            val isCancellationMessage: Boolean,
            val phoneNumber: String
    ) : ResDetailsEvents()

    sealed class ResDetailsNavEvents : ResDetailsEvents() {
        data object NavigateToCancelledTripsTab : ResDetailsNavEvents()
        data class NavigateToWeb(val url: String) : ResDetailsNavEvents()
        data class NavigateToCoBrandWebView(val url: String) : ResDetailsNavEvents()
        data class NavigateToNUARequest(val tripId: String) : ResDetailsNavEvents()
        data class NavigateToRoomDetails(val tripId: String) : ResDetailsNavEvents()
        data class NavigateToModifyBooking(val tripId: String) : ResDetailsNavEvents()
        data class NavigateToModifyPayment(val tripId: String) : ResDetailsNavEvents()
        data class NavigateToDialer(val phoneNumber: String) : ResDetailsNavEvents()
        data class NavigateToHotelDetail(val propertyCode: String) : ResDetailsNavEvents()
        data class NavigateToCurrentTripsTab(val message: String? = null) : ResDetailsNavEvents()
        data class NavigateToMemberPrompt(val prefillJoinUserInfo: PrefillJoinUserInfo?) :
            ResDetailsNavEvents()

        data class NavigateToRoomUpgrade(val tripId: String, val propertyCode: String) :
            ResDetailsNavEvents()

        data class NavigateToCancellationFeeDialog(val fee: Double, val currency: String) :
            ResDetailsNavEvents()

        data class NavigateToCancellationConfirmationDialog(
                val title: String,
                val message: String
        ) : ResDetailsNavEvents()

        data class NavigateToPhotoFragment(
                val roomType: String,
                val imageUrl: String,
                val propertyCode: String,
                val propertyName: String?
        ) : ResDetailsNavEvents()

        data class NavigateToCustomizeYourStay(
                val tripId: String,
                val brandCode: String,
                val propertyCode: String
        ) : ResDetailsNavEvents()
    }
}
