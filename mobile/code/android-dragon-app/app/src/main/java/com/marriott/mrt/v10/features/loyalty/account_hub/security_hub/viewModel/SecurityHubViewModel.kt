package com.marriott.mrt.v10.features.loyalty.account_hub.security_hub.viewModel

import android.widget.CompoundButton
import androidx.annotation.VisibleForTesting
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.primaryOrFirst
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.observe
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.BiometricUtil
import com.marriott.mrt.v10.core.util.filterSignedIn
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.common.mfa.utils.HRTMFAEvent
import com.marriott.mrt.v10.features.common.mfa.utils.MFAUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.change_password.view.ChangePasswordFragment
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class SecurityHubViewModel @Inject constructor(
        private val authManager: AuthManager,
        private val userRepository: UserRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        private val mfaUtils: MFAUtils,
        private val biometricUtil: BiometricUtil,
        analytics: SecurityHubAnalytics
) : MarriottBaseViewModel<SecurityHubState, SecurityHubEvent>(analytics) {

    private val userInfo = userRepository.userInfo.observe().filterTerminalValues()
            .filterSignedIn(authManager)

    private var isMFAEnhancedSecuritySwitchEnabled =
            FeatureFlagEntry.MFA_GLOBAL_FEATURE.defaultValueAsBoolean
    private var isMFAGlobalFeatureFlagEnabled =
            FeatureFlagEntry.MFA_GLOBAL_FEATURE.defaultValueAsBoolean
    private var isMFAUSCAFeatureFlagEnabled =
            FeatureFlagEntry.MFA_USA_AND_CANADA_ONLY_FEATURE.defaultValueAsBoolean
    private var isHrtEnabled = FeatureFlagEntry.MRT_HRT_403_HANDLING.defaultValueAsBoolean
    private var navigationDestination: String? = null

    private val shouldNavigateToChangePassword: Boolean get() = navigationDestination == ChangePasswordFragment::class.simpleName

    override fun buildInitialState() = SecurityHubState()

    init {
        viewModelScope.launch {
            mfaUtils.mfaEvent.collectLatest { mfaEvent ->
                if (isHrtEnabled.not()) {
                    when (mfaEvent) {
                        is HRTMFAEvent.HRTMFASuccess -> {
                            if (shouldNavigateToChangePassword) {
                                sendEvent(SecurityHubEvent.NavigateToChangePassword)
                            }
                        }

                        HRTMFAEvent.HRTMFAFailure -> {

                        }
                    }
                }
            }
        }

        viewModelScope.launch {
            loadFeatureFlags()
            userInfo.collect { userInfoLoadingState ->
                if (userInfoLoadingState.isSuccess) {
                    userInfoLoadingState.value()
                    updateState {
                        copy(
                                isMFAEnabled = userInfoLoadingState.value()?.mfaOptIn.getOrDefault(),
                                showMFASwitch = isMFAEnhancedSecuritySwitchEnabled &&
                                        shouldShowMFASwitch(
                                                userInfoLoadingState.value()?.addresses?.primaryOrFirst()?.countryCode.orEmpty()
                                        )
                        )
                    }
                }
            }
        }

        updateState { copy(touchIdEnabled = (biometricUtil.isBiometricEnabled())) }
    }

    /**
     * This function Enable/Disable the Touch id switch based on whether
     * Biometric option is available in device
     */
    fun setBiometricOptions() {
        if (!biometricUtil.isBiometricHardwareAvailable()) {
            biometricUtil.setEnableBiometric(false)
            updateState { copy(isBiometricEnabled = false) }
        } else {
            updateState { copy(isBiometricEnabled = true) }
        }
    }

    fun updateBiometrics(isEnabled: Boolean) {
        updateState {
            copy(
                    touchIdEnabled = isEnabled
            )
        }
    }

    @Suppress("UnusedParameter")
    fun onTouchIdCheckedChanged(switch: CompoundButton, isChecked: Boolean) {
        biometricUtil.setEnableBiometric(isChecked)
        updateState { copy(touchIdEnabled = isChecked) }
    }

    fun onClickBack() {
        sendEvent(SecurityHubEvent.NavigateBack)
    }

    fun onEnableSecurityCheckedChanged(switch: CompoundButton, isChecked: Boolean) {
        // We need switch state to be updated only after gql is success, so reverting back to
        // current state.
        if (switch.isPressed) {
            if (isHrtEnabled) {
                updateCustomerAuthPreferenceWithHrt(authManager.customerIdOrEmpty, isChecked)
            } else {
                sendEvent(
                        SecurityHubEvent.NavigateToProtectYourAccount(
                                currentState.isMFAEnabled.not()
                        )
                )
            }
            switch.isPressed = false
        }
    }

    private suspend fun loadFeatureFlags() {
        isMFAEnhancedSecuritySwitchEnabled =
                featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MFA_HIDE_SWITCH_FEATURE).not()
        isMFAGlobalFeatureFlagEnabled =
                featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MFA_GLOBAL_FEATURE)
        isMFAUSCAFeatureFlagEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MFA_USA_AND_CANADA_ONLY_FEATURE
        )
        isHrtEnabled = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
    }

    @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
    fun shouldShowMFASwitch(countryCode: String): Boolean {
        // case 1: GlobalMFA is enabled && Country is Not China - Display toggle
        // case 2: GlobalMFA is enabled && Country is China - Don't Display toggle
        // case 3: US_CANADA MFA is enabled && Country is US - Display toggle
        // case 4: US_CANADA MFA is enabled && Country is Canada - Display toggle
        // case 5: US_CANADA MFA is enabled && Country is not US/Canada - Don't Display toggle
        return if (isMFAUSCAFeatureFlagEnabled) {
            (countryCode == Locale.US.country || countryCode == Locale.CANADA.country) &&
                    countryCode != Locale.CHINA.country
        } else {
            isMFAGlobalFeatureFlagEnabled && countryCode != Locale.CHINA.country
        }
    }

    private fun updateCustomerAuthPreferenceWithHrt(
            customerId: String,
            isMFAEnabled: Boolean
    ) {
        viewModelScope.launch {
            userRepository.updateCustomerAuthPreferenceWithHrt(customerId, isMFAEnabled)
                    .filterTerminalValues().first().let { response ->
                        when (response) {
                            is LoadingState.Success -> {
                                updateState {
                                    copy(isMFAEnabled = isMFAEnabled)
                                }
                                sendEvent(
                                    SecurityHubEvent.OnMFAToggleSuccess(isMFAEnabled)
                                )
                            }

                            is LoadingState.Error -> {
                                response.getApiError()?.message?.let { errorMessage ->
                                    sendEvent(
                                            SecurityHubEvent.DisplayOtpOptionsErrorMessage(
                                                    errorMessage
                                            )
                                    )
                                }
                            }

                            is LoadingState.Loading -> {
                                // no-op
                            }
                        }
                    }
        }
    }

    // Overloaded method for use with composable view
    fun onEnableSecurityCheckedChanged(isChecked: Boolean) {
        if (isHrtEnabled) {
            updateCustomerAuthPreferenceWithHrt(authManager.customerIdOrEmpty, isChecked)
        } else {
            sendEvent(
                    SecurityHubEvent.NavigateToProtectYourAccount(
                            currentState.isMFAEnabled.not()
                    )
            )
        }
    }

    // Overloaded method for use with composable view
    fun onTouchIdCheckedChanged(isChecked: Boolean) {
        biometricUtil.setEnableBiometric(isChecked)
        updateState { copy(touchIdEnabled = isChecked) }
    }
}
