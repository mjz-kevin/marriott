package com.marriott.mrt.v10.features.booking.sub_features.rate_verification.view_model

sealed class RateVerificationIntent {
    data object NavigateBack : RateVerificationIntent()
    data object OnVerifyEmploymentClicked : RateVerificationIntent()
    data class OnButtonLoadingChanged(val isLoading: Boolean) : RateVerificationIntent()
}
