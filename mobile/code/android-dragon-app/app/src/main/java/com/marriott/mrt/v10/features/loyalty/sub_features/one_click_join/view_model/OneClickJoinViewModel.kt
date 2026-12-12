package com.marriott.mrt.v10.features.loyalty.sub_features.one_click_join.view_model

import android.content.SharedPreferences
import android.telephony.PhoneNumberUtils
import android.text.InputType
import android.view.View
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo3.api.Optional
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.view_extensions.INTERNATIONAL_ZIP_CODE
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.EnrollmentCommunicationPreference
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.EnrollmentPrivacyConsentTypes
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.EnrollmentPrivacyConsents
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.network.services.config.response.ContentResponse
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AJOBlock
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.core.util.IntegerConstants
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppPhoneNumbers
import com.marriott.mrt.v10.core.persistence.models.config.getMobilePasswordRules
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import com.marriott.mrt.v10.core.persistence.models.join.PrefillJoinUserInfo
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.celebration.CelebrationRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.convertRatePrice
import com.marriott.mrt.v10.core.repositories.guest.TemporaryGuestInfo
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.lookups.observeLookup
import com.marriott.mrt.v10.core.repositories.signin.SignInRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.PhoneUtils.formatChinesePhoneNumber
import com.marriott.mrt.v10.core.util.ValidationUtils
import com.marriott.mrt.v10.core.util.diffUtil
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.AgreementConsentAction
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.AgreementConsentType
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.TermAndConditionAction
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.utils.CnCountdownUtil
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.consnet_provider.CNConsentProvider
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.consnet_provider.CommonConsentProvider
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.consnet_provider.HMTConsentProvider
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.consnet_provider.JPConsentProvider
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.consnet_provider.KRConsentProvider
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.consnet_provider.VNConsentProvider
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.PasswordRulesListWrapper
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.PasswordRulesTileListItem
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view_model.JoinDialogViewModel.Companion.CURRENCY_CODE
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view_model.JoinDialogViewModel.Companion.DUPLICATE_PHONE_AND_EMAIL_ERROR
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view_model.JoinDialogViewModel.Companion.DUPLICATE_PHONE_ERROR
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view_model.JoinDialogViewModel.Companion.ENROLLMENT_REWARDS_PROGRAM_INPUT
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view_model.JoinDialogViewModel.Companion.ENROLMENT_SOURCE
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view_model.JoinDialogViewModel.Companion.PHONE_TYPE
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view_model.refineCnConsentTermsUrl
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject
import javax.inject.Named

@HiltViewModel
class OneClickJoinViewModel @Inject constructor(
        private val lookupsRepository: LookupsRepository,
        private val userRepository: UserRepository,
        private val signInRepository: SignInRepository,
        private val celebrationRepository: CelebrationRepository,
        private val contentResolver: MRTContentResolver,
        private val authManager: AuthManager,
        private val configRepository: ConfigRepository,
        private val bookingRepository: BookingRepository,
        private val exchangeRateRepository: ExchangeRateRepository,
        private val oneClickJoinAnalytics: OneClickJoinAnalytics,
        @Named(SharedPreferenceConstants.KoreanConsentPrefs.NAME) val koreanSharedPrefs: SharedPreferences,
) : MarriottBaseViewModel<OneClickJoinState, OneClickJoinEvents>(),
    AgreementConsentAction,
    TermAndConditionAction {

    private var pageSourceAnalytics: String = ""
    private var countryCode = ""
    private var isFirstTimeLaunch = true
    private var yourPrivacyRightsUrl: String = ""
    private var dataPrivacyCenterUrl = ""
    private var globalTermsAndConditionUrl = ""
    private var globalPrivacyStatementUrl: String = ""
    private var chinaPrivacyStatementUrl: String = ""
    private var chinaPrivacyStatementExcludeCNUrl: String = ""
    private var callServicePhone: String = ""
    private var isRequestingOtp: Boolean = false
    private var isKRCompliance: Boolean = false
    private var isCNCompliance: Boolean = false
    private var isHMTCompliance: Boolean = false
    private var isJPCompliance: Boolean = false
    private var isVNCompliance: Boolean = false
    private var showPrivacyRights: Boolean = false
    private var isUSLocale: Boolean = false
    private var isCanadaLocale: Boolean = false
    private var isAsiaPacificLocal: Boolean = false
    private var isFirstTimeSendCode: Boolean = true
    private var isTermChecked: Boolean = false
    private var zipCodeErrorMsg: Int? = null
    private var transactionId: String? = null
    private var zipCodeInputType: Int = INTERNATIONAL_ZIP_CODE
    private var clickedAgreementConsentType: AgreementConsentType = AgreementConsentType.NONE

    private var prefillJoinUserInfo: PrefillJoinUserInfo? = null
    private var cnConsentProvider: CNConsentProvider? = null
    private var hmtConsentProvider: HMTConsentProvider? = null
    private var vNConsentProvider: VNConsentProvider? = null
    private var kRConsentProvider: KRConsentProvider? = null
    private var jpConsentProvider: JPConsentProvider? = null
    private var commonConsentProvider: CommonConsentProvider? = null
    private var cnCountdownUtil: CnCountdownUtil? = null
    private var signInStatus: AuthStatus = AuthStatus.UserNotSignedIn

    private val bookingFlow = bookingRepository.booking()
    private val specialBrandCodes = arrayListOf("xe", "el", "hv", "pr", "ri", "ts")

    companion object {
        private const val COMMON_POINT_RATE = 10
        private const val SPECIAL_BRAND_POINT_RATE = 5
        private const val ENGLISH_LANGUAGE_CODE = "en"
    }

    init {
        viewModelScope.launch {
            authManager.customerIdFlow.collect {
                if (it.isNotEmpty()) {
                    sendEvent(OneClickJoinEvents.NavigateBack)
                }
            }
            cnCountdownUtil = CnCountdownUtil()
        }
    }

    override fun buildInitialState(): OneClickJoinState = OneClickJoinState(
            resendText = contentResolver.getString(R.string.OTP_SEND_CODE_BUTTON_TITLE)
    )

    override fun onConsentTermClicked(
            agreeConsentType: AgreementConsentType,
            url: String,
            isChecked: Boolean
    ) {
        isTermChecked = isChecked
        clickedAgreementConsentType = agreeConsentType
        sendEvent(OneClickJoinEvents.ViewTermsEvent(url))
    }

    override fun onTermAndConditionClicked(url: String) {
        sendEvent(OneClickJoinEvents.OpenWebViewEvent(url))
    }

    override fun onConsentCheckClicked(agreeConsentType: AgreementConsentType) {
        when (agreeConsentType) {
            AgreementConsentType.KOREAN_JOIN_MAIN_CONSENT_TEXT -> onCheckedClickWithUpdateKrConsentList {
                kRConsentProvider?.onAllKRConsentSelected()
            }

            AgreementConsentType.KOREAN_JOIN_COLLECTION_USAGE_TEXT -> onCheckedClickWithUpdateKrConsentList {
                kRConsentProvider?.onKrPersonalDataSelected()
            }

            AgreementConsentType.KOREAN_JOIN_CROSS_BORDER_TEXT -> onCheckedClickWithUpdateKrConsentList {
                kRConsentProvider?.onKrCrossBorderSelected()
            }

            AgreementConsentType.KOREAN_CONSENT_COLLECTION_SWITCH_TEXT -> onCheckedClickWithUpdateKrConsentList {
                kRConsentProvider?.onKrConsentCollectionSelected()
            }

            AgreementConsentType.KOREAN_CONSENT_PROVISION_SWITCH_TEXT -> onCheckedClickWithUpdateKrConsentList {
                kRConsentProvider?.onKrConsentProvisionSelected()
            }

            AgreementConsentType.KOREAN_CONSENT_CROSS_BORDER_MARKETING_SWITCH_TEXT -> onCheckedClickWithUpdateKrConsentList {
                kRConsentProvider?.onKrConsentCrossBorderMarketingSelected()
            }

            AgreementConsentType.KOREAN_CONSENT_ELECTRONIC_SWITCH_TEXT -> onCheckedClickWithUpdateKrConsentList {
                kRConsentProvider?.onKrConsentElectronicSelected()
            }

            AgreementConsentType.KOREAN_CONSENT_COLLECTION_PERSONALIZED_SWITCH_TEXT -> onCheckedClickWithUpdateKrConsentList {
                kRConsentProvider?.onKrConsentCollectionPersonalizedSelected()
            }

            AgreementConsentType.KOREAN_CONSENT_PROVISION_PERSONALIZED_SWITCH_TEXT -> onCheckedClickWithUpdateKrConsentList {
                kRConsentProvider?.onKrConsentProvisionPersonalDataPersonalizedSelected()
            }

            AgreementConsentType.KOREAN_CONSENT_CROSS_BORDER_PERSONAL_SWITCH_TEXT -> onCheckedClickWithUpdateKrConsentList {
                kRConsentProvider?.onKrConsentProvisionCrossBorderPersonalDataPersonalizedSelected()
            }

            AgreementConsentType.COMMON_CONSENT_PREFS_ONE_SELECTED,
            AgreementConsentType.CN_JOIN_RECEIVE_PERSONALIZED_INFO -> onCheckedClickWithUpdateKrConsentList {
                oneClickJoinAnalytics.trackCommonConsentToggleTapped()
                when {
                    isCNCompliance -> cnConsentProvider?.onCommonPrefsOneSelected()
                    isHMTCompliance -> hmtConsentProvider?.onCommonPrefsOneSelected()
                    else -> commonConsentProvider?.onCommonPrefsOneSelected()
                }
            }

            AgreementConsentType.COMMON_CONSENT_PREFS_TWO_SELECTED,
            AgreementConsentType.CN_JOIN_SHARE_PERSONAL_INFO -> onCheckedClickWithUpdateKrConsentList {
                when {
                    isCNCompliance -> cnConsentProvider?.onCommonPrefsTwoSelected()
                    isHMTCompliance -> hmtConsentProvider?.onCommonPrefsTwoSelected()
                    else -> commonConsentProvider?.onCommonPrefsTwoSelected()
                }
            }

            AgreementConsentType.CN_AND_VN_JOIN_PROCESSING_MY_PERSONAL_INFO -> onCheckedClickWithUpdateKrConsentList {
                cnConsentProvider?.onConsentPrivacySelected()
            }

            AgreementConsentType.CN_AND_VN_JOIN_PROVIDE_MY_PERSONAL_INFO_CROSS_BORDER -> onCheckedClickWithUpdateKrConsentList {
                cnConsentProvider?.onConsentCrossBorderSelected()
            }

            AgreementConsentType.CN_JOIN_PROVIDE_MY_PERSONAL_INFO_SENSITIVE_DATA -> onCheckedClickWithUpdateKrConsentList {
                cnConsentProvider?.onConsentSensitiveDataSelected()
            }

            AgreementConsentType.CN_JOIN_PROVIDE_MY_PERSONAL_INFO_THIRD_PARTY -> onCheckedClickWithUpdateKrConsentList {
                cnConsentProvider?.onConsentThirdPartySelected()
            }

            AgreementConsentType.ALL -> onCheckedClickWithUpdateKrConsentList {
                cnConsentProvider?.onAgreeAllClicked()
            }

            AgreementConsentType.NONE -> {}
        }
    }

    /**
     * Initialize the data of user information and page sources from
     */
    fun initData(pageSource: String) {
        viewModelScope.launch {
            prefillJoinUserInfo =
                    bookingFlow.first().reservation.temporaryGuestInfo?.toPrefillJoinUserInfo()
            prefillJoinUserInfo?.let {
                updateGuestInfo(it)
            }
            updatePageSource(pageSource)
        }
    }

    /**
     * To close this dialog
     */
    fun onCloseClicked() {
        oneClickJoinAnalytics.trackCancelClick()
        sendEvent(OneClickJoinEvents.NavigateBack)
    }

    /**
     * Resent the otp code.
     * The action will be ignored if the request is not returned,
     * The action will also be ignored if less than 60 seconds have
     * passed since the last request was sent
     */
    fun sendOtpCode() {
        if (isRequestingOtp || (cnCountdownUtil?.isCountDown() == true)) {
            return
        }
        isRequestingOtp = true
        val phone = PhoneNumberUtils.normalizeNumber(prefillJoinUserInfo?.phoneNumber)
                .formatChinesePhoneNumber()
        viewModelScope.launch {
            val result = userRepository.generateOneTimePasswordForPhoneNumber(
                    phoneNumber = phone,
            )
            isRequestingOtp = false
            updateState { copy(isJoinButtonLoading = false) }
            if (result.isSuccess) {
                startCountDown()

                val message = if (isFirstTimeSendCode) {
                    isFirstTimeSendCode = false
                    contentResolver.getString(
                            R.string.FORGOT_PASSWORD_PHONE_CODE_HAS_BEEN_SENT,
                            phone
                    )
                } else {
                    contentResolver.getString(R.string.VERIFICATION_CODE_RESEND_RESEND_SUCCESS)
                }

                sendEvent(OneClickJoinEvents.ShowSuccessEvent(message))
                transactionId = result.successValue().getOrDefault()

            } else {
                handleGenerateAccountOneTimePasswordError(result)
            }
        }
    }

    /**
     * Validate the input data and send join request
     */
    fun onJoinMarriottClicked() {
        oneClickJoinAnalytics.trackJoinClick()
        prefillJoinUserInfo?.let {
            passwordTextWatcher.invoke(currentState.password)
            confirmPasswordTextWatcher.invoke(currentState.confirmPassword)
            if (isUSLocale || isCanadaLocale) {
                zipCodeTextWatcher.invoke(currentState.zipCode)
            }

            if (areInputsValid()) {
                updateState { copy(isJoinButtonLoading = true) }
                performJoin(it)
            } else {
                cnConsentProvider?.updateConsentStyle()
                updateState {
                    copy(
                            consentItemList = currentState.consentItemList diffUtil buildConsentItemList()
                    )
                }
                if (isCNCompliance && cnConsentProvider?.isCoreRequiredConsentSelected() == false) {
                    sendEvent(
                            OneClickJoinEvents.ShowErrorEvent(
                                    contentResolver.getString(R.string.CN_CONSENT_REQUIRED_CONSENTS_TOAST)
                            )
                    )
                }
            }
        }
    }

    /**
     * Navigate to join page
     */
    fun editProfile() {
        prefillJoinUserInfo?.let {
            oneClickJoinAnalytics.trackEditPersonalInfoClick()
            sendEvent(OneClickJoinEvents.NavigateToJoinMarriott(it))
        }
    }

    /**
     * Navigate to sign in page
     */
    fun onSignInButtonClicked() {
        oneClickJoinAnalytics.trackSignInClick()
        sendEvent(OneClickJoinEvents.NavigateToSignIn)
    }

    val zipCodeTextWatcher = fun(zipCode: String) {
        updateState {
            copy(
                    zipCode = zipCode,
                    zipCodeErrorMsg = validateZipCode(zipCode, countryCode)
            )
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
                        password = password
                )
            }
        }

        if (currentState.confirmPassword.isNotEmpty()) {
            if (currentState.confirmPassword == password) {
                updateState { copy(confirmPasswordErrorMsg = null) }
            } else {
                val confirmPasswordErrorMessage = if (currentState.confirmPassword == password) {
                    null
                } else {
                    R.string.JOIN_NOW_CONFIRM_PASSWORD_MATCH_ERROR_TITLE
                }
                updateState {
                    copy(
                            confirmPasswordErrorMsg = confirmPasswordErrorMessage,
                    )
                }
            }
        }
    }

    val confirmPasswordTextWatcher = fun(confirmPassword: String) {
        updateState {
            val confirmPasswordErrorMessage =
                    if (currentState.password == confirmPassword && confirmPassword.isNotBlank()) {
                        null
                    } else {
                        R.string.JOIN_NOW_CONFIRM_PASSWORD_MATCH_ERROR_TITLE
                    }
            copy(
                    confirmPassword = confirmPassword,
                    confirmPasswordErrorMsg = confirmPasswordErrorMessage,
            )
        }
    }

    val otpWatcher = fun(otpCode: String) {
        updateState {
            copy(
                    otpCode = otpCode
            )
        }
    }

    /**
     * To show the password rules when the input of password get the focus
     */
    fun passwordFocused() {
        if (currentState.showPasswordRules.not()) {
            updateState { copy(showPasswordRules = true) }
        }
    }

    /**
     * Emit the status of sign in
     */
    fun postSignInStatus() {
        authManager.postSignInStatus(signInStatus)
    }

    /***
     * For providing customer support by call service
     */
    fun onCustomerSupport() {
        sendEvent(OneClickJoinEvents.NavigateToDialer(callServicePhone))
    }

    /**
     * Display the guest info by country code and device language
     */
    private fun updateGuestInfo(prefillJoinUserInfo: PrefillJoinUserInfo) {
        countryCode = prefillJoinUserInfo.countryCode
        viewModelScope.launch {
            val point = getPoint()
            isKRCompliance = (countryCode == Locale.KOREA.country)
            isCNCompliance = (countryCode == Locale.CHINA.country)
            isHMTCompliance = LocaleUtils.isHMTLocale(countryCode)
            isVNCompliance = (countryCode == LocaleUtils.VIETNAM_COUNTRY_CODE)
            isJPCompliance = (countryCode == Locale.JAPAN.country) &&
                    !(countryCode == Locale.JAPAN.country && LocaleUtils.isChineseLocale())
            isUSLocale = (countryCode == Locale.US.country)
            isCanadaLocale = (countryCode == Locale.CANADA.country)
            showPrivacyRights = (countryCode == Locale.US.country)
            isAsiaPacificLocal = LocaleUtils.isAsiaPacificLocal(
                    countryCode
            )
            zipCodeInputType =
                    if (countryCode == Locale.US.country) InputType.TYPE_CLASS_NUMBER else INTERNATIONAL_ZIP_CODE
            zipCodeErrorMsg = if (isFirstTimeLaunch) {
                getDefaultZipCodeError(
                        countryCode
                )
            } else {
                (validateZipCode(currentState.zipCode, countryCode))
            }

            isFirstTimeLaunch = false
            configRepository.config().first().let { configModel ->
                initConfigData(configModel)
                val zipCodeTitle = getZipCodeLabel(countryCode)
                commonConsentProvider?.updateCommonConsentPrefsPreSelection(countryCode)
                updateState {
                    copy(
                            username = "${prefillJoinUserInfo.firstName} ${prefillJoinUserInfo.lastName}, $countryCode",
                            contactInformation = "${prefillJoinUserInfo.phoneNumber},${prefillJoinUserInfo.emailAddress}",
                            displayCnCompliance = isCNCompliance && LocaleUtils.isMainlandChinaLocale(),
                            displayZipCodeInput = isUSLocale || isCanadaLocale,
                            zipCodeTitle = zipCodeTitle,
                            consentItemList = buildConsentItemList(),
                            pointText = contentResolver.getString(
                                    R.string.ONE_CLICK_JOIN_PAGE_BENEFIT_EARN_POINTS_TEXT,
                                    point
                            )
                    )
                }
                createJoinRulesList(
                        ValidationUtils.extractPasswordRules(
                                configModel.getMobilePasswordRules(
                                        ContentResponse.KEY_LINK_SIGNUP
                                )
                        )
                )
            }
        }
    }

    private suspend fun getPoint(): Int =
            bookingFlow.first().reservation.finalCart?.grandTotalRate?.let {
                exchangeRateRepository.convertRatePrice(it, CurrencyType.USD)
            }?.originValue.getOrDefault().toInt().let {
                val brandCode = bookingFlow.first().search.area.property?.brandCode
                it * if (specialBrandCodes.contains(brandCode?.lowercase())) {
                    SPECIAL_BRAND_POINT_RATE
                } else {
                    COMMON_POINT_RATE
                }
            }

    /**
     * Updating pageSourceAnalytics with the page source from where this page is redirecting.
     * This is necessary for the analytics purpose
     */
    private fun updatePageSource(pageSource: String) {
        pageSourceAnalytics = pageSource
        viewModelScope.launch {
            configRepository.config().first().let { configModel ->
                createJoinRulesList(
                        ValidationUtils.extractPasswordRules(
                                configModel.getMobilePasswordRules(
                                        ContentResponse.KEY_LINK_SIGNUP
                                )
                        )
                )
            }
        }
    }

    private fun initConfigData(configModel: ConfigModel) {
        globalTermsAndConditionUrl = getGlobalTermsAndConditionUrl(configModel)
        dataPrivacyCenterUrl =
                configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_ABOUT_PRIVACY_URL,
                        contentResolver = contentResolver
                )
        globalPrivacyStatementUrl = configModel.getFullMobileNativeAppLink(
                key = ContentResponse.KEY_ABOUT_PRIVACY_URL,
                contentResolver = contentResolver
        )
        chinaPrivacyStatementUrl =
                configModel.baseUrlZh + configModel.getGenericMobileNativeAppLink(
                        key = ContentResponse.KEY_ABOUT_PRIVACY_URL,
                        contentResolver = contentResolver
                )
        chinaPrivacyStatementExcludeCNUrl = configModel.baseUrlZh.replace(
                ".cn", ""
        ) + configModel.getGenericMobileNativeAppLink(
                key = ContentResponse.KEY_REGION_CHINA_PRIVACY_EXCLUDE_CN_URL,
                contentResolver = contentResolver
        )
        callServicePhone = getCallServicePhone(configModel)
        yourPrivacyRightsUrl = configModel.getGenericMobileNativeAppLink(
                key = ConfigModelKeys.KEY_YOUR_PRIVACY_RIGHTS,
                contentResolver = contentResolver
        )
        val termsOfUseUrl = getTermsOfUseUrl(configModel)
        val californiaNoticeAndFinancialIncentivesButtonText =
                if (LocaleUtils.isUSLocale()) R.string.JOIN_NOW_CALIFORNIA_NOTICE_FINANCIAL_INCENTIVES else null
        val cnOrVnTermsAndConditionUrl =
                if (isCNCompliance) chinaPrivacyStatementUrl else globalPrivacyStatementUrl
        val cnOrVnPrivacyStatementUrl = setCnOrVnPrivacyStatementUrl(isCNCompliance)
        cnConsentProvider = CNConsentProvider(
                cnOrVnPrivacyStatementUrl = getCnPrivacyStatementUrl(),
                cnOrVnTermsAndConditionUrl = globalTermsAndConditionUrl.refineCnConsentTermsUrl(configModel),
                termsOfUseUrl = termsOfUseUrl.refineCnConsentTermsUrl(configModel),
                contentResolver = contentResolver
        )
        hmtConsentProvider = HMTConsentProvider(
                termsOfUseUrl = termsOfUseUrl,
                termsAndConditionUrl = globalTermsAndConditionUrl,
                privacyStatementUrl = globalPrivacyStatementUrl,
                contentResolver = contentResolver,
        )
        vNConsentProvider = VNConsentProvider(
                cnOrVnTermsAndConditionUrl = cnOrVnTermsAndConditionUrl,
                cnOrVnPrivacyStatementUrl = cnOrVnPrivacyStatementUrl,
                termsOfUseUrl = termsOfUseUrl,
                contentResolver = contentResolver
        )
        initCommonConsentProvider(configModel, californiaNoticeAndFinancialIncentivesButtonText)
        initKRConsentProvider(configModel)
        initJpConsentProvider(configModel)
        commonConsentProvider?.displayTermsAndCondition(isKRCompliance)
        if (isCNCompliance) {
            cnConsentProvider?.displayConsentText()
        } else {
            vNConsentProvider?.displayConsentText()
        }
        commonConsentProvider?.displayCommonPreferenceText(isAsiaPacificLocal)
    }

    private fun areInputsValid() = currentState.zipCodeErrorMsg == null &&
            currentState.confirmPasswordErrorMsg == null &&
            currentState.confirmPassword.isNotBlank() &&
            currentState.isValidPassword &&
            isUsAndCanadaSubmitReady() &&
            isCnConsentSubmitReady()

    private fun isCnConsentSubmitReady(): Boolean = if (isCNCompliance) {
        cnConsentProvider?.isCoreRequiredConsentSelected() == true
    } else {
        true
    }

    private fun isUsAndCanadaSubmitReady(): Boolean = if (isUSLocale || isCanadaLocale) {
        currentState.zipCodeErrorMsg == null
    } else {
        true
    }

    /**
     *  This function makes GQL call for join
     */
    private fun performJoin(userInfo: PrefillJoinUserInfo) {
        val preferenceList: MutableList<EnrollmentCommunicationPreference> = arrayListOf()
        val privacyConsentsList: MutableList<EnrollmentPrivacyConsents> = arrayListOf()

        if (isKRCompliance) {
            val errorMessageRes = kRConsentProvider?.isAllReadyToSubmit()
            if (errorMessageRes != null && errorMessageRes != Int.MIN_VALUE) {
                sendEvent(
                        OneClickJoinEvents.ShowErrorEvent(
                                contentResolver.getString(errorMessageRes)
                        )
                )
                updateState {
                    copy(isJoinButtonLoading = false)
                }
                return
            }

            kRConsentProvider?.saveIsAllTermsAccepted()
            preferenceList.addAll(
                    kRConsentProvider?.getEnrollmentCommunicationPreference() ?: emptyList()
            )
            privacyConsentsList.addAll(
                    kRConsentProvider?.getEnrollmentPrivacyConsent() ?: emptyList()
            )

        } else if (isVNCompliance) {
            if (vNConsentProvider?.isCoreRequiredSelected() == false) {
                updateState { copy(isJoinButtonLoading = false) }
                return
            }
        } else if (isCNCompliance) {
            cnConsentProvider?.run {
                preferenceList.addAll(getEnrollmentCommunicationPreferenceList())
            }
        } else if (isHMTCompliance) {
            hmtConsentProvider?.run {
                preferenceList.addAll(getEnrollmentCommunicationPreferenceList())
            }
        } else {
            preferenceList.addAll(
                    commonConsentProvider?.getEnrollmentCommunicationPreferenceList(countryCode)
                            ?: emptyList()
            )
        }

        // save KR, VN, CN core required consent to UGI
        if (isKRCompliance || isVNCompliance || isCNCompliance) {
            privacyConsentsList.add(
                    EnrollmentPrivacyConsents(
                            code = Optional.presentIfNotNull(
                                    EnrollmentPrivacyConsentTypes.CORE_REQUIRED_CONSENT
                            ),
                            optIn = Optional.presentIfNotNull(agreedCoreRequiredConsent())
                    )
            )
        }

        sendEnrollRequest(preferenceList, userInfo, privacyConsentsList)
    }

    private fun sendEnrollRequest(
            preferenceList: MutableList<EnrollmentCommunicationPreference>,
            userInfo: PrefillJoinUserInfo,
            privacyConsentsList: MutableList<EnrollmentPrivacyConsents>
    ) {
        viewModelScope.launch {
            val deviceLocale =
                    lookupsRepository.languageTypes.observeLookup().filterSuccessfulValues()
                            .first().dataItemList.firstOrNull()?.code ?: ENGLISH_LANGUAGE_CODE
            userRepository.enrollCustomer(
                    communicationPreferences = preferenceList,
                    countryCode = countryCode,
                    currencyCode = CURRENCY_CODE,
                    emailAddress = userInfo.emailAddress,
                    enrollmentSource = ENROLMENT_SOURCE,
                    givenName = userInfo.firstName,
                    password = currentState.password,
                    phone = PhoneNumberUtils.normalizeNumber(userInfo.phoneNumber),
                    phoneType = PHONE_TYPE,
                    dialingCountryCodeSelected = userInfo.countryCode,
                    postalCode = currentState.zipCode,
                    programs = ENROLLMENT_REWARDS_PROGRAM_INPUT,
                    surname = userInfo.lastName,
                    nameTranslated = false,
                    translatedGivenName = userInfo.firstName,
                    translatedSurName = userInfo.lastName,
                    privacyConsents = privacyConsentsList,
                    deviceLocale = deviceLocale,
                    otpCode = currentState.otpCode,
                    transactionId = transactionId ?: ""
            ).addTransactionTimerProperty(
                    CrashReporter.CrashReporterConstants.JoinScreen.TRANSACTION,
                    CrashReporter.CrashReporterConstants.JoinScreen.PROPERTY_TIMER_ENROLL_CUSTOMER
            )
                    .filterTerminalValues().first().let {
                        if (it.isSuccess) {
                            addEnrollStatusBreadCrumb("Enroll is SUCCESS")
                            signInPerformViaEAA(userInfo.emailAddress)
                        } else {
                            sendEvent(OneClickJoinEvents.ShowErrorEvent(it.getApiError()?.message))
                            updateState { copy(isJoinButtonLoading = false) }
                            addEnrollStatusBreadCrumb(
                                    "Enroll is FAIL - ${it.getApiError()?.message}"
                            )
                        }
                    }
        }
    }

    private fun getGlobalTermsAndConditionUrl(configModel: ConfigModel) =
            if (configModel.getGenericMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_JOIN_KR_TERMS_AND_CONDITION_URL,
                        contentResolver = contentResolver
                ).isBlank()
            ) {
                configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_JOIN_TERMS_AND_CONDITION_URL,
                        contentResolver = contentResolver
                )
            } else {
                configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_JOIN_KR_TERMS_AND_CONDITION_URL,
                        contentResolver = contentResolver
                )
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

    private fun validateZipCode(zipCode: String, countryCode: String): Int? = when {
        countryCode.contentEquals(Locale.US.country) &&
                (zipCode.length < IntegerConstants.US_ZIP_CODE_LENGTH) -> R.string.EDIT_GUEST_INFO_ZIPCODE_ERROR_TITLE

        countryCode.contentEquals(Locale.CANADA.country) &&
                (zipCode.length < IntegerConstants.CANADA_ZIP_CODE_LENGTH) -> R.string.EDIT_GUEST_INFO_POSTAL_CODE_ERROR_TITLE

        else -> null
    }

    private fun buildConsentItemList(): List<GenericItem> {
        return mutableListOf<GenericItem>().apply {
            // CN or VN Compliance
            when {
                isCNCompliance ->
                    addAll(
                            cnConsentProvider?.buildCoreRequiredConsentItemList(
                                    this@OneClickJoinViewModel,
                                    this@OneClickJoinViewModel
                            ) ?: emptyList()
                    )

                isHMTCompliance -> Unit
                isVNCompliance ->
                    addAll(
                            vNConsentProvider?.buildCoreRequiredConsentItemList(
                                    this@OneClickJoinViewModel,
                                    this@OneClickJoinViewModel
                            ) ?: emptyList()
                    )

                isJPCompliance ->
                    addAll(
                            jpConsentProvider?.buildCommonTermsAndConditionItemList(
                                    showPrivacyRights,
                                    this@OneClickJoinViewModel
                            ) ?: emptyList()
                    )

                else ->
                    addAll(
                            commonConsentProvider?.buildCommonTermsAndConditionItemList(
                                    showPrivacyRights,
                                    this@OneClickJoinViewModel
                            ) ?: emptyList()
                    )
            }

            when {
                isKRCompliance ->
                    addAll(
                            kRConsentProvider?.buildKrConsentItemList(this@OneClickJoinViewModel)
                                    ?: emptyList()
                    )

                isCNCompliance ->
                    addAll(
                            cnConsentProvider?.buildMarketingConsentItemList(
                                    this@OneClickJoinViewModel,
                                    this@OneClickJoinViewModel,
                            ) ?: emptyList()
                    )

                isHMTCompliance ->
                    addAll(
                            hmtConsentProvider?.buildMarketingConsentItemList(
                                    agreeConsentAction = this@OneClickJoinViewModel,
                                    termAndConditionAction = this@OneClickJoinViewModel,
                            ) ?: emptyList()
                    )

                else ->
                    addAll(
                            commonConsentProvider?.buildCommonConsentItemList(
                                    isUSLocale,
                                    this@OneClickJoinViewModel
                            ) ?: emptyList()
                    )
            }
        }
    }

    private fun onCheckedClickWithUpdateKrConsentList(onCheckedClick: () -> Unit) {
        onCheckedClick()
        updateState {
            copy(
                    consentItemList = currentState.consentItemList diffUtil buildConsentItemList()
            )
        }
    }

    private fun getZipCodeLabel(countryCode: String): Int = when (countryCode) {
        Locale.US.country -> R.string.JOIN_NOW_ZIPCODE_TITLE
        Locale.CANADA.country -> R.string.EDIT_GUEST_INFO_POSTAL_CODE_TITLE
        else -> View.NO_ID
    }

    private fun getCallServicePhone(configModel: ConfigModel): String {
        return if (LocaleUtils.isCNLocale()) {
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
    }

    private fun getDefaultZipCodeError(countryCode: String): Int? =
            if (countryCode == Locale.CANADA.country || countryCode == Locale.US.country) {
                R.string.text_empty_string
            } else {
                null
            }

    private fun getCnPrivacyStatementUrl(): String {
        return if (LocaleUtils.isMainlandChinaLocale()) {
            chinaPrivacyStatementUrl
        } else {
            chinaPrivacyStatementExcludeCNUrl
        }
    }

    private fun setCnOrVnPrivacyStatementUrl(isCnCompliance: Boolean): String {
        return if (isCnCompliance) {
            if (LocaleUtils.isMainlandChinaLocale()) {
                chinaPrivacyStatementUrl
            } else {
                chinaPrivacyStatementExcludeCNUrl
            }
        } else {
            globalTermsAndConditionUrl
        }
    }

    private fun initCommonConsentProvider(
            configModel: ConfigModel,
            californiaNoticeAndFinancialIncentivesButtonText: Int?
    ) {
        val termsOfUseUrl = getTermsOfUseUrl(configModel)
        val californiaNoticeAndFinancialIncentivesUrl = configModel.californiaPrivacyActStmtUrl
        commonConsentProvider = CommonConsentProvider(
                californiaNoticeAndFinancialIncentivesUrl = californiaNoticeAndFinancialIncentivesUrl,
                yourPrivacyRightsUrl = yourPrivacyRightsUrl,
                termsOfUseUrl = termsOfUseUrl,
                privacyUrl = if (isKRCompliance) globalTermsAndConditionUrl else dataPrivacyCenterUrl,
                contentResolver = contentResolver,
                termsAndConditionStringRes = R.string.JOIN_NOW_TERMS_CONDITIONS_TITLE,
                joinPrivacyStatement = R.string.JOIN_NOW_PRIVACY_STATEMENT,
                californiaNoticeAndFinancialIncentivesButtonText = californiaNoticeAndFinancialIncentivesButtonText
        )
    }

    private fun initJpConsentProvider(configModel: ConfigModel) {
        jpConsentProvider = JPConsentProvider(
                jpTermsConditionsModalUrl = configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_JOIN_JP_TERMS_CONDITION_MODAL_URL,
                        contentResolver = contentResolver
                ),
                jpTermsConditionsUrl = configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_JOIN_JP_TERMS_CONDITION_URL,
                        contentResolver = contentResolver
                ),
                jpPrivacyModelUrl = configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_JOIN_JP_PRIVACY_MODAL_URL,
                        contentResolver = contentResolver
                ),
                jpPrivacyMarriottGroupUrl = configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_JOIN_JP_PRIVACY_MARRIOTT_GROUP_MODAL_URL,
                        contentResolver = contentResolver
                ),
                jpPPCUrl = configModel.getGenericMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_JOIN_JP_PPC_URL,
                        contentResolver = contentResolver
                ),
                yourPrivacyRightsUrl = configModel.californiaPrivacyActStmtUrl,
                contentResolver = contentResolver,
                termsAndConditionStringRes = R.string.JOIN_NOW_TERMS_CONDITIONS_JP_TITLE
        )
    }

    private fun initKRConsentProvider(configModel: ConfigModel) {
        kRConsentProvider = KRConsentProvider(
                collectionUserPersonalDataUrl = configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_VIEW_TERMS_COLLECTION_USER_PERSONAL_DATA_URL,
                        contentResolver = contentResolver
                ),
                provisionsPersonalDataUrl = configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_VIEW_TERMS_PROVISIONS_PERSONAL_DATA_URL,
                        contentResolver = contentResolver
                ),
                personalDataUseMarketingUrl = configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_VIEW_TERMS_PERSONAL_DATA_USE_MARKETING_URL,
                        contentResolver = contentResolver
                ),
                provisionDataUseMarketingUrl = configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_VIEW_TERMS_PROVISION_DATA_USE_MARKETING_URL,
                        contentResolver = contentResolver
                ),
                provisionDataUseCrossBorderMarketingUrl = configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_VIEW_TERMS_CROSS_BORDER_PROVISION_DATA_USE_MARKETING_URL,
                        contentResolver = contentResolver
                ),
                marketingChannelUrl = configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_VIEW_TERMS_MARKETING_CHANNEL_URL,
                        contentResolver = contentResolver
                ),
                joinKrConsentCollectionPersonalizedUrl = configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_VIEW_TERMS_CONSENT_PERSONALIZED_SERVICE_URL,
                        contentResolver = contentResolver
                ),
                joinKrConsentProvisionPersonalizedUrl = configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_VIEW_TERMS_CONSENT_PROVISION_PERSONAL_DATA_PERSONALIZED_SERVICE_URL,
                        contentResolver = contentResolver
                ),
                joinKrConsentProvisionCrossBorderPersonalizedUrl = configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_VIEW_TERMS_CONSENT_PROVISION_CROSS_BORDER_PERSONAL_DATA_PERSONALIZED_SERVICE_URL,
                        contentResolver = contentResolver
                ),
                contentResolver = contentResolver,
                koreanSharedPrefs = koreanSharedPrefs
        )
    }

    private fun getTermsOfUseUrl(configModel: ConfigModel): String {
        return configModel.getFullMobileNativeAppLink(
                key = ConfigModelKeys.KEY_LINK_JOIN_TERMS_OF_USE_URL,
                contentResolver = contentResolver
        )
    }

    private fun agreedCoreRequiredConsent() =
            when {
                isKRCompliance -> kRConsentProvider?.isAgreeAllRequiredConsent()
                isVNCompliance -> vNConsentProvider?.isCoreRequiredConsentSelected()
                isCNCompliance -> cnConsentProvider?.isCoreRequiredConsentSelected()
                else -> false
            }

    private fun addEnrollStatusBreadCrumb(details: String) {
        CrashReporter.leaveBreadCrumb(OneClickJoinViewModel::class.java, "performJoin", details)
    }

    private suspend fun signInPerformViaEAA(emailAddress: String) {
        signInRepository.signInUserViaEAA(emailAddress, currentState.password).let {
            if (it.isSuccess) {
                authManager.rememberUserName(userName = emailAddress)
                onSignInSuccess()
                it.value()?.let { eaaModel ->
                    authManager.saveEaaSignInInfo(currentState.password, eaaModel)
                }
            } else {
                sendEvent(OneClickJoinEvents.ShowErrorEvent(it.getApiError()?.message))
                updateState { copy(isJoinButtonLoading = false) }
                CrashReporter.leaveBreadCrumb(
                        currentClass = OneClickJoinViewModel::class.java,
                        methodName = "signInPerformViaEAA",
                        details = "SignInFailed"
                )
                CrashReporter.failTransaction(
                        CrashReporter.CrashReporterConstants.JoinScreen.TRANSACTION,
                        "SignInFailed: ${it.getApiError()?.message}"
                )
            }
        }
    }

    /**
     * Save isNewJoiner flag to display animation in respective home page
     *
     * @param isNewJoiner - make it true when joining newly
     */
    private fun onSignInSuccess() {
        celebrationRepository.saveIsNewJoiner(true)
        MarriottAnalytics.AJO_BLOCK_STATUS = AJOBlock.blockAJOTemporarily()
        signInStatus = AuthStatus.UserSignedInSuccess
        CrashReporter.endTransaction(CrashReporter.CrashReporterConstants.JoinScreen.TRANSACTION)
    }

    private fun TemporaryGuestInfo.toPrefillJoinUserInfo(): PrefillJoinUserInfo =
            PrefillJoinUserInfo(
                    emailAddress = emailAddress,
                    firstName = firstName,
                    lastName = lastName,
                    phoneNumber = phoneNumber,
                    countryCode = countryCode,
                    phoneNumberDialCode = phoneNumberDialCode,
                    postalCode = postalCode
            )

    private fun handleGenerateAccountOneTimePasswordError(it: LoadingState<String>) {
        val responseApiError = it.getApiError()?.code
        when (responseApiError) {
            DUPLICATE_PHONE_ERROR -> sendEvent(
                    OneClickJoinEvents.DuplicatePhoneAndEmailAddressErrorEvent(
                            PhoneNumberUtils.normalizeNumber(
                                    prefillJoinUserInfo?.phoneNumber
                            ),
                            contentResolver.getString(
                                    R.string.JOIN_NOW_PHONE_ALREADY_IN_USE_ERR_MSG
                            )
                    )
            )

            DUPLICATE_PHONE_AND_EMAIL_ERROR -> sendEvent(
                    OneClickJoinEvents.DuplicatePhoneAndEmailAddressErrorEvent(
                            PhoneNumberUtils.normalizeNumber(
                                    prefillJoinUserInfo?.phoneNumber
                            ),
                            contentResolver.getString(
                                    R.string.JOIN_NOW_PHONE_AND_EMAIL_ALREADY_IN_USE_ERR_MSG
                            )
                    )
            )

            else -> sendEvent(OneClickJoinEvents.ShowErrorEvent(it.getApiError()?.message))
        }
    }

    private fun startCountDown() {
        viewModelScope.launch {
            cnCountdownUtil?.start { periodTime ->
                val sendOtpButtonText = if (periodTime < 0) {
                    contentResolver.getString(R.string.MOBILE_KEY_SHARING_RESEND_INVITATION)
                } else {
                    contentResolver.getString(R.string.VERIFICATION_CODE_RESEND_IN, periodTime)
                }

                updateState {
                    copy(
                            resendText = sendOtpButtonText,
                            currentCount = periodTime
                    )
                }
            }
        }
    }
}
