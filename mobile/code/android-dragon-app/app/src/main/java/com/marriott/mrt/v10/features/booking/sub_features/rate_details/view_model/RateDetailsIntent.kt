package com.marriott.mrt.v10.features.booking.sub_features.rate_details.view_model

sealed class RateDetailsIntent {
    data class InitRateDetails(
        val isTerms: Boolean,
        val confirmationNumber: String?,
        val isRateListScreen: Boolean,
    ) : RateDetailsIntent()

    data object OnBackClicked : RateDetailsIntent()

    data object OnRateSelected : RateDetailsIntent()

    data object OnRetryClicked : RateDetailsIntent()
}
