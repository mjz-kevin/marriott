package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.request_mobile_key.view_model

sealed class RequestMobileKeyEvents {
    object NavigateBack : RequestMobileKeyEvents()
    data class RequestMobileKey(val termsAccepted: Boolean) : RequestMobileKeyEvents()
    data class ViewTermsAndConditions(val url: String) : RequestMobileKeyEvents()
}
