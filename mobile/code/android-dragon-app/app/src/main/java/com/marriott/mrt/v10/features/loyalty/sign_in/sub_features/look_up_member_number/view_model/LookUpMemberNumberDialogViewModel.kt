package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.look_up_member_number.view_model

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asFlow
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppPhoneNumbers
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.lookups.observeLookup
import com.marriott.mrt.v10.core.repositories.member_number.MemberNumberRepository
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.ValidationUtils
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class LookUpMemberNumberDialogViewModel @Inject constructor(
        private val lookupsRepository: LookupsRepository,
        private val memberNumberRepository: MemberNumberRepository,
        private val configRepository: ConfigRepository,
        private val contentResolver: MRTContentResolver,
        private val lookUpMemberNumberAnalytics: LookUpMemberNumberAnalytics,
) : MarriottBaseViewModel<LookUpMemberNumberDialogState, LookUpMemberNumberDialogEvent>(
        lookUpMemberNumberAnalytics
) {

    val countrySelection = MutableLiveData(-1)
    private var countryList = emptyList<DataItem>()
    private var aboutPrivacyUrl: String = ""
    private var helpCenterUrl: String = ""
    private var isSubmitReady: Boolean = false
    private var phoneNumber: String = ""

    init {
        lookUpMemberNumberAnalytics.trackLookUpMemberNumberState()
        handleCountrySelectionChanged()

        viewModelScope.launch {
            lookupsRepository.sortedCountryList.observeLookup().filterSuccessfulValues().collect { lookUpModel ->
                countryList = lookUpModel.dataItemList
                val countryNameList = lookUpModel.dataItemList.mapNotNull { dataItem -> dataItem.description }
                updateState {
                    copy(countryNameList = countryNameList)
                }
                countrySelection.value = countryList.indexOfFirst { it.code == Locale.getDefault().country }
            }
        }
        viewModelScope.launch {
            configRepository.config().collect { configModel ->
                aboutPrivacyUrl = configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_ABOUT_PRIVACY_URL,
                        contentResolver = contentResolver
                )
                helpCenterUrl = configModel.getGenericMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_CONTACT_MEMBER_SUPPORT_URL,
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
                            helpCenterTitle = if (LocaleUtils.isEnglishLocale()) R.string.VISIT_HELP_CENTER_TEXT else R.string.LOGIN_PAGE_CUSTOMER_SUPPORT_BUTTON_TITLE,
                            helpCenterEndImageIcon = if (LocaleUtils.isEnglishLocale()) R.drawable.ic_arrow_right_10 else R.drawable.ic_call_10
                    )
                }
            }
        }
    }

    override fun buildInitialState(): LookUpMemberNumberDialogState {
        return LookUpMemberNumberDialogState()
    }

    fun onBackClicked() = sendEvent(LookUpMemberNumberDialogEvent.NavigateBackEvent)

    fun dismissKeyboard() = sendEvent(LookUpMemberNumberDialogEvent.DismissKeyboard)

    fun onVisitHelpCenterClicked() {
        if (LocaleUtils.isEnglishLocale()) {
            sendEvent(LookUpMemberNumberDialogEvent.NavigateVisitHelpCenterEvent(helpCenterUrl))
        } else {
            sendEvent(LookUpMemberNumberDialogEvent.NavigateToDialerEvent(phoneNumber))
        }

        lookUpMemberNumberAnalytics.trackVisitHelpClick()
    }

    fun onPrivacyStatementClicked() = sendEvent(
            LookUpMemberNumberDialogEvent.NavigatePrivacyStatementEvent(aboutPrivacyUrl)
    )

    val email = fun(email: String) {
        val emailValid = email.validateEmail(true)
        isSubmitReady = emailValid and currentState.firstName.validateFirstName() and currentState.lastName.validateLastName() and validateCountryCode()
        updateState {
            copy(rewardOrEmail = email)
        }

    }

    val firstName = fun(firstName: String) {
        val isFirstNameValid = firstName.validateFirstName(true)
        isSubmitReady = isFirstNameValid and currentState.rewardOrEmail.validateEmail() and currentState.lastName.validateLastName() and validateCountryCode()
        updateState {
            copy(firstName = firstName)
        }
    }

    val lastName = fun(lastName: String) {
        val isLastNameValid = lastName.validateLastName(true)
        isSubmitReady = isLastNameValid and currentState.rewardOrEmail.validateEmail() and currentState.firstName.validateFirstName() and validateCountryCode()
        updateState {
            copy(lastName = lastName)
        }
    }

    fun lookUpMemberNumberPerform() {
        lookUpMemberNumberAnalytics.trackLookUpMemberNumberClick()
        if (isSubmitReady) {
            dismissKeyboard()
            updateState { copy(isSubmitButtonLoading = true) }
            viewModelScope.launch {
                val response = memberNumberRepository.performLookUpMemberNumber(
                        currentState.rewardOrEmail,
                        currentState.firstName,
                        currentState.lastName,
                        getCountryCode()
                )

                if (response.isSuccess) {
                    lookUpMemberNumberAnalytics.trackLookUpMemberNumberSuccess()
                    updateState { copy(isSubmitButtonLoading = false) }
                    sendEvent(
                            LookUpMemberNumberDialogEvent.NavigateToSignIn(
                                    contentResolver.getString(R.string.FORGOT_MEMBER_NUMBER_SUCCESS_TITLE) + " " +
                                            contentResolver.getString(R.string.FORGOT_MEMBER_NUMBER_SUCCESS_MESSAGE, currentState.rewardOrEmail)
                            )
                    )
                } else {
                    lookUpMemberNumberAnalytics.trackLookUpMemberNumberApiError(response.getApiError()?.message)
                    updateState {
                        copy(apiError = response.getApiError()?.message, isSubmitButtonLoading = false)
                    }
                }
            }
        } else {
            validateEmptyFieldsError()
        }
    }

    private fun validateEmptyFieldsError() {
        if (currentState.rewardOrEmail.isEmpty()) {
            email("")
        }

        if (currentState.firstName.isEmpty()) {
            firstName("")
        }

        if (currentState.lastName.isEmpty()) {
            lastName("")
        }
    }

    private fun String.validateEmail(displayError: Boolean = false): Boolean {
        return if (ValidationUtils.isEmailValidFormat(this)) {
            sendEmailErrorMsgEvent(displayError)
            true
        } else {
            sendEmailErrorMsgEvent(displayError, R.string.LOGIN_PAGE_INVALID_USERNAME)
            false
        }
    }

    private fun sendEmailErrorMsgEvent(displayError: Boolean, errorMsg: Int? = null) {
        if (displayError) {
            updateState {
                copy(emailErrorMsg = errorMsg)
            }
        }
    }

    private fun String.validateFirstName(displayError: Boolean = false): Boolean {
        if (this.isEmpty()) {
            sendFirstNameErrorMsg(displayError, R.string.ENTER_FIRST_NAME_ERROR_TITLE)
        } else if (!ValidationUtils.isInputValid(this, ValidationUtils.REGEX_NAME_VALIDATION)) {
            sendFirstNameErrorMsg(displayError, R.string.INVALID_CHARACTERS_ERROR)
        } else {
            sendFirstNameErrorMsg(displayError)
            return true
        }
        return false
    }

    private fun sendFirstNameErrorMsg(displayError: Boolean, errorMsg: Int? = null) {
        if (displayError) {
            updateState {
                copy(firstNameErrorMsg = errorMsg)
            }
        }
    }

    private fun String.validateLastName(displayError: Boolean = false): Boolean {
        if (this.isEmpty()) {
            sendLastNameErrorMsg(displayError, R.string.ENTER_LAST_NAME_ERROR_TITLE)
        } else if (!ValidationUtils.isInputValid(this, ValidationUtils.REGEX_NAME_VALIDATION)) {
            sendLastNameErrorMsg(displayError, R.string.INVALID_CHARACTERS_ERROR)
        } else {
            sendLastNameErrorMsg(displayError)
            return true
        }
        return false
    }

    private fun sendLastNameErrorMsg(displayError: Boolean, errorMsg: Int? = null) {
        if (displayError) {
            updateState {
                copy(lastNameErrorMsg = errorMsg)
            }
        }
    }

    private fun validateCountryCode(): Boolean = countrySelection.value?.let { countryList.getOrNull(it) != null }
            ?: false

    private fun getCountryCode(): String = countrySelection.value?.let { countryList.getOrNull(it)?.code }
            ?: ""

    private fun handleCountrySelectionChanged() {
        viewModelScope.launch {
            countrySelection.asFlow().distinctUntilChanged()
                    .filter { it > -1 } // don't allow empty state
                    .collect {
                        isSubmitReady = currentState.rewardOrEmail.validateEmail() &&
                                currentState.firstName.validateFirstName() &&
                                currentState.lastName.validateLastName() &&
                                validateCountryCode()
                    }
        }
    }

}
