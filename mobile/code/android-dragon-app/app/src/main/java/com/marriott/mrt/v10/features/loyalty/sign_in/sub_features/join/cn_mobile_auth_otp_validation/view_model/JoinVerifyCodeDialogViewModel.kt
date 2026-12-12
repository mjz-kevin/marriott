package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppPhoneNumbers
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.PhoneUtils.formatChinesePhoneNumber
import com.marriott.mrt.v10.core.util.filterSignedIn
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.utils.CnOtpEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.utils.CnOtpUtils
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.view.JoinVerifyCodeDialogFragmentArgs
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.util.ProfileRefreshEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.util.ProfileRefreshUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class JoinVerifyCodeDialogViewModel @Inject constructor(
        private val configRepository: ConfigRepository,
        private val userRepository: UserRepository,
        private val authManager: AuthManager,
        private val contentResolver: MRTContentResolver,
        private val cnOtpUtils: CnOtpUtils,
        private val profileRefreshUtils: ProfileRefreshUtils,
) : MarriottBaseViewModel<JoinVerifyCodeDialogState, JoinVerifyCodeDialogEvent>() {

    companion object {
        val TAG: String = JoinVerifyCodeDialogViewModel::class.java.simpleName
        const val MIN_LENGTH_OF_CODE = 6
        const val INITIAL_PERIOD_TIME = 60
        const val DELAY_TIME_MILLIS = 1000L
    }

    private var isRequestingOtp = false
    private var phoneNumber: String = ""
    private var visitHelpCenterUrl: String = ""
    private var transactionId = ""
    private var phone = ""
    private var periodTime = INITIAL_PERIOD_TIME
    private var isRegisterMobilePhone = false
    private var isFirstRequestOtpCode = false
    private val rewards = userRepository.rewards.observeUser().filterTerminalValues()
            .filterSignedIn(authManager)

    init {
        observeCnOtpChanges()
        viewModelScope.launch {
            configRepository.config().collect {
                visitHelpCenterUrl = it.getGenericMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_CONTACT_MEMBER_SUPPORT_URL,
                        contentResolver = contentResolver
                )
                phoneNumber = it.getGenericMobileNativeAppPhoneNumbers(
                        key = ConfigModelKeys.REWARDS_LOGIN_HELP_CN,
                        contentResolver = contentResolver
                )
            }
        }
    }

    override fun buildInitialState(): JoinVerifyCodeDialogState {
        return JoinVerifyCodeDialogState(
                resendText = contentResolver.getString(
                        R.string.MOBILE_KEY_SHARING_RESEND_INVITATION
                ),
                loadingText = contentResolver.getString(R.string.JOIN_LOADING_TITLE)
        )
    }

    /***
     * Initialize args of JoinVerifyCodeDialogFragment
     */
    fun initArgs(args: JoinVerifyCodeDialogFragmentArgs) {
        transactionId = args.transactionId
        phone = args.phone

        updateState {
            copy(
                    checkAccountAssociation = args.checkAccountAssociation
            )
        }

        isRegisterMobilePhone = args.registerMobilePhone

        if (isRegisterMobilePhone) {
            isFirstRequestOtpCode = true
            onRequestCode()
            updateState {
                copy(
                        loadingText = contentResolver.getString(R.string.GENERAL_VERIFYING_BUTTON)
                )
            }
        } else {
            startCountDown()
        }
    }

    /***
     * send event of Profile Refresh Success
     */
    fun sendProfileRefreshSuccessEvent() {
        profileRefreshUtils.sendProfileRefreshEvent(ProfileRefreshEvent.ProfileRefreshSuccess)
    }

    /***
     * Navigate up
     */
    fun onBackClicked() {
        profileRefreshUtils.sendProfileRefreshEvent(ProfileRefreshEvent.ShowProfileRefreshNudge)
        sendEvent(JoinVerifyCodeDialogEvent.NavigateBackEvent)
    }

    /***
     * Navigate to visit help center
     */
    fun onVisitHelpCenterClicked() {
        if (LocaleUtils.isEnglishLocale()) {
            sendEvent(JoinVerifyCodeDialogEvent.NavigateVisitHelpCenterEvent(visitHelpCenterUrl))
        } else {
            sendEvent(JoinVerifyCodeDialogEvent.NavigateToDialer(phoneNumber))
        }
    }

    /***
     * Monitor the input of verification code.
     */
    val otpCodeWatcher = fun(otpCode: String) {
        updateState { copy(otpCode = otpCode) }
    }

    /***
     * Request verification code
     */
    fun onRequestCode() {
        if (isRequestingOtp) {
            return
        }
        isRequestingOtp = true
        viewModelScope.launch {
            val result = userRepository.generateOneTimePasswordForPhoneNumber(
                    phoneNumber = phone.formatChinesePhoneNumber(),
                    checkAccountAssociation = currentState.checkAccountAssociation
            )
            isRequestingOtp = false
            if (result.isSuccess) {
                startCountDown()
                transactionId = result.successValue().getOrDefault()
                if (isRegisterMobilePhone && isFirstRequestOtpCode) {
                    isFirstRequestOtpCode = false
                } else {
                    sendEvent(
                            JoinVerifyCodeDialogEvent.ShowSuccessEvent(
                                    contentResolver.getString(
                                            R.string.VERIFICATION_CODE_RESEND_RESEND_SUCCESS
                                    )
                            )
                    )
                }
            } else {
                updateState { copy(enableResendOtp = true) }
                sendEvent(JoinVerifyCodeDialogEvent.ShowErrorEvent(result.getApiError()?.message))
            }
        }
    }

    /***
     * Verify verification code
     */
    fun onVerifyCode() {
        if ((currentState.otpCode?.length ?: 0) < MIN_LENGTH_OF_CODE) {
            sendEvent(
                    JoinVerifyCodeDialogEvent.ShowErrorEvent(
                            contentResolver.getString(R.string.OTP_SUBMIT_TEXTFIELD_ERROR_MESSAGE)
                    )
            )
            return
        }

        updateState { copy(isLoading = true) }
        if (isRegisterMobilePhone) {
            registerMobilePhone()
        } else {
            verifyJoinOtpCode()
        }
    }

    private fun verifyJoinOtpCode() {
        cnOtpUtils.sendCnOtpEvent(
                CnOtpEvent.NotifyToEnrollCustomer(
                        currentState.otpCode.getOrDefault(),
                        transactionId.getOrDefault()
                )
        )
        observeSignInStateChanges()
    }

    /***
     * register Mobile Phone
     */
    private fun registerMobilePhone() {
        viewModelScope.launch {
            val rewardNumber: String = rewards.first().value()?.rewardsNumber.getOrDefault()
            val result = userRepository.registerMobilePhone(
                    otpCode = currentState.otpCode.getOrDefault(),
                    phoneNumber = phone.formatChinesePhoneNumber(),
                    rewardsNumber = rewardNumber,
                    transactionId = transactionId
            )

            updateState { copy(isLoading = false) }
            if (result.isSuccess && result.value() == true) {
                sendEvent(
                        JoinVerifyCodeDialogEvent.RegisterMobilePhoneSuccessEvent(
                                contentResolver.getString(
                                        R.string.EDIT_PERSONAL_INFORMATION_PROFILE
                                )
                        )
                )
            } else {
                result.getApiError()?.message?.let {
                    sendEvent(
                            JoinVerifyCodeDialogEvent.RegisterMobilePhoneErrorEvent(it)
                    )
                }
            }
        }
    }

    private fun observeCnOtpChanges() {
        viewModelScope.launch {
            cnOtpUtils.cnOtpEvent.collectLatest {
                when (it) {
                    is CnOtpEvent.RequestFailure -> {
                        updateState { copy(isLoading = false) }
                        sendEvent(JoinVerifyCodeDialogEvent.ShowErrorEvent(it.errorMsg))
                    }

                    else -> {}
                }
            }
        }
    }

    private fun observeSignInStateChanges() = viewModelScope.launch {
        authManager.customerIdFlow.collect {
            if (it.isNotEmpty()) {
                updateState { copy(isLoading = false) }
                sendEvent(JoinVerifyCodeDialogEvent.NavigateBackEvent)
            }
        }
    }

    private fun startCountDown() {
        viewModelScope.launch {
            periodTime = INITIAL_PERIOD_TIME
            viewModelScope.launch {
                updateTime()
            }
        }
    }

    private suspend fun updateTime() {
        periodTime--
        if (periodTime < 0) {
            updateState {
                copy(
                        enableResendOtp = true,
                        resendText = contentResolver.getString(
                                R.string.MOBILE_KEY_SHARING_RESEND_INVITATION
                        ),
                        currentCount = periodTime
                )
            }
            return
        }
        updateState {
            copy(
                    enableResendOtp = false,
                    resendText = contentResolver.getString(
                            R.string.VERIFICATION_CODE_RESEND_IN,
                        periodTime
                    ),
                    currentCount = periodTime
            )
        }
        delay(DELAY_TIME_MILLIS)
        updateTime()
    }

}
