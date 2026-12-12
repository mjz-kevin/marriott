package com.marriott.mrt.v10.features.trips.sub_features.find_reservation.view_model

sealed class FindReservationDialogEvent {
    data object NavigateBackEvent : FindReservationDialogEvent()
    data object NavigateToConfirmationInfoDialog : FindReservationDialogEvent()
    data class NavigateToReservationDetailsEvent(
            val confirmationNumber: String,
            val startDate: String,
            val endDate: String,
            val itemId: String,
            val propertyCode: String,
            val orderId: String
    ) : FindReservationDialogEvent()

    @Deprecated("Cleanup when MRTNewReservationDetailsFeature is removed.")
    data class NavigateToLegacyReservationDetailsEvent(
            val confirmationNumber: String,
            val startDate: String,
            val endDate: String,
            val itemId: String,
            val propertyCode: String,
            val orderId: String
    ) : FindReservationDialogEvent()

    data class OnFirstFailureEvent(
            val errorMessage: String?
    ) : FindReservationDialogEvent()

    data class OnMultipleFailureEvent(
            val errorMessage: String,
            val callCustomerCareNumber: String = ""
    ) : FindReservationDialogEvent()

    data class NavigateToPhoneCall(val phoneNumber: String) : FindReservationDialogEvent()
}
