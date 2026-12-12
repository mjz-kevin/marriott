package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view_model

import android.content.SharedPreferences
import android.telephony.PhoneNumberUtils
import android.text.InputType
import android.view.View
import android.widget.CompoundButton
import androidx.core.net.toUri
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asFlow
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
import com.marriott.mrt.core.util.IntegerConstants
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.JoinScreen.PROPERTY_TIMER_ENROLL_CUSTOMER
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.JoinScreen.PROPERTY_TIMER_JOIN_FETCH_DIALING_COUNTRY_CODES
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.JoinScreen.PROPERTY_TIMER_JOIN_NAME_TRANSLATION
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.JoinScreen.PROPERTY_TIMER_OTP_PHONE_ENROLLMENT
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.JoinScreen.PROPERTY_TIMER_SIGN_IN_POST_JOIN
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.JoinScreen.TRANSACTION
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppPhoneNumbers
import com.marriott.mrt.v10.core.persistence.models.config.getMobilePasswordRules
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.join.PrefillJoinUserInfo
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.repositories.celebration.CelebrationRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.lookups.observeLookup
import com.marriott.mrt.v10.core.repositories.signin.SignInRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.BiometricUtil
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.LocaleUtils.isUSLocale
import com.marriott.mrt.v10.core.util.PhoneUtils.formatCNPhoneNumberWithCountryCodeAndHyphen
import com.marriott.mrt.v10.core.util.PhoneUtils.formatChinesePhoneNumber
import com.marriott.mrt.v10.core.util.ValidationUtils
import com.marriott.mrt.v10.core.util.diffUtil
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.AgreementConsentAction
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.AgreementConsentType
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.TermAndConditionAction
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.utils.CnOtpEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.utils.CnOtpUtils
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.consnet_provider.CNConsentProvider
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.consnet_provider.CommonConsentProvider
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.consnet_provider.HMTConsentProvider
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.consnet_provider.JPConsentProvider
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.consnet_provider.KRConsentProvider
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.consnet_provider.VNConsentProvider
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.tracker.JoinDialogMarketingTracker
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.PasswordRulesListWrapper
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.PasswordRulesTileListItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject
import javax.inject.Named

/**
 * ViewModel for Join Dialog Fragment
 */
@HiltViewModel
class JoinDialogViewModel @Inject constructor(
        private val lookupsRepository: LookupsRepository,
        private val userRepository: UserRepository,
        private val configRepository: ConfigRepository,
        private val signInRepository: SignInRepository,
        private val celebrationRepository: CelebrationRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        private val contentResolver: MRTContentResolver,
        private val biometricUtil: BiometricUtil,
        private val analytics: JoinDialogAnalytics,
        private val marketingTracker: JoinDialogMarketingTracker,
        private val authManager: AuthManager,
        private val cnOtpUtils: CnOtpUtils,
        @Named(SharedPreferenceConstants.KoreanConsentPrefs.NAME) val koreanSharedPrefs: SharedPreferences,
) : MarriottBaseViewModel<JoinDialogState, JoinDialogEvent>(
        analytics
),
    AgreementConsentAction,
    TermAndConditionAction {

    companion object {
        private val TAG by lazy { JoinDialogViewModel::class.java.simpleName }

        private const val ENGLISH_LANGUAGE_CODE = "en"
        const val SUBSCRIPTION_OFFER = "subscriptionsOffers"
        const val SUBSCRIPTION_OFFER_THIRD_PARTY = "subscriptions3rdParty"
        const val CURRENCY_CODE = "HP"
        const val ENROLMENT_SOURCE = "MRMB"
        const val PHONE_TYPE = "MT"
        const val ENROLLMENT_REWARDS_PROGRAM_INPUT = "HGA"
        const val DUPLICATE_PHONE_ERROR = "phone.duplicate.marriott.account.already.exists"
        const val DUPLICATE_EMAIL_ERROR = "email.duplicate.marriott.account.already.exists"
        const val DUPLICATE_PHONE_AND_EMAIL_ERROR =
                "email.phone.duplicate.marriott.account.already.exists"
        private const val DUPLICATE_EMAIL_ADDRESS_ERROR = "DUPLICATE_EMAIL_ADDRESS"
        private const val COUNTRY_CODE_OF_CHINA = "CN"
        private const val REGION_CODE_OF_CHINA = "+86"
        private const val CN_LENGTH_OF_PHONE_NUMBER = 11
    }

    private var dialingCountryCodeList = emptyList<DataItem>()
    val countrySelection = MutableLiveData("")

    private var isFirstTimeLaunch = true
    private var dataPrivacyCenterUrl = ""
    private var globalTermsOfUseUrl = ""
    private var globalTermsAndConditionUrl = ""
    private var globalPrivacyStatementUrl: String = ""
    private var cnConsentPrivacyStatementUrl: String = ""
    private var cnConsentTermsOfUseUrl: String = ""
    private var chinaPrivacyStatementUrl: String = ""
    private var chinaPrivacyStatementExcludeCNUrl: String = ""
    private var isTermChecked: Boolean = false
    private var yourPrivacyRightsUrl: String = ""
    var isTalkBackTurnedOn = false
    private var callServicePhone: String = ""
    private var clickedAgreementConsentType: AgreementConsentType = AgreementConsentType.NONE

    private var isKRCompliance: Boolean = false
    private var isCNCompliance: Boolean = false

    // Hong kong, Macau, Taiwan
    private var isHMTCompliance: Boolean = false
    private var isVNCompliance: Boolean = false
    private var isJPCompliance: Boolean = false
    private var showPrivacyRights: Boolean = false
    private var isUSLocale: Boolean = false

    // APEC Marketing Consent Expanded by the US FSD-73528
    private var isAsiaPacificLocal: Boolean = false
    private var cnConsentProvider: CNConsentProvider? = null
    private var hmtConsentProvider: HMTConsentProvider? = null
    private var vNConsentProvider: VNConsentProvider? = null
    private var kRConsentProvider: KRConsentProvider? = null
    private var jpConsentProvider: JPConsentProvider? = null
    private var commonConsentProvider: CommonConsentProvider? = null

    private var preferenceList: MutableList<EnrollmentCommunicationPreference> = arrayListOf()
    private var privacyConsentsList: MutableList<EnrollmentPrivacyConsents> = arrayListOf()
    private var nameTranslated = false
    private var translatedGivenName = ""
    private var translatedSurName = ""
    private var isCnMobileAuthEnable: Boolean =
            FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_FEATURE.defaultValueAsBoolean
    private var isCnMobileAuthEnrollmentEnable: Boolean =
            FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_ENROLLMENT_FEATURE.defaultValueAsBoolean

    private val loadLanguageType = viewModelScope.async {
        lookupsRepository.languageTypes.observeLookup().filterSuccessfulValues().first()
    }

    private val countryDialingCodeModelState by lazy {
        lookupsRepository.countryDialingCode.observeLookup()
                .addTransactionTimerProperty(
                        TRANSACTION,
                        PROPERTY_TIMER_JOIN_FETCH_DIALING_COUNTRY_CODES
                ).filterSuccessfulValues()
    }

    init {
        enableBiometric(biometricUtil.isBiometricEnabled())

        viewModelScope.launch {
            countryDialingCodeModelState.collectLatest { lookupModel ->
                dialingCountryCodeList = fetchDialingCountryCodeList(lookupModel)

                var defaultCountrySelected =
                        dialingCountryCodeList.find { it.label == Locale.getDefault().country }
                if (defaultCountrySelected == null) {
                    defaultCountrySelected =
                            dialingCountryCodeList.find { it.label == Locale.US.country }
                }
                showPrivacyRights = isUSLocale
                countrySelection.value = defaultCountrySelected?.label
                handleDialingCountryCodeSelectionChanged(
                        dialingCountryCodeList.indexOfFirst { it.label == countrySelection.value }
                )
                isCnMobileAuthEnable = featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_FEATURE
                )
                isCnMobileAuthEnrollmentEnable = featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_ENROLLMENT_FEATURE
                )
                if (isCnMobileAuthEnable && isCnMobileAuthEnrollmentEnable) {
                    observeCnOtpChanges()
                }
                updateState {
                    copy(
                            countryCode = countrySelection.value.orEmpty(),
                            zipCodeTitle = getZipCodeLabel(countrySelection.value.orEmpty()),
                            countryNameSelected = defaultCountrySelected?.description.orEmpty(),
                            isValidCountrySelection = validateCountryCode(
                                    countrySelection.value.orEmpty()
                            ),
                            emailHintText = getEmailHintText(
                                    countrySelection.value.orEmpty(),
                                    currentState.countryCodeSelected
                            ),
                            phoneHintText = getPhoneHintText(
                                    countrySelection.value.orEmpty(),
                                    currentState.countryCodeSelected
                            )
                    )
                }
            }
        }

        viewModelScope.launch {
            configRepository.config().collect { configModel ->
                globalTermsAndConditionUrl =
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
                dataPrivacyCenterUrl =
                        configModel.getFullMobileNativeAppLink(
                                key = ConfigModelKeys.KEY_ABOUT_PRIVACY_URL,
                                contentResolver = contentResolver
                        )
                globalPrivacyStatementUrl = configModel.getFullMobileNativeAppLink(
                        key = ContentResponse.KEY_ABOUT_PRIVACY_URL,
                        contentResolver = contentResolver
                )
                /**
                 * The below link will be used when region is China and system language is Simplified-Chinese.
                 */
                chinaPrivacyStatementUrl =
                        configModel.baseUrlZh + configModel.getGenericMobileNativeAppLink(
                                key = ContentResponse.KEY_ABOUT_PRIVACY_URL,
                                contentResolver = contentResolver
                        )
                /**
                 * The below link will be used when region is China but system language is non-Simplified-Chinese.
                 */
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
                globalTermsOfUseUrl = configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_JOIN_TERMS_OF_USE_URL,
                        contentResolver = contentResolver
                )
                val californiaNoticeAndFinancialIncentivesButtonText =
                        if (isUSLocale()) R.string.JOIN_NOW_CALIFORNIA_NOTICE_FINANCIAL_INCENTIVES else null
                val cnOrVnTermsAndConditionUrl =
                        if (isCNCompliance) chinaPrivacyStatementUrl else globalPrivacyStatementUrl
                val cnOrVnPrivacyStatementUrl = setCnOrVnPrivacyStatementUrl(isCNCompliance)
                cnConsentPrivacyStatementUrl = globalTermsAndConditionUrl.refineCnConsentTermsUrl(configModel)
                cnConsentTermsOfUseUrl = globalTermsOfUseUrl.refineCnConsentTermsUrl(configModel)
                cnConsentProvider = CNConsentProvider(
                        cnOrVnPrivacyStatementUrl = getCnPrivacyStatementUrl(),
                        cnOrVnTermsAndConditionUrl = cnConsentPrivacyStatementUrl,
                        termsOfUseUrl = cnConsentTermsOfUseUrl,
                        contentResolver = contentResolver
                )
                hmtConsentProvider = HMTConsentProvider(
                        termsOfUseUrl = globalTermsOfUseUrl,
                        termsAndConditionUrl = globalTermsAndConditionUrl,
                        privacyStatementUrl = globalPrivacyStatementUrl,
                        contentResolver = contentResolver,
                )
                vNConsentProvider = VNConsentProvider(
                        cnOrVnTermsAndConditionUrl = cnOrVnTermsAndConditionUrl,
                        cnOrVnPrivacyStatementUrl = cnOrVnPrivacyStatementUrl,
                        termsOfUseUrl = globalTermsOfUseUrl,
                        contentResolver = contentResolver
                )

                initCommonConsentProvider(
                        configModel,
                        californiaNoticeAndFinancialIncentivesButtonText
                )
                handleCountrySelectionChanged()

                initKRConsentProvider(configModel)
                initJpConsentProvider(configModel)
                createJoinRulesList(
                        ValidationUtils.extractPasswordRules(
                                configModel.getMobilePasswordRules(
                                        ContentResponse.KEY_LINK_SIGNUP
                                )
                        )
                )
            }
        }

        updateState {
            copy(allowChineseInput = LocaleUtils.isChineseLocale())
        }
    }

    val firstNameTextWatcher = fun(firstName: String, _: Boolean, error: Int?) {
        updateState {
            copy(
                    firstName = firstName,
                    firstNameErrorMsg = error
            )
        }
        /* Focusing the first name TextInputLayout if it has error msg */
        if (error != null && isTalkBackTurnedOn) {
            sendEvent(JoinDialogEvent.FirstNameOnFocusEvent(error.getOrDefault()))
        }
    }

    val lastNameTextWatcher = fun(lastName: String, _: Boolean, error: Int?) {
        updateState {
            copy(
                    lastName = lastName,
                    lastNameErrorMsg = error
            )
        }
    }

    val zipCodeTextWatcher = fun(zipCode: String) {
        updateState {
            copy(
                    zipCode = zipCode,
                    zipCodeErrorMsg = validateZipCode(zipCode, currentState.countryCode)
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

    val mobileTextWatcher = fun(mobile: String) {
        updateState {
            copy(
                    mobile = mobile,
                    phoneErrorMsg = getPhoneErrorMsg(mobile)
            )
        }
    }

    val emailTextWatcher = fun(email: String) {
        var isValidEmail = ValidationUtils.isEmailValidFormat(email)
        if (isChineseRegionUser()) {
            isValidEmail = email.isEmpty() || ValidationUtils.isEmailValidFormat(email)
        }
        updateState {
            copy(
                    email = email,
                    emailErrorMsg = if (isValidEmail) null else R.string.EDIT_GUEST_INFO_EMAIL_ERROR_TITLE
            )
        }
    }

    override fun buildInitialState(): JoinDialogState =
            JoinDialogState(
                    // For Korean and Japanese language, only Alphanumeric English Characters are supported
                    isAlphanumericEnglishCharsOnlySupported = LocaleUtils.isKRLocale() || LocaleUtils.isJPLocale(),
                    countryNameSelected = Locale.getDefault().country,
                    emailHintText = getEmailHintText("", ""),
                    phoneHintText = getPhoneHintText("", "")
            )

    override fun onConsentCheckClicked(agreeConsentType: AgreementConsentType) {
        when (agreeConsentType) {
            AgreementConsentType.KOREAN_JOIN_MAIN_CONSENT_TEXT -> kRConsentProvider?.onAllKRConsentSelected()
            AgreementConsentType.KOREAN_JOIN_COLLECTION_USAGE_TEXT -> kRConsentProvider?.onKrPersonalDataSelected()
            AgreementConsentType.KOREAN_JOIN_CROSS_BORDER_TEXT -> kRConsentProvider?.onKrCrossBorderSelected()
            AgreementConsentType.KOREAN_CONSENT_COLLECTION_SWITCH_TEXT -> kRConsentProvider?.onKrConsentCollectionSelected()
            AgreementConsentType.KOREAN_CONSENT_PROVISION_SWITCH_TEXT -> kRConsentProvider?.onKrConsentProvisionSelected()
            AgreementConsentType.KOREAN_CONSENT_CROSS_BORDER_MARKETING_SWITCH_TEXT -> kRConsentProvider?.onKrConsentCrossBorderMarketingSelected()
            AgreementConsentType.KOREAN_CONSENT_ELECTRONIC_SWITCH_TEXT -> kRConsentProvider?.onKrConsentElectronicSelected()
            AgreementConsentType.KOREAN_CONSENT_COLLECTION_PERSONALIZED_SWITCH_TEXT -> kRConsentProvider?.onKrConsentCollectionPersonalizedSelected()
            AgreementConsentType.KOREAN_CONSENT_PROVISION_PERSONALIZED_SWITCH_TEXT -> kRConsentProvider?.onKrConsentProvisionPersonalDataPersonalizedSelected()
            AgreementConsentType.KOREAN_CONSENT_CROSS_BORDER_PERSONAL_SWITCH_TEXT -> kRConsentProvider?.onKrConsentProvisionCrossBorderPersonalDataPersonalizedSelected()
            AgreementConsentType.COMMON_CONSENT_PREFS_ONE_SELECTED -> commonConsentProvider?.onCommonPrefsOneSelected()
            AgreementConsentType.COMMON_CONSENT_PREFS_TWO_SELECTED -> commonConsentProvider?.onCommonPrefsTwoSelected()
            AgreementConsentType.CN_JOIN_RECEIVE_PERSONALIZED_INFO ->
                when {
                    isCNCompliance -> cnConsentProvider?.onCommonPrefsOneSelected()
                    isHMTCompliance -> hmtConsentProvider?.onCommonPrefsOneSelected()
                }

            AgreementConsentType.CN_JOIN_SHARE_PERSONAL_INFO ->
                when {
                    isCNCompliance -> cnConsentProvider?.onCommonPrefsTwoSelected()
                    isHMTCompliance -> hmtConsentProvider?.onCommonPrefsTwoSelected()
                }

            AgreementConsentType.CN_AND_VN_JOIN_PROCESSING_MY_PERSONAL_INFO -> if (isCNCompliance) {
                cnConsentProvider?.onConsentPrivacySelected()
            } else {
                vNConsentProvider?.onConsentPrivacySelected()
            }

            AgreementConsentType.CN_AND_VN_JOIN_PROVIDE_MY_PERSONAL_INFO_CROSS_BORDER -> if (isCNCompliance) {
                cnConsentProvider?.onConsentCrossBorderSelected()
            } else {
                vNConsentProvider?.onConsentCrossBorderSelected()
            }

            AgreementConsentType.CN_JOIN_PROVIDE_MY_PERSONAL_INFO_SENSITIVE_DATA -> cnConsentProvider?.onConsentSensitiveDataSelected()
            AgreementConsentType.CN_JOIN_PROVIDE_MY_PERSONAL_INFO_THIRD_PARTY -> cnConsentProvider?.onConsentThirdPartySelected()
            AgreementConsentType.ALL -> cnConsentProvider?.onAgreeAllClicked()
            AgreementConsentType.NONE -> {}
        }

        updateState {
            copy(
                    consentItemList = currentState.consentItemList diffUtil buildConsentItemList()
            )
        }
    }

    override fun onConsentTermClicked(
            agreeConsentType: AgreementConsentType,
            url: String,
            isChecked: Boolean
    ) {
        isTermChecked = isChecked
        clickedAgreementConsentType = agreeConsentType
        sendEvent(JoinDialogEvent.ViewTermsEvent(url))
    }

    override fun onTermAndConditionClicked(url: String) {
        sendEvent(JoinDialogEvent.OpenWebViewEvent(url))
    }

    fun onCloseClicked() {
        CrashReporter.cancelledTransaction(
                TRANSACTION,
                mapOf(
                        "PROPERTY_END_REASON" to "UserClosedDialog"
                )
        )
        sendEvent(JoinDialogEvent.NavigateCloseEvent)
    }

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

    fun onCountryListClick(isRegionCodeSelect: Boolean) {
        sendEvent(
                JoinDialogEvent.NavigateToCountryList(currentState.countryCode, isRegionCodeSelect)
        )
    }

    /**
     * when user click on Agree in webview checkbox will be checked.
     */
    fun onTermsAgreed() {
        if (isTermChecked.not()) {
            onConsentCheckClicked(clickedAgreementConsentType)
        }
    }

    /**
     * Updates the phone number and country code field.
     * The data is returned from the Phone Number Hint API.
     *
     * Country code field is only updated if the digits returned is greater than [maxPhoneNumberLength].
     *
     * @param digits the data returned from the Phone Number Hint API
     */
    fun setPhoneNumber(digits: String) {
        val maxPhoneNumberLength = 10

        if (digits.length > maxPhoneNumberLength) {
            val phoneNumberStartIndex = digits.length - maxPhoneNumberLength

            val phoneNumber = digits.substring(phoneNumberStartIndex)
            val countryCode = digits.substring(0, phoneNumberStartIndex).trim()
            updateState {
                copy(
                        mobile = phoneNumber,
                        countryCodeSelected = countryCode,
                        emailHintText = getEmailHintText(currentState.countryCode, countryCode),
                        phoneHintText = getPhoneHintText(currentState.countryCode, countryCode),
                        phoneErrorMsg = getPhoneErrorMsg(phoneNumber)
                )
            }
        } else {
            updateState {
                copy(
                        mobile = digits,
                        phoneErrorMsg = getPhoneErrorMsg(digits)
                )
            }
        }
    }

    private fun observeCnOtpChanges() {
        viewModelScope.launch {
            cnOtpUtils.cnOtpEvent.collectLatest {
                when (it) {
                    is CnOtpEvent.NotifyToEnrollCustomer -> notifyToEnrollCnCustomer(
                            it.otpCode,
                            it.transactionId
                    )

                    else -> {}
                }
            }
        }
    }

    fun onNavigateToSignInClicked() {
        analytics.trackSignInButtonClick()
        sendEvent(JoinDialogEvent.NavigateToSignIn)
    }

    /***
     * Called when successfully registered by cn phone.
     */
    private fun notifyToEnrollCnCustomer(otpCode: String, transactionId: String) {
        enrollCustomer(
                preferenceList,
                nameTranslated,
                translatedGivenName,
                translatedSurName,
                privacyConsentsList,
                otpCode,
                transactionId
        )
    }

    private fun initCommonConsentProvider(
            configModel: ConfigModel,
            californiaNoticeAndFinancialIncentivesButtonText: Int?
    ) {
        val termsOfUseUrl = if (isCNCompliance) {
            configModel.getGenericMobileNativeAppLink(
                    key = ConfigModelKeys.KEY_LINK_JOIN_TERMS_OF_USE_URL,
                    contentResolver = contentResolver
            )
        } else {
            configModel.getFullMobileNativeAppLink(
                    key = ConfigModelKeys.KEY_LINK_JOIN_TERMS_OF_USE_URL,
                    contentResolver = contentResolver
            )
        }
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

    private fun initKRConsentProvider(
            configModel: ConfigModel
    ) {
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

    /**
     * This function will call the  API for Transliteration.
     * Chinese  name to English when input is in chinese.
     */
    private fun performNameTransliteration() {
        updateState { copy(isJoinButtonLoading = true) }
        if (ValidationUtils.isChineseInput(
                    currentState.firstName
            ) or ValidationUtils.isChineseInput(currentState.lastName)
        ) {
            viewModelScope.launch {
                CrashReporter.startTransactionTimerProperty(
                        TRANSACTION,
                        PROPERTY_TIMER_JOIN_NAME_TRANSLATION,
                        trackWithTrace = true
                )
                val response = userRepository.transliterate(
                        currentState.firstName,
                        currentState.lastName
                )
                CrashReporter.endTransactionTimerProperty(
                        TRANSACTION,
                        PROPERTY_TIMER_JOIN_NAME_TRANSLATION
                )
                if (response.isSuccess) {
                    response.value()?.let {
                        onTransliterateSuccess(givenName = it.givenName, surname = it.lastName)
                    }
                } else {
                    sendEvent(JoinDialogEvent.ShowErrorEvent(response.getApiError()?.message))
                    CrashReporter.leaveBreadCrumb(
                            currentClass = JoinDialogViewModel::class.java,
                            methodName = "performNameTransliteration",
                            details = "Failed to perform NameTransliteration"
                    )
                    updateState {
                        copy(isJoinButtonLoading = false)
                    }

                }
            }
        } else {
            performJoin()
        }
    }

    private fun onTransliterateSuccess(givenName: String, surname: String) {
        performJoin(givenName, surname, true)
    }

    // This function makes GQL call for join
    private fun performJoin(
            translatedGivenName: String = "",
            translatedSurName: String = "",
            nameTranslated: Boolean = false
    ) {
        val preferenceList: MutableList<EnrollmentCommunicationPreference> = arrayListOf()
        val privacyConsentsList: MutableList<EnrollmentPrivacyConsents> = arrayListOf()

        if (isKRCompliance) {
            val errorMessageRes = kRConsentProvider?.isAllReadyToSubmit()
            if (errorMessageRes != null && errorMessageRes != Int.MIN_VALUE) {
                sendEvent(
                        JoinDialogEvent.ShowErrorEvent(contentResolver.getString(errorMessageRes))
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
                updateState {
                    copy(
                            isJoinButtonLoading = false
                    )
                }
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
                    // TODO(in a separate PR) We should also capture countrySelection into currentState class instead of a class var here so we are following the same pattern
                    countrySelection.value?.let {
                        commonConsentProvider?.getEnrollmentCommunicationPreferenceList(
                                it
                        )
                    } ?: emptyList()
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

        this.preferenceList = preferenceList
        this.privacyConsentsList = privacyConsentsList
        this.nameTranslated = nameTranslated
        this.translatedGivenName = translatedGivenName
        this.translatedSurName = translatedSurName

        if (isChineseRegionUser()) {
            requestVerificationCode()
        } else {
            enrollCustomer(
                    preferenceList,
                    nameTranslated,
                    translatedGivenName,
                    translatedSurName,
                    privacyConsentsList
            )
        }
    }

    private fun enrollCustomer(
            preferenceList: MutableList<EnrollmentCommunicationPreference>,
            nameTranslated: Boolean,
            translatedGivenName: String,
            translatedSurName: String,
            privacyConsentsList: MutableList<EnrollmentPrivacyConsents>,
            otpCode: String = "",
            transactionId: String = "",
    ) {
        viewModelScope.launch {
            val deviceLocale = loadLanguageType.await().dataItemList.firstOrNull {
                it.code == LocaleUtils.getDeviceLanguage()
            }?.code ?: ENGLISH_LANGUAGE_CODE
            userRepository.enrollCustomer(
                    communicationPreferences = preferenceList,
                    countryCode = currentState.countryCode,
                    currencyCode = CURRENCY_CODE,
                    emailAddress = currentState.email,
                    enrollmentSource = ENROLMENT_SOURCE,
                    givenName = currentState.firstName,
                    password = currentState.password,
                    phone = PhoneNumberUtils.normalizeNumber(currentState.mobile),
                    phoneType = PHONE_TYPE,
                    dialingCountryCodeSelected = currentState.dialingCountryCodeSelected,
                    postalCode = currentState.zipCode,
                    programs = ENROLLMENT_REWARDS_PROGRAM_INPUT,
                    surname = currentState.lastName,
                    nameTranslated = nameTranslated,
                    translatedGivenName = translatedGivenName,
                    translatedSurName = translatedSurName,
                    privacyConsents = privacyConsentsList,
                    deviceLocale = deviceLocale,
                    otpCode = otpCode,
                    transactionId = transactionId
            ).addTransactionTimerProperty(TRANSACTION, PROPERTY_TIMER_ENROLL_CUSTOMER)
                    .filterTerminalValues().first().let {
                        if (it.isSuccess) {
                            addEnrollStatusBreadCrumb("Enroll is SUCCESS")
                            signInPerformViaEAA(it.successValue()?.rewardsNumber.getOrDefault())
                        } else {
                            analytics.trackAPIError(it.getApiError()?.message)
                            if (DUPLICATE_EMAIL_ADDRESS_ERROR == it.getApiError()?.code) {
                                sendEvent(
                                        JoinDialogEvent.DuplicatePhoneAndEmailAddressErrorEvent(
                                                currentState.email,
                                                contentResolver.getString(
                                                        R.string.JOIN_NOW_EMAIL_ALREADY_IN_USE_ERR_MSG
                                                )
                                        )
                                )
                            } else {
                                sendEvent(JoinDialogEvent.ShowErrorEvent(it.getApiError()?.message))
                            }
                            updateState { copy(isJoinButtonLoading = false) }
                            addEnrollStatusBreadCrumb(
                                    "Enroll is FAIL - ${it.getApiError()?.message}"
                            )
                            cnOtpUtils.sendCnOtpEvent(
                                    CnOtpEvent.RequestFailure(it.getApiError()?.message)
                            )
                        }
                    }
        }
    }

    private fun requestVerificationCode() {
        viewModelScope.launch {
            CrashReporter.startTransactionTimerProperty(
                    TRANSACTION,
                    PROPERTY_TIMER_OTP_PHONE_ENROLLMENT,
                    trackWithTrace = true
            )
            val result = userRepository.generateOneTimePasswordForPhoneNumber(
                    phoneNumber = PhoneNumberUtils.normalizeNumber(
                            currentState.mobile
                    ).formatChinesePhoneNumber(),
                    email = currentState.email
            )
            CrashReporter.endTransactionTimerProperty(
                    TRANSACTION,
                    PROPERTY_TIMER_OTP_PHONE_ENROLLMENT
            )
            updateState { copy(isJoinButtonLoading = false) }
            if (result.isSuccess) {
                val transactionId = result.successValue().getOrDefault()
                sendEvent(
                        JoinDialogEvent.NavigateToJoinVerifyCodeDialogFragment(
                                PhoneNumberUtils.normalizeNumber(currentState.mobile),
                                transactionId
                        )
                )
            } else {
                handleGenerateAccountOneTimePasswordError(result)
            }
        }
    }

    private fun handleGenerateAccountOneTimePasswordError(it: LoadingState<String>) {
        val responseApiError = it.getApiError()?.code
        CrashReporter.leaveBreadCrumb(
                currentClass = JoinDialogViewModel::class.java,
                methodName = "handleGenerateAccountOneTimePasswordError",
                details = "responseApiError"
        )
        when (responseApiError) {
            DUPLICATE_PHONE_ERROR -> {
                sendEvent(
                        JoinDialogEvent.DuplicatePhoneAndEmailAddressErrorEvent(
                                PhoneNumberUtils.normalizeNumber(
                                        currentState.mobile
                                ),
                                contentResolver.getString(
                                        R.string.JOIN_NOW_PHONE_ALREADY_IN_USE_ERR_MSG
                                )
                        )
                )
            }

            DUPLICATE_EMAIL_ERROR -> {
                sendEvent(
                        JoinDialogEvent.DuplicatePhoneAndEmailAddressErrorEvent(
                                currentState.email,
                                contentResolver.getString(
                                        R.string.JOIN_NOW_EMAIL_ALREADY_IN_USE_ERR_MSG
                                )
                        )
                )
            }

            DUPLICATE_PHONE_AND_EMAIL_ERROR -> {
                sendEvent(
                        JoinDialogEvent.DuplicatePhoneAndEmailAddressErrorEvent(
                                PhoneNumberUtils.normalizeNumber(
                                        currentState.mobile
                                ),
                                contentResolver.getString(
                                        R.string.JOIN_NOW_PHONE_AND_EMAIL_ALREADY_IN_USE_ERR_MSG
                                )
                        )
                )
            }

            else -> {
                sendEvent(JoinDialogEvent.ShowErrorEvent(it.getApiError()?.message))
            }
        }
    }

    /**
     * Pre-fill the Join form with user information from an existing reservation.
     * Invokes the text watchers where possible to run through the same validation logic on the inputs.
     *
     * Directly updates ViewState for first / last name since the logic to determine
     * if there is an input error via RegEx lives in binding adapters.
     * There should not be any errors on the name fields since they were used to successfully book a reservation.
     */
    fun prefillUserInfo(userInfo: PrefillJoinUserInfo) {
        viewModelScope.launch {
            countryDialingCodeModelState.collectLatest { lookupModel ->
                dialingCountryCodeList = fetchDialingCountryCodeList(lookupModel)

                handleDialingCountryCodeSelectionChanged(
                        dialingCountryCodeList.indexOfFirst { it.label == userInfo.countryCode }
                )
                countrySelection.value = userInfo.countryCode

                zipCodeTextWatcher.invoke(userInfo.postalCode.orEmpty())
                mobileTextWatcher.invoke(
                    userInfo.phoneNumber.getOrDefault()
                        .formatCNPhoneNumberWithCountryCodeAndHyphen()
                )
                emailTextWatcher.invoke(userInfo.emailAddress)
                updateState {
                    copy(
                            firstName = userInfo.firstName,
                            lastName = userInfo.lastName,
                            countryCode = userInfo.countryCode,
                            emailHintText = getEmailHintText(
                                    userInfo.countryCode,
                                    currentState.countryCodeSelected
                            ),
                            phoneHintText = getPhoneHintText(
                                    userInfo.countryCode,
                                    currentState.countryCodeSelected
                            ),
                            phoneErrorMsg = getPhoneErrorMsg()
                    )
                }
            }
        }
    }

    fun setCountrySelection(countryCode: String, countryName: String, regionCode: String) {
        countrySelection.value = countryCode
        updateState {
            copy(
                    countryCode = countryCode,
                    countryNameSelected = countryName,
                    countryCodeSelected = "+$regionCode",
                    dialingCountryCodeSelected = countryCode,
                    emailHintText = getEmailHintText(countryCode, "+$regionCode"),
                    phoneHintText = getPhoneHintText(countryCode, "+$regionCode"),
                    phoneErrorMsg = getPhoneErrorMsg(),
            )
        }
    }

    private fun agreedCoreRequiredConsent() =
            when {
                isKRCompliance -> kRConsentProvider?.isAgreeAllRequiredConsent()
                isVNCompliance -> vNConsentProvider?.isCoreRequiredConsentSelected()
                isCNCompliance -> cnConsentProvider?.isCoreRequiredConsentSelected()
                else -> false
            }

    private fun areInputsValid() = phoneOrEmailValid() &&
            currentState.firstNameErrorMsg == null &&
            currentState.firstName.isNotBlank() &&
            currentState.lastNameErrorMsg == null &&
            currentState.lastName.isNotBlank() &&
            currentState.zipCodeErrorMsg == null &&
            currentState.confirmPasswordErrorMsg == null &&
            currentState.confirmPassword.isNotBlank() &&
            currentState.isValidPassword &&
            currentState.isValidCountrySelection &&
            isCnConsentSubmitReady()

    private fun phoneOrEmailValid() = if (isChineseRegionUser()) {
        currentState.phoneErrorMsg == null &&
                currentState.mobile.isNotBlank() &&
                currentState.emailErrorMsg == null
    } else {
        currentState.emailErrorMsg == null &&
                currentState.email.isNotBlank()
    }

    private fun isCnConsentSubmitReady(): Boolean =
            if (isCNCompliance) {
                cnConsentProvider?.isCoreRequiredConsentSelected() == true
            } else {
                true
            }

    private fun validateCountryCode(countryCode: String): Boolean = countryCode.isNotEmpty()

    private fun handleCountrySelectionChanged() {
        viewModelScope.launch {
            countrySelection.asFlow().distinctUntilChanged()
                    .filter { country ->
                        country.isNullOrBlank().not()
                    }
                    .collect {
                        updateStateForCountrySelection()
                        isFirstTimeLaunch = false
                        commonConsentProvider?.displayTermsAndCondition(isKRCompliance)
                        commonConsentProvider?.californiaNoticeAndFinancialIncentivesButtonText =
                                if (it == Locale.US.country) R.string.JOIN_NOW_CALIFORNIA_NOTICE_FINANCIAL_INCENTIVES else null
                        if (isCNCompliance) {
                            cnConsentProvider?.cnOrVnTermsAndConditionUrl =
                                    cnConsentPrivacyStatementUrl
                            cnConsentProvider?.cnOrVnPrivacyStatementUrl =
                                    getCnPrivacyStatementUrl()
                            cnConsentProvider?.displayConsentText()
                        } else {
                            vNConsentProvider?.cnOrVnTermsAndConditionUrl =
                                    globalTermsAndConditionUrl
                            vNConsentProvider?.cnOrVnPrivacyStatementUrl =
                                    setCnOrVnPrivacyStatementUrl(false)
                            vNConsentProvider?.displayConsentText()
                        }
                        commonConsentProvider?.displayCommonPreferenceText(isAsiaPacificLocal)
                        updateState {
                            copy(consentItemList = currentState.consentItemList diffUtil buildConsentItemList())
                        }
                    }
        }
    }

    private fun updateStateForCountrySelection() {
        val selectedCountryCode = countrySelection.value.orEmpty()
        commonConsentProvider?.updateCommonConsentPrefsPreSelection(selectedCountryCode)
        updateState {
            isKRCompliance = (selectedCountryCode == Locale.KOREA.country)
            isCNCompliance = (selectedCountryCode == Locale.CHINA.country)
            isHMTCompliance = LocaleUtils.isHMTLocale(selectedCountryCode)
            isJPCompliance = (selectedCountryCode == Locale.JAPAN.country) &&
                    !(selectedCountryCode == Locale.JAPAN.country && LocaleUtils.isChineseLocale())
            isVNCompliance = (selectedCountryCode == LocaleUtils.VIETNAM_COUNTRY_CODE)
            isUSLocale = (selectedCountryCode == Locale.US.country)
            showPrivacyRights = (selectedCountryCode == Locale.US.country)
            isAsiaPacificLocal = LocaleUtils.isAsiaPacificLocal(selectedCountryCode)

            sendEvent(JoinDialogEvent.HandleNamePositionEvent(isKRCompliance or isCNCompliance or isHMTCompliance))
            commonConsentProvider?.privacyUrl =
                    if (isKRCompliance) globalTermsAndConditionUrl else dataPrivacyCenterUrl
            copy(

                    countryCode = selectedCountryCode,
                    emailHintText = getEmailHintText(
                            selectedCountryCode,
                            currentState.countryCodeSelected
                    ),
                    phoneHintText = getPhoneHintText(
                            selectedCountryCode,
                            currentState.countryCodeSelected
                    ),
                    phoneErrorMsg = getPhoneErrorMsg(),
                    zipCodeTitle = getZipCodeLabel(selectedCountryCode),
                    zipCodeErrorMsg = if (isFirstTimeLaunch) {
                        getDefaultZipCodeError(selectedCountryCode)
                    } else {
                        (validateZipCode(currentState.zipCode, selectedCountryCode))
                    },
                    isValidCountrySelection = validateCountryCode(selectedCountryCode),
                    zipCodeInputType = if (selectedCountryCode == Locale.US.country) InputType.TYPE_CLASS_NUMBER else INTERNATIONAL_ZIP_CODE,
            )
        }
    }

    private fun handleDialingCountryCodeSelectionChanged(selectedPosition: Int) {
        dialingCountryCodeList.getOrNull(selectedPosition)?.let {
            updateState {
                copy(
                        countryNameSelected = it.description.orEmpty(),
                        countryCodeSelected = "+${it.code}",
                        dialingCountryCodeSelected = it.label.orEmpty(),
                        emailHintText = getEmailHintText(currentState.countryCode, "+${it.code}"),
                        phoneHintText = getPhoneHintText(currentState.countryCode, "+${it.code}"),
                        phoneErrorMsg = getPhoneErrorMsg()
                )
            }
        }
    }

    private fun validateZipCode(zipCode: String, countryCode: String): Int? = when {
        countryCode.contentEquals(Locale.US.country) &&
                (zipCode.length < IntegerConstants.US_ZIP_CODE_LENGTH) -> R.string.EDIT_GUEST_INFO_ZIPCODE_ERROR_TITLE

        countryCode.contentEquals(Locale.CANADA.country) &&
                (zipCode.length < IntegerConstants.CANADA_ZIP_CODE_LENGTH) -> R.string.EDIT_GUEST_INFO_POSTAL_CODE_ERROR_TITLE

        else -> null
    }

    private fun getZipCodeLabel(selectedCountryCode: String): Int = when (selectedCountryCode) {
        Locale.US.country -> R.string.JOIN_NOW_ZIPCODE_TITLE
        Locale.CANADA.country -> R.string.EDIT_GUEST_INFO_POSTAL_CODE_TITLE
        else -> View.NO_ID
    }

    private fun getDefaultZipCodeError(countryCode: String): Int? =
            if (countryCode == Locale.CANADA.country || countryCode == Locale.US.country) {
                R.string.text_empty_string
            } else {
                null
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

    private suspend fun signInPerformViaEAA(rewardsNumber: String) {
        CrashReporter.startTransactionTimerProperty(
                TRANSACTION,
                PROPERTY_TIMER_SIGN_IN_POST_JOIN,
                trackWithTrace = true
        )
        signInRepository.signInUserViaEAA(
                rewardsNumber,
                currentState.password
        ).let {
            CrashReporter.endTransactionTimerProperty(
                    TRANSACTION,
                    PROPERTY_TIMER_SIGN_IN_POST_JOIN
            )
            if (it.isSuccess) {
                analytics.trackJoinSuccess()
                marketingTracker.trackEnrollSuccessPage()
                authManager.rememberUserName(userName = currentState.email)
                onSignInSuccess()
                observeSignInStateChanges()
                it.value()?.let { eaaModel ->
                    authManager.saveEaaSignInInfo(
                            currentState.password,
                            eaaModel
                    )
                }
            } else {
                sendEvent(JoinDialogEvent.ShowErrorEvent(it.getApiError()?.message))
                updateState { copy(isJoinButtonLoading = false) }
                CrashReporter.leaveBreadCrumb(
                        currentClass = JoinDialogViewModel::class.java,
                        methodName = "signInPerformViaEAA",
                        details = "SignInFailed"
                )
                CrashReporter.failTransaction(
                        TRANSACTION,
                        "SignInFailed: ${it.getApiError()?.message}"
                )
                cnOtpUtils.sendCnOtpEvent(CnOtpEvent.RequestFailure(it.getApiError()?.message))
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
        sendEvent(JoinDialogEvent.UpdateSignInStatus)
        CrashReporter.endTransaction(TRANSACTION)
    }

    private fun observeSignInStateChanges() = viewModelScope.launch {
        // if successful user sign-in detected, pass customerId to analytics server and close this dialog
        authManager.customerIdFlow.collect {
            if (it.isNotEmpty()) {
                analytics.trackJoinButtonClick()
                sendEvent(JoinDialogEvent.NavigateToApp)
            }
        }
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
                    JoinDialogEvent.ShowErrorEvent(
                            contentResolver.getString(R.string.FINGERPRINT_ERROR)
                    )
            )
            CrashReporter.leaveBreadCrumb(
                    currentClass = JoinDialogViewModel::class.java,
                    methodName = "setBiometricOptions",
                    details = "FINGERPRINT_ERROR"
            )
            biometricUtil.setEnableBiometric(false)
        }
    }

    /*
     * This function handles join button click based on the biometric switch is enabled/disabled.
     * If Biometric switch is enabled then biometric prompt is displayed for verification
     * else Join api is called.
     */
    fun handleJoinButtonClick() {
        checkIsSubmitReady()
        if (currentState.firstName.isBlank()) {
            firstNameTextWatcher.invoke(
                    currentState.firstName,
                    false,
                    R.string.ENTER_FIRST_NAME_ERROR_TITLE
            )
        }
        if (currentState.lastName.isBlank()) {
            lastNameTextWatcher.invoke(
                    currentState.lastName,
                    false,
                    R.string.ENTER_LAST_NAME_ERROR_TITLE
            )
        }
        zipCodeTextWatcher.invoke(currentState.zipCode)
        mobileTextWatcher.invoke(currentState.mobile)
        emailTextWatcher.invoke(currentState.email)
        passwordTextWatcher.invoke(currentState.password)
        confirmPasswordTextWatcher.invoke(currentState.confirmPassword)
        if (areInputsValid()) {
            if (!biometricUtil.isBiometricHardwareAvailable()) {
                performNameTransliteration()
            } else {
                performBiometricCheck()
            }
        } else {
            cnConsentProvider?.updateConsentStyle()
            updateState {
                copy(consentItemList = currentState.consentItemList diffUtil buildConsentItemList())
            }
            if (isTalkBackTurnedOn) {
                sendEvent(JoinDialogEvent.AccessibilityErrorAnnouncement)
            }
            if (isCNCompliance && cnConsentProvider?.isCoreRequiredConsentSelected() == false) {
                sendEvent(
                        JoinDialogEvent.ShowErrorEvent(
                                contentResolver.getString(R.string.CN_CONSENT_REQUIRED_CONSENTS_TOAST)
                        )
                )
            }
        }
    }

    /**
     * For handling touch id
     */
    fun onEnableTouchIdCheckedChanged(switch: CompoundButton, isChecked: Boolean) {
        analytics.trackToggleFaceID()
        biometricUtil.setEnableBiometric(isChecked)
        enableBiometric(isChecked)
        sendEvent(JoinDialogEvent.UpdateTouchId(isChecked))
    }

    fun onBiometricAuthenticated() {
        performNameTransliteration()
    }

    fun onBiometricCancelled() {
        enableBiometric(false)
        biometricUtil.setEnableBiometric(false)
    }

    /***
     * For providing customer support by call service
     */
    fun onCustomerSupport() {
        sendEvent(JoinDialogEvent.NavigateToDialer(callServicePhone))
    }

    fun onBiometricError() {
        enableBiometric(false)
        sendEvent(
                JoinDialogEvent.ShowErrorEvent(
                        contentResolver.getString(R.string.FINGERPRINT_ERROR)
                )
        )
        CrashReporter.leaveBreadCrumb(
                currentClass = JoinDialogViewModel::class.java,
                methodName = "onBiometricError",
                details = "FINGERPRINT_ERROR"
        )
        biometricUtil.setEnableBiometric(false)
    }

    fun onDismiss() {
        // cancelledTransaction will be recorded if user has dismissed dialog without clicking
        // X button. If the transaction was successful before dismiss, this cancelled transaction
        // will have no effect.
        CrashReporter.cancelledTransaction(
                TRANSACTION,
                mapOf(
                        "PROPERTY_END_REASON" to "UserDismissedDialog"
                )
        )
    }

    private fun enableBiometric(enable: Boolean) =
            updateState {
                copy(
                        isBiometricEnabled = enable
                )
            }

    private fun isChineseRegionUser(
            countryCode: String = currentState.countryCode,
            regionCode: String = currentState.countryCodeSelected
    ): Boolean {
        return isCnMobileAuthEnable && isCnMobileAuthEnrollmentEnable && LocaleUtils.isMainlandChinaLocale() && COUNTRY_CODE_OF_CHINA == countryCode && REGION_CODE_OF_CHINA == regionCode
    }

    private fun getPhoneErrorMsg(mobile: String = currentState.mobile): Int? {
        return if (isChineseRegionUser() && mobile.replace(
                    " ", ""
            ).length != CN_LENGTH_OF_PHONE_NUMBER
        ) {
            R.string.JOIN_NOW_ENTER_CELL_PHONE_NUMBER
        } else {
            null
        }
    }

    private fun getEmailHintText(
            countryCode: String,
            regionCode: String
    ): String = if (isChineseRegionUser(
                countryCode,
                regionCode
        )
    ) {
        contentResolver.getString(R.string.JOIN_NOW_EMAIL_ADDRESS_TITLE_FOR_CHINA)
    } else {
        contentResolver.getString(R.string.JOIN_NOW_EMAILADDRESS_TITLE)
    }

    private fun getPhoneHintText(
            countryCode: String,
            regionCode: String
    ): String = if (isChineseRegionUser(
                countryCode,
                regionCode
        )
    ) {
        contentResolver.getString(R.string.EDIT_PROFILE_MOBILE_PHONE_TITLE)
    } else {
        contentResolver.getString(R.string.JOIN_NOW_PHONENUMBER_TITLE)
    }

    private fun performBiometricCheck() {
        if (biometricUtil.isBiometricEnabled()) {
            if (biometricUtil.isBiometricRegistered()) {
                if (biometricUtil.initCipher()) {
                    sendEvent(JoinDialogEvent.NavigateToBiometricDialog)
                } else {
                    enableBiometric(false)
                    sendEvent(
                            JoinDialogEvent.ShowErrorEvent(
                                    contentResolver.getString(R.string.FINGERPRINT_ERROR)
                            )
                    )
                    CrashReporter.leaveBreadCrumb(
                            currentClass = JoinDialogViewModel::class.java,
                            methodName = "performBiometricCheck",
                            details = "FINGERPRINT_ERROR"
                    )
                    biometricUtil.setEnableBiometric(false)
                }

            } else {
                sendEvent(
                        JoinDialogEvent.ShowErrorEvent(
                                contentResolver.getString(R.string.FINGERPRINT_NOT_ENROLLED_ERROR)
                        )
                )
                CrashReporter.leaveBreadCrumb(
                        currentClass = JoinDialogViewModel::class.java,
                        methodName = "performBiometricCheck",
                        details = "FINGERPRINT_NOT_ENROLLED_ERROR"
                )
            }
        } else {
            performNameTransliteration()
        }
    }

    private fun addEnrollStatusBreadCrumb(details: String) {
        CrashReporter.leaveBreadCrumb(JoinDialogViewModel::class.java, "performJoin", details)
    }

    private fun buildConsentItemList(): List<GenericItem> {
        return mutableListOf<GenericItem>().apply {
            // CN or VN Compliance
            when {
                isCNCompliance ->
                    addAll(
                            cnConsentProvider?.buildCoreRequiredConsentItemList(
                                    this@JoinDialogViewModel,
                                    this@JoinDialogViewModel
                            ) ?: emptyList()
                    )

                isHMTCompliance -> Unit
                isVNCompliance ->
                    addAll(
                            vNConsentProvider?.buildCoreRequiredConsentItemList(
                                    this@JoinDialogViewModel,
                                    this@JoinDialogViewModel
                            ) ?: emptyList()
                    )

                isJPCompliance ->
                    addAll(
                            jpConsentProvider?.buildCommonTermsAndConditionItemList(
                                    showPrivacyRights,
                                    this@JoinDialogViewModel
                            ) ?: emptyList()
                    )

                else ->
                    addAll(
                            commonConsentProvider?.buildCommonTermsAndConditionItemList(
                                    showPrivacyRights,
                                    this@JoinDialogViewModel
                            ) ?: emptyList()
                    )
            }

            when {
                isKRCompliance ->
                    addAll(
                            kRConsentProvider?.buildKrConsentItemList(
                                    this@JoinDialogViewModel
                            ) ?: emptyList()
                    )

                isCNCompliance ->
                    addAll(
                            cnConsentProvider?.buildMarketingConsentItemList(
                                    this@JoinDialogViewModel,
                                    this@JoinDialogViewModel,
                            ) ?: emptyList()
                    )

                isHMTCompliance ->
                    addAll(
                            hmtConsentProvider?.buildMarketingConsentItemList(
                                    agreeConsentAction = this@JoinDialogViewModel,
                                    termAndConditionAction = this@JoinDialogViewModel,
                            ) ?: emptyList()
                    )

                else ->
                    addAll(
                            commonConsentProvider?.buildCommonConsentItemList(
                                    isUSLocale,
                                    this@JoinDialogViewModel
                            ) ?: emptyList()
                    )
            }

        }
    }

    private fun fetchDialingCountryCodeList(lookupModel: LookupModel) =
            lookupModel.dataItemList.filter { it.description != null }.map {
                it.copy(code = it.code.filter { c -> c.isDigit() }) // removes the extra + returned by API for +0
            }
}

fun String.refineCnConsentTermsUrl(configModel: ConfigModel): String {
    val uri = toUri()
    val baseUriZh = configModel.baseUrlZh.toUri()
    val chineseLocale = LocaleUtils.isMainlandChinaLocale()
    return when {
        chineseLocale.not() && uri.authority == baseUriZh.authority
            -> uri.buildUpon().encodedAuthority(baseUriZh.authority?.replace(".cn", ""))
                .toString()

        chineseLocale && uri.authority != baseUriZh.authority
            -> uri.buildUpon().encodedAuthority(baseUriZh.authority).toString()

        else -> this
    }
}
