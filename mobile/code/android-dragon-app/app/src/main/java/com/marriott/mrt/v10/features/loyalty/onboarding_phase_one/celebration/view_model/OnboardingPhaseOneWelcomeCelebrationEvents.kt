package com.marriott.mrt.v10.features.loyalty.onboarding_phase_one.celebration.view_model

/**
 * [OnboardingPhaseOneWelcomeCelebrationEvents] sealed class is responsible to send
 * the multiple of events for respective functionality
 */
sealed class OnboardingPhaseOneWelcomeCelebrationEvents {
    data object NavigateToHome : OnboardingPhaseOneWelcomeCelebrationEvents()
    data object NavigateBack : OnboardingPhaseOneWelcomeCelebrationEvents()
    data object NavigateToAccountDetails : OnboardingPhaseOneWelcomeCelebrationEvents()
    data object StartConfetti : OnboardingPhaseOneWelcomeCelebrationEvents()
    data class NavigateToBookATrip(
        val isMGPLocationSearchRedesignEnabled: Boolean
    ) : OnboardingPhaseOneWelcomeCelebrationEvents()
    data class MboxNavigation(val uri: String) : OnboardingPhaseOneWelcomeCelebrationEvents()
}
