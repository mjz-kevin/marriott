package com.marriott.mrt.v10.features.loyalty.sub_features.mfa

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPhoneModel
import com.marriott.mrt.v10.core.repositories.celebration.CelebrationRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.features.common.mfa.view.UpdateMobileNumberFragment
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.mfa.view_model.ProtectYourAccountAnalytics
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.mfa.view_model.ProtectYourAccountDialogEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.mfa.view_model.ProtectYourAccountDialogState
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.mfa.view_model.ProtectYourAccountDialogViewModel
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.mfa.view_model.ProtectYourAccountState
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.NudgeUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.NudgeViewType
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProtectYourAccountDialogViewModelTest :
    MarriottBaseViewModelTest<ProtectYourAccountDialogState, ProtectYourAccountDialogEvent, ProtectYourAccountDialogViewModel>() {

    private val nudgeUtils: NudgeUtils = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val celebrationRepository: CelebrationRepository = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val protectYourAccountAnalytics: ProtectYourAccountAnalytics = mockk(relaxed = true)

    private val nudgeDelayTimeMillis = 1000L + 500L

    override fun viewModelProvider() = ProtectYourAccountDialogViewModel(
            nudgeUtils = nudgeUtils,
            userRepository = userRepository,
            celebrationRepository = celebrationRepository,
            featureFlagRepository = featureFlagRepository,
            protectYourAccountAnalytics = protectYourAccountAnalytics
    )

    @Test
    fun `given need protect your account dialog is loaded when building initial state then current state is correct`() {
        // given
        setupViewModel()

        //when
        val viewState = viewModel.buildInitialState()

        //then
        viewState isEqualTo ProtectYourAccountDialogState(
                errorMsg = ""
        )
    }

    @Test
    fun `given need protect your account dialog is loaded when setUpAnalytics is called for new joiner then correct fun is called`() {
        // given
        every { celebrationRepository.getIsNewJoiner() } returns true
        setupViewModel()

        //then
        verify { protectYourAccountAnalytics.setState(ProtectYourAccountState.MFA_ONBOARDING_SCREEN) }
    }

    @Test
    fun `given need protect your account dialog is loaded when setUpAnalytics is called then correct fun is called`() {
        // given
        every { celebrationRepository.getIsNewJoiner() } returns false
        setupViewModel()

        //then
        verify { protectYourAccountAnalytics.setState(ProtectYourAccountState.MFA_NUDGE) }
    }

    @Test
    fun `given on close clicked when nudge type is dual nudge then correct event is triggered`() {
        runTest {
            // given
            every {
                nudgeUtils.getNudgeViewType(
                        any(), any(), any()
                )
            } returns NudgeViewType.DUAL_NUDGE
            setDataMock()
            setupViewModel()

            //when
            viewModel.onCloseClicked()

            //then
            advanceTimeBy(nudgeDelayTimeMillis)
            verify { protectYourAccountAnalytics.trackSkipClicked() }
            verifyEvent(ProtectYourAccountDialogEvent.NavigateToNotificationModalFragment)
        }
    }

    @Test
    fun `given on close clicked when nudge type is marketing nudge then correct event is triggered`() {
        runTest {
            // given
            every {
                nudgeUtils.getNudgeViewType(
                        any(), any(), any()
                )
            } returns NudgeViewType.MARKETING_NUDGE
            setDataMock()
            setupViewModel()

            //when
            viewModel.onCloseClicked()
            advanceTimeBy(nudgeDelayTimeMillis)

            //then
            verify { protectYourAccountAnalytics.trackSkipClicked() }
            verifyEvent(ProtectYourAccountDialogEvent.NavigateToMarketingConsentFragment)
        }
    }

    @Test
    fun `given on close clicked when nudge type is none then correct event is triggered`() {
        runTest {
            // given
            every {
                nudgeUtils.getNudgeViewType(
                        any(), any(), any()
                )
            } returns NudgeViewType.NONE
            setDataMock()
            setupViewModel()

            //when
            viewModel.onCloseClicked()
            advanceTimeBy(nudgeDelayTimeMillis)

            //then
            verify { protectYourAccountAnalytics.trackSkipClicked() }
            verifyEvent(ProtectYourAccountDialogEvent.NavigateCloseEvent)
        }
    }

    @Test
    fun `given on close clicked when user info is error then correct event is triggered`() {
        // given
        coEvery {
            userRepository.userInfo.observeUser()
        } returns flowOf(
                LoadingState.Error(defaultData<UserInfoModel>())
        )
        setupViewModel()

        //when
        viewModel.onCloseClicked()

        //then
        verify { protectYourAccountAnalytics.trackSkipClicked() }
        verifyEvent(ProtectYourAccountDialogEvent.NavigateToNotificationModalFragment, 0)
        verifyEvent(ProtectYourAccountDialogEvent.NavigateToMarketingConsentFragment, 0)
        verifyEvent(ProtectYourAccountDialogEvent.NavigateCloseEvent, 0)
    }

    @Test
    fun `given on getStarted when phone number is not empty clicked then correct event is triggered`() {
        // given
        mockkStatic(UpdateMobileNumberFragment::class)
        setDataMock()
        setupViewModel()

        //when
        viewModel.onGetStartedClicked()

        //then
        verify { protectYourAccountAnalytics.trackEnableClicked() }
        verifyEvent(
                ProtectYourAccountDialogEvent.NavigateToMFAFragment("")
        )
    }

    @Test
    fun `given on getStarted when phone number is empty clicked then correct event is triggered`() {
        // given
        mockkStatic(UpdateMobileNumberFragment::class)
        coEvery {
            userRepository.userInfo.observeUser()
        } returns flowOf(
                LoadingState.Success(
                        defaultData<UserInfoModel>().copy(
                                phones = emptyList()
                        )
                )
        )
        setupViewModel()

        //when
        viewModel.onGetStartedClicked()

        //then
        verify { protectYourAccountAnalytics.trackEnableClicked() }
        verifyEvent(
                ProtectYourAccountDialogEvent.NavigateToMFAFragment(
                        UpdateMobileNumberFragment::class.simpleName
                )
        )
    }

    private fun setDataMock() {
        coEvery {
            userRepository.userInfo.observeUser()
        } returns flowOf(
                LoadingState.Success(buildUserInfoModel())
        )

        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_SHOW_DUAL_NUDGE
            )
        } returns true

        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_SHOW_MARKETING_NUDGE
            )
        } returns true
    }

    private fun buildUserInfoModel() = defaultData<UserInfoModel>().copy(
            customerId = "customerId",
            givenName = "Test",
            phones = listOf(
                    UserPhoneModel(
                            countryCode = "IN",
                            phoneCode = "+91",
                            phoneNumber = "0123456789",
                            phoneTypeDescription = "mobile"
                    )
            )
    )

}
