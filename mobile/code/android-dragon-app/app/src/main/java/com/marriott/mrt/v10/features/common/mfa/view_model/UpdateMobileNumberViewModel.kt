package com.marriott.mrt.v10.features.common.mfa.view_model

import android.telephony.PhoneNumberUtils
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.MFAOptInScreen.PROPERTY_TIMER_UPDATE_MOBILE_NUM
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.MFAOptInScreen.TRANSACTION
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.lookups.observeLookup
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class UpdateMobileNumberViewModel @Inject constructor(
        private val lookupsRepository: LookupsRepository,
        private val userRepository: UserRepository,
        updateMobileAnalytics: UpdateMobileAnalytics,
        private val mrtContentResolver: MRTContentResolver,
        private val authManager: AuthManager
) : MarriottBaseViewModel<UpdateMobileNumberState, UpdateMobileNumberEvent>(updateMobileAnalytics) {

    private var dialingCountryCodeList = emptyList<DataItem>()
    val countrySelection = MutableLiveData(-1)
    private var countryList = emptyList<DataItem>()
    private var shouldUpdateAuthPref: Boolean = false
    private var isMFAEnabled: Boolean = false

    companion object {
        const val PHONE_TYPE = "MT"
    }

    override fun buildInitialState(): UpdateMobileNumberState = UpdateMobileNumberState()

    init {
        viewModelScope.launch {
            dialingCountryCodeList =
                    lookupsRepository.countryDialingCode.observeLookup().filterSuccessfulValues()
                            .first().dataItemList.filter { it.description != null }.map {
                                it.copy(code = it.code.filter { c -> c.isDigit() }) // removes the extra + returned by API for +0
                            }

            handleDialingCountryCodeSelectionChanged(
                    dialingCountryCodeList.indexOfFirst { it.label == Locale.getDefault().country }
            )

            updateState {
                copy(countryCodeOptions = dialingCountryCodeList.map { "${it.description} (+${it.code})" })
            }
        }

        viewModelScope.launch {
            countryList =
                    lookupsRepository.sortedCountryList.observeLookup().filterSuccessfulValues()
                            .first().dataItemList
            countrySelection.value =
                    countryList.indexOfFirst { it.code == Locale.getDefault().country }
            updateState {
                copy(
                        countryNameList = countryList.mapNotNull { dataItem -> dataItem.description },
                        countryCode = getCountryCode()
                )
            }
        }
    }

    val mobileTextWatcher = fun(mobile: String) {
        updateState {
            copy(
                    phoneNumberErrorMsg = if (mobile.isBlank()) {
                        R.string.EDIT_GUEST_INFO_PHONE_ERROR_TITLE
                    } else {
                        null
                    },
                    mobilePhoneNumber = mobile
            )
        }
    }

    fun onCloseClicked() {
        navigateOnCloseEvent(true)
    }

    fun handleDialingCountryCodeSelectionChanged(selectedPosition: Int) {
        dialingCountryCodeList.getOrNull(selectedPosition)?.let {
            updateState {
                copy(
                        countryCodeSelected = "+${it.code}",
                        dialingCountryCodeSelected = it.label.orEmpty()
                )
            }
        }
    }

    fun openDialingCodeDropDown() {
        sendEvent(UpdateMobileNumberEvent.ShowDialingCode(currentState.countryCodeOptions))
    }

    /**
     * Rechecks the validity of all inputs and updates viewState if the validity has changed.
     */
    fun checkInputValidity() {
        if (currentState.areInputsValid != areInputsValid()) {
            updateState { copy(areInputsValid = areInputsValid()) }
        }
    }

    fun handleSubmitButtonClick() {
        mobileTextWatcher.invoke(currentState.mobilePhoneNumber)
        if (areInputsValid()) {
            updateState {
                copy(isDoneButtonLoading = true)
            }
            continueUpdateMobileNumber()
        }
    }

    /**
     * Start the Embrace transaction
     */
    fun startEmbraceTransaction() {
        CrashReporter.startTransaction(TRANSACTION)
    }

    fun endEmbraceTransaction() {
        CrashReporter.endTransaction(TRANSACTION)
    }

    /**
     * Function to continue updating user phone number once we get true from otp verification
     */
    private fun continueUpdateMobileNumber() {
        viewModelScope.launch {
            userRepository.updateUserPhoneNumber(
                    countryCode = currentState.dialingCountryCodeSelected,
                    phoneNumber = PhoneNumberUtils.normalizeNumber(currentState.mobilePhoneNumber),
                    phoneType = PHONE_TYPE
            ).addTransactionTimerProperty(TRANSACTION, PROPERTY_TIMER_UPDATE_MOBILE_NUM).filterTerminalValues()
                    .first().let { loadingState ->
                        when {
                            loadingState.isError -> {
                                updateState {
                                    copy(isDoneButtonLoading = false)
                                }
                                val error = loadingState.getApiError()
                                CrashReporter.logFailureBreadCrumb(
                                        currentClass = UpdateMobileNumberViewModel::class.java,
                                        methodName = "continueUpdateMobileNumber",
                                        errorMessage = "Error Updating PhoneNumber",
                                        apiError = error
                                )
                                CrashReporter.failTransaction(TRANSACTION)
                                sendEvent(UpdateMobileNumberEvent.ShowErrorEvent(error?.message))
                            }

                            loadingState.isSuccess -> {
                                updateState {
                                    copy(isDoneButtonLoading = false)
                                }
                                navigateOnCloseEvent(false)
                            }
                        }
                    }
        }
    }

    fun setArgs(shouldUpdateAuthPref: Boolean, isMFAEnabled: Boolean) {
        this.shouldUpdateAuthPref = shouldUpdateAuthPref
        this.isMFAEnabled = isMFAEnabled
    }

    /**
     * While SignIn, If MFA is enabled and Update Mobile number is done, customerId should be set
     * only while exiting the UpdateMobileNumber screen.
     */
    private fun navigateOnCloseEvent(isUserClicked: Boolean) {
        viewModelScope.launch {
            with(authManager) {
                if (customerId.isNullOrEmpty()) {
                    // We want to update customer ID if MFA and Update Mobile Number is complete
                    // When we update customer ID, temp customer ID should be reset.
                    authManager.apply {
                        setCustomerId(authManager.tempCustomerId)
                        tempCustomerId = ""
                        isFirstSignIn = false
                    }
                } else {
                    authManager.postSignInStatus(AuthStatus.UserSignedInSuccess)
                }
            }
            if (isUserClicked) {
                CrashReporter.cancelledTransaction(TRANSACTION)
            }
            sendEvent(UpdateMobileNumberEvent.NavigateCloseEvent(getConfirmationMessage()))

        }

    }

    private fun getConfirmationMessage(): String {
        var successMessage = ""
        if (currentState.mobilePhoneNumber.isNotEmpty()) {
            successMessage = mrtContentResolver.getString(R.string.MFA_ADD_MOBILE_NUMBER_CONFIRMATION) + " "
        }
        if (shouldUpdateAuthPref) {
            successMessage += if (isMFAEnabled) {
                mrtContentResolver.getString(R.string.MFA_TWO_STEP_VERIFICATION_TURNED_ON)
            } else {
                mrtContentResolver.getString(R.string.MFA_TWO_STEP_VERIFICATION_TURNED_OFF)
            }
        }
        return successMessage
    }

    private fun areInputsValid() =
            currentState.phoneNumberErrorMsg == null

    private fun getCountryCode(): String {
        if (countrySelection.value.getOrDefault() > 0 && countryList.size > countrySelection.value.getOrDefault()) {
            return countrySelection.value?.let { countryList[it].code }.orEmpty()
        }
        return countryList.firstOrNull()?.code.getOrDefault()
    }
}
