package com.marriott.mrt.v10.features.loyalty.sub_features.settings.change_password.view_model

import android.widget.CompoundButton
import androidx.annotation.StringRes
import androidx.annotation.VisibleForTesting
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.network.services.config.response.ContentResponse
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ChangePasswordScreen
import com.marriott.mrt.v10.core.persistence.models.config.getMobilePasswordRules
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.signin.SignInRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.BiometricUtil
import com.marriott.mrt.v10.core.util.ValidationUtils
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.PasswordRulesListWrapper
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.PasswordRulesTileListItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChangePasswordViewModel @Inject constructor(
        private val contentResolver: MRTContentResolver,
        private val configRepository: ConfigRepository,
        private val userRepository: UserRepository,
        private val signInRepository: SignInRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        val biometricUtil: BiometricUtil,
        val authManager: AuthManager
) : MarriottBaseViewModel<ChangePasswordViewState, ChangePasswordEvent>() {

    private var isHrtEnabled = FeatureFlagEntry.MRT_HRT_403_HANDLING.defaultValueAsBoolean
    private var userInfo: UserInfoModel? = null

    private val signInDelayInMs = 1000L

    init {
        enableBiometric(biometricUtil.isBiometricEnabled())

        viewModelScope.launch {
            userInfo = userRepository.userInfo.observeUser().filterTerminalValues().first().value()

            isHrtEnabled =
                    featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)

            if (isHrtEnabled) {
                CrashReporter.startTransaction(ChangePasswordScreen.TRANSACTION)
            }

            configRepository.config().first().let { configData ->
                newJoinRulesList(
                        ValidationUtils.extractPasswordRules(
                                configData.getMobilePasswordRules(
                                        ContentResponse.KEY_LINK_SIGNUP
                                )
                        )
                )
            }
        }
    }

    private fun newJoinRulesList(list: List<String>) {
        updateState {
            copy(
                    newPasswordRulesWrapper = PasswordRulesListWrapper(
                            list.map {
                                PasswordRulesTileListItem(
                                        title = it
                                )
                            }
                    )
            )
        }
    }

    override fun buildInitialState(): ChangePasswordViewState {
        return ChangePasswordViewState()
    }

    fun onCloseClicked() {
        if (isHrtEnabled) {
            CrashReporter.cancelledTransaction(ChangePasswordScreen.TRANSACTION)
        }
        sendEvent(ChangePasswordEvent.NavigateCloseEvent)
    }

    /**
     * Function to watch text change for current  password
     * and update UI
     * @param password: user enter password
     */
    val currentPasswordTextWatcher = fun(password: String) {
        @StringRes var errorResId: Int? = null
        if (password.isBlank()) {
            errorResId = R.string.VALID_CURRENT_PASSWORD_ERROR
        }
        updateState {
            copy(
                    currentPassword = password,
                    currentPasswordErrorMsg = errorResId,
            )
        }
    }

    /**
     * Function to watch text change for new password
     * and update UI
     * @param password: user enter password
     */
    val newPasswordTextWatcher = fun(password: String) {
        ValidationUtils.validatePassword(
                password,
                currentState.newPasswordRulesWrapper
        ) { passwordRulesWrapper, isValid ->
            @StringRes var errorResId: Int? = null
            if (password.isBlank()) {
                errorResId = R.string.VALID_NEW_PASSWORD_ERROR
            }
            updateState {
                copy(
                        newPasswordRulesWrapper = passwordRulesWrapper,
                        isNewValidPassword = isValid,
                        newPassword = password,
                        newPasswordErrorMsg = errorResId,
                )
            }

            if (currentState.confirmPassword.isNotEmpty()) {
                if (currentState.confirmPassword == password) {
                    updateState { copy(confirmPasswordErrorMsg = null) }
                } else {
                    updateState {
                        copy(
                                confirmPasswordErrorMsg = if (currentState.confirmPassword == password) null else R.string.JOIN_NOW_CONFIRM_PASSWORD_MATCH_ERROR_TITLE
                        )
                    }
                }
            }
        }
    }

    fun newPasswordFocused() {
        if (currentState.showNewPasswordRules.not()) {
            updateState {
                copy(showNewPasswordRules = true)
            }
        }
    }

    /**
     * Function to watch text change for conform password
     * and update UI
     * @param confirmPassword: user enter password
     */
    val confirmPasswordTextWatcher = fun(confirmPassword: String) {
        @StringRes val errorResId = when {
            confirmPassword.isBlank() -> R.string.VALID_CONFIRM_PASSWORD_ERROR
            confirmPassword != currentState.newPassword -> R.string.JOIN_NOW_CONFIRM_PASSWORD_MATCH_ERROR_TITLE
            else -> null
        }
        updateState {
            copy(
                    confirmPassword = confirmPassword,
                    confirmPasswordErrorMsg = errorResId,
            )
        }
    }

    fun areInputsValid() = currentState.newPassword.isNotBlank() &&
            currentState.confirmPassword.isNotBlank() &&
            currentState.newPasswordErrorMsg == null &&
            currentState.confirmPasswordErrorMsg == null &&
            currentState.isNewValidPassword

    @VisibleForTesting
    fun performChangePassword() {
        if (areInputsValid()) {
            if (authManager.password != null) {
                if (isHrtEnabled) {
                    changePasswordWithHrt()
                } else {
                    changePassword()
                }
            }
        }
    }

    /**
     * For handling touch id
     */
    fun onEnableTouchIdCheckedChanged(switch: CompoundButton, isChecked: Boolean) {
        biometricUtil.setEnableBiometric(isChecked)
        enableBiometric(isChecked)
        sendEvent(ChangePasswordEvent.UpdateTouchId(isChecked))
    }

    /**
     * This function Enable/Disable the Touch id switch based on whether
     * Biometric option is available in device
     */
    fun setBiometricOptions() {
        biometricUtil.checkBiometricsAvailabilityOnDevice()

        if (!biometricUtil.isBiometricHardwareAvailable()) {
            enableBiometric(false)
        } else if (biometricUtil.isBiometricRegistered() && !biometricUtil.createKey()) {
            sendEvent(
                    ChangePasswordEvent.ShowErrorEvent(
                            contentResolver.getString(R.string.FINGERPRINT_ERROR)
                    )
            )
            biometricUtil.setEnableBiometric(false)
        }
    }

    fun handleSubmitButtonClick() {
        if (currentState.currentPassword.isBlank()) {
            currentPasswordTextWatcher("")
        }
        if (currentState.newPassword.isBlank()) {
            newPasswordTextWatcher("")
        }
        if (currentState.confirmPassword.isBlank()) {
            confirmPasswordTextWatcher("")
        }

        if (!biometricUtil.isBiometricHardwareAvailable()) {
            performChangePassword()
        } else {
            if (biometricUtil.isBiometricEnabled()) {
                if (biometricUtil.isBiometricRegistered()) {
                    if (biometricUtil.initCipher()) {
                        sendEvent(ChangePasswordEvent.NavigateToBiometricDialog)
                    } else {
                        enableBiometric(false)
                        sendEvent(
                                ChangePasswordEvent.ShowErrorEvent(
                                        contentResolver.getString(R.string.FINGERPRINT_ERROR)
                                )
                        )
                        biometricUtil.setEnableBiometric(false)
                    }

                } else {
                    sendEvent(
                            ChangePasswordEvent.ShowErrorEvent(
                                    contentResolver.getString(
                                            R.string.FINGERPRINT_NOT_ENROLLED_ERROR
                                    )
                            )
                    )
                }
            } else {
                performChangePassword()
            }
        }
    }

    fun onBiometricAuthenticated() {
        performChangePassword()
    }

    fun onBiometricCancelled() {
        enableBiometric(false)
        biometricUtil.setEnableBiometric(false)
    }

    fun onBiometricError() {
        enableBiometric(false)
        sendEvent(
                ChangePasswordEvent.ShowErrorEvent(
                        contentResolver.getString(R.string.FINGERPRINT_ERROR)
                )
        )
        biometricUtil.setEnableBiometric(false)
    }

    private fun enableBiometric(enable: Boolean) =
            updateState {
                copy(
                        isBiometricEnabled = enable
                )
            }

    private suspend fun signInViaEAA(userName: String, password: String) {
        signInRepository.signInUserViaEAA(
                userName = userName,
                password = password
        ).let {
            if (it.isSuccess) {
                authManager.rememberUserName(userName = userName)
                CrashReporter.leaveBreadCrumb(
                        currentClass = ChangePasswordViewModel::class.java,
                        methodName = "signInViaEAA",
                        details = "SignInSuccess with New Password"
                )
                it.value()?.let { eaaModel ->
                    authManager.saveEaaSignInInfo(
                            password,
                            eaaModel
                    )
                }
            } else {
                CrashReporter.leaveBreadCrumb(
                        currentClass = ChangePasswordViewModel::class.java,
                        methodName = "signInViaEAA",
                        details = "SignInFailed with New Password : error - ${it.getApiError()?.message}"
                )
            }
        }
    }

    private fun changePassword() {
        viewModelScope.launch {
            val model: UserRewardsModel =
                    userRepository.rewards.observeUser().filterSuccessfulValues().first()
            val changePasswordResponse = userRepository.changePassword(
                    customerId = model.rewardsNumber,
                    newPassword = currentState.newPassword,
                    oldPassword = authManager.password.getOrDefault()
            )

            when (changePasswordResponse) {
                is LoadingState.Loading -> {
                    updateIsSaveButtonLoadingState(true)
                }

                is LoadingState.Success -> {
                    updateIsSaveButtonLoadingState(false)
                    signInAndSendChangePasswordSuccessEvent(model)
                }

                is LoadingState.Error -> {
                    updateIsSaveButtonLoadingState(false)
                    sendEvent(
                            ChangePasswordEvent.ShowErrorEvent(
                                    changePasswordResponse.error?.message
                            )
                    )
                }
            }
        }
    }

    private fun changePasswordWithHrt() {
        viewModelScope.launch {
            val model: UserRewardsModel =
                    userRepository.rewards.observeUser().filterSuccessfulValues().first()
            val changePasswordResponse = userRepository.changePasswordWithHrt(
                    customerId = model.rewardsNumber,
                    newPassword = currentState.newPassword,
                    oldPassword = authManager.password.getOrDefault()
            )

            when (changePasswordResponse) {
                is LoadingState.Loading -> {
                    updateIsSaveButtonLoadingState(true)
                }

                is LoadingState.Success -> {
                    updateIsSaveButtonLoadingState(false)
                    signInAndSendChangePasswordSuccessEvent(model)
                    if (isHrtEnabled) {
                        CrashReporter.endTransaction(ChangePasswordScreen.TRANSACTION)
                    }
                }

                is LoadingState.Error -> {
                    updateIsSaveButtonLoadingState(false)
                    changePasswordResponse.error?.message?.let { message ->
                        sendEvent(
                                ChangePasswordEvent.ShowErrorEvent(message)
                        )
                        CrashReporter.leaveBreadCrumb(
                                ChangePasswordViewModel::class.java,
                                "changePasswordWithHrt",
                                "ChangePassword failed - $message"
                        )
                    }
                }
            }
        }
    }

    private fun updateIsSaveButtonLoadingState(isLoading: Boolean) {
        updateState {
            copy(isSaveButtonLoading = isLoading)
        }
    }

    private fun signInAndSendChangePasswordSuccessEvent(model: UserRewardsModel) =
            viewModelScope.launch {
                val isUserMfaOptIn = userInfo?.mfaOptIn == true

                if (isUserMfaOptIn) {
                    sendEvent(
                            ChangePasswordEvent.ShowSuccessEvent(
                                    successMessage = R.string.VALID_CHANGE_PASSWORD_SUCCESS
                            )
                    )

                    // show the sign in screen after a short delay so that the current screen
                    // can display password success and reason to show sign in screen
                    delay(signInDelayInMs)
                    authManager.postSignInStatus(AuthStatus.SignInRequired)

                    sendEvent(ChangePasswordEvent.NavigateCloseEvent)
                } else {
                    authManager.setPassword(currentState.newPassword)
                    signInViaEAA(model.rewardsNumber, currentState.newPassword)

                    sendEvent(
                            ChangePasswordEvent.ShowSuccessEvent(
                                    successMessage = R.string.VALID_CHANGE_PASSWORD_SUCCESS
                            )
                    )
                    sendEvent(ChangePasswordEvent.NavigateCloseEvent)
                }
            }
}
