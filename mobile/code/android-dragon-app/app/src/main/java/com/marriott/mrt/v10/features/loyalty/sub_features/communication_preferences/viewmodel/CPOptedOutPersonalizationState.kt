package com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel

data class CPOptedOutPersonalizationState(
        val isOptedOut: Boolean = false,
        val switchAdaContentDescription: String,
        val isLoading: Boolean = false
)
