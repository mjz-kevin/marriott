package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OtpPreference
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.network.services.config.response.ContentResponse
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AJOBlock
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppPhoneNumbers
import com.marriott.mrt.v10.core.persistence.models.config.getMobilePasswordRules
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.signin.SignInRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.PhoneUtils.cnMaskPhoneNumberWithPrefix
import com.marriott.mrt.v10.core.util.ValidationUtils
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view.ChinaChangePasswordFragmentArgs
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.PasswordRulesListWrapper
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.PasswordRulesTileListItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class ChinaChangePasswordViewModel @Inject constructor(
        val configRepository: ConfigRepository,
        val contentResolver: MRTContentResolver,
        val userRepository: UserRepository,
        val signInRepository: SignInRepository,
        val featureFlagRepository: FeatureFlagRepository,
        val authManager: AuthManager,
) : MarriottBaseViewModel<ChinaChangePasswordState, ChinaChangePasswordEvent>() {

    companion object {
        private const val MIN_LENGTH_OF_CODE = 6
        private const val INITIAL_PERIOD_TIME = 60
        private const val DELAY_TIME_MILLIS = 1000L
        private const val NORMAL_ERROR_CODE = 422
        private const val ERROR_CODE_MATCH_HISTORY_PASSWORD = "PASSWORD_MATCH_WITH_HISTORY_ERROR"
        private const val ERROR_CODE_TRANSACTION_ID_EXPIRED = "TRANSACTION_ID_EXPIRED"
    }

    private var phone: String = ""
    private var transactionId: String = ""
    private var token: String = ""
    private var args: ChinaChangePasswordFragmentArgs? = null
    private var periodTime = INITIAL_PERIOD_TIME
    private var hasSignedIn: Boolean = false
    private var otpPreference: OtpPreference = OtpPreference.PHONE

    init {
        viewModelScope.launch {
            configRepository.config().first().let { configData ->
                passwordRulesList(
                        ValidationUtils.extractPasswordRules(
                                configData.getMobilePasswordRules(
                                        ContentResponse.KEY_LINK_SIGNUP
                                )
                        )
                )
            }
        }
    }

    override fun buildInitialState(): ChinaChangePasswordState = ChinaChangePasswordState(
            resendText = contentResolver.getString(R.string.MOBILE_KEY_SHARING_RESEND_INVITATION)
    )

    /***
     * change signin status to success
     */
    val verifyCodeWatcher = fun(verifyCode: String) {
        updateState {
            copy(
                    verifyCode = verifyCode,
                    isEnableWithVerify = verifyCode.length >= MIN_LENGTH_OF_CODE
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
            var errorResId: Int? = null
            if (password.isBlank()) {
                errorResId = R.string.VALID_NEW_PASSWORD_ERROR
            }

            var confirmPasswordErrorMsg: Int? = currentState.confirmPasswordErrorMsg
            if (currentState.confirmPassword.isNotEmpty()) {
                confirmPasswordErrorMsg =
                        if (currentState.confirmPassword == password) null else R.string.JOIN_NOW_CONFIRM_PASSWORD_MATCH_ERROR_TITLE
            }

            updateState {
                copy(
                        newPasswordRulesWrapper = passwordRulesWrapper,
                        isNewValidPassword = isValid,
                        newPassword = password,
                        newPasswordErrorMsg = errorResId,
                        confirmPasswordErrorMsg = confirmPasswordErrorMsg
                )
            }
        }
    }

    /**
     * Function to watch text change for conform password
     * and update UI
     * @param confirmPassword: user enter password
     */
    val confirmPasswordTextWatcher = fun(confirmPassword: String) {
        val errorResId = when {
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

    /***
     * Initialize data from ChinaChangePasswordFragmentArgs
     */
    fun initViewModel(navArgs: ChinaChangePasswordFragmentArgs) {
        this.args = navArgs
        this.phone = navArgs.changePasswordInput?.phone.orEmpty()
        this.transactionId = navArgs.changePasswordInput?.transactionId.orEmpty()
        this.token = navArgs.changePasswordInput?.token.orEmpty()
        updateShowViaEmailChangePasswordState(navArgs.showViaEmailChangePassword)
        startCountDown()
    }

    /**
     * Function to listen to focus on the new password input layout, and change the showNewPasswordRules state.
     */
    fun newPasswordFocused() {
        if (currentState.showNewPasswordRules.not()) {
            updateState {
                copy(showNewPasswordRules = true)
            }
        }
    }

    /***
     * handler back click
     */
    fun onBackClicked() = sendEvent(ChinaChangePasswordEvent.NavigateBackEvent)

    /***
     * Function to  handel change password via email click
     */
    fun onResetPasswordViaEmailClick() {
        args?.changePasswordInput?.let {
            sendEvent(ChinaChangePasswordEvent.NavigateToChangePasswordViaEmail(it))
        }
    }

    /***
     * Function to handler resend code click
     */
    fun onResendClick() {
        viewModelScope.launch {
            userRepository.resetCustomerPassword(
                    phone,
                    args?.changePasswordInput?.firstName.orEmpty(),
                    args?.changePasswordInput?.lastName.orEmpty(),
                    args?.changePasswordInput?.countryCode.orEmpty(),
                    otpPreference = otpPreference
            ).let {
                when (it) {
                    is LoadingState.Success -> {
                        startCountDown()
                        transactionId = it.value.transactionId.orEmpty()
                        token = it.value.token.orEmpty()
                        sendEvent(
                                ChinaChangePasswordEvent.ShowSuccessEvent(
                                        contentResolver.getString(
                                                R.string.FORGOT_PASSWORD_PHONE_CODE_HAS_BEEN_SENT,
                                                cnMaskPhoneNumberWithPrefix(phone)
                                        )
                                )
                        )
                    }

                    is LoadingState.Error -> {
                        sendEvent(ChinaChangePasswordEvent.ShowErrorEvent(it.error?.message))
                    }

                    else -> {}
                }
            }
        }
    }

    /***
     * Function to handler visit help click
     */
    fun onVisitHelpCenterClicked() {
        getPhoneNumber {
            sendEvent(ChinaChangePasswordEvent.NavigateToDialerEvent(it.getOrDefault()))
        }
    }

    /***
     * Function to handler verify click
     */
    fun onVerifyCode() {
        if (areInputsValid()) {
            handlerChangePassword()
        } else {
            updateUIError()
        }
    }

    private fun updateShowViaEmailChangePasswordState(showViaEmailChangePassword: Boolean) {
        viewModelScope.launch {
            val changePasswordViaEmailFeatureEnable = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_CHANGE_PASSWORD_VIE_EMAIL_FEATURE
            )
            updateState {
                copy(
                        showViaEmailChangePassword = showViaEmailChangePassword && changePasswordViaEmailFeatureEnable
                )
            }
        }
    }

    private fun areInputsValid() = currentState.verifyCode.isNotBlank() &&
            currentState.newPassword.isNotBlank() &&
            currentState.confirmPassword.isNotBlank() &&
            currentState.newPasswordErrorMsg == null &&
            currentState.confirmPasswordErrorMsg == null &&
            currentState.isNewValidPassword

    private fun passwordRulesList(list: List<String>) {
        updateState {
            this.copy(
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

    private fun handlerChangePassword() {
        viewModelScope.launch {
            completeCustomerPasswordReset()
        }
    }

    private suspend fun completeCustomerPasswordReset() {
        updateState { copy(isLoadingWithVerify = true) }
        val response = userRepository.completeCustomerPasswordReset(
                otpCode = currentState.verifyCode,
                token = token,
                password = currentState.newPassword,
                transactionId = transactionId
        )
        when (response) {
            is LoadingState.Loading -> {}

            is LoadingState.Success -> {
                signIn(phone, currentState.newPassword)
            }

            is LoadingState.Error -> {
                val errorMessage = getResetPasswordErrorMessage(response)
                sendEvent(ChinaChangePasswordEvent.ShowErrorEvent(errorMessage))
                updateState { copy(isLoadingWithVerify = false) }
            }
        }
    }

    private fun getResetPasswordErrorMessage(response: LoadingState.Error<*>): String {
        val errorCode = response.error?.code
        val httpStatus = response.error?.httpStatus
        return when (errorCode) {
             ERROR_CODE_MATCH_HISTORY_PASSWORD -> {
                // Used history password, reenter is required
                contentResolver.getString(R.string.FORGOT_PASSWORD_INPUT_PASSWORD_MATCH_HISTORY)
            }
            ERROR_CODE_TRANSACTION_ID_EXPIRED -> {
                // OTP is expired, resend is required
                contentResolver.getString(R.string.FORGOT_PASSWORD_INPUT_VERIFICATION_CODE_IS_EXPIRED)
            }
            else -> when (httpStatus) {
                NORMAL_ERROR_CODE -> {
                    // Invalid OTP, reenter is required
                    contentResolver.getString(R.string.FORGOT_PASSWORD_INPUT_VERIFICATION_CODE_IS_INVALID)
                }
                else -> { // Show user error msg
                    response.error?.message.orEmpty()
                }
            }
        }
    }

    private fun updateUIError() {
        if (currentState.newPassword.isBlank()) {
            newPasswordTextWatcher("")
        }
        if (currentState.confirmPassword.isBlank()) {
            confirmPasswordTextWatcher("")
        }
    }

    private fun signIn(userName: String, password: String) = viewModelScope.launch {
        signInPerformViaEAA(userName, password)
    }

    private suspend fun signInPerformViaEAA(userName: String, password: String) {
        signInRepository.signInUserViaEAA(
                userName,
                password
        ).let {
            updateState { copy(isLoadingWithVerify = false) }
            if (it.isSuccess) {
                it.value()?.let { eaaModel ->
                    authManager.saveEaaSignInInfo(
                            password,
                            eaaModel
                    )
                    signInSuccess()
                }
            } else {
                sendEvent(ChinaChangePasswordEvent.ShowErrorEvent(it.getApiError()?.message))
            }
        }
    }

    private fun signInSuccess() {
        sendEvent(
                ChinaChangePasswordEvent.ShowResetPasswordSuccessEvent(
                        contentResolver.getString(R.string.CHANGE_PASSWORD_SUCCESS_ALERT)
                )
        )
        MarriottAnalytics.AJO_BLOCK_STATUS = AJOBlock.blockAJOTemporarily()
        hasSignedIn = true
        authManager.postSignInStatus(AuthStatus.UserSignedInSuccess)
        sendEvent(ChinaChangePasswordEvent.NavigateToSignIn)
    }

    private fun getPhoneNumber(callback: (String) -> Unit) {
        viewModelScope.launch {
            configRepository.config().first().let {
                val phoneNumber = if (LocaleUtils.isCNLocale()) {
                    it.getGenericMobileNativeAppPhoneNumbers(
                            key = ConfigModelKeys.REWARDS_LOGIN_HELP_CN,
                            contentResolver = contentResolver
                    )
                } else {
                    val currentLocale = ConfigModelKeys.CURRENT_LOCALE + Locale.getDefault().country
                    it.getGenericMobileNativeAppPhoneNumbers(
                            key = currentLocale,
                            contentResolver = contentResolver
                    )
                }
                callback.invoke(phoneNumber)
            }
        }
    }

    private fun startCountDown() {
        viewModelScope.launch {
            periodTime = INITIAL_PERIOD_TIME
            updateTime()
        }
    }

    private suspend fun updateTime() {
        periodTime--
        if (periodTime < 0) {
            updateState {
                copy(
                        isEnableWithResent = true,
                        resendText = contentResolver.getString(
                                R.string.MOBILE_KEY_SHARING_RESEND_INVITATION
                        ),
                )
            }
            return
        }
        updateState {
            copy(
                    isEnableWithResent = false,
                    resendText = contentResolver.getString(
                            R.string.VERIFICATION_CODE_RESEND_IN,
                            periodTime
                    ),
            )
        }
        delay(DELAY_TIME_MILLIS)
        updateTime()
    }

}
