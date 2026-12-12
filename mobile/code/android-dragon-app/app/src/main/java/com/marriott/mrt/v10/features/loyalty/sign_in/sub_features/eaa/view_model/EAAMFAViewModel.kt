package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.eaa.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.core.util.IntegerConstants
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.OTPScreen.PROPERTY_TIMER_OTP_CHALLENGE
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.OTPScreen.PROPERTY_TIMER_OTP_VERIFY
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.OTPScreen.TRANSACTION
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppPhoneNumbers
import com.marriott.mrt.v10.core.persistence.models.signIn.ChallengeUserSignInModel
import com.marriott.mrt.v10.core.persistence.models.signIn.EAASignInModel
import com.marriott.mrt.v10.core.persistence.models.signIn.MFAOptionType
import com.marriott.mrt.v10.core.repositories.assess_customer_risks.GQLAssessCustomerRiskInfoBuilder.OneTimePasswordErrorCodes.OTP_MAX_ATTEMPTS_EXCEEDED
import com.marriott.mrt.v10.core.repositories.assess_customer_risks.GQLAssessCustomerRiskInfoBuilder.OneTimePasswordErrorCodes.SESSION_EXPIRED
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.signin.SignInRepository
import com.marriott.mrt.v10.core.util.EmailUtils.getMaskedEmail
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.NetworkExtensions.reason
import com.marriott.mrt.v10.features.common.mfa.view_model.MFAAnalytics
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.eaa.view.EAAMFAFragmentArgs
import com.marriott.mrt.v10.features.loyalty.sub_features.view.adapter.model.mfa.MFAEditPersonalInfoChangePasswordListItem
import com.marriott.mrt.v10.features.loyalty.sub_features.view.adapter.model.mfa.MFAEditPersonalInfoChangePasswordListItemActions
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class EAAMFAViewModel @Inject constructor(
        configRepository: ConfigRepository,
        private val signInRepository: SignInRepository,
        private val mfaAnalytics: MFAAnalytics,
        private val authManager: AuthManager,
        private val contentResolver: MRTContentResolver,
) : MarriottBaseViewModel<EAAMFAViewState, EAAMFAEvents>(),
    MFAEditPersonalInfoChangePasswordListItemActions {

    companion object {
        private const val OPEN_BRACKETS = "("
        private const val BULLET_WITHOUT_SPACE = "•"
        private const val CLOSE_BRACKETS = ")"
        private const val SPACE_CHAR = ' '
        private const val DASH_STRING = "-"
        private const val SPACE_STRING = " "
    }

    private var hasUserTappedSignInButton: Boolean = false
    private val configData = configRepository.config()
    private var visitHelpCenterUrl: String? = null
    private var smsTermsAndConditionsURL: String? = null
    private var customerCarePhoneNumber: String? = null
    private var phoneNumber: String = ""
    private var selectedOtpType: MFAEditPersonalInfoChangePasswordListItem? = null
    private var eaaModel: EAASignInModel? = null
    private var signInSuccessful: Boolean = false
    private var loyaltyCustomerSupportUrl: String? = null

    override fun buildInitialState() = EAAMFAViewState(isResendOtp = false)

    init {
        viewModelScope.launch {
            configData.collect { configModel ->
                smsTermsAndConditionsURL = configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_SMS_TERMS_CONDITION_PAGE_URL,
                        contentResolver = contentResolver
                )
                visitHelpCenterUrl = configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_CONTACT_MEMBER_SUPPORT_URL,
                        contentResolver = contentResolver
                )
                customerCarePhoneNumber = configModel.getGenericMobileNativeAppPhoneNumbers(
                        key = ConfigModelKeys.KEY_ONE_TIME_PASSWORD_SUPPORT,
                        contentResolver = contentResolver
                )
                loyaltyCustomerSupportUrl = configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LOYALTY_PROGRAM_CUSTOMER_SUPPORT_MARRIOTT_URL,
                        contentResolver = contentResolver
                )
                phoneNumber = if (LocaleUtils.isCNLocale()) {
                    configModel.getGenericMobileNativeAppPhoneNumbers(
                            key = ConfigModelKeys.REWARDS_LOGIN_HELP_CN,
                            contentResolver = contentResolver
                    )
                } else {
                    val currentLocale = ConfigModelKeys.CURRENT_LOCALE + Locale.getDefault().country
                    configModel.getGenericMobileNativeAppPhoneNumbers(
                            key = currentLocale,
                            contentResolver = contentResolver
                    )
                }
                updateState {
                    copy(
                            codeSentTipText = contentResolver.getString(
                                    R.string.OTP_OPTIONS_DETAIL_LABEL_TEXT
                            ).filter { it != ':' },
                            codeSentViaColon = ":",
                            helpCenterTitle = if (LocaleUtils.isEnglishLocale()) R.string.VISIT_HELP_CENTER_TEXT else R.string.LOGIN_PAGE_CUSTOMER_SUPPORT_BUTTON_TITLE,
                            helpCenterEndImageIcon = if (LocaleUtils.isEnglishLocale()) R.drawable.ic_arrow_right_10 else R.drawable.ic_call_10
                    )
                }
            }
        }
    }

    override fun onOTPRadioButtonClicked(otpItem: MFAEditPersonalInfoChangePasswordListItem) {
        updateState {
            copy(otpViaTypeList = currentState.otpViaTypeList.map {
                if (it == otpItem) {
                    selectedOtpType = it
                }
                it.copy(isChecked = it == otpItem)
            })
        }
    }

    /**
     * Saving arguments that are passed from SignInDialogViewModel when logging in from EAA flow
     * These arguments are used in challenge GQL query and also signInUser GQL query
     * @param args - sessionId, phoneNumber, emailId, mfaOptions passed in via arguments
     */
    fun setEAAMFAArgs(args: EAAMFAFragmentArgs?) {
        hasUserTappedSignInButton = args?.hasUserTapped == true
        args?.eaaModel?.let { model ->
            eaaModel = model
            updateState {
                copy(
                        otpViaTypeList = getOtpOptionsList(
                                model.emailAddress,
                                model.phoneNumbers?.toList(),
                                model.mfaOptions?.toList()
                        ),
                        sessionId = model.sessionId,
                        noneVisible = model.mfaOptions?.isEmpty().getOrDefault()
                )
            }
        }
        setDefaultSelection()
    }

    fun onVerificationCodeTextChanged(verificationCodeText: String) {
        updateState {
            copy(verificationCode = verificationCodeText, errorMessage = null)
        }
    }

    /**
     * Click events for all the click actions
     */
    fun onClickBackButton() {
        if (currentState.isOTPViewEnabled) {
            updateState {
                copy(
                        isOTPViewEnabled = false,
                        errorMessage = null,
                        verificationCode = "",
                        isResendOtp = true
                )
            }
        } else {
            sendEvent(EAAMFAEvents.NavigateBackEvent(isFirstSignIn = authManager.isFirstSignIn))
            CrashReporter.cancelledTransaction(TRANSACTION)
        }
    }

    /**
     * click event for visit help center
     */
    fun onClickVisitHelpCenter() {
        if (LocaleUtils.isEnglishLocale()) {
            visitHelpCenterUrl?.let {
                sendEvent(EAAMFAEvents.NavigateVisitHelpCenterEvent(it))
            }
        } else {
            sendEvent(EAAMFAEvents.OpenNativePhoneDialer(phoneNumber))
        }
    }

    /**
     * onClick to view terms and conditions
     */
    fun onClickTermsAndConditions() {
        if (smsTermsAndConditionsURL.isNullOrEmpty().not()) {
            sendEvent(EAAMFAEvents.NavigateToTermsAndConditions(smsTermsAndConditionsURL.orEmpty()))
        }
    }

    /**
     * onClick to contact customer care
     */
    fun onClickContactCustomerCareButton() {
        if (customerCarePhoneNumber?.isNotEmpty() == true) {
            sendEvent(EAAMFAEvents.OpenNativePhoneDialer(customerCarePhoneNumber.getOrDefault()))
        }
    }

    /**
     * Click Action for request a new one option
     */
    fun onClickRequestANewOne() {
        CrashReporter.cancelledTransaction(TRANSACTION)
        updateState {
            copy(
                    isOTPViewEnabled = false,
                    errorMessage = null,
                    verificationCode = "",
                    isResendOtp = true
            )
        }
    }

    fun onCantAccessCodeInfoPressed() {
        sendEvent(
                EAAMFAEvents.ShowMessageDialog(
                        title = R.string.OTP_CANT_ACCESS_CODE_TITLE,
                        body = R.string.OTP_CANT_ACCESS_CODE_BODY,
                        button = R.string.CONTACT_US_LABEL
                )
        )
    }

    /**
     * Callback from action dialog button click.
     *
     * @param buttonRes the action dialog title res.
     * @param buttonPressed true if button was pressed
     */
    fun handleMessage(buttonRes: Int?, buttonPressed: Boolean?) {
        if (buttonPressed == true && buttonRes == R.string.CONTACT_US_LABEL) {
            sendEvent(EAAMFAEvents.NavigateToWebView(loyaltyCustomerSupportUrl.orEmpty()))
        }
    }

    /**
     *
     * Click option for verify button, OTP is verified in this function
     */
    fun onClickVerify() {
        viewModelScope.launch {
            if (currentState.verificationCode.isEmpty()) {
                updateState {
                    copy(
                            errorMessage = contentResolver.getString(
                                    R.string.OTP_SUBMIT_ERROR_HEADER_TEXT
                            ),
                            isVerifyButtonLoading = false
                    )
                }
            } else {
                updateState {
                    copy(errorMessage = null, isVerifyButtonLoading = true)
                }
                val result = CrashReporter.addTransactionTimerProperty(
                        transactionTag = TRANSACTION,
                        timerPropertyKey = PROPERTY_TIMER_OTP_VERIFY
                ) {
                    signInRepository.signInUserEAAWithOTP(
                            currentState.verificationCode,
                            currentState.sessionId.orEmpty()
                    )
                }

                when (result) {
                    is LoadingState.Loading -> {
                        updateState {
                            copy(errorMessage = null, isVerifyButtonLoading = true)
                        }
                    }

                    is LoadingState.Success -> {
                        onSignInUserEAAWithOTPSuccess(result)
                    }

                    else -> {
                        onSignInUserEAAWithOTPFailure(result)
                    }
                }
            }
        }
    }

    /**
     * Click action for Submit button, OTP gets generated in this function
     */
    fun onClickSubmit() {
        viewModelScope.launch {
            CrashReporter.startTransaction(TRANSACTION)
            if (selectedOtpType == null) {
                sendEvent(
                        EAAMFAEvents.DisplayOTPOptionsErrorMessage(
                                contentResolver.getString(
                                        R.string.STAY_SERVICES_SELECT_ITEM_ERROR
                                )
                        )
                )
            } else {
                updateState {
                    copy(errorMessage = null, isVerifyButtonLoading = true)
                }

                val authenticationMethod =
                        getAuthenticationMethod(selectedOtpType?.authenticationMethod)

                val customerOtpResponse = CrashReporter.addTransactionTimerProperty(
                        transactionTag = TRANSACTION,
                        timerPropertyKey = PROPERTY_TIMER_OTP_CHALLENGE
                ) {
                    signInRepository.signInOTPChallenge(
                            sessionId = currentState.sessionId.orEmpty(),
                            mfaOptionType = authenticationMethod,
                            phoneNumber = selectedOtpType?.index.takeUnless { it == -1 }?.let {
                                eaaModel?.phoneNumbers?.get(it).getOrDefault()
                            }.orEmpty(),
                            emailAddress = eaaModel?.emailAddress.orEmpty(),
                            isResendOtp = currentState.isResendOtp,
                            isElevatedToken = false
                    )
                }

                when (customerOtpResponse) {
                    is LoadingState.Loading -> {
                        updateState {
                            copy(errorMessage = null, isVerifyButtonLoading = true)
                        }
                    }

                    is LoadingState.Success -> {
                        onSignInOTPChallengeSuccess(customerOtpResponse)
                    }

                    is LoadingState.Error -> {
                        onSignInOTPChallengeFailure(customerOtpResponse)
                    }
                }
            }
        }
    }

    fun onDialogDismiss() {
        if (signInSuccessful) {
            authManager.postSignInStatus(AuthStatus.UserSignedInSuccess)
            CrashReporter.endTransaction(TRANSACTION)
            CrashReporter.endTransaction(
                    CrashReporter.CrashReporterConstants.MFAOptInScreen.TRANSACTION
            )
            CrashReporter.endTransaction(
                    CrashReporter.CrashReporterConstants.LoginScreen.TRANSACTION
            )
        } else {
            CrashReporter.cancelledTransaction(TRANSACTION)
            CrashReporter.cancelledTransaction(
                    CrashReporter.CrashReporterConstants.MFAOptInScreen.TRANSACTION
            )
            CrashReporter.cancelledTransaction(
                    CrashReporter.CrashReporterConstants.LoginScreen.TRANSACTION
            )
        }
    }

    private fun onSignInUserEAAWithOTPFailure(
            result: LoadingState<EAASignInModel>
    ) {
        updateState {
            copy(
                    isVerifyButtonLoading = false
            )
        }
        CrashReporter.logFailureBreadCrumb(
                currentClass = EAAMFAViewModel::class.java,
                methodName = "onSignInUserEAAWithOTPFailure",
                errorMessage = result.getApiError()
                        ?.reason("Verification Of OTP failed")
                        .toString(),
                apiError = result.getApiError()
        )
        handleErrorMessage(result.getApiError())
    }

    private fun onSignInUserEAAWithOTPSuccess(
            result: LoadingState<EAASignInModel>
    ) {
        updateState {
            copy(errorMessage = null, isVerifyButtonLoading = false)
        }
        signInSuccessful = true
        CrashReporter.endTransaction(TRANSACTION)
        CrashReporter.endTransaction(
                CrashReporter.CrashReporterConstants.MFAOptInScreen.TRANSACTION
        )
        CrashReporter.endTransaction(
                CrashReporter.CrashReporterConstants.LoginScreen.TRANSACTION
        )
        CrashReporter.leaveBreadCrumb(
                currentClass = EAAMFAViewModel::class.java,
                methodName = "onSignInUserEAAWithOTPSuccess",
                details = "signInUserEAAWithOTP is success"
        )
        //Saving all data needed for login if otp is verified
        authManager.saveEaaSignInOtpCompleteInfo(
                accessToken = result.value()?.accessToken.orEmpty(),
                expiresIn = result.value()?.expiresIn,
                refreshToken = result.value()?.refreshToken.orEmpty(),
                rewardsNumber = result.value()?.rewardsNumber.orEmpty()
        )
        sendEvent(EAAMFAEvents.NavigateToApp)
        mfaAnalytics.trackSuccessLogin(hasUserTappedSignInButton)
    }

    private fun onSignInOTPChallengeFailure(
            customerOtpResponse: LoadingState<ChallengeUserSignInModel>
    ) {
        updateState {
            copy(isVerifyButtonLoading = false)
        }
        CrashReporter.logFailureBreadCrumb(
                EAAMFAViewModel::class.java,
                "onSignInOTPChallengeFailure",
                customerOtpResponse.getApiError()
                        ?.reason("signInOTPChallenge failed")
                        .toString(),
                customerOtpResponse.getApiError()
        )
        handleErrorMessage(customerOtpResponse.getApiError())
    }

    private fun onSignInOTPChallengeSuccess(
            customerOtpResponse: LoadingState.Success<ChallengeUserSignInModel>
    ) {
        updateState {
            copy(isVerifyButtonLoading = false)
        }
        val challengeUserSignInModel = customerOtpResponse.value
        val codeSentVia = getCodeSentViaText(selectedOtpType?.authenticationMethod)
        CrashReporter.leaveBreadCrumb(
                currentClass = EAAMFAViewModel::class.java,
                methodName = "onSignInOTPChallengeSuccess",
                details = "signInOTPChallenge is success:: $codeSentVia selected"
        )

        if (customerOtpResponse.value() != null && challengeUserSignInModel.sessionId != null) {
            updateUiState(codeSentVia)
            sendEvent(EAAMFAEvents.ADAVerifyCodeFocus)
        } else {
            handleErrorMessage(
                    ApiError(
                            message = contentResolver.getString(
                                    R.string.MFA_SESSION_EXPIRED_TRY_AGAIN
                            ),
                            field = SESSION_EXPIRED
                    )
            )
            CrashReporter.logFailureBreadCrumb(
                    EAAMFAViewModel::class.java,
                    "onSignInOTPChallengeSuccess",
                    "SessionId or response is null",
                    customerOtpResponse.getApiError()
            )
        }
        mfaAnalytics.trackState(MFAAnalytics.PAGE_OTP_SUBMIT)
    }

    private fun handleErrorMessage(apiError: ApiError?) {
        apiError?.let { error ->
            mfaAnalytics.trackFailureLogin(
                    error.field.getOrDefault(error.code.getOrDefault(error.message.getOrDefault())),
                    hasUserTappedSignInButton
            )
            val errorMessage = apiError.message.getOrDefault(
                    contentResolver.getString(R.string.GENERAL_RETRY_MESSAGE)
            )
            sendEvent(EAAMFAEvents.ADAInvalidCodeFocus)
            when {
                apiError.field == OTP_MAX_ATTEMPTS_EXCEEDED || apiError.field == SESSION_EXPIRED -> {
                    //when error is of max attempts or session expired, user can't do anything.
                    //Redirect to signIn Screen and show toast message
                    sendEvent(
                            EAAMFAEvents.NavigateBackEvent(
                                    isFirstSignIn = authManager.isFirstSignIn,
                                    displayMessage = apiError.message
                            )
                    )
                    CrashReporter.cancelledTransaction(TRANSACTION)
                }

                currentState.isOTPViewEnabled -> {
                    updateState {
                        copy(errorMessage = errorMessage)
                    }
                }

                else -> {
                    sendEvent(
                            EAAMFAEvents.DisplayOTPOptionsErrorMessage(errorMessage)
                    )
                }
            }
        }
    }

    /**
     * This function sets the default selection to text message, if its not available, set to the first
     * OTP option in the list.
     */
    private fun setDefaultSelection() {
        var otpListItemSelected = false
        for (listItem in currentState.otpViaTypeList) {
            if (listItem.authenticationMethod == MFAOptionType.OOB_SMS) {
                otpListItemSelected = true
                listItem.actions.onOTPRadioButtonClicked(listItem)
                break
            }
        }
        if (!otpListItemSelected) {
            currentState.otpViaTypeList.firstOrNull()?.let { item ->
                item.actions.onOTPRadioButtonClicked(item)
            }
        }
    }

    private fun getAuthenticationMethod(authenticationMethod: String?): String {
        return when (authenticationMethod) {
            MFAOptionType.OOB_SMS -> {
                getAuthenticationMethodType(MFAOptionType.OOB_SMS)
            }

            else -> {
                getAuthenticationMethodType(MFAOptionType.OTP_EMAIL)
            }
        }
    }

    private fun getCodeSentViaText(authenticationMethod: String?): String {
        return if (authenticationMethod.equals(
                    MFAOptionType.OTP_EMAIL,
                    true
            )
        ) {
            String.format(
                    contentResolver.getString(
                            R.string.OTP_OPTIONS_DETAIL_LABEL_TEXT_COMPLETE
                    ),
                    contentResolver.getString(R.string.EDIT_PROFILE_EMAIL_TITLE)
            )
        } else {
            contentResolver.getString(R.string.OTP_OPTIONS_SCREEN_INFO_TEXT)
        }
    }

    private fun updateUiState(codeSentVia: String) {
        updateState {
            copy(
                    isOTPViewEnabled = true,
                    codeSentViaText = codeSentVia,
                    errorMessage = null,
                    isVerifyButtonLoading = false
            )
        }
    }

    private fun getOtpOptionsList(
            emailAddress: String?,
            phoneNumbers: List<String>?,
            mfaOptions: List<String>?
    ): List<MFAEditPersonalInfoChangePasswordListItem> {
        val otpOptionsList: MutableList<MFAEditPersonalInfoChangePasswordListItem> = ArrayList()
        mfaOptions?.forEach { mfaOption ->
            if (mfaOption.equals(MFAOptionType.OTP_EMAIL, true)) {
                otpOptionsList.add(
                        MFAEditPersonalInfoChangePasswordListItem(
                                authenticationMethod = MFAOptionType.OTP_EMAIL,
                                emailAddressOrPhoneNumber = contentResolver.getString(
                                        R.string.OTP_OPTIONS_EMAIL_LABEL_TEXT,
                                        getMaskedEmail(emailAddress)
                                ),
                                maskedEmailOrPhoneNumber = getMaskedEmail(emailAddress),
                                false,
                                phoneNumberLastFourDigits = "",
                                this
                        )
                )
            }

            if (mfaOption.equals(MFAOptionType.OOB_SMS, true)) {
                phoneNumbers?.forEachIndexed { index, phoneNumber ->
                    otpOptionsList.add(
                            MFAEditPersonalInfoChangePasswordListItem(
                                    authenticationMethod = MFAOptionType.OOB_SMS,
                                    emailAddressOrPhoneNumber = contentResolver.getString(
                                            R.string.OTP_OPTIONS_SMS_LABEL_TEXT,
                                            getMaskedPhoneNumber(phoneNumber, "").first
                                    ),
                                    maskedEmailOrPhoneNumber = getMaskedPhoneNumber(
                                            phoneNumber,
                                            ""
                                    ).first,
                                    false,
                                    phoneNumberLastFourDigits = getMaskedPhoneNumber(
                                            phoneNumber,
                                            ""
                                    ).second.getOrDefault(),
                                    this,
                                    index = index
                            )
                    )
                }
            }

        }
        return otpOptionsList
    }

    /**
     * Users complete phone number will not be displayed to the user,
     * Only last four digits will be displayed. This functions
     * Masks the other digits using a mask character(bullet here) in a particular format
     * @param phoneNumber
     * @param phoneDetails
     * @return
     */
    private fun getMaskedPhoneNumber(
            phoneNumber: String?,
            phoneDetails: String?
    ): Pair<String, String?> {
        val lastFourDigits = getPhoneNumberSubString(phoneNumber)
        val maskedPhoneNumber = StringBuilder().apply {
            append(OPEN_BRACKETS)
            append(BULLET_WITHOUT_SPACE)
            append(BULLET_WITHOUT_SPACE)
            append(BULLET_WITHOUT_SPACE)
            append(CLOSE_BRACKETS)
            append(SPACE_CHAR)
            append(BULLET_WITHOUT_SPACE)
            append(BULLET_WITHOUT_SPACE)
            append(BULLET_WITHOUT_SPACE)
            append(DASH_STRING)
            append(lastFourDigits)
            append(SPACE_STRING)
            if (phoneDetails?.isNotEmpty() == true) {
                append(OPEN_BRACKETS)
                append(phoneDetails)
                append(CLOSE_BRACKETS)
            }
        }

        return Pair(maskedPhoneNumber.toString(), lastFourDigits)
    }

    private fun getPhoneNumberSubString(
            phoneNumber: String?
    ): String? {
        return try {
            phoneNumber?.substring(
                    phoneNumber.length - IntegerConstants.INDEX_FOUR,
                    phoneNumber.length - IntegerConstants.INDEX_ZERO
            )
        } catch (exception: Exception) {
            ""
        }

    }

    /**
     * This functions returns the OTP Method by taking String as an Input
     * @param authenticationMethodType
     * @return OTPType - String
     */
    private fun getAuthenticationMethodType(authenticationMethodType: String): String {
        return when (authenticationMethodType) {
            MFAOptionType.OTP_EMAIL -> MFAOptionType.OTP_EMAIL
            else -> MFAOptionType.OOB_SMS
        }
    }

}
