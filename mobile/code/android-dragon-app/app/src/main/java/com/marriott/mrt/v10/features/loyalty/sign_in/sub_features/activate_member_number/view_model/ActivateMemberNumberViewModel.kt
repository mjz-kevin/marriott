package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view_model

import android.text.Html
import androidx.annotation.StringRes
import androidx.lifecycle.viewModelScope
import com.marriott.components.view_extensions.REGEX_NAME_VALIDATION
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.IntegerConstants
import com.marriott.mrt.core.util.StringConstants.CANADA_COUNTRY_CODE
import com.marriott.mrt.core.util.StringConstants.UNITED_STATES_COUNTRY_CODE
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppPhoneNumbers
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.lookups.observeLookup
import com.marriott.mrt.v10.core.repositories.user.AccountActivationReadinessModel
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.LocaleUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.regex.Pattern
import javax.inject.Inject

@HiltViewModel
class ActivateMemberNumberViewModel @Inject constructor(
        private val lookupsRepository: LookupsRepository,
        private val userRepository: UserRepository,
        val contentResolver: MRTContentResolver,
        private val configRepository: ConfigRepository,
        private val activateMemberNumberAnalytics: ActivateMemberNumberAnalytics
) : MarriottBaseViewModel<ActivateMemberNumberDialogState, ActivateMemberNumberDialogEvent>(
        activateMemberNumberAnalytics
) {
    companion object {
        const val ACTIVATION_SOURCE_CODE = "MRIS"
        private const val PROFILE_ALREADY_ACTIVATED_ERROR = "PROFILE_ALREADY_ACTIVATED_ERROR"
    }

    private var visitHelpCenterUrl: String = ""
    private var aboutPrivacyUrl: String = ""
    private var phoneNumber: String = ""

    init {
        viewModelScope.launch {
            lookupsRepository.sortedCountryList.observeLookup().collect { it ->
                when (it) {
                    is LoadingState.Success -> {
                        val countryList = it.value.dataItemList
                        updateState {
                            copy(
                                    countryList = countryList,
                                    selectedCountryIndex = countryList.indexOfFirst { it.code == Locale.getDefault().country },
                                    postalCodeLabel = getZipCodeLabel(Locale.getDefault().country),
                                    countryErrorMsg = null
                            )
                        }
                    }

                    is LoadingState.Error -> {
                        updateState {
                            copy(
                                    countryErrorMsg = R.string.COUNTRY_REGION_ERROR
                            )
                        }
                    }

                    is LoadingState.Loading -> {
                        //Do Nothing
                    }
                }
            }
        }
        viewModelScope.launch {
            configRepository.config().collect { configModel ->
                visitHelpCenterUrl = configModel.getGenericMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_CONTACT_MEMBER_SUPPORT_URL,
                        contentResolver = contentResolver
                )
                aboutPrivacyUrl = configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_ABOUT_PRIVACY_URL,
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

    override fun buildInitialState(): ActivateMemberNumberDialogState {
        return ActivateMemberNumberDialogState()
    }

    fun onBackClicked() = sendEvent(ActivateMemberNumberDialogEvent.NavigateBackEvent)

    fun onInfoClicked() = sendEvent(ActivateMemberNumberDialogEvent.OpenTooltipEvent)

    fun onVisitHelpCenterClicked() = if (LocaleUtils.isEnglishLocale()) {
        sendEvent(ActivateMemberNumberDialogEvent.NavigateToWebviewActivity(visitHelpCenterUrl))
    } else {
        sendEvent(ActivateMemberNumberDialogEvent.NavigateToDialer(phoneNumber))
    }

    /***
     * For providing customer support by call service
     */
    fun onCustomerSupport() {
        sendEvent(ActivateMemberNumberDialogEvent.NavigateToDialer(phoneNumber))
    }

    fun onDataPrivacyCenterClicked() =
            sendEvent(ActivateMemberNumberDialogEvent.NavigateToWebviewActivity(aboutPrivacyUrl))

    fun onMemberNumberChanged(memberNumber: String) {
        updateState {
            copy(
                    memberNumberErrorMsg = if (memberNumber.isEmpty()) R.string.MEMBER_NUMBER_ERROR else null,
                    memberNumber = memberNumber,
                    activateMemberNumberApiError = null
            )
        }
    }

    fun onFirstNameChanged(firstName: String) {
        updateState {
            copy(
                    firstNameErrorMsg = nameErrorResource(firstName, R.string.ENTER_FIRST_NAME_ERROR_TITLE),
                    firstName = firstName,
                    activateMemberNumberApiError = null
            )
        }
    }

    fun onLastNameChanged(lastName: String) {
        updateState {
            copy(
                    lastNameErrorMsg = nameErrorResource(lastName, R.string.ENTER_LAST_NAME_ERROR_TITLE),
                    lastName = lastName,
                    activateMemberNumberApiError = null
            )
        }
    }

    fun onCountrySelected(index: Int, name: String) {
        updateState {
            val countryCode = this.countryList.getOrNull(index)?.code
            val zipCodeErrorMsg = validateZipCode(countryCode, "")
            copy(
                    selectedCountryIndex = index,
                    postalCodeLabel = getZipCodeLabel(countryCode),
                    countryErrorMsg = null,
                    zipCode = null,
                    zipCodeErrorMsg = zipCodeErrorMsg,
                    activateMemberNumberApiError = null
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

    fun onPostalCodeChanged(zipCode: String) {
        updateState {
            val countryCode = this.selectedCountryIndex?.let { this.countryList.getOrNull(it)?.code }
            val zipCodeErrorMsg = validateZipCode(countryCode, zipCode)
            copy(
                    zipCode = zipCode,
                    zipCodeErrorMsg = zipCodeErrorMsg,
                    activateMemberNumberApiError = null
            )
        }
    }

    fun onContinueClicked() {
        if (currentState.isContinueButtonLoading) return
        if (!isInputValid()) {
            validateEmptyFields()
            return
        }
        updateState {
            copy(
                activateMemberNumberApiError = null,
                isContinueButtonLoading = true,
            )
        }
        viewModelScope.launch {
            userRepository.fetchCustomerActivationReadiness(
                    ACTIVATION_SOURCE_CODE,
                    currentState.selectedCountryCode ?: "",
                    currentState.firstName?: "",
                    currentState.zipCode ?: "",
                    currentState.lastName?: "",
                    currentState.memberNumber ?: ""
            ).let {
                when (it) {
                    is LoadingState.Loading -> {
                        // Loading is already shown before the request starts
                    }

                    is LoadingState.Success -> {
                        updateState {
                            copy(isContinueButtonLoading = false)
                        }
                        //Handle success. Navigate to next screen
                        sendEvent(
                                ActivateMemberNumberDialogEvent.NavigateToCustomerActivation(
                                        it.value.email.getOrDefault().lowercase(
                                                Locale.ROOT
                                        ),
                                        it.value.phone.getOrDefault()
                                )
                        )

                    }

                    is LoadingState.Error -> {
                        showLoadingError(it)
                    }
                }
            }
        }
    }

    private fun showLoadingError(loadingState: LoadingState.Error<AccountActivationReadinessModel>) {
        val isProfileAlreadyActivatedError = PROFILE_ALREADY_ACTIVATED_ERROR == loadingState.error?.code
        if (isProfileAlreadyActivatedError) {
            sendActivateMemberNumberDialogEvent()
        }
        updateState {
            copy(
                    isContinueButtonLoading = false,
                    activateMemberNumberApiError = if (!isProfileAlreadyActivatedError && loadingState.error?.message != null) {
                        Html.fromHtml(
                                loadingState.error?.message,
                                Html.FROM_HTML_MODE_COMPACT
                        ).toString()
                    } else {
                        null
                    }
            )
        }
    }

    private fun sendActivateMemberNumberDialogEvent() {
        sendEvent(
            ActivateMemberNumberDialogEvent.NavigateToProfileAlreadyActivatedErrorDialog(currentState.memberNumber ?: "")
        )
    }

    private fun isInputValid(): Boolean {
        return currentState.memberNumber.isNullOrEmpty().not() && currentState.memberNumberErrorMsg == null &&
                currentState.firstName.isNullOrEmpty().not() && currentState.firstNameErrorMsg == null &&
                currentState.lastName.isNullOrEmpty().not() && currentState.lastNameErrorMsg == null &&
                currentState.selectedCountryIndex != null && currentState.countryErrorMsg == null &&
                (currentState.postalCodeLabel == null || currentState.zipCode.isNullOrEmpty().not()) &&
        currentState.zipCodeErrorMsg == null
    }

    private fun validateEmptyFields() {
        if (currentState.memberNumber.isNullOrEmpty()) {
            updateState {
                copy(memberNumberErrorMsg = R.string.MEMBER_NUMBER_ERROR)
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

        if (currentState.zipCode.isNullOrEmpty()) {
            onPostalCodeChanged("")
        }
    }

    private fun validateZipCode(selectedCountryCode: String?, zipCode: String): Int? {
        return if (
                (selectedCountryCode == UNITED_STATES_COUNTRY_CODE && zipCode.length < IntegerConstants.US_ZIP_CODE_LENGTH) ||
                (selectedCountryCode == CANADA_COUNTRY_CODE && zipCode.length < IntegerConstants.CANADA_ZIP_CODE_LENGTH)
        ) {
            R.string.CREDIT_CARD_POSTAL_CODE_ERROR
        } else {
            null
        }
    }

    private fun getZipCodeLabel(selectedCountryCode: String?): Int? {
        return when (selectedCountryCode) {
            UNITED_STATES_COUNTRY_CODE -> R.string.EDIT_GUEST_INFO_ZIPCODE_TITLE
            CANADA_COUNTRY_CODE -> R.string.EDIT_GUEST_INFO_POSTAL_CODE_TITLE
            else -> null
        }
    }
}
