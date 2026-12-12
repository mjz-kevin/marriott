package com.marriott.mrt.v10.features.loyalty.onboarding_phase_one

import android.content.SharedPreferences
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.repositories.onboarding.OnboardingRepository
import com.marriott.mrt.v10.features.loyalty.onboarding_phase_one.view_model.OnboardingAnalytics
import com.marriott.mrt.v10.features.loyalty.onboarding_phase_one.view_model.OnboardingViewEvent
import com.marriott.mrt.v10.features.loyalty.onboarding_phase_one.view_model.OnboardingViewModel
import com.marriott.mrt.v10.features.loyalty.onboarding_phase_one.view_model.OnboardingViewState
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import javax.inject.Named

class OnboardingPhaseOneViewModelTest :
    MarriottBaseViewModelTest<OnboardingViewState, OnboardingViewEvent, OnboardingViewModel>() {
    private val authManager: AuthManager = mockk(relaxed = true)
    private val onboardingAnalytics: OnboardingAnalytics = mockk(relaxed = true)

    @Named(SharedPreferenceConstants.OnboardPrefs.NAME)
    private val sharedPrefs: SharedPreferences = mockk(relaxed = true)

    override fun viewModelProvider() = OnboardingViewModel(
        authManager = authManager,
        onboardingRepository = OnboardingRepository(sharedPrefs = sharedPrefs),
        onboardingAnalytics = onboardingAnalytics
    )

    @Test
    fun `initial state check`() {
        setupViewModel()
        viewModel.buildInitialState() isEqualTo OnboardingViewState()
    }

    @Test
    fun `given user is already signed in when init viewmodel then expect navigate back to app`() {
        // given
        every { authManager.customerIdOrEmpty } returns ""
        every { authManager.customerIdFlow } returns flowOf("customerId")

        // when
        setupViewModel()

        // then
        verifyEvent(OnboardingViewEvent.NavigateBackToApp)
    }

    @Test
    fun `given user is not signed in and initialCustomerId is not empty when init viewmodel then expect navigate back to app is ZERO`() {
        // given
        every { authManager.customerIdOrEmpty } returns "customerId"
        every { authManager.customerIdFlow } returns flowOf("customerId")

        // when
        setupViewModel()

        // then
        verifyEvent(OnboardingViewEvent.NavigateBackToApp, exactly = 0)
    }

    @Test
    fun `given user is not signed in and customerId is empty when init viewmodel then expect navigate back to app is ZERO`() {
        // given
        every { authManager.customerIdOrEmpty } returns ""
        every { authManager.customerIdFlow } returns flowOf("")

        // when
        setupViewModel()

        // then
        verifyEvent(OnboardingViewEvent.NavigateBackToApp, exactly = 0)
    }

    @Test
    fun `given user is not signed in and customerId is empty and initialCustomerId is not empty when init viewmodel then expect navigate back to app is ZERO`() {
        // given
        every { authManager.customerIdOrEmpty } returns "customerId"
        every { authManager.customerIdFlow } returns flowOf("")

        // when
        setupViewModel()

        // then
        verifyEvent(OnboardingViewEvent.NavigateBackToApp, exactly = 0)
    }

    @Test
    fun `given viewModel is initialized when signIn button clicked then verify event and analytics are correctly triggered`() {
        // given
        setupViewModel()

        // when
        viewModel.onSignInClicked()

        // then
        verifyEvent(OnboardingViewEvent.NavigateToSignIn)
        verify {
            onboardingAnalytics.trackSignInClicked()
        }
    }

    @Test
    fun `given viewModel is initialized when join button clicked then verify event and analytics are correctly triggered`() {
        // given
        setupViewModel()

        // when
        viewModel.onJoinClicked()

        // then
        verifyEvent(OnboardingViewEvent.NavigateToJoin)
        verify {
            onboardingAnalytics.trackJoinClicked()
        }
    }

    @Test
    fun `given viewModel is initialized when continue to guest button clicked then verify event and analytics are correctly triggered`() {
        // given
        setupViewModel()

        // when
        viewModel.onContinueAsGuestClicked()

        // then
        verifyEvent(OnboardingViewEvent.NavigateBackToApp)
        verify {
            onboardingAnalytics.trackContinueAsGuestClicked()
        }
    }
}
