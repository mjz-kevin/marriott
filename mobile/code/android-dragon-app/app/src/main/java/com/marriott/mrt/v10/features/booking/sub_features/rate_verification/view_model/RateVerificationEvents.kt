package com.marriott.mrt.v10.features.booking.sub_features.rate_verification.view_model

sealed class RateVerificationEvents {
    data object NavigateBack : RateVerificationEvents()
    data class NavigateToQrvPortal(val url: String) : RateVerificationEvents()
}
