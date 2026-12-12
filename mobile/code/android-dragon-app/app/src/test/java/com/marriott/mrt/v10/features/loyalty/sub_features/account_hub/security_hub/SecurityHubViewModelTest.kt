package com.marriott.mrt.v10.features.loyalty.sub_features.account_hub.security_hub

import android.widget.CompoundButton
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.BiometricUtil
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.features.common.mfa.utils.MFAUtils
import com.marriott.mrt.v10.features.loyalty.account_hub.security_hub.viewModel.SecurityHubAnalytics
import com.marriott.mrt.v10.features.loyalty.account_hub.security_hub.viewModel.SecurityHubEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.security_hub.viewModel.SecurityHubState
import com.marriott.mrt.v10.features.loyalty.account_hub.security_hub.viewModel.SecurityHubViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.util.Locale

class SecurityHubViewModelTest :
    MarriottBaseViewModelTest<SecurityHubState, SecurityHubEvent, SecurityHubViewModel>() {

    private val authManager: AuthManager = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val mfaUtils: MFAUtils = mockk(relaxed = true)
    private val biometricUtil: BiometricUtil = mockk(relaxed = true)
    private val analytics: SecurityHubAnalytics = mockk(relaxed = true)

    override fun viewModelProvider() =
            SecurityHubViewModel(
                    authManager = authManager,
                    userRepository = userRepository,
                    featureFlagRepository = featureFlagRepository,
                    mfaUtils = mfaUtils,
                    biometricUtil = biometricUtil,
                    analytics = analytics
            )

    override fun setup() {
        super.setup()
        mockkObject(DeviceUtils.Application)
        setupInitialMocks()
    }

    override fun tearDown() {
        super.tearDown()
        unmockkAll()
    }

    @Test
    fun `given view model is initialized when building initial state then state is correct`() {
        // given
        setupViewModel()

        // when
        val initialState = viewModel.buildInitialState()

        // then
        initialState isEqualTo SecurityHubState(
                showMFASwitch = false,
                isMFAEnabled = false,
                isBiometricEnabled = false,
                touchIdEnabled = false
        )
    }

    @Test
    fun `given biometric hardware isn't available when updating state then verify isBiometricEnabled is set to false`() {
        // given
        every {
            biometricUtil.isBiometricHardwareAvailable()
        } returns false

        // when
        setupViewModel()
        viewModel.setBiometricOptions()

        // then
        verify {
            biometricUtil.setEnableBiometric(false)
        }
        currentState.isBiometricEnabled.isFalse()
    }

    @Test
    fun `given biometric hardware is available when updating state then verify isBiometricEnabled is set to true`() {
        // given
        every {
            biometricUtil.isBiometricHardwareAvailable()
        } returns true

        // when
        setupViewModel()
        viewModel.setBiometricOptions()

        // then

        currentState.isBiometricEnabled.isTrue()
    }

    @Test
    fun `given updateBiometrics is called when updating state to true verify state is updated correctly`() {
        // given
        setupViewModel()

        viewModel.updateBiometrics(true)

        // when
        val touchIdEnable = currentState.touchIdEnabled

        // then
        touchIdEnable.isTrue()
    }

    @Test
    fun `given updateBiometrics is called when updating state to false verify state is updated correctly`() {
        // given
        setupViewModel()

        viewModel.updateBiometrics(false)

        // when
        val touchIdEnable = currentState.touchIdEnabled

        // then
        touchIdEnable.isFalse()
    }

    @Test
    fun `given onTouchIdCheckedChanged is called when updating state to true then verify state is updated correctly`() {
        // given
        setupViewModel()

        val compoundButton: CompoundButton = mockk(relaxed = true)
        viewModel.onTouchIdCheckedChanged(compoundButton, true)

        // when
        val isTouchIdEnable = currentState.touchIdEnabled

        // then
        verify {
            biometricUtil.setEnableBiometric(true)
        }
        isTouchIdEnable.isTrue()
    }

    @Test
    fun `given onTouchIdCheckedChanged is called when updating state to false then verify state is updated correctly`() {
        // given
        setupViewModel()

        val compoundButton: CompoundButton = mockk(relaxed = true)
        viewModel.onTouchIdCheckedChanged(compoundButton, false)

        // when
        val isTouchIdEnable = currentState.touchIdEnabled

        // then
        verify {
            biometricUtil.setEnableBiometric(false)
        }
        isTouchIdEnable.isFalse()
    }

    @Test
    fun `given onClickBack is called when sending event then event is captured`() {
        // given
        setupViewModel()

        viewModel.onClickBack()

        // then
        verifyEvent(
                SecurityHubEvent.NavigateBack
        )
    }

    @Test
    fun `given globalmfa is enabled and country is not china when updating state isMFAEnabled is true`() =
            runTest {
                // given
                coEvery {
                    featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MFA_GLOBAL_FEATURE)
                } returns true

                // when
                setupViewModel()

                val shouldShowMFASwitch = viewModel.shouldShowMFASwitch(Locale.FRANCE.country)

                // then
                shouldShowMFASwitch.isTrue()
            }

    @Test
    fun `given globalmnfa is enabled and country is china when checking if switch should show false is returned`() {
        // given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MFA_GLOBAL_FEATURE)
        } returns true

        // when
        setupViewModel()

        val shouldShowMFASwitch = viewModel.shouldShowMFASwitch(Locale.CHINA.country)

        // then
        shouldShowMFASwitch.isFalse()
    }

    @Test
    fun `given us canada mfa is enabled and country is us when country is us then toggle is displayed`() {
        // given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MFA_GLOBAL_FEATURE)
        } returns false

        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MFA_USA_AND_CANADA_ONLY_FEATURE)
        } returns true

        // when
        setupViewModel()

        val shouldShowMFASwitch = viewModel.shouldShowMFASwitch(Locale.US.country)

        shouldShowMFASwitch.isTrue()
    }

    @Test
    fun `given us canada mfa is enabled when country is canada then toggle is displayed`() {
        // given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MFA_GLOBAL_FEATURE)
        } returns false

        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MFA_USA_AND_CANADA_ONLY_FEATURE)
        } returns true

        // when
        setupViewModel()

        val shouldShowMFASwitch = viewModel.shouldShowMFASwitch(Locale.CANADA.country)

        shouldShowMFASwitch.isTrue()
    }

    @Test
    fun `given us canada mfa is enabled when country is not us or canada then toggle is displayed`() {
        // given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MFA_GLOBAL_FEATURE)
        } returns false

        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MFA_USA_AND_CANADA_ONLY_FEATURE)
        } returns true

        // when
        setupViewModel()

        val shouldShowMFASwitch = viewModel.shouldShowMFASwitch(Locale.FRANCE.country)

        shouldShowMFASwitch.isFalse()
    }

    @Test
    fun `given HRT FF is true when Enabling Enhanced Security and api is successful then verify State`() {
        // given
        val compoundButton: CompoundButton = mockk(relaxed = true)
        every {
            compoundButton.isPressed
        } returns true

        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns true

        every {
            authManager.customerIdOrEmpty
        } returns "id"

        coEvery {
            userRepository.updateCustomerAuthPreferenceWithHrt("id", true)
        } returns flowOf(LoadingState.Success(true))

        // when
        setupViewModel()
        viewModel.onEnableSecurityCheckedChanged(compoundButton, true)

        // Then
        currentState.isMFAEnabled.isTrue()
        verifyEvent(
                SecurityHubEvent.OnMFAToggleSuccess(true)
        )
    }

    @Test
    fun `given HRT FF is true when disable Enhanced Security and api is successful then verify State`() {
        // given
        val compoundButton: CompoundButton = mockk(relaxed = true)
        every {
            compoundButton.isPressed
        } returns true

        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns true

        every {
            authManager.customerIdOrEmpty
        } returns "id"

        coEvery {
            userRepository.updateCustomerAuthPreferenceWithHrt("id", false)
        } returns flowOf(LoadingState.Success(true))

        // when
        setupViewModel()
        viewModel.onEnableSecurityCheckedChanged(compoundButton, false)

        // Then
        currentState.isMFAEnabled isEqualTo false
        verifyEvent(
                SecurityHubEvent.OnMFAToggleSuccess(false)
        )
    }

    @Test
    fun `given HRT FF is true when Enabling Enhanced Security toggle to invoke the API call then on failure verify the error message event correctly sent`() {
        // given
        val compoundButton: CompoundButton = mockk(relaxed = true)
        every {
            compoundButton.isPressed
        } returns true

        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns true

        every {
            authManager.customerIdOrEmpty
        } returns "id"

        coEvery {
            userRepository.updateCustomerAuthPreferenceWithHrt("id", true)
        } returns flowOf(
                LoadingState.Error(
                        error = ApiError(
                                message = "error message"
                        )
                )
        )

        // when
        setupViewModel()
        viewModel.onEnableSecurityCheckedChanged(compoundButton, true)

        // Then
        verifyEvent(
                SecurityHubEvent.DisplayOtpOptionsErrorMessage("error message")
        )
    }

    @Test
    fun `given HRT FF is false when Enabling Enhanced Security then verify event`() {
        // given
        val compoundButton: CompoundButton = mockk(relaxed = true)
        every {
            compoundButton.isPressed
        } returns true

        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns false

        // when
        setupViewModel()
        viewModel.onEnableSecurityCheckedChanged(compoundButton, false)

        // Then
        verifyEvent(
                SecurityHubEvent.NavigateToProtectYourAccount(currentState.isMFAEnabled.not())
        )
    }

    private fun setupInitialMocks() {
        every {
            userRepository.userInfo.observeUser()
        } returns flowOf(
                LoadingState.Success(
                        DataDefaults.defaultData<UserInfoModel>().copy(
                                customerId = "id"
                        )
                )
        )
    }
}
