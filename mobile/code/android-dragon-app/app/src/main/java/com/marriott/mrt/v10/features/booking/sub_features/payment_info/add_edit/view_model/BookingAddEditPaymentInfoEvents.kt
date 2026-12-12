package com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.v10.features.common.payments.AddEditPaymentEvents

/**
 * To handle the events related to between BookingAddEditPaymentInfoFragment and BookingAddEditPaymentInfoViewModel.
 */
sealed class BookingAddEditPaymentInfoEvents : AddEditPaymentEvents {
    data object NavigateBack : BookingAddEditPaymentInfoEvents()
    data object NavigateToCameraScanCard : BookingAddEditPaymentInfoEvents()
    data object UseTemporaryCard : BookingAddEditPaymentInfoEvents()
    data object HideSoftKeyboard : BookingAddEditPaymentInfoEvents()
    data object ShowCameraPermissionReminder : BookingAddEditPaymentInfoEvents()
    data object RequestCameraPermission : BookingAddEditPaymentInfoEvents()
    data class NavigateToReservationDetails(val confirmationNumber: String?) : BookingAddEditPaymentInfoEvents()

    @Deprecated("Cleanup when MRTNewReservationDetailsFeature is removed.")
    data class NavigateToLegacyReservationDetails(val confirmationNumber: String?) : BookingAddEditPaymentInfoEvents()
    data class DisplayFullScreenProgressLoader(val isVisible: Boolean) : BookingAddEditPaymentInfoEvents()
    data class DisplayMessage(@StringRes val message: Int) : BookingAddEditPaymentInfoEvents()
    data class DisplayErrorMessage(
            val errorMessage: String,
            val navigateBack: Boolean = false
    ) : BookingAddEditPaymentInfoEvents()

    data class TrackApiError(val errorMessage: String) : BookingAddEditPaymentInfoEvents()
}
