package com.marriott.mrt.v10.features.loyalty.celebration.view_model

sealed class WelcomeCelebrationEvents {
    data object NavigateToExploreHotels : WelcomeCelebrationEvents()
    data object NavigateBack : WelcomeCelebrationEvents()
    data class NavigateToBenefits(val level: String) : WelcomeCelebrationEvents()
    data class NavigateToBookATrip(val isMGPLocationSearchRedesignEnabled: Boolean) : WelcomeCelebrationEvents()
    data class NavigateToShare(val celebrationType: String) : WelcomeCelebrationEvents()
}
