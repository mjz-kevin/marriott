package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model

sealed class ShareYourKeyEvents {
    object NavigateBack : ShareYourKeyEvents()
    data class DisplayTermsOfUse(val url: String?) : ShareYourKeyEvents()
    object DisplayErrorMessage : ShareYourKeyEvents()
    data class NavigateToShare(val shareKeyContent: String) : ShareYourKeyEvents()
}
