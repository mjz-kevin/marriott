package com.marriott.mrt.v10.features.common.mfa.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerAuthenticationMethod
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.core.vm.launchIO
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.MFAOptInScreen.PROPERTY_TIMER_PING_FED_ASSESS_CUSTOMER_RISK_INFO
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.OTPScreen.PROPERTY_TIMER_OTP_CHALLENGE
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.OTPScreen.PROPERTY_TIMER_OTP_CUST_AUTH_UPDATE
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.OTPScreen.PROPERTY_TIMER_OTP_VERIFY
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.OTPScreen.TRANSACTION
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.TRANSACTION_CHECK_IN_MFA
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.TRANSACTION_FAILED_SEND_OTP
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.TRANSACTION_FAILED_UPDATE_AUTH_PREF
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppPhoneNumbers
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.hrt.HrtRequiredModel
import com.marriott.mrt.v10.core.persistence.models.signIn.MFAOptionType
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.repositories.assess_customer_risks.AssessCustomerRiskAuthenticationMethodTypes
import com.marriott.mrt.v10.core.repositories.assess_customer_risks.AssessCustomerRiskModel
import com.marriott.mrt.v10.core.repositories.assess_customer_risks.GQLAssessCustomerRiskInfoBuilder.OneTimePasswordErrorCodes.OTP_MAX_ATTEMPTS_EXCEEDED
import com.marriott.mrt.v10.core.repositories.assess_customer_risks.ValidateOneTimePasswordAdaptiveModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.signin.SignInRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.EmailUtils.getMaskedEmail
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.common.mfa.utils.HRTMFAEvent
import com.marriott.mrt.v10.features.common.mfa.utils.MFAUtils
import com.marriott.mrt.v10.features.common.mfa.view.UpdateMobileNumberFragment
import com.marriott.mrt.v10.features.loyalty.account_hub.security_hub.view.SecurityHubFragment
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.util.ProfileRefreshEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.util.ProfileRefreshUtils
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.view.ProfileRefreshNudgeFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.NudgeUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.NudgeViewType
import com.marriott.mrt.v10.features.loyalty.sub_features.view.adapter.model.mfa.MFAEditPersonalInfoChangePasswordListItem
import com.marriott.mrt.v10.features.loyalty.sub_features.view.adapter.model.mfa.MFAEditPersonalInfoChangePasswordListItemActions
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.MFACheckInEvent
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.MFASecureYourAccountAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.view.CheckInFragment
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MFAViewModel @Inject constructor(
        private val userRepository: UserRepository,
        private val signInRepository: SignInRepository,
        private val contentResolver: MRTContentResolver,
        configRepository: ConfigRepository,
        private val mfaAnalytics: MFAAnalytics,
        private val authManager: AuthManager,
        private val featureFlagRepository: FeatureFlagRepository,
        private val tripsRepository: TripsRepository,
        private val mfaSecureYourAccountAnalytics: MFASecureYourAccountAnalytics,
        private val nudgeUtils: NudgeUtils,
        private val mfaUtils: MFAUtils,
        private val profileRefreshUtils: ProfileRefreshUtils
) : MarriottBaseViewModel<MFAViewState, MFAEvents>(
        mfaAnalytics
),
    MFAEditPersonalInfoChangePasswordListItemActions {

    private val configData = configRepository.config()

    private var selectedOtpType: MFAEditPersonalInfoChangePasswordListItem? = null
    private var navigateToDestinationName: String = ""
    private var isMFAEnabled: Boolean = false
    private var shouldUpdateAuthPref: Boolean = false
    private var isPhoneNumberEmpty: Boolean = true
    private var hrtUxlRequiredModel: HrtRequiredModel? = null

    private var isMfaUpdateMobileNumberEnabled: Boolean =
            FeatureFlagEntry.MFA_SHOW_UPDATE_MOBILE_NUMBER_SCREEN.defaultValueAsBoolean

    private val isCheckInMFA: Boolean get() = navigateToDestinationName == CheckInFragment::class.simpleName
    private val isSecurityHubUpdateAuthPreferenceMFA: Boolean get() = navigateToDestinationName == SecurityHubFragment::class.simpleName
    private val isUpdateMobileNumberMFA: Boolean get() = navigateToDestinationName == UpdateMobileNumberFragment::class.simpleName
    private val isProfileRefresh: Boolean get() = navigateToDestinationName == ProfileRefreshNudgeFragment::class.simpleName

    private var isOTPVerified: Boolean = false

    private var isSignInComplete: Boolean = false

    private val userInfo = userRepository.userInfo.observeUser().filterTerminalValues()

    private var configModel: ConfigModel? = null

    private val isHrt: Boolean
        get() = authManager.signInStatusFlow.value is AuthStatus.ElevatedTokenRequired

    val verificationCodeText = fun(verificationCodeText: String) {
        updateState {
            copy(verificationCode = verificationCodeText, errorMessage = null)
        }
    }

    init {
        viewModelScope.launch {
            configModel = configData.first()
        }
    }

    override fun onCleared() {
        super.onCleared()
        if (isHrt) {
            // navigating away from HRT MFA - post successful or failed status for HRTInterceptor
            if (isSignInComplete) {
                authManager.postSignInStatus(AuthStatus.ElevatedTokenSuccess)
            } else {
                authManager.postSignInStatus(AuthStatus.ElevatedTokenFailure)
            }
        } else if (isSignInComplete) {
            // navigating away from normal MFA - if successful post status
            authManager.postSignInStatus(AuthStatus.UserSignedInSuccess)
        }
    }

    override fun buildInitialState() = MFAViewState(
            otpViaTypeList = listOf(
                    SkeletonLoaderItem(R.layout.loyalty_item_confirm_your_identity_skeleton_view_10)
            )
    )

    override fun onOTPRadioButtonClicked(otpItem: MFAEditPersonalInfoChangePasswordListItem) {
        updateState {
            copy(
                otpViaTypeList = currentState.otpViaTypeList.map { item ->
                    if (item is MFAEditPersonalInfoChangePasswordListItem) {
                        item.copy(isChecked = (item == otpItem)).also {
                            if (it.isChecked) {
                                selectedOtpType = it
                            }
                        }
                    } else {
                        item
                    }
                }
            )
        }
    }

    /**
     * Set the arguments that are passed from Settings Fragment, SignInMFA Fragment
     * @param navigateTo - Destination fragment to be navigated once 2 factor complete
     * @param shouldUpdateAuthPref - Used if it's true update Authentication preference
     * @param isMFAEnabled - value of Enhanced Security preference
     * @param hrtRequiredModel - HRT Model
     */
    fun setArgs(
            navigateTo: String,
            shouldUpdateAuthPref: Boolean,
            isMFAEnabled: Boolean,
            hrtRequiredModel: HrtRequiredModel?
    ) {
        navigateToDestinationName = navigateTo
        this.shouldUpdateAuthPref = shouldUpdateAuthPref
        this.isMFAEnabled = isMFAEnabled
        this.hrtUxlRequiredModel = hrtRequiredModel

        viewModelScope.launch {
            val userInfoModel = userInfo.firstOrNull()?.successValue()

            isPhoneNumberEmpty =
                    userInfoModel?.phones?.firstOrNull()?.phoneNumber.isNullOrEmpty()
            isMfaUpdateMobileNumberEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MFA_SHOW_UPDATE_MOBILE_NUMBER_SCREEN
            )

            // Set navigation destination to Update mobile number when profile phone number is empty
            // and FF is enabled
            if (isPhoneNumberEmpty && isMfaUpdateMobileNumberEnabled) {
                navigateToDestinationName =
                        UpdateMobileNumberFragment::class.simpleName.orEmpty()
            }

            buildOtpOptions(userInfoModel)

            when {
                isCheckInMFA -> {
                    updateState {
                        copy(isSkippable = true)
                    }
                }

                isUpdateMobileNumberMFA -> {
                    if (!isPhoneNumberEmpty) {
                        navigateToDestinationName = ""
                    }
                }
            }
        }
    }

    /**
     * Builds the OTP options to display on the fragment.
     *
     * If no OTP options is set by the fragment from navigation args, then
     * call the API to grab OTP options.
     */
    private suspend fun buildOtpOptions(userInfoModel: UserInfoModel?) {
        if (hrtUxlRequiredModel == null) {
            // Call the API to grab OTP options
            mfaAnalytics.trackState(MFAAnalytics.PAGE_OTP_OPTIONS)
            assessCustomerRiskDisplayOTPOptions(userInfoModel)
        } else {
            // OTP options set from navigation args
            displayOtpOptionsFromMemory()
        }
    }

    fun onCantAccessCodeInfoPressed() {
        sendEvent(
                MFAEvents.ShowMessageDialog(
                        title = R.string.OTP_CANT_ACCESS_CODE_TITLE,
                        body = R.string.OTP_CANT_ACCESS_CODE_BODY,
                        button = R.string.CONTACT_US_LABEL
                )
        )
    }

    /**
     * onClick listener for back button click
     */
    fun onClickBackButton() {
        if (currentState.isOTPViewEnabled) {
            showOTPOptions()
        } else {
            if (isCheckInMFA) {
                tripsRepository.sendCheckInMFAEvent(MFACheckInEvent.Cancelled)
            }
            if (isProfileRefresh) {
                profileRefreshUtils.sendProfileRefreshEvent(
                        ProfileRefreshEvent.ShowProfileRefreshNudge
                )
            }
            sendEvent(MFAEvents.NavigateBackEvent())
            CrashReporter.cancelledTransaction(TRANSACTION)
        }
    }

    /**
     * onClick to view terms and conditions
     */
    fun onClickTermsAndConditions() {
        viewModelScope.launchIO {
            val smsTermsAndConditionsURL = configModel?.getFullMobileNativeAppLink(
                    key = ConfigModelKeys.KEY_SMS_TERMS_CONDITION_PAGE_URL,
                    contentResolver = contentResolver
            )
            if (smsTermsAndConditionsURL.isNullOrEmpty().not()) {
                sendEvent(MFAEvents.NavigateToWebView(smsTermsAndConditionsURL.orEmpty()))
            }
        }
    }

    /**
     * onClick to contact customer care
     */
    fun onClickContactCustomerCareButton() {
        viewModelScope.launchIO {
            val customerCarePhoneNumber = configModel?.getGenericMobileNativeAppPhoneNumbers(
                    key = ConfigModelKeys.KEY_ONE_TIME_PASSWORD_SUPPORT,
                    contentResolver = contentResolver
            )
            if (customerCarePhoneNumber?.isNotEmpty() == true) {
                sendEvent(MFAEvents.OpenNativePhoneDialer(customerCarePhoneNumber.getOrDefault()))
            }
        }
    }

    /**
     * On Click when user wants to get OTP to phone or email
     */
    fun onClickSendCode() {
        //When user not opted option, simply return with msg
        if (selectedOtpType?.authenticationMethod.isNullOrEmpty()) {
            sendEvent(
                    MFAEvents.DisplayOTPOptionsErrorMessage(
                            contentResolver.getString(R.string.STAY_SERVICES_SELECT_ITEM_ERROR)
                    )
            )
            return //You got nothing to do when authentication option not selected so just return
        }

        updateState { copy(isSubmitButtonLoading = true) }

        if (isHrt) {
            challengeOtpWitHrt(userInfo)
        } else {
            generateCustomerOneTimePassword()
        }
    }

    fun onClickSkip() {
        if (isCheckInMFA) {
            mfaSecureYourAccountAnalytics.trackMFA2StepAuthDeclineModalPageLoad()
        }
        sendEvent(MFAEvents.DisplaySkipConfirmationDialog)
    }

    fun onSkipConfirmed() {
        if (isCheckInMFA) {
            mfaSecureYourAccountAnalytics.trackMFA2StepAuthDeclineSelected()
            tripsRepository.sendCheckInMFAEvent(MFACheckInEvent.Skipped)
        }
        sendEvent(MFAEvents.NavigateBackEvent())
    }

    /**
     * Callback from action dialog button click.
     *
     * @param buttonRes the action dialog title res.
     * @param buttonPressed true if button was pressed
     */
    fun handleMessage(buttonRes: Int?, buttonPressed: Boolean?) {
        viewModelScope.launchIO {
            val loyaltyCustomerSupportUrl = configModel?.getFullMobileNativeAppLink(
                    key = ConfigModelKeys.KEY_LOYALTY_PROGRAM_CUSTOMER_SUPPORT_MARRIOTT_URL,
                    contentResolver = contentResolver
            )
            if (loyaltyCustomerSupportUrl.isNullOrEmpty().not() &&
                buttonPressed == true && buttonRes == R.string.CONTACT_US_LABEL
            ) {
                sendEvent(MFAEvents.NavigateToWebView(loyaltyCustomerSupportUrl.orEmpty()))
            }
        }
    }

    /**
     * onClick when user taps on verify
     * OTP verification API gets called on the click once verification code validation passes
     */
    fun onClickVerify() {
        // When verification code not entered just return
        if (currentState.verificationCode.isEmpty()) {
            updateState {
                copy(
                        errorMessage = contentResolver.getString(
                                R.string.OTP_SUBMIT_ERROR_HEADER_TEXT
                        ),
                        isVerifyButtonLoading = false
                )
            }
            return //You got nothing to do when code not entered so simply return
        }

        viewModelScope.launch {
            updateState {
                copy(errorMessage = null, isVerifyButtonLoading = true)
            }
            if (isHrt) {
                with(
                        userRepository.verifyOtpAdaptive(
                                isElevatedToken = true,
                                otpValue = currentState.verificationCode,
                                sessionId = hrtUxlRequiredModel?.sessionId.getOrDefault()
                        )
                ) {
                    handleVerifyOtpAdaptiveResponse(this)
                }
            } else {
                CrashReporter.startTransactionTimerProperty(TRANSACTION, PROPERTY_TIMER_OTP_VERIFY)
                userRepository.verifyCustomerOneTimePassword(
                        currentState.transactionId,
                        getAuthenticationMethodType(
                                selectedOtpType?.authenticationMethod.getOrDefault()
                        ),
                        currentState.verificationCode,
                        false
                ).let {
                    handleVerifyCustomerOTPResponse(it)
                }
            }
        }
    }

    /**
     * this function is used when we need to see OTP options again
     * might happen if OTP is not received and we need the OTP again
     */
    fun onClickRequestANewOne() {
        showOTPOptions()

        viewModelScope.launch {
            if (isOTPVerified.not() && hrtUxlRequiredModel == null) {
                val userInfoModel = userInfo.first()
                assessCustomerRiskDisplayOTPOptions(
                        userInfoModel = userInfoModel.value(),
                        requestingNewCode = true
                )
            } else {
                displayOtpOptionsFromMemory()
            }
        }
    }

    private fun handleVerifyCustomerOTPResponse(it: LoadingState<String>) {
        when (it) {
            is LoadingState.Success -> {
                CrashReporter.endTransactionTimerProperty(TRANSACTION, PROPERTY_TIMER_OTP_VERIFY)
                isOTPVerified = true
                updateState {
                    copy(errorMessage = null, isVerifyButtonLoading = false)
                }
                if (shouldUpdateAuthPref) {
                    updateCustomerAuthPreference()
                } else {
                    handlePostVerification()
                }
            }

            is LoadingState.Error -> {
                CrashReporter.endTransactionTimerProperty(TRANSACTION, PROPERTY_TIMER_OTP_VERIFY)
                updateState {
                    copy(errorMessage = it.error?.message, isVerifyButtonLoading = false)
                }
                CrashReporter.logFailureBreadCrumb(
                        currentClass = MFAViewModel::class.java,
                        methodName = "handleVerifyCustomerOTPResponseHRTDisabled",
                        errorMessage = "Error in verifyCustomerOneTimePassword",
                        apiError = it.error
                )
                handleOTPVerificationErrorMessage(it.error)
            }

            else -> {}
        }
    }

    private fun challengeOtpWitHrt(userInfo: Flow<LoadingState<UserInfoModel>>) {
        viewModelScope.launch {
            val authenticationMethod = getCustomerAuthenticationMethodType(
                    selectedOtpType?.authenticationMethod.getOrDefault()
            )
            val userInfoModel = userInfo.first()
            userInfoModel.value()?.let { _ ->
                //Find the selected phone number
                val phoneNumber = hrtUxlRequiredModel?.phones?.find {
                    selectedOtpType?.phoneNumberLastFourDigits?.let { lastFourDigit ->
                        it.number?.number?.contains(lastFourDigit)
                    } == true
                }?.number?.number.getOrDefault()

                val customerOtpResponse = signInRepository.signInOTPChallenge(
                        sessionId = hrtUxlRequiredModel?.sessionId.getOrDefault(),
                        mfaOptionType = authenticationMethod,
                        phoneNumber = phoneNumber,
                        emailAddress = hrtUxlRequiredModel?.emailAddress.getOrDefault(),
                        isResendOtp = currentState.isResendOtp,
                        isElevatedToken = true
                )

                when (customerOtpResponse) {
                    is LoadingState.Success -> {
                        val codeSentVia = getCodeSentViaMsg()
                        customerOtpResponse.value()?.let {
                            updateState {
                                copy(
                                        isOTPViewEnabled = true,
                                        codeSentViaText = codeSentVia,
                                        headerTitle = R.string.OTP_VERIFY_SCREEN_TITLE_TEXT
                                )
                            }
                        }
                        updateState { copy(isSubmitButtonLoading = false) }
                        mfaAnalytics.trackState(
                                MFAAnalytics.PAGE_OTP_SUBMIT
                        )
                        sendEvent(MFAEvents.ADAVerifyCodeFocus)
                    }

                    is LoadingState.Error -> {
                        updateState { copy(isSubmitButtonLoading = false) }
                        sendEvent(
                                MFAEvents.DisplayOTPOptionsErrorMessage(
                                        contentResolver.getString(
                                                R.string.OTP_TROUBLE_SENDING_YOUR_CODE
                                        )
                                )
                        )
                    }

                    else -> {}
                }
            }
        }
    }

    private fun generateCustomerOneTimePassword() {
        viewModelScope.launch {
            val authenticationMethod = customerAuthenticationMethod()
            val maskedValue = getMaskedValue()

            CrashReporter.startTransactionTimerProperty(TRANSACTION, PROPERTY_TIMER_OTP_CHALLENGE)
            userRepository.generateCustomerOneTimePassword(
                    transactionId = currentState.transactionId,
                    authenticationMethod = authenticationMethod,
                    maskedValue = maskedValue
            ).let {
                when (it) {
                    is LoadingState.Success -> {
                        CrashReporter.endTransactionTimerProperty(
                                TRANSACTION,
                                PROPERTY_TIMER_OTP_CHALLENGE
                        )
                        val codeSentVia = getCodeSentViaMsg()
                        it.value()?.let {
                            updateState {
                                copy(
                                        isOTPViewEnabled = true,
                                        codeSentViaText = codeSentVia,
                                        headerTitle = R.string.OTP_VERIFY_SCREEN_TITLE_TEXT
                                )
                            }
                        }
                        updateState { copy(isSubmitButtonLoading = false) }
                        mfaAnalytics.trackState(
                                MFAAnalytics.PAGE_OTP_SUBMIT
                        )
                        sendEvent(MFAEvents.ADAVerifyCodeFocus)
                    }

                    is LoadingState.Error -> {
                        CrashReporter.endTransactionTimerProperty(
                                TRANSACTION,
                                PROPERTY_TIMER_OTP_CHALLENGE
                        )
                        updateState { copy(isSubmitButtonLoading = false) }
                        sendGenerateOneTimePwdFailTransaction(it)
                        sendEvent(
                                MFAEvents.DisplayOTPOptionsErrorMessage(
                                        contentResolver.getString(
                                                R.string.OTP_TROUBLE_SENDING_YOUR_CODE
                                        )
                                )
                        )
                    }

                    else -> {}
                }
            }
        }
    }

    private fun handleVerifyOtpAdaptiveResponse(
            it: LoadingState<ValidateOneTimePasswordAdaptiveModel>
    ) {
        when (it) {
            is LoadingState.Success -> {
                isOTPVerified = true
                authManager.setAccessToken(it.value.accessToken.getOrDefault())
                updateState {
                    copy(errorMessage = null, isVerifyButtonLoading = false)
                }
                handlePostVerification()
                authManager.postSignInStatus(AuthStatus.ElevatedTokenSuccess)
            }

            is LoadingState.Error -> {
                updateState {
                    copy(errorMessage = it.error?.message, isVerifyButtonLoading = false)
                }
                CrashReporter.logFailureBreadCrumb(
                        currentClass = MFAViewModel::class.java,
                        methodName = "handleVerifyCustomerOTPResponseHRTEnabled",
                        errorMessage = "Error in verifyOneTimePasswordAdaptive",
                        apiError = it.error
                )
                handleOTPVerificationErrorMessage(it.error)
            }

            else -> {}
        }
    }

    private fun handleOTPVerificationErrorMessage(apiError: ApiError?) {
        apiError?.let {
            if (apiError.field == OTP_MAX_ATTEMPTS_EXCEEDED) {
                sendEvent(MFAEvents.NavigateBackEvent(displayMessage = apiError.message))
            } else {
                sendEvent(MFAEvents.ADAInvalidCodeFocus)
            }
        }
    }

    private fun getCodeSentViaMsg() = if (selectedOtpType?.authenticationMethod.equals(
                AssessCustomerRiskAuthenticationMethodTypes.OOB_EMAIL,
                true
        )
    ) {
        contentResolver.getString(
                R.string.OTP_VERIFY_SCREEN_LABEL_TEXT_DESCRIPTION,
                contentResolver.getString(R.string.OTP_OPTIONS_EMAIL_LABEL)
        )
    } else {
        contentResolver.getString(
                R.string.OTP_VERIFY_SCREEN_LABEL_TEXT_DESCRIPTION,
                contentResolver.getString(R.string.OTP_OPTIONS_TEXT_LABEL)
        )
    }

    private fun getMaskedValue() =
            if (selectedOtpType?.authenticationMethod == AssessCustomerRiskAuthenticationMethodTypes.OOB_EMAIL) {
                selectedOtpType?.maskedEmailOrPhoneNumber.getOrDefault()
            } else {
                selectedOtpType?.phoneNumberLastFourDigits.getOrDefault()
            }

    private fun customerAuthenticationMethod() = when (selectedOtpType?.authenticationMethod) {
        AssessCustomerRiskAuthenticationMethodTypes.OOB_EMAIL -> {
            CustomerAuthenticationMethod.OOB_EMAIL
        }

        AssessCustomerRiskAuthenticationMethodTypes.OOB_SMS -> {
            CustomerAuthenticationMethod.OOB_SMS
        }

        else -> {
            CustomerAuthenticationMethod.OOB_PHONE
        }
    }

    /**
     * This functions returns the OTP Method by taking String as an Input
     * @param authenticationMethodType
     * @return OTPType - String
     */
    private fun getCustomerAuthenticationMethodType(authenticationMethodType: String): String {
        return when (authenticationMethodType) {
            AssessCustomerRiskAuthenticationMethodTypes.OOB_EMAIL -> MFAOptionType.OTP_EMAIL
            else -> MFAOptionType.OOB_SMS
        }
    }

    private fun getOtpOptionsList(
            userInfoModel: UserInfoModel?,
            assessCustomerRiskModel: AssessCustomerRiskModel?
    ): List<MFAEditPersonalInfoChangePasswordListItem> {
        val otpOptionsList: MutableList<MFAEditPersonalInfoChangePasswordListItem> = ArrayList()
        assessCustomerRiskModel?.authenticationMethods?.forEach { authenticationMethod ->
            if (authenticationMethod.equals(
                        AssessCustomerRiskAuthenticationMethodTypes.OOB_EMAIL,
                        true
                )
            ) {
                otpOptionsList.add(
                        MFAEditPersonalInfoChangePasswordListItem(
                                authenticationMethod = AssessCustomerRiskAuthenticationMethodTypes.OOB_EMAIL,
                                emailAddressOrPhoneNumber = contentResolver.getString(
                                        R.string.OTP_OPTIONS_EMAIL_LABEL_TEXT,
                                        getMaskedEmail(
                                                userInfoModel?.emails?.firstOrNull()?.emailAddress
                                        )
                                ),
                                maskedEmailOrPhoneNumber = getMaskedEmail(
                                        userInfoModel?.emails?.firstOrNull()?.emailAddress
                                ),
                                false,
                                phoneNumberLastFourDigits = "",
                                this
                        )
                )
            }

            if (authenticationMethod.equals(
                        AssessCustomerRiskAuthenticationMethodTypes.OOB_SMS,
                        true
                )
            ) {
                mfaUtils.getMaskedPhoneNumber(userInfoModel)
                        ?.forEachIndexed { index, userPhoneModel ->
                            otpOptionsList.add(
                                    MFAEditPersonalInfoChangePasswordListItem(
                                            authenticationMethod = AssessCustomerRiskAuthenticationMethodTypes.OOB_SMS,
                                            emailAddressOrPhoneNumber = contentResolver.getString(
                                                    R.string.OTP_OPTIONS_SMS_LABEL_TEXT,
                                                    userPhoneModel.first
                                            ),
                                            maskedEmailOrPhoneNumber = userPhoneModel.first,
                                            false,
                                            phoneNumberLastFourDigits = userPhoneModel.second.orEmpty(),
                                            this,
                                            index = index
                                    )
                            )
                        }
            }
        }
        return otpOptionsList
    }

    private fun updateCustomerAuthPreference() {
        authManager.customerId?.let { customerId ->
            viewModelScope.launch {
                userRepository.updateCustomerAuthPreference(
                        customerId = customerId,
                        isMFAEnabled = isMFAEnabled
                ).addTransactionTimerProperty(TRANSACTION, PROPERTY_TIMER_OTP_CUST_AUTH_UPDATE)
                        .collect {
                            when (it) {
                                is LoadingState.Loading -> {
                                    updateState {
                                        copy(isVerifyButtonLoading = true)
                                    }
                                }

                                is LoadingState.Success -> {
                                    updateState {
                                        copy(isVerifyButtonLoading = false)
                                    }
                                    handlePostVerification()
                                }

                                is LoadingState.Error -> {
                                    it.error?.message?.let { errorMessage ->
                                        sendEvent(
                                                MFAEvents.DisplayOTPOptionsErrorMessage(
                                                        errorMessage
                                                )
                                        )
                                    }

                                    updateState {
                                        copy(isVerifyButtonLoading = false)
                                    }

                                    sendUpdateAuthPrefFailTransaction(it)

                                }
                            }
                        }
            }
        }
    }

    private fun handlePostVerification() {
        if (authManager.customerId.isNullOrEmpty() && navigateToDestinationName != UpdateMobileNumberFragment::class.simpleName) {
            // setCustomerId will be done in UpdateMobileNumberViewModel for UpdateMobileNumber screen
            CrashReporter.endTransaction(TRANSACTION)
            authManager.apply {
                setCustomerId(authManager.tempCustomerId)
                tempCustomerId = ""
                isFirstSignIn = false
                CrashReporter.endTransaction(
                        CrashReporter.CrashReporterConstants.MFAOptInScreen.TRANSACTION
                )
                CrashReporter.endTransaction(
                        CrashReporter.CrashReporterConstants.LoginScreen.TRANSACTION
                )
            }
            isSignInComplete = true
            sendEvent(MFAEvents.NavigateToAppAfterSignIn)
        } else {
            //Caller fragment unknown send event to him
            if (navigateToDestinationName.isEmpty()) {
                //Sends event to caller fragments
                mfaUtils.sendMFAEvent(HRTMFAEvent.HRTMFASuccess)
                sendEvent(MFAEvents.NavigateBackEvent())
                return
            }
            when {
                isCheckInMFA -> {
                    tripsRepository.sendCheckInMFAEvent(MFACheckInEvent.Complete)
                    sendEvent(MFAEvents.NavigateBackEvent())
                }

                isSecurityHubUpdateAuthPreferenceMFA -> {
                    viewModelScope.launch {
                        if (goToUpdateMobileScreen().not()) {
                            CrashReporter.endTransaction(TRANSACTION)
                            sendEvent(
                                    MFAEvents.NavigateBackEvent(
                                            displayMessage = getDisplayMessage()
                                    )
                            )
                        }
                    }
                }

                isUpdateMobileNumberMFA -> {
                    viewModelScope.launch {
                        if (goToUpdateMobileScreen().not()) {
                            sendEvent(MFAEvents.NavigateBackEvent())
                        }
                    }
                }

                isProfileRefresh -> {
                    profileRefreshUtils.sendProfileRefreshEvent(ProfileRefreshEvent.MFASuccess)
                    sendEvent(MFAEvents.NavigateBackEvent())
                }

                else -> {
                    // Here means you are from SignIn Flow
                    // Launch Promotions nudges if not consented
                    launchNudgeScreen()
                }
            }
        }
    }

    private fun getDisplayMessage() = if (isMFAEnabled) {
        contentResolver.getString(R.string.MFA_TWO_STEP_VERIFICATION_TURNED_ON)
    } else {
        contentResolver.getString(R.string.MFA_TWO_STEP_VERIFICATION_TURNED_OFF)
    }

    private fun goToUpdateMobileScreen(): Boolean =
            if (isPhoneNumberEmpty && isMfaUpdateMobileNumberEnabled) {
                sendEvent(
                        MFAEvents.NavigateToUpdatePhoneNumberFragment(
                                isMFAEnabled,
                                shouldUpdateAuthPref
                        )
                )
                true
            } else {
                false
            }

    private fun launchNudgeScreen() {
        viewModelScope.launch {
            CrashReporter.endTransaction(TRANSACTION)
            userInfo.takeIf {
                it.first().isSuccess
            }?.first()?.value()?.let { userInfo ->
                val isDualNudgeEnabled = featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_SHOW_DUAL_NUDGE
                )
                val isMarketingNudgeEnabled = featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_SHOW_MARKETING_NUDGE
                )
                when (
                    nudgeUtils.getNudgeViewType(
                            userInfo,
                            isDualNudgeEnabled,
                            isMarketingNudgeEnabled
                    )
                ) {
                    NudgeViewType.DUAL_NUDGE -> {
                        delay(timeMillis = 1000)
                        sendEvent(MFAEvents.NavigateToNotificationModalFragment)
                    }

                    NudgeViewType.MARKETING_NUDGE -> {
                        delay(timeMillis = 1000)
                        sendEvent(MFAEvents.NavigateToMarketingConsentFragment)
                    }

                    NudgeViewType.NONE -> {
                        isSignInComplete = true
                        if (!isHrt) {
                            authManager.postSignInStatus(AuthStatus.UserSignedInSuccess)
                        }
                        sendEvent(MFAEvents.NavigateToAppAfterSignIn)
                    }
                }
            }
        }
    }

    /**
     * This function resets the VM to display the layout that has the user's contact information
     */
    private fun showOTPOptions() {
        updateState {
            copy(
                    isOTPViewEnabled = false,
                    errorMessage = null,
                    verificationCode = "",
                    headerTitle = R.string.OTP_OPTIONS_SCREEN_TITLE_TEXT,
                    isResendOtp = true
            )
        }
    }

    private suspend fun assessCustomerRiskDisplayOTPOptions(
            userInfoModel: UserInfoModel?,
            requestingNewCode: Boolean = false
    ) {
        if (userInfoModel != null) {
            CrashReporter.startTransaction(TRANSACTION)
            CrashReporter.startTransactionTimerProperty(
                    TRANSACTION,
                    PROPERTY_TIMER_PING_FED_ASSESS_CUSTOMER_RISK_INFO
            )

            if (userRepository.assessRisk().isSuccess) {
                val assessCustomerRiskModel = userRepository.assessRisk().successValue()
                val isEnglishLocale = LocaleUtils.isEnglishLocale()
                val otpOptionsList = getOtpOptionsList(userInfoModel, assessCustomerRiskModel)
                if (!requestingNewCode) {
                    updateState {
                        copy(
                                otpViaTypeList = otpOptionsList,
                        )
                    }
                    setDefaultSelection()
                }
                updateState {
                    copy(
                            transactionId = assessCustomerRiskModel?.transactionId,
                            noneVisible = otpOptionsList.isEmpty(),
                            helpCenterTitle = if (isEnglishLocale) R.string.VISIT_HELP_CENTER_TEXT else R.string.LOGIN_PAGE_CUSTOMER_SUPPORT_BUTTON_TITLE,
                            helpCenterEndImageIcon = if (isEnglishLocale) R.drawable.ic_arrow_right_10 else R.drawable.ic_call_10
                    )
                }

                CrashReporter.endTransactionTimerProperty(
                        TRANSACTION,
                        PROPERTY_TIMER_PING_FED_ASSESS_CUSTOMER_RISK_INFO
                )
            }
        }
    }

    private fun displayOtpOptionsFromMemory() {
        CrashReporter.startTransaction(TRANSACTION)
        val isEnglishLocale = LocaleUtils.isEnglishLocale()

        updateState {
            copy(
                    otpViaTypeList = getOtpOptions(),
                    noneVisible = hrtUxlRequiredModel?.mfaOptions?.isEmpty().getOrDefault(),
                    helpCenterTitle = if (isEnglishLocale) R.string.VISIT_HELP_CENTER_TEXT else R.string.LOGIN_PAGE_CUSTOMER_SUPPORT_BUTTON_TITLE,
                    helpCenterEndImageIcon = if (isEnglishLocale) R.drawable.ic_arrow_right_10 else R.drawable.ic_call_10
            )
        }
        setDefaultSelection()
    }

    private fun getOtpOptions() = mutableListOf<MFAEditPersonalInfoChangePasswordListItem>().apply {
        hrtUxlRequiredModel?.mfaOptions?.forEach {
            if (it == MFAOptionType.OTP_EMAIL) {
                this.add(
                        MFAEditPersonalInfoChangePasswordListItem(
                                authenticationMethod = AssessCustomerRiskAuthenticationMethodTypes.OOB_EMAIL,
                                emailAddressOrPhoneNumber = contentResolver.getString(
                                        R.string.OTP_OPTIONS_EMAIL_LABEL_TEXT,
                                        getMaskedEmail(hrtUxlRequiredModel?.emailAddress)
                                ),
                                maskedEmailOrPhoneNumber = getMaskedEmail(
                                        hrtUxlRequiredModel?.emailAddress
                                ),
                                false,
                                phoneNumberLastFourDigits = "",
                                this@MFAViewModel
                        )
                )
            } else if (it == MFAOptionType.OOB_SMS) {
                hrtUxlRequiredModel?.phones?.forEachIndexed { index, phone ->
                    val lastFourDigits =
                            mfaUtils.getPhoneNumberSubstring(phone.number?.number.getOrDefault())
                    this.add(
                            MFAEditPersonalInfoChangePasswordListItem(
                                    authenticationMethod = AssessCustomerRiskAuthenticationMethodTypes.OOB_SMS,
                                    emailAddressOrPhoneNumber = contentResolver.getString(
                                            R.string.OTP_OPTIONS_SMS_LABEL_TEXT,
                                            mfaUtils.maskPhoneDetails(lastFourDigits, "")
                                    ),
                                    maskedEmailOrPhoneNumber = mfaUtils.maskPhoneDetails(
                                            lastFourDigits,
                                            ""
                                    ).toString(),
                                    false,
                                    phoneNumberLastFourDigits = lastFourDigits,
                                    this@MFAViewModel,
                                    index = index
                            )
                    )
                }
            }
        }
    }

    /**
     * This function sets the default selection to text message, if it's not available, set to the first
     * OTP option in the list.
     */
    private fun setDefaultSelection() {
        for (otpListItem in currentState.otpViaTypeList) {
            (otpListItem as? MFAEditPersonalInfoChangePasswordListItem)?.let { listItem ->
                if (listItem.authenticationMethod == AssessCustomerRiskAuthenticationMethodTypes.OOB_SMS) {
                    listItem.actions.onOTPRadioButtonClicked(listItem)
                    return
                }
            }
        }
        //Sets the first otp option as default option
        (currentState.otpViaTypeList.firstOrNull() as? MFAEditPersonalInfoChangePasswordListItem)?.let { listItem ->
            listItem.actions.onOTPRadioButtonClicked(listItem)
        }
    }

    /**
     * This functions returns the Authentication Method by taking String as an Input
     * @param authenticationMethodType
     * @return AuthenticationMethod
     */
    private fun getAuthenticationMethodType(
            authenticationMethodType: String
    ): CustomerAuthenticationMethod {
        return when (authenticationMethodType) {
            AssessCustomerRiskAuthenticationMethodTypes.OOB_EMAIL -> CustomerAuthenticationMethod.OOB_EMAIL
            AssessCustomerRiskAuthenticationMethodTypes.OOB_SMS -> CustomerAuthenticationMethod.OOB_SMS
            AssessCustomerRiskAuthenticationMethodTypes.OOB_PHONE -> CustomerAuthenticationMethod.OOB_PHONE
            else -> CustomerAuthenticationMethod.UNKNOWN__
        }
    }

    private fun sendGenerateOneTimePwdFailTransaction(loadingState: LoadingState.Error<String>) {
        if (isCheckInMFA) {
            CrashReporter.failTransaction(
                    TRANSACTION_CHECK_IN_MFA,
                    TRANSACTION_FAILED_SEND_OTP,
                    mapOf(
                            "ErrorCode" to loadingState.error?.code.orEmpty(),
                            "ErrorMsg" to loadingState.error?.message.orEmpty()
                    )
            )
        } else {
            CrashReporter.failTransaction(
                    TRANSACTION,
                    TRANSACTION_FAILED_SEND_OTP,
                    mapOf(
                            CrashReporter.CrashReporterConstants.PROPERTY_STATUS_CODE to (loadingState.error?.code.orEmpty()),
                            CrashReporter.CrashReporterConstants.PROPERTY_ERROR_MESSAGE to (loadingState.error?.message.orEmpty())
                    )
            )
        }
        CrashReporter.logFailureBreadCrumb(
                currentClass = MFAViewModel::class.java,
                methodName = "onClickSendCode",
                errorMessage = "Error in generateCustomerOneTimePassword",
                apiError = loadingState.error
        )
    }

    private fun sendUpdateAuthPrefFailTransaction(loadingState: LoadingState.Error<Boolean>) {
        if (isCheckInMFA) {
            CrashReporter.failTransaction(
                    TRANSACTION_CHECK_IN_MFA,
                    TRANSACTION_FAILED_UPDATE_AUTH_PREF,
                    mapOf(
                            "ErrorCode" to loadingState.error?.code.orEmpty(),
                            "ErrorMsg" to loadingState.error?.message.orEmpty()
                    )
            )
        } else {
            CrashReporter.failTransaction(
                    TRANSACTION,
                    TRANSACTION_FAILED_UPDATE_AUTH_PREF,
                    mapOf(
                            CrashReporter.CrashReporterConstants.PROPERTY_STATUS_CODE to (loadingState.error?.code.orEmpty()),
                            CrashReporter.CrashReporterConstants.PROPERTY_ERROR_MESSAGE to (loadingState.error?.message.orEmpty())
                    )
            )
        }

        CrashReporter.logFailureBreadCrumb(
                currentClass = MFAViewModel::class.java,
                methodName = "updateCustomerAuthPreference",
                errorMessage = "Error in updateCustomerAuthPreference",
                apiError = loadingState.error
        )
    }

}
