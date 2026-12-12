package com.marriott.mrt.v10.features.booking.sub_features.customize_your_stay.view_model

/**
 * Actions that can be taken from the Non Room Products page.
 */
sealed class CustomizeYourStayEvents {
    data object NavigateUp : CustomizeYourStayEvents()
    data object NavigateToReviewReservation : CustomizeYourStayEvents()
    data class NavigateToWebView(val url: String) : CustomizeYourStayEvents()
    data class DisplayWarningMessage(val errMessage: String) : CustomizeYourStayEvents()
}
