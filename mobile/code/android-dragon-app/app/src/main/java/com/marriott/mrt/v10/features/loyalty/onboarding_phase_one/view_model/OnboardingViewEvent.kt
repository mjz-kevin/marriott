package com.marriott.mrt.v10.features.loyalty.onboarding_phase_one.view_model

sealed class OnboardingViewEvent {
    object NavigateToSignIn : OnboardingViewEvent()
    object NavigateToJoin : OnboardingViewEvent()
    object NavigateBackToApp : OnboardingViewEvent()
}
