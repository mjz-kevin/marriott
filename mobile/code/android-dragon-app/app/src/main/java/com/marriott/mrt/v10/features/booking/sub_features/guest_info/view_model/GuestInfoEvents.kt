package com.marriott.mrt.v10.features.booking.sub_features.guest_info.view_model

import androidx.annotation.IdRes

sealed class GuestInfoEvents {
    object NavigateBack : GuestInfoEvents()
    object HideSoftKeyboard : GuestInfoEvents()
    object AccessibilityErrorAnnouncement : GuestInfoEvents()
    data class ScrollToViewId(@IdRes val id: Int) : GuestInfoEvents()
    data class NavigateToWebView(val destinationUrl: String) : GuestInfoEvents()
    data class DisplayErrorMessage(val errorMessage: String, val navigateBack: Boolean = false) : GuestInfoEvents()
    data class TrackApiError(val errorMessage: String) : GuestInfoEvents()
    data class NavigateToCountryList(
        val selectedCountryCode: String,
        val isRegionCodeSelect: Boolean
    ) : GuestInfoEvents()
    data class NavigateToStateList(val selectedCountryCode: String) : GuestInfoEvents()
}
