package com.marriott.mrt.v10.features.booking.sub_features.dining_details.view_model

sealed class DiningDetailsEvents {
    object NavigateBack : DiningDetailsEvents()
    object DisplayErrorMessage : DiningDetailsEvents()
    data class NavigateToWebView(val url: String) : DiningDetailsEvents()
    data class NavigateToDialer(val phoneNumber: String) : DiningDetailsEvents()
    data class ShareDiningDetails(val title: String, val content: String, val pageName: String) : DiningDetailsEvents()
}
