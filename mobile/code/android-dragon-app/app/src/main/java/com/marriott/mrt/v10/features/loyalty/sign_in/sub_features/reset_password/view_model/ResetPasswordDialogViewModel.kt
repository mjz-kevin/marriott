package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.reset_password.view_model

import android.content.SharedPreferences
import android.util.Patterns
import androidx.annotation.StringRes
import androidx.lifecycle.viewModelScope
import com.marriott.components.view_extensions.REGEX_NAME_VALIDATION
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.isNumeric
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.networking.HttpResponseStatus
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants.RewardsNumberPrefs.Keys.REWARDS_NUMBER
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppPhoneNumbers
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.lookups.observeLookup
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.PhoneUtils.formatChinesePhoneNumber
import com.marriott.mrt.v10.core.util.PhoneUtils.isChinesePhoneNumber
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view_model.ChangePasswordInput
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.regex.Pattern
import javax.inject.Inject
import javax.inject.Named

@HiltViewModel
class ResetPasswordDialogViewModel @Inject constructor(
        private val lookupsRepository: LookupsRepository,
        private val configRepository: ConfigRepository,
        private val userRepository: UserRepository,
        private val contentResolver: MRTContentResolver,
        private val featureFlagRepository: FeatureFlagRepository,
        @param:Named(
                SharedPreferenceConstants.RewardsNumberPrefs.NAME
        ) private val rewardSharedPrefs: SharedPreferences
) : MarriottBaseViewModel<ResetPasswordDialogState, ResetPasswordDialogEvent>() {

    constructor(
            lookupsRepository: LookupsRepository,
            configRepository: ConfigRepository,
            userRepository: UserRepository,
            contentResolver: MRTContentResolver,
            featureFlagRepository: FeatureFlagRepository,
            rewardSharedPrefs: SharedPreferences,
            emailPattern: Pattern
    ): this(lookupsRepository, configRepository, userRepository, contentResolver, featureFlagRepository, rewardSharedPrefs) {
        this.emailPattern = emailPattern
    }

    companion object {
        private const val COUNTRY_CODE_OF_CHINA = "CN"
    }

    private var emailPattern = Patterns.EMAIL_ADDRESS
    private var visitHelpCenterUrl: String = ""
    private var phoneNumber: String = ""
    private var isCnMobileAuthEnable: Boolean =
            FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_FEATURE.defaultValueAsBoolean
    private var isCnMobileAuthResetPasswordEnable: Boolean =
            FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_RESETPASSWORD_FEATURE.defaultValueAsBoolean

    init {
        viewModelScope.launch {
            isCnMobileAuthEnable = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_FEATURE
            )
            isCnMobileAuthResetPasswordEnable = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_RESETPASSWORD_FEATURE
            )
            configRepository.config().collect {
                visitHelpCenterUrl = it.getGenericMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_CONTACT_MEMBER_SUPPORT_URL,
                        contentResolver = contentResolver
                )
                phoneNumber = if (LocaleUtils.isCNLocale()) {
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
                updateState {
                    copy(
                            helpCenterTitle = if (LocaleUtils.isEnglishLocale()) R.string.VISIT_HELP_CENTER_TEXT else R.string.LOGIN_PAGE_CUSTOMER_SUPPORT_BUTTON_TITLE,
                            helpCenterEndImageIcon = if (LocaleUtils.isEnglishLocale()) R.drawable.ic_arrow_right_10 else R.drawable.ic_call_10,
                            userNameHint = getUserNameHint()
                    )
                }
            }
        }

        viewModelScope.launch {
            lookupsRepository.sortedCountryList.observeLookup().filterSuccessfulValues()
                    .collect { lookUpModel ->
                        val countryList = lookUpModel.dataItemList
                        updateState {
                            copy(
                                    countryList = countryList,
                                    selectedCountryIndex = countryList.indexOfFirst { it.code == Locale.getDefault().country }
                            )
                        }
                    }
        }
    }

    override fun buildInitialState(): ResetPasswordDialogState {
        return ResetPasswordDialogState(emptyList())
    }

    fun onBackClicked() = sendEvent(ResetPasswordDialogEvent.NavigateBackEvent)

    fun onVisitHelpCenterClicked() {
        if (LocaleUtils.isEnglishLocale()) {
            sendEvent(ResetPasswordDialogEvent.NavigateVisitHelpCenterEvent(visitHelpCenterUrl))
        } else {
            sendEvent(ResetPasswordDialogEvent.NavigateToDialer(phoneNumber))
        }
    }

    /***
     * For init username from arguments
     */
    fun initUserName(userName: String?) {
        if (userName?.isNotEmpty() == true) {
            onMemberNumberChanged(userName)
        }
    }

    fun onInfoClicked() {
        sendEvent(ResetPasswordDialogEvent.NavigateToMemberNumberLookUp)
    }

    fun onMemberNumberChanged(userName: String) {
        val isValid = userName.isNotEmpty() && emailPattern.matcher(userName)
                .matches() || userName.isNumeric()

        updateState {
            copy(
                    userName = userName,
                    memberNumberErrorMsg = if (isValid) null else R.string.LOGIN_PAGE_INVALID_USERNAME,
                    apiError = null
            )
        }
    }

    fun onFirstNameChanged(firstName: String) {
        updateState {
            copy(
                    firstName = firstName.trimEnd(),
                    firstNameErrorMsg = nameErrorResource(firstName, R.string.ENTER_FIRST_NAME_ERROR_TITLE),
                    apiError = null
            )
        }
    }

    fun onLastNameChanged(lastName: String) {
        updateState {
            copy(
                    lastName = lastName.trimEnd(),
                    lastNameErrorMsg = nameErrorResource(lastName, R.string.ENTER_LAST_NAME_ERROR_TITLE),
                    apiError = null
            )
        }
    }

    private fun nameErrorResource(name: String?, @StringRes emptyErrorStringRes: Int): Int? {
        val pattern = Pattern.compile(REGEX_NAME_VALIDATION, Pattern.CASE_INSENSITIVE)
        return if (name.isNullOrBlank()) {
            emptyErrorStringRes
        } else if (!pattern.matcher(name).matches()) {
            R.string.INVALID_CHARACTERS_ERROR
        } else {
            null
        }
    }

    fun onCountrySelected(index: Int, name: String) {
        updateState {
            copy(
                    selectedCountryIndex = index,
                    apiError = null,
                    userNameHint = getUserNameHint()
            )
        }
    }

    fun onLookUpMemberNumberClicked() {
        sendEvent(ResetPasswordDialogEvent.NavigateToMemberNumberLookUp)
    }

    private fun onUpdateSuccess() = sendEvent(ResetPasswordDialogEvent.SuccessMessageEvent)

    private fun dismissKeyboard() = sendEvent(ResetPasswordDialogEvent.DismissKeyboardEvent)

    fun performResetPassword() {
        if (isInputValid()) {
            dismissKeyboard()

            viewModelScope.launch {
                val userName =
                        if (isChineseRegionUser() && currentState.userName?.isChinesePhoneNumber() == true) {
                            currentState.userName?.formatChinesePhoneNumber()
                        } else {
                            currentState.userName
                        }
                updateState { copy(isSubmitButtonLoading = true) }

                userRepository.resetCustomerPassword(
                        userName ?: "",
                        currentState.firstName ?: "",
                        currentState.lastName ?: "",
                        currentState.selectedCountryCode ?: "",
                        null
                ).let {
                    when (it) {
                        is LoadingState.Loading -> {}

                        is LoadingState.Success -> {
                            updateState {
                                copy(isSubmitButtonLoading = false)
                            }
                            if (isChineseRegionUser() && it.value.phone?.isNotEmpty() == true) {
                                val transactionId = it.value.transactionId.orEmpty()
                                val token = it.value.token.orEmpty()
                                val phone = it.value.phone?.replace("+", "").orEmpty()
                                sendEvent(
                                        ResetPasswordDialogEvent.NavigationToChangePassword(
                                                ChangePasswordInput(
                                                        firstName = currentState.firstName ?: "",
                                                        lastName = currentState.lastName ?: "",
                                                        countryCode = currentState.selectedCountryCode ?: "",
                                                        phone = phone,
                                                        transactionId = transactionId,
                                                        token = token
                                                ),
                                                showViaEmailChangePassword = it.value.isEmailExists == true
                                        )
                                )
                            } else {
                                onUpdateSuccess()
                            }
                            rewardSharedPrefs.edit().putString(REWARDS_NUMBER, userName)
                                    .apply()
                        }

                        is LoadingState.Error -> {
                            onUpdateError(it.error)
                        }
                    }
                }
            }
        } else {
            validateEmptyFields()
        }
    }

    private fun isInputValid(): Boolean {
        return currentState.userName.isNullOrEmpty().not() && currentState.memberNumberErrorMsg == null &&
                currentState.firstName.isNullOrEmpty().not() && currentState.firstNameErrorMsg == null &&
                currentState.lastName.isNullOrEmpty().not() && currentState.lastNameErrorMsg == null &&
                currentState.selectedCountryIndex != null
    }

    private fun onUpdateError(
            error: ApiError?
    ) {
        if (isGatedOfferErrorStatus(error?.code)) {
            updateState {
                copy(isSubmitButtonLoading = false)
            }
            sendEvent(ResetPasswordDialogEvent.PhoneNumberUnverifiedEvent)
        } else {
            updateState {
                copy(apiError = error?.message, isSubmitButtonLoading = false)
            }
        }
    }

    private fun isGatedOfferErrorStatus(code: String?): Boolean =
            isChineseRegionUser() && code == HttpResponseStatus.ERROR_UNPROCESSABLE_REQUEST.toString()

    private fun isChineseRegionUser(): Boolean {
        return isCnMobileAuthEnable && isCnMobileAuthResetPasswordEnable && LocaleUtils.isMainlandChinaLocale() && COUNTRY_CODE_OF_CHINA == currentState.selectedCountryCode
    }

    private fun getUserNameHint(): String {
        return contentResolver.getString(R.string.FORGOT_PASSWORD_EMAIL_PHONE_OR_REWARDS_NUMBER)
    }

    private fun validateEmptyFields() {
        if (currentState.userName.isNullOrEmpty()) {
            updateState {
                copy(memberNumberErrorMsg = R.string.LOGIN_PAGE_INVALID_USERNAME)
            }
        }
        if (currentState.firstName.isNullOrEmpty()) {
            updateState {
                copy(firstNameErrorMsg = R.string.ENTER_FIRST_NAME_ERROR_TITLE)
            }
        }
        if (currentState.lastName.isNullOrEmpty()) {
            updateState {
                copy(lastNameErrorMsg = R.string.ENTER_LAST_NAME_ERROR_TITLE)
            }
        }
    }
}
