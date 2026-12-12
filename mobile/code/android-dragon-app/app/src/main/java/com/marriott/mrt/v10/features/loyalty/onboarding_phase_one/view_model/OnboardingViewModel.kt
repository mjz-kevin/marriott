package com.marriott.mrt.v10.features.loyalty.onboarding_phase_one.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.repositories.onboarding.OnboardingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val authManager: AuthManager,
    onboardingRepository: OnboardingRepository,
    private val onboardingAnalytics: OnboardingAnalytics,
) : MarriottBaseViewModel<OnboardingViewState, OnboardingViewEvent>(onboardingAnalytics) {

    init {
        viewModelScope.launch {
            checkIfUserHasSignedIn()
        }
        onboardingRepository.updateLastShownOnboarding()
    }

    override fun buildInitialState(): OnboardingViewState = OnboardingViewState()

    private suspend fun checkIfUserHasSignedIn() {
        val initialCustomerId = authManager.customerIdOrEmpty
        authManager.customerIdFlow.collect { customerId ->
            if (initialCustomerId.isEmpty() && customerId.isNotEmpty()) {
                // user has signed in / joined - leave onboarding screen
                sendEvent(OnboardingViewEvent.NavigateBackToApp)
            }
        }
    }

    fun onSignInClicked() {
        sendEvent(OnboardingViewEvent.NavigateToSignIn)
        onboardingAnalytics.trackSignInClicked()
    }

    fun onJoinClicked() {
        sendEvent(OnboardingViewEvent.NavigateToJoin)
        onboardingAnalytics.trackJoinClicked()
    }

    fun onContinueAsGuestClicked() {
        sendEvent(OnboardingViewEvent.NavigateBackToApp)
        onboardingAnalytics.trackContinueAsGuestClicked()
    }
}
