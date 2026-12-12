package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.change_password.view_model

import android.widget.CompoundButton
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.network.services.config.response.ContentResponse
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.config.getMobilePasswordRules
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.BiometricUtil
import com.marriott.mrt.v10.core.util.ValidationUtils
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.PasswordRulesListWrapper
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.PasswordRulesTileListItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoggedOutChangePasswordViewModel @Inject constructor(
        private val authManager: AuthManager,
        private val configRepository: ConfigRepository,
        private val userRepository: UserRepository,
        private val contentResolver: MRTContentResolver,
        private val biometricUtil: BiometricUtil
) : MarriottBaseViewModel<LoggedOutChangePasswordState, LoggedOutChangePasswordEvent>() {

    private var resetToken = ""

    override fun buildInitialState(): LoggedOutChangePasswordState {
        return LoggedOutChangePasswordState()
    }

    init {
        enableBiometric(biometricUtil.isBiometricEnabled())

        viewModelScope.launch {
            configRepository.config().collect { configModel ->
                createJoinRulesList(
                        ValidationUtils.extractPasswordRules(
                                configModel.getMobilePasswordRules(ContentResponse.KEY_LINK_SIGNUP)
                        )
                )
            }
        }
    }

    val passwordTextWatcher = fun(password: String) {
        ValidationUtils.validatePassword(
                password,
                currentState.passwordRulesWrapper
        ) { passwordRulesWrapper, isValid ->
            updateState {
                copy(
                        passwordRulesWrapper = passwordRulesWrapper,
                        isValidPassword = isValid,
                        password = password,
                        apiError = ""
                )
            }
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

    val confirmPasswordTextWatcher = fun(confirmPassword: String) {
        updateState {
            copy(
                    confirmPassword = confirmPassword,
                    confirmPasswordErrorMsg = if (confirmPassword == currentState.password) null else R.string.JOIN_NOW_CONFIRM_PASSWORD_MATCH_ERROR_TITLE,
                    apiError = ""
            )
        }
    }

    fun onCloseClicked() = sendEvent(LoggedOutChangePasswordEvent.NavigateBackEvent)

    /**
     * When password edittext is focused for first time, all password rules are displayed,
     * with default icon.
     */
    fun passwordFocused() {
        if (currentState.showPasswordRules.not()) {
            updateState { copy(showPasswordRules = true) }
        }
    }

    fun checkIsSubmitReady() {
        if (currentState.isSubmitReady != areInputsValid()) {
            updateState { copy(isSubmitReady = areInputsValid()) }
        }
    }

    /**
     * Getting reset token from Deep linking.
     */
    fun setResetToken(resetToken: String) {
        this.resetToken = resetToken
    }

    fun performChangePassword() {
        viewModelScope.launch {
            updateState {
                copy(isSubmitButtonLoading = true)
            }

            userRepository.completeCustomerPasswordReset(
                    password = currentState.password,
                    resetToken = resetToken
            ).let {
                when (it) {
                    is LoadingState.Success -> {
                        updateState {
                            copy(isSubmitButtonLoading = false)
                        }
                        authManager.setPassword(currentState.password)
                        sendEvent(LoggedOutChangePasswordEvent.NavigateToSignIn)
                    }

                    is LoadingState.Error -> {
                        updateState {
                            copy(apiError = it.error?.message, isSubmitButtonLoading = false)
                        }
                    }

                    else -> {}
                }
            }
        }
    }

    private fun areInputsValid() = currentState.confirmPasswordErrorMsg == null &&
            currentState.isValidPassword

    private fun createJoinRulesList(list: List<String>) {
        updateState {
            copy(
                    passwordRulesWrapper = PasswordRulesListWrapper(
                            list.map {
                                PasswordRulesTileListItem(
                                        title = it
                                )
                            }
                    )
            )
        }
    }

    /**
     * For handling touch id
     */
    fun onEnableTouchIdCheckedChanged(switch: CompoundButton, isChecked: Boolean) {
        biometricUtil.setEnableBiometric(isChecked)
        enableBiometric(isChecked)
        sendEvent(LoggedOutChangePasswordEvent.UpdateTouchId(isChecked))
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
                    LoggedOutChangePasswordEvent.ShowErrorEvent(contentResolver.getString(R.string.FINGERPRINT_ERROR))
            )
            biometricUtil.setEnableBiometric(false)
        }
    }

    fun handleSubmitButtonClick() {
        if (!biometricUtil.isBiometricHardwareAvailable()) {
            performChangePassword()
        } else {
            if (biometricUtil.isBiometricEnabled()) {
                if (biometricUtil.isBiometricRegistered()) {
                    if (biometricUtil.initCipher()) {
                        sendEvent(LoggedOutChangePasswordEvent.NavigateToBiometricDialog)
                    } else {
                        enableBiometric(false)
                        sendEvent(
                                LoggedOutChangePasswordEvent.ShowErrorEvent(
                                        contentResolver.getString(
                                                R.string.FINGERPRINT_ERROR
                                        )
                                )
                        )
                        biometricUtil.setEnableBiometric(false)
                    }

                } else {
                    sendEvent(
                            LoggedOutChangePasswordEvent.ShowErrorEvent(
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
        sendEvent(LoggedOutChangePasswordEvent.ShowErrorEvent(contentResolver.getString(R.string.FINGERPRINT_ERROR)))
        biometricUtil.setEnableBiometric(false)
    }

    private fun enableBiometric(enable: Boolean) =
            updateState {
                copy(
                        isBiometricEnabled = enable
                )
            }

}
