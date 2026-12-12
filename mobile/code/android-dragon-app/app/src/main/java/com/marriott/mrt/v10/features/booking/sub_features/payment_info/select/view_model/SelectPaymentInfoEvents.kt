package com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view_model

import androidx.annotation.StringRes

/**
 * To handle the events related to between SelectPaymentInfoFragment and SelectPaymentInfoViewModel.
 */
sealed class SelectPaymentInfoEvents {
    object NavigateBack : SelectPaymentInfoEvents()
    object ScrollToTop : SelectPaymentInfoEvents()
    object NavigateToAddPaymentInfo : SelectPaymentInfoEvents()
    object OnSaveSelection : SelectPaymentInfoEvents()
    data class NavigateToEditPaymentInfo(val id: String) : SelectPaymentInfoEvents()
    data class NavigateToCoBrandWebView(val url: String) : SelectPaymentInfoEvents()
    data class DisplayFullScreenProgressLoader(val isVisible: Boolean) : SelectPaymentInfoEvents()
    data class DisplayMessage(@param:StringRes val message: Int) : SelectPaymentInfoEvents()
    data class DisplayErrorMessage(
        val errorMessage: String,
        val navigateBack: Boolean = false,
    ) : SelectPaymentInfoEvents()

    data class TrackApiError(val errorMessage: String) : SelectPaymentInfoEvents()
}
