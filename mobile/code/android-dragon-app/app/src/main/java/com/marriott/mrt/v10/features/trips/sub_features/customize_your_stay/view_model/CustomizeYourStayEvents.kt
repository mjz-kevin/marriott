package com.marriott.mrt.v10.features.trips.sub_features.customize_your_stay.view_model

/**
 * Actions that can be taken from the Non Room Products page.
 */
sealed class CustomizeYourStayEvents {
    data object NavigateUp : CustomizeYourStayEvents()
    data class NavigateToWebView(val url: String) : CustomizeYourStayEvents()

    data class DisplayToast(
            val message: String,
            val isError: Boolean = false,
            val persistToast: Boolean = false
    ) : CustomizeYourStayEvents()
}
