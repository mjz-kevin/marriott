package com.marriott.mrt.v10.features.loyalty.celebration.view_model

sealed class MRTCelebrationEvents {
    data object NavigateToExploreHotels : MRTCelebrationEvents()
    data object NavigateBack : MRTCelebrationEvents()
    data class NavigateToBenefitsFragment(val level: String) : MRTCelebrationEvents()
    data class NavigateToShare(val celebrationType: String) : MRTCelebrationEvents()
}
