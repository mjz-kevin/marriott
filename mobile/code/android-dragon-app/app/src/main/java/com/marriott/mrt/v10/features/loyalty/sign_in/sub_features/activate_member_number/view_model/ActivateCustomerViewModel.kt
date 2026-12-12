package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view_model

import android.text.Html
import android.text.TextUtils
import android.util.Patterns
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.network.services.config.response.ContentResponse
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.persistence.models.activate_account.ActivateCustomerModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppPhoneNumbers
import com.marriott.mrt.v10.core.persistence.models.config.getMobilePasswordRules
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.lookups.observeLookup
import com.marriott.mrt.v10.core.repositories.signin.SignInRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.PhoneUtils.formatChinesePhoneNumber
import com.marriott.mrt.v10.core.util.PhoneUtils.isChinesePhoneNumber
import com.marriott.mrt.v10.core.util.ValidationUtils
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view_model.ActivateMemberNumberViewModel.Companion.ACTIVATION_SOURCE_CODE
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.utils.CnOtpEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.utils.CnOtpUtils
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.PasswordRulesListWrapper
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.PasswordRulesTileListItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.regex.Pattern
import javax.inject.Inject
import androidx.core.text.isDigitsOnly

@HiltViewModel
class ActivateCustomerViewModel constructor(
        private val userRepository: UserRepository,
        private val signInRepository: SignInRepository,
        private val configRepository: ConfigRepository,
        val contentResolver: MRTContentResolver,
        private val activateCustomerAnalytics: ActivateCustomerAnalytics,
        private val authManager: AuthManager,
        private val emailPattern: Pattern = Patterns.EMAIL_ADDRESS,
        private val lookupsRepository: LookupsRepository,
        private val cnOtpUtils: CnOtpUtils,
        private val featureFlagRepository: FeatureFlagRepository,
) : MarriottBaseViewModel<ActivateCustomerDialogState, ActivateCustomerDialogEvent>(
        activateCustomerAnalytics
) {
    @Inject constructor(
            userRepository: UserRepository,
            signInRepository: SignInRepository,
            configRepository: ConfigRepository,
            contentResolver: MRTContentResolver,
            activateCustomerAnalytics: ActivateCustomerAnalytics,
            authManager: AuthManager,
            lookupsRepository: LookupsRepository,
            cnOtpUtils: CnOtpUtils,
            featureFlagRepository: FeatureFlagRepository
    ): this(userRepository, signInRepository, configRepository, contentResolver, activateCustomerAnalytics, authManager, Patterns.EMAIL_ADDRESS, lookupsRepository, cnOtpUtils, featureFlagRepository)

    companion object {
        private const val STEP_COUNT = 2
        private const val MAX_STEP_COUNT = 2
    }

    var stepCountLabel =
            String.format(
                    contentResolver.getString(R.string.STEP_X_OF_Y),
                    STEP_COUNT,
                    MAX_STEP_COUNT
            )
    private var visitHelpCenterUrl: String = ""
    private var aboutPrivacyUrl: String = ""
    private var isValidNewPassword: Boolean = false
    private var phoneNumber: String = ""
    private var isSubmitReady: Boolean = false
    private var isMobileAuthEnable: Boolean =
            FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_FEATURE.defaultValueAsBoolean
    private var isPhoneActivatedEnable =
            FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_ACTIVATED_FEATURE.defaultValueAsBoolean
    private var supportPhoneNumber: String = ""
    private var dialingCountryCodeList = emptyList<DataItem>()

    init {
        viewModelScope.launch {
            configRepository.config().collect { configModel ->
                createJoinRulesList(
                        ValidationUtils.extractPasswordRules(
                                configModel.getMobilePasswordRules(
                                        ContentResponse.KEY_LINK_SIGNUP
                                )
                        )
                )
                visitHelpCenterUrl = configModel.getGenericMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_CONTACT_MEMBER_SUPPORT_URL,
                        contentResolver = contentResolver
                )
                aboutPrivacyUrl = configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_ABOUT_PRIVACY_URL,
                        contentResolver = contentResolver
                )
                supportPhoneNumber = if (LocaleUtils.isCNLocale()) {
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
                            helpCenterTitle = if (LocaleUtils.isEnglishLocale()) R.string.VISIT_HELP_CENTER_TEXT else R.string.LOGIN_PAGE_CUSTOMER_SUPPORT_BUTTON_TITLE,
                            helpCenterEndImageIcon = if (LocaleUtils.isEnglishLocale()) R.drawable.ic_arrow_right_10 else R.drawable.ic_call_10
                    )
                }
            }
        }
        observeCnOtpChanges()
    }

    override fun buildInitialState(): ActivateCustomerDialogState {
        return ActivateCustomerDialogState()
    }

    fun onBackClicked() = sendEvent(ActivateCustomerDialogEvent.NavigateBackEvent)

    fun onVisitHelpCenterClicked() = if (LocaleUtils.isEnglishLocale()) {
        sendEvent(ActivateCustomerDialogEvent.NavigateToWebviewActivity(visitHelpCenterUrl))
    } else {
        sendEvent(ActivateCustomerDialogEvent.NavigateToDialer(supportPhoneNumber))
    }

    fun onDataPrivacyCenterClicked() =
            sendEvent(ActivateCustomerDialogEvent.NavigateToWebviewActivity(aboutPrivacyUrl))

    fun onEmailAddressChanged(emailAddress: String) {
        val isValidEmail = emailAddress.isNotEmpty() &&
                (emailPattern.matcher(emailAddress).matches() || emailAddress.isDigitsOnly())
        updateState {
            copy(
                    emailAddressErrorMsg = if (isValidEmail || emailAddress.isEmpty()) null else R.string.EDIT_GUEST_INFO_EMAIL_ERROR_TITLE,
                    emailAddress = emailAddress,
                    activateCustomerApiError = ""
            )
        }
        isSubmitReady = areInputsValid()
    }

    fun onCnMobileChanged(mobile: String) {
        val phone = mobile.replace(" ", "")
        val isValidChineseMobile = phone.isChinesePhoneNumber()
        val error = if (isValidChineseMobile || !currentState.isPhoneRequired) {
            null
        } else {
            R.string.PROFILE_REFRESH_MISSING_PHONE_NUDGE_TITLE
        }
        updateState { copy(mobileError = error, mobile = phone) }
        isSubmitReady = areInputsValid()
    }

    fun onPasswordChanged(password: String) {
        ValidationUtils.validatePassword(
                password,
                currentState.passwordRulesWrapper
        ) { passwordRulesWrapper, isValid ->
            updateState {
                copy(
                        passwordRulesWrapper = passwordRulesWrapper,
                        activateCustomerApiError = null,
                        password = password
                )
            }

            isValidNewPassword = isValid
            if (currentState.confirmPassword.isNotEmpty()) {
                updateState {
                    copy(
                            confirmPasswordErrorMsg = if (currentState.confirmPassword == password)
                                null
                            else R.string.JOIN_NOW_CONFIRM_PASSWORD_MATCH_ERROR_TITLE
                    )
                }
            }
        }
    }

    fun onConfirmPasswordChanged(confirmPassword: String) {
        updateState {
            copy(
                    confirmPasswordErrorMsg = if (confirmPassword == currentState.password)
                        null
                    else R.string.JOIN_NOW_CONFIRM_PASSWORD_MATCH_ERROR_TITLE,
                    confirmPassword = confirmPassword,
                    activateCustomerApiError = null,
            )
        }
    }

    fun onPasswordFieldGainedFocus() {
        updateState { copy(showPasswordRules = true) }
    }

    /**
     * Function to  enable the button if all check is satisfied
     * and update UI
     */
    fun checkIsSubmitReady() {
        if (isSubmitReady != areInputsValid()) {
            isSubmitReady = areInputsValid()
        }
    }

    fun onSubmitClicked() {
        if (areInputsValid()) {
            if (currentState.isPhoneRequired) {
                generateOtpCodeByPhoneNumber()
            } else {
                activateCustomer()
            }
        } else {
            if (!currentState.isPhoneRequired && currentState.emailAddress.isEmpty()) {
                updateState {
                    copy(
                            emailAddressErrorMsg = R.string.EDIT_GUEST_INFO_EMAIL_ERROR_TITLE,
                            emailAddress = "",
                            activateCustomerApiError = ""
                    )
                }
            }

            if (currentState.emailAddress.isEmpty()) {
                updateState {
                    copy(emailAddressErrorMsg = R.string.EDIT_GUEST_INFO_EMAIL_ERROR_TITLE)
                }
            }

            if (currentState.password.isEmpty()) {
                if (currentState.confirmPassword.isEmpty()) {
                    onPasswordFieldGainedFocus()
                } else {
                    onPasswordChanged("")
                }
            }

            if (currentState.confirmPassword.isEmpty()) {
                onConfirmPasswordChanged("")
            }
        }
    }


    /**
     * Handle the logic when the country dialing changed
     */
    fun handleDialingCountryCodeSelectionChanged(selectedPosition: Int) {
        dialingCountryCodeList.getOrNull(selectedPosition)?.let {
            val dialingCodeSelected = "+${it.code}"
            updateCountryCode(it.label.orEmpty())
            val isPhoneRequired = isPhoneRequired()
            updateState {
                copy(
                        isPhoneRequired = isPhoneRequired,
                        mobileTitle = if (isPhoneRequired) {
                            R.string.EDIT_PROFILE_MOBILE_PHONE_TITLE
                        } else {
                            R.string.JOIN_NOW_PHONENUMBER_TITLE
                        },
                        emailHintText = if (isPhoneRequired) {
                            R.string.JOIN_NOW_EMAIL_ADDRESS_TITLE_FOR_CHINA
                        } else {
                            R.string.EDIT_GUEST_INFO_EMAIL_ADDRESS_TITLE
                        },
                        dialingCodeSelected = dialingCodeSelected
                )
            }
        }
    }

    /**
     * Init the user data and display them on the UI
     */
    fun updateUserData(
            firstName: String,
            lastName: String,
            countryCode: String,
            zipCode: String?,
            memberNumber: String,
            emailAddress: String,
            phone: String,
    ) {
        updateState {
            copy(
                    firstName = firstName,
                    surname = lastName,
                    zipCode = zipCode,
                    countryCode = countryCode,
                    memberNumber = memberNumber,
                    emailAddress = emailAddress,
                    mobile = phone
            )
        }
        viewModelScope.launch {
            initFeatureFlag()
            initDialingCountryCode()
        }
    }

    fun areInputsValid(): Boolean {
        return currentState.run {
            if (LocaleUtils.isMainlandChinaLocale()) {
                if (currentState.isPhoneRequired) { // phone required, email optional
                    isPhoneRequiredValid()
                } else { // phone optional, email required
                    ieEmailRequiredValid()
                }
            } else {
                emailAddress.isNotEmpty() &&
                        (emailPattern.matcher(emailAddress).matches() || TextUtils.isDigitsOnly(
                                emailAddress
                        )) && password.isNotBlank() &&
                        confirmPassword.isNotBlank() &&
                        confirmPasswordErrorMsg == null &&
                        isValidNewPassword &&
                        confirmPassword == password
            }
        }
    }

    private suspend fun initFeatureFlag() {
        isMobileAuthEnable =
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_FEATURE
                )
        isPhoneActivatedEnable =
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_ACTIVATED_FEATURE
                )
        val isPhoneRequired = isPhoneRequired()
        updateState {
            copy(
                    isPhoneRequired = isPhoneRequired,
                    emailHintText = if (isPhoneRequired) R.string.JOIN_NOW_EMAIL_ADDRESS_TITLE_FOR_CHINA else R.string.EDIT_GUEST_INFO_EMAIL_ADDRESS_TITLE,
            )
        }
    }

    private fun updateCountryCode(countryCode: String) {
        updateState {
            copy(
                    countryCode = countryCode
            )
        }
    }

    private fun isPhoneRequired(): Boolean = isMobileAuthEnable &&
            isPhoneActivatedEnable &&
            currentState.countryCode == Locale.CHINA.country &&
            LocaleUtils.isMainlandChinaLocale()

    private suspend fun initDialingCountryCode() {
        if (isPhoneRequired()) {
            dialingCountryCodeList =
                    lookupsRepository.countryDialingCode.observeLookup()
                            .addTransactionTimerProperty(
                                    CrashReporter.CrashReporterConstants.JoinScreen.TRANSACTION,
                                    CrashReporter.CrashReporterConstants.JoinScreen.PROPERTY_TIMER_JOIN_FETCH_DIALING_COUNTRY_CODES
                            )
                            .filterSuccessfulValues()
                            .first().dataItemList.filter { it.description != null }
                            .map {
                                it.copy(code = it.code.filter { c -> c.isDigit() }) // removes the extra + returned by API for +0
                            }
            handleDialingCountryCodeSelectionChanged(
                    dialingCountryCodeList.indexOfFirst { it.label == Locale.getDefault().country }
            )
            updateState {
                copy(
                        isChineseLocal = true,
                        countryCodeOptions = dialingCountryCodeList.map { "${it.description} (+${it.code})" }
                )
            }
        }
    }

    private fun generateOtpCodeByPhoneNumber() {
        viewModelScope.launch {
            updateState {
                copy(
                        isSubmitButtonLoading = true
                )
            }
            //format chinese phone number starting with +86
            val phoneNumber = currentState.mobile.formatChinesePhoneNumber()
            val result = userRepository.generateOneTimePasswordForPhoneNumber(
                    phoneNumber = phoneNumber,
                    checkAccountAssociation = false
            )

            if (result.isLoading.not()) {
                updateState {
                    copy(
                            isSubmitButtonLoading = false
                    )
                }
            }

            if (result.isSuccess) {
                sendEvent(
                        ActivateCustomerDialogEvent.NavigateToJoinVerifyCodeDialogFragment(
                                phoneNumber,
                                result.successValue().getOrDefault(),
                                true
                        )
                )
            } else {
                result.getApiError()?.message?.let {
                    updateState {
                        copy(
                                activateCustomerApiError = Html.fromHtml(
                                        it,
                                        Html.FROM_HTML_MODE_COMPACT
                                ).toString()
                        )
                    }
                }
            }
        }
    }

    private fun performActivateAccountByPhone(otpCode: String, transactionId: String) {
        viewModelScope.launch {
            userRepository.activateCustomerWithOtpCode(
                    ACTIVATION_SOURCE_CODE,
                    currentState.countryCode,
                    currentState.firstName,
                    currentState.surname,
                    currentState.password,
                    currentState.zipCode,
                    currentState.memberNumber,
                    currentState.emailAddress,
                    currentState.mobile.formatChinesePhoneNumber(),
                    otpCode,
                    transactionId,
            ).collect {
                when (it) {
                    is LoadingState.Loading -> {
                        //Show progress bar
                        updateState {
                            copy(isSubmitButtonLoading = true)
                        }
                    }

                    is LoadingState.Success -> {
                        handlerActivateAccountSuccess(it)
                    }

                    is LoadingState.Error -> {
                        handlerActivateAccountFailed(it)
                    }
                }
            }
        }
    }
    /**
     * Open dialing drop down dialog
     */
    fun openDialingCodeDropDown() {
        sendEvent(ActivateCustomerDialogEvent.ShowDialingCode(currentState.countryCodeOptions))
    }

    private fun activateCustomer() = viewModelScope.launch {
        when (
            val response = userRepository.activateCustomer(
                    ACTIVATION_SOURCE_CODE,
                    currentState.countryCode,
                    currentState.firstName,
                    currentState.surname,
                    currentState.password,
                    currentState.zipCode,
                    currentState.memberNumber,
                    currentState.emailAddress
            )
        ) {
            is LoadingState.Loading -> {
                //Show progress bar
                updateState {
                    copy(isSubmitButtonLoading = true)
                }
            }

            is LoadingState.Success -> {
                activateCustomerAnalytics.trackActivateAccountClick()
                updateState {
                    copy(
                            isSubmitButtonLoading = false,
                            activateCustomerApiError = Html.fromHtml(
                                    response.value.status,
                                    Html.FROM_HTML_MODE_COMPACT
                            )?.toString()
                    )
                }
                signInPerformViaEAA()
            }

            is LoadingState.Error -> {
                updateState {
                    copy(
                            isSubmitButtonLoading = false,
                            activateCustomerApiError = Html.fromHtml(
                                    response.error?.message,
                                    Html.FROM_HTML_MODE_COMPACT
                            )?.toString()
                    )
                }
            }

            else -> {
                // do nothing
            }
        }
    }

    private fun handlerActivateAccountFailed(
            it: LoadingState.Error<ActivateCustomerModel>
    ) {
        updateState {
            copy(isSubmitButtonLoading = false)
        }
        if (currentState.isPhoneRequired) {
            cnOtpUtils.sendCnOtpEvent(CnOtpEvent.RequestFailure(it.getApiError()?.message))
        } else {
            updateState {
                copy(
                        activateCustomerApiError = Html.fromHtml(
                                it.error?.code,
                                Html.FROM_HTML_MODE_COMPACT
                        ).toString()
                )
            }
        }
    }

    private suspend fun ActivateCustomerViewModel.handlerActivateAccountSuccess(
            it: LoadingState.Success<ActivateCustomerModel>
    ) {
        activateCustomerAnalytics.trackActivateAccountClick()
        updateState {
            copy(
                    isSubmitButtonLoading = false,
                    activateCustomerApiError = Html.fromHtml(
                            it.value.status,
                            Html.FROM_HTML_MODE_COMPACT
                    )?.toString()
            )
        }
        signInPerformViaEAA()
    }

    private suspend fun signInPerformViaEAA() {
        updateState { copy(isSubmitButtonLoading = true) }
        signInRepository.signInUserViaEAA(
                currentState.memberNumber,
                currentState.password,
        ).let {
            if (it.isSuccess) {
                authManager.rememberUserName(userName = currentState.memberNumber)
                it.value()?.let { eaaModel ->
                    authManager.saveEaaSignInInfo(
                            currentState.password,
                            eaaModel
                    )
                }
                sendEvent(ActivateCustomerDialogEvent.NavigateHomeEvent)
            } else {
                updateState {
                    copy(
                            isSubmitButtonLoading = false,
                            activateCustomerApiError = it.getApiError()?.message
                    )
                }
            }
        }
    }

    fun updateUserData(
            firstName: String,
            lastName: String,
            countryCode: String,
            zipCode: String?,
            memberNumber: String,
            emailAddress: String,
    ) {
        updateState {
            copy(
                    firstName = firstName,
                    surname = lastName,
                    zipCode = zipCode,
                    countryCode = countryCode,
                    memberNumber = memberNumber,
                    emailAddress = emailAddress,
                    emailAddressIsFocusable = emailAddress.isBlank()
            )
        }
    }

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

    private fun observeCnOtpChanges() {
        viewModelScope.launch {
            cnOtpUtils.cnOtpEvent.collectLatest {
                when (it) {
                    is CnOtpEvent.NotifyToEnrollCustomer -> performActivateAccountByPhone(
                            it.otpCode,
                            it.transactionId
                    )

                    else -> {}
                }
            }
        }
    }

    private fun ActivateCustomerDialogState.ieEmailRequiredValid() =
            emailAddressErrorMsg == null &&
                    password.isNotBlank() &&
                    confirmPassword.isNotBlank() &&
                    confirmPasswordErrorMsg == null &&
                    isValidNewPassword &&
                    confirmPassword == password

    private fun ActivateCustomerDialogState.isPhoneRequiredValid() =
            mobileError == null &&
                    password.isNotBlank() &&
                    confirmPassword.isNotBlank() &&
                    confirmPasswordErrorMsg == null &&
                    isValidNewPassword &&
                    confirmPassword == password &&
                    (emailAddress.isEmpty() || emailAddressErrorMsg == null)
}
