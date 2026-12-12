package com.marriott.mrt.v10.features.booking.sub_features.guest_info.view_model

import android.text.InputType
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asFlow
import androidx.lifecycle.viewModelScope
import com.marriott.components.view_extensions.INTERNATIONAL_ZIP_CODE
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.proceedOnSuccess
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.extensions.toNumericDigitsOnly
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPhoneModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.persistence.models.user.primaryOrFirst
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.guest.GuestRepository
import com.marriott.mrt.v10.core.repositories.guest.TemporaryGuestInfo
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.lookups.observeLookup
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.ValidationUtils
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class GuestInfoViewModel @Inject constructor(
    userRepository: UserRepository,
    private val lookupsRepository: LookupsRepository,
    private val bookingRepository: BookingRepository,
    private val guestRepository: GuestRepository,
    private val contentResolver: MRTContentResolver,
    authManager: AuthManager
) : MarriottBaseComposeViewModel<GuestInfoState, GuestInfoEvents, GuestInfoIntent>() {

    companion object {
        // API throws non-specific error if <7 characters passed in for required phone number input
        private const val PHONE_NUMBER_MIN_LENGTH = 7
        private const val ZIP_CODE_LENGTH_USA = 5
        private const val ZIP_CODE_LENGTH_CANADA = 6
        private val TAG by lazy { GuestInfoViewModel::class.simpleName }
    }

    private val userInfoModel = userRepository.userInfo.observeUser().filterTerminalValues()
    private val rewardsInfoModel = userRepository.rewards.observeUser().filterTerminalValues()
    private var statePositionToBeUpdated: String? = null
    private val isAuthenticated = authManager.customerIdOrEmpty.isNotEmpty()

    //For filling the dropdowns
    private val addressTypeModelCall: Deferred<LoadingState<LookupModel>> = viewModelScope.async {
        lookupsRepository.addressTypes.observeLookup().filterTerminalValues().first()
    }
    private val stateListModelCall: Deferred<LookupModel?> = viewModelScope.async {
        lookupsRepository.countryRegionList.observeLookup().filterTerminalValues().first().let {
            if (it.isSuccess) {
                it.value()
            } else {
                null
            }
        }
    }

    // used to hookup the correct index when pre-filling the dropdowns
    private var dialingCountryCodeList = emptyList<DataItem>()
    private var stateListCodes: List<String> = emptyList()
    private var addressTypeCodes: List<String> = emptyList()
    private val stateSelection = MutableLiveData("")
    private val countryCodeSelection = MutableLiveData("")

    // for Main Land china app legal requirement https://marriottcloud.atlassian.net/browse/APP-22330
    private val isChinaCustomer = LocaleUtils.isChinaMarketCustomer()

    override fun processIntent(intent: GuestInfoIntent) {
        when (intent) {
            GuestInfoIntent.OnBackClicked -> onBackClicked()
            GuestInfoIntent.OnSaveClicked -> onDoneClicked()
            is GuestInfoIntent.OnEmailChanged -> onEmailChanged(intent.value)
            is GuestInfoIntent.OnAlternateEmailChanged -> onAlternateEmailChanged(intent.value)
            is GuestInfoIntent.OnFirstNameChanged -> onFirstNameChanged(intent.value)
            is GuestInfoIntent.OnLastNameChanged -> onLastNameChanged(intent.value)
            is GuestInfoIntent.OnAddressLine1Changed -> onAddressLine1Changed(intent.value)
            is GuestInfoIntent.OnAddressLine2Changed -> onAddressLine2Changed(intent.value)
            is GuestInfoIntent.OnCityChanged -> onCityChanged(intent.value)
            is GuestInfoIntent.OnStateChanged -> onStateChanged(intent.value)
            is GuestInfoIntent.OnPhoneNumberChanged -> onPhoneNumberChanged(intent.value)
            is GuestInfoIntent.OnZipCodeChanged -> onZipCodeChanged(intent.value)
            is GuestInfoIntent.OnCountryDropdownClicked -> onCountryDropdownClicked(intent.isRegionCodeSelect)
            GuestInfoIntent.OnStateDropdownClicked -> onStateDropdownClicked()
            is GuestInfoIntent.OnAddressTypeSelected -> onAddressTypeSelected(intent.index)
        }
    }

    private fun onEmailChanged(email: String?) {
        updateState {
            copy(
                emailAddressErrorMsg = if (
                    currentState.isEmailRequired && !ValidationUtils.isEmailValidFormat(email)
                ) {
                    R.string.EDIT_GUEST_INFO_EMAIL_ERROR_TITLE
                } else {
                    null
                },
                emailAddress = email
            )
        }
        checkInputValidity()
    }

    private fun onAlternateEmailChanged(email: String) {
        updateState {
            copy(
                alternateEmailAddressErrorMsg = if (email.isNotBlank() &&
                    !ValidationUtils.isEmailValidFormat(email)
                ) {
                    R.string.EDIT_GUEST_INFO_EMAIL_ERROR_TITLE
                } else {
                    null
                },
                alternateEmail = email.orNull()
            )
        }
        checkInputValidity()
    }

    private fun onFirstNameChanged(name: String) {
        updateState {
            copy(
                firstNameErrorMsg = when {
                    name.isBlank() -> R.string.EDIT_GUEST_INFO_FIRST_NAME_ERROR_TITLE
                    name.containsSpecialChar() -> R.string.INVALID_CHARACTERS_ERROR
                    else -> null
                },
                firstName = name
            )
        }
        checkInputValidity()
    }

    private fun onLastNameChanged(name: String) {
        updateState {
            copy(
                lastNameErrorMsg = when {
                    name.isBlank() -> R.string.EDIT_GUEST_INFO_LAST_NAME_ERROR_TITLE
                    name.containsSpecialChar() -> R.string.INVALID_CHARACTERS_ERROR
                    else -> null
                },
                lastName = name
            )
        }
        checkInputValidity()
    }

    private fun onAddressLine1Changed(addressLine1: String) {
        updateState {
            copy(
                addressLine1ErrorMsg = if (addressLine1.isBlank() && !isChinaCustomer) {
                    R.string.EDIT_GUEST_INFO_STREET_ADDRESS_ERROR_TITLE
                } else {
                    null
                },
                addressLine1 = addressLine1
            )
        }
        checkInputValidity()
    }

    private fun onAddressLine2Changed(addressLine2: String) {
        updateState { copy(addressLine2 = addressLine2) }
        checkInputValidity()
    }

    private fun onCityChanged(cityName: String) {
        updateState {
            copy(
                cityErrorMsg = if (cityName.isBlank() && !isChinaCustomer) {
                    R.string.EDIT_GUEST_INFO_CITY_ERROR_TITLE
                } else {
                    null
                },
                city = cityName
            )
        }
        checkInputValidity()
    }

    private fun onStateChanged(stateName: String) {
        updateState { copy(stateOrProvince = stateName) }
        checkInputValidity()
    }

    private fun onPhoneNumberChanged(phoneNumber: String) {
        updateState {
            copy(
                phoneNumberErrorMsg = if (phoneNumber.isBlank() || phoneNumber.toNumericDigitsOnly().length < PHONE_NUMBER_MIN_LENGTH) {
                    R.string.EDIT_GUEST_INFO_PHONE_ERROR_TITLE
                } else {
                    null
                },
                phoneNumber = phoneNumber
            )
        }
        checkInputValidity()
    }

    private fun onZipCodeChanged(zipCode: String) {
        val countryCode = currentState.countryCode

        updateState {
            copy(
                zipCodeErrorMsg = when {
                    countryCode == Locale.US.country && zipCode.length < ZIP_CODE_LENGTH_USA -> R.string.EDIT_GUEST_INFO_ZIPCODE_ERROR_TITLE
                    countryCode == Locale.CANADA.country && zipCode.length < ZIP_CODE_LENGTH_CANADA -> R.string.ERROR_ENTER_POSTAL_CODE_LABEL
                    else -> null
                },
                zipCode = zipCode,
                zipCodeHintLabel = codeHintMsg(countryCode)
            )
        }
        checkInputValidity()
    }

    private fun onAddressTypeSelected(index: Int) {
        updateState { copy(addressTypeSelectedIndex = index) }
        checkInputValidity()
    }

    init {
        applyChinaOptionalAddressHintsIfNeeded()
        handleCountryNameSelectionChanged()
        populateGuestInfo()
        initializeDialingCountryCodeSelection()
    }

    override fun buildInitialState(): GuestInfoState = GuestInfoState()

    private fun applyChinaOptionalAddressHintsIfNeeded() {
        if (isChinaCustomer) {
            updateState {
                copy(
                    addressLine1HintLabel = R.string.EDIT_GUEST_INFO_STREET_ADDRESS_OPTIONAL_TITLE,
                    cityHintLabel = R.string.EDIT_GUEST_INFO_CITY_OPTIONAL_TITLE,
                )
            }
        }
    }

    private fun onBackClicked() {
        sendEvent(GuestInfoEvents.NavigateBack)
    }

    /**
     * When Done button is clicked all the values are checked and if it valid then we call the api
     * to generate the guest id
     */
    private fun onDoneClicked() {
        sendEvent(GuestInfoEvents.HideSoftKeyboard)
        revalidateAllInputs()
        validateStateOrProvinceSelector()

        if (!areInputsValid()) {
            updateState { copy(requestAccessibilityErrorFocus = requestAccessibilityErrorFocus + 1) }
            sendEvent(GuestInfoEvents.AccessibilityErrorAnnouncement)
            return
        }

        val temporaryGuestInfo = buildTemporaryGuestInfoObject()
        if (!isInputsAlphaNumeric(temporaryGuestInfo)) {
            sendEvent(
                GuestInfoEvents.DisplayErrorMessage(
                    contentResolver.getString(R.string.EDIT_GUEST_INFO_AlPHA_NUMERIC_ERROR_MESSAGE)
                )
            )
            return
        }

        saveGuestInfo(temporaryGuestInfo)
    }

    private fun revalidateAllInputs() {
        onEmailChanged(currentState.emailAddress)
        onAlternateEmailChanged(currentState.alternateEmail.orEmpty())
        onFirstNameChanged(currentState.firstName.orEmpty())
        onLastNameChanged(currentState.lastName.orEmpty())
        onAddressLine1Changed(currentState.addressLine1.orEmpty())
        onCityChanged(currentState.city.orEmpty())
        onStateChanged(currentState.stateOrProvince.orEmpty())
        onPhoneNumberChanged(currentState.phoneNumber.orEmpty())
        onZipCodeChanged(currentState.zipCode.orEmpty())
    }

    private fun saveGuestInfo(temporaryGuestInfo: TemporaryGuestInfo) {
        viewModelScope.launch {
            updateState { copy(isDoneButtonLoading = true) }
            val bookingModel = bookingRepository.booking().first()

            val response = guestRepository.createGuestInfo(
                guestInfo = temporaryGuestInfo,
                rewardsNumber = currentState.bonvoyNumber,
                bookingModel = bookingModel
            )
            when (response) {
                is LoadingState.Loading -> Unit

                is LoadingState.Success -> {
                    bookingRepository.updateReservation {
                        copy(
                            temporaryGuestInfo = temporaryGuestInfo,
                            guestsId = response.value
                        )
                    }
                    updateState { copy(isDoneButtonLoading = false) }
                    sendEvent(GuestInfoEvents.NavigateBack)
                }

                is LoadingState.Error -> {
                    TLogger.e(TAG, response.error?.message)
                    logInfoGuest(
                        methodName = "onDoneClicked",
                        message = "Create Guest Info failed",
                        apiError = response.getApiError()
                    )
                    updateState { copy(isDoneButtonLoading = false) }
                    sendEvent(
                        GuestInfoEvents.DisplayErrorMessage(
                            response.error?.message.getOrDefault(
                                contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
                            )
                        )
                    )
                }
            }
        }
    }

    /**
     * Rechecks the validity of all inputs and updates viewState if the validity has changed.
     */
    fun checkInputValidity() {
        if (currentState.areInputsValid != areInputsValid()) {
            updateState { copy(areInputsValid = areInputsValid()) }
        }
    }

    /**
     * Called from fragment to set the state selected
     */
    fun setStateSelection(stateCode: String) {
        updateState {
            copy(
                stateOrProvince = stateCode
            )
        }
        stateSelection.value = stateCode
        checkInputValidity()
    }

    /**
     * Called from fragment to set the country/region code selected
     */
    fun setCountrySelection(countryCode: String, countryName: String, regionCode: String) {
        updateState {
            copy(
                country = countryName,
                countryCode = countryCode,
                countryCodeSelected = "+$regionCode",
                dialingCountryCodeSelected = countryCode
            )
        }
        loadStateOrRegion(
            countryCode = countryCode
        )
        updateZipCodeFieldType(countryCode)
        checkInputValidity()
    }

    private fun codeHintMsg(countryCode: String?): Int =
        when (countryCode) {
            Locale.US.country -> {
                R.string.EDIT_GUEST_INFO_ZIPCODE_TITLE
            }

            Locale.CANADA.country -> {
                R.string.EDIT_GUEST_INFO_POSTAL_CODE_TITLE
            }

            else -> {
                R.string.EDIT_GUEST_INFO_ZIPCODE_OPTIONAL_TITLE
            }
        }

    private fun initializeDialingCountryCodeSelection() {
        viewModelScope.launch {
            val lookUpModel = lookupsRepository.countryDialingCode.observeLookup().filterSuccessfulValues().first()

            dialingCountryCodeList = lookUpModel.dataItemList.filter { it.description != null }.map {
                it.copy(code = it.code.filter { c -> c.isDigit() }) // removes the extra + returned by API for +0
            }

            var defaultCountrySelected = dialingCountryCodeList.find { it.label == Locale.getDefault().country }
            if (defaultCountrySelected == null) {
                defaultCountrySelected = dialingCountryCodeList.find { it.label == Locale.US.country }
            }

            // If no country code is available, use the Locale default, or if that is not available, default to the US
            val dialingCountryItem = if (currentState.countryCode.isNullOrEmpty()) {
                dialingCountryCodeList.find { it.label == defaultCountrySelected?.label.orEmpty() }
            } else {
                dialingCountryCodeList.find { it.label == currentState.countryCode }
            }

            val regionCode = dialingCountryItem?.code.orEmpty()
            val dialingCountryCode = dialingCountryItem?.label.orEmpty()

            val country = if (currentState.country.isNullOrEmpty()) {
                dialingCountryItem?.country
            } else {
                currentState.country
            }

            updateState {
                copy(
                    country = country,
                    countryCode = dialingCountryCode,
                    countryCodeSelected = "+$regionCode",
                    dialingCountryCodeSelected = dialingCountryCode,
                    zipCodeHintLabel = codeHintMsg(dialingCountryCode)
                )
            }

            countryCodeSelection.value = currentState.countryCode
        }
    }

    private fun handleCountryNameSelectionChanged() {
        viewModelScope.launch {
            countryCodeSelection.asFlow().distinctUntilChanged()
                .filter(String::isNotEmpty)
                .collect { countryCode ->
                    loadStateOrRegion(
                        countryCode = countryCode
                    )
                    if (currentState.countryCode?.isNotEmpty() == true) {
                        updateState {
                            copy(
                                country = dialingCountryCodeList.find { it.label == countryCode }?.description
                            )
                        }
                    }
                    updateZipCodeFieldType(countryCode)
                }
        }

        viewModelScope.launch {
            stateSelection.asFlow().distinctUntilChanged()
                .filter(String::isNotEmpty)
                .collect {
                    updateState {
                        copy(stateOrProvinceSelectorErrorMsg = null)
                    }
                }
        }
    }

    private fun loadStateOrRegion(countryCode: String) {
        if (isNorthAmerica(countryCode)) {
            viewModelScope.launch {
                stateListModelCall.await()?.let {
                    onStateListLoaded(it)
                }
            }
        } else {
            updateState {
                copy(
                    stateList = emptyList(),
                    stateListNotEmpty = false
                )
            }
        }
    }

    private val onFailureCallback = fun(methodName: String, message: String) {
        logInfoGuest(methodName, message)
        sendEvent(
            GuestInfoEvents.DisplayErrorMessage(
                contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE),
                true
            )
        )
    }

    /**
     * Is inputs alpha numeric checks the input fields to make sure
     * each input contains only Alpha Numeric characters. Current CreateGuestList
     * API does not support non Alpha Numeric characters.
     *
     * email address input fields are omitted since they are checked separately on [onEmailChanged]
     * and [onAlternateEmailChanged]
     *
     * @param temporaryGuestInfo
     * @return Boolean
     */
    private fun isInputsAlphaNumeric(temporaryGuestInfo: TemporaryGuestInfo): Boolean {
        val list: List<String> = listOf(
            temporaryGuestInfo.firstName,
            temporaryGuestInfo.lastName,
            temporaryGuestInfo.addressLine1,
            temporaryGuestInfo.addressLine2.orEmpty(),
            temporaryGuestInfo.city,
            temporaryGuestInfo.stateProvince,
            temporaryGuestInfo.postalCode.orEmpty()
        )

        return ValidationUtils.isInputsLatinScript(list)
    }

    /**
     * If we have the details stored in the Booking Repo, we populate the guest info from there.
     * Otherwise we will call API.
     */
    private fun populateGuestInfo() {
        viewModelScope.launch {
            //Filling the drop downs with data
            addressTypeModelCall.await().proceedOnSuccess(
                onSuccessCallback = {
                    onAddressTypesLoaded(it)
                },
                onFailureCallback = {
                    onFailureCallback(
                        "populateGuestInfo",
                        "Lookup for address type failed to load"
                    )
                }
            )

            //If the guest info is already available in bookingRepo, populate the same from temporaryGuestInfo
            if (bookingRepository.booking().first().reservation.temporaryGuestInfo != null) {
                bookingRepository.booking().first().reservation.temporaryGuestInfo?.let {
                    updateState {
                        copy(
                            isEmailRequired = !isAuthenticated || (isAuthenticated && it.emailAddress.isBlank()),
                            emailAddress = it.emailAddress.orNull(),
                            alternateEmail = it.alternateEmailAddress?.orNull(),
                            isFirstNameRequired = !isAuthenticated || (isAuthenticated && it.firstName.isBlank()),
                            firstName = it.firstName,
                            isLastNameRequired = !isAuthenticated || (isAuthenticated && it.lastName.isBlank()),
                            lastName = it.lastName,
                            phoneNumber = it.phoneNumber,
                            addressLine1 = it.addressLine1,
                            addressLine2 = it.addressLine2,
                            city = it.city,
                            stateOrProvince = it.stateProvince,
                            country = it.country,
                            countryCode = it.countryCode,
                            countryCodeSelected = it.countryCode,
                            zipCode = it.postalCode,
                            zipCodeHintLabel = codeHintMsg(it.countryCode)
                        )
                    }
                    updateDropDownPositions(
                        it.countryCode,
                        it.stateProvince,
                        it.addressTypeCode.orEmpty()
                    )
                }
            } else if (isAuthenticated) {
                viewModelScope.launch {
                    userInfoModel.collect { loadingState ->
                        if (loadingState.isSuccess) {
                            loadingState.value()?.let { onModelChanged(it) }
                        }
                    }
                }
            }
            observeAuthState()
        }
    }

    /**
     * For collecting bonvoy number if the user is already signed in
     */
    private fun observeAuthState() {
        if (isAuthenticated) {
            updateState { copy(isGuest = false) }
            viewModelScope.launch {
                rewardsInfoModel.collect { loadingState ->
                    if (loadingState.isSuccess) {
                        loadingState.value()?.let { onModelChanged(it) }
                    }
                }
            }
        }
    }

    private fun updateAddressTypePosition(addressType: String) {
        val addressTypeIndex = addressTypeCodes.indexOf(addressType)
        if (addressTypeIndex >= 0) {
            updateState { copy(addressTypeSelectedIndex = addressTypeIndex) }
        }
    }

    private fun onModelChanged(model: UserInfoModel) {
        val email = model.emails.primaryOrFirst()?.emailAddress?.orNull()
        updateState {
            copy(
                isEmailRequired = email == null,
                emailAddress = email,
                isFirstNameRequired = model.givenName.isBlank(),
                firstName = model.givenName,
                isLastNameRequired = model.lastName.isBlank(),
                lastName = model.lastName,
                phoneNumber = model.phones.firstFormattedString(),
                addressLine1 = model.addresses.primaryOrFirst()?.addressLine1,
                addressLine2 = model.addresses.primaryOrFirst()?.addressLine2,
                city = model.addresses.primaryOrFirst()?.city,
                stateOrProvince = model.addresses.primaryOrFirst()?.state,
                country = model.addresses.primaryOrFirst()?.country,
                countryCode = model.addresses.primaryOrFirst()?.countryCode,
                zipCode = model.addresses.primaryOrFirst()?.postalCode,
                zipCodeHintLabel = codeHintMsg(model.addresses.primaryOrFirst()?.countryCode)
            )
        }

        updateDropDownPositions(
            countryCode = model.addresses.primaryOrFirst()?.countryCode.orEmpty(),
            state = model.addresses.primaryOrFirst()?.state.orEmpty(),
            addressType = model.addresses.primaryOrFirst()?.addressType?.firstOrNull().toString()
        )
    }

    private fun updateDropDownPositions(countryCode: String, state: String, addressType: String) {
        statePositionToBeUpdated = if (isNorthAmerica(countryCode)) state else null
        updateAddressTypePosition(addressType)
    }

    private fun List<UserPhoneModel>.firstFormattedString(): String? =
        this.firstOrNull()?.phoneNumber

    private fun onAddressTypesLoaded(model: LookupModel) {
        addressTypeCodes = model.dataItemList.map { it.code }
        updateState {
            copy(
                addressTypes = model.dataItemList.map { it.label.toString() },
                addressTypeSelectedIndex = 0,
            )
        }
    }

    private fun onStateListLoaded(lookupModel: LookupModel) {
        val countryCode = currentState.countryCode

        countryCode?.let {
            val filteredStateList = lookupModel.dataItemList.filter {
                it.country.contentEquals(countryCode)
            }
            stateListCodes = filteredStateList.map { it.code }
            val stateList = filteredStateList.mapNotNull(DataItem::description)

            updateState {
                copy(
                    stateList = stateList,
                    stateListNotEmpty = stateList.isNotEmpty(),
                    countryNameSelectionErrorMsg = null
                )
            }
        }

        stateSelection.value = currentState.stateOrProvince.orEmpty()
    }

    private fun onModelChanged(model: UserRewardsModel) {
        updateState { copy(bonvoyNumber = model.rewardsNumber) }
    }

    /**
     * Determines if any errors are present on the relevant input fields.
     */
    private fun areInputsValid() =
        currentState.emailAddressErrorMsg == null &&
            currentState.alternateEmailAddressErrorMsg == null &&
            currentState.firstNameErrorMsg == null &&
            currentState.lastNameErrorMsg == null &&
            currentState.addressLine1ErrorMsg == null &&
            currentState.phoneNumberErrorMsg == null &&
            currentState.countryNameSelectionErrorMsg == null &&
            currentState.cityErrorMsg == null &&
            (
                currentState.stateOrProvinceSelectorErrorMsg == null ||
                    !isNorthAmerica(currentState.countryCode.getOrDefault())
                ) &&
            currentState.zipCodeErrorMsg == null

    private fun validateStateOrProvinceSelector() {
        val countryCode = currentState.countryCode.getOrDefault()

        updateState {
            copy(
                stateOrProvinceSelectorErrorMsg = if (isNorthAmerica(countryCode) &&
                    stateSelection.value?.isEmpty() == true
                ) {
                    R.string.EDIT_GUEST_INFO_STATE_OR_PROVINCE_ERROR_TITLE
                } else {
                    null
                }
            )
        }
    }

    private fun onCountryDropdownClicked(isRegionCodeSelect: Boolean) {
        sendEvent(
            GuestInfoEvents.NavigateToCountryList(
                selectedCountryCode = currentState.countryCode.getOrDefault(),
                isRegionCodeSelect = isRegionCodeSelect,
            )
        )
    }

    private fun onStateDropdownClicked() {
        sendEvent(
            GuestInfoEvents.NavigateToStateList(
                currentState.countryCode.getOrDefault()
            )
        )
    }

    private fun buildTemporaryGuestInfoObject(): TemporaryGuestInfo {
        val countryCode = currentState.countryCode.getOrDefault()

        return TemporaryGuestInfo(
            emailAddress = currentState.emailAddress.orEmpty(),
            firstName = currentState.firstName?.trim().orEmpty(),
            lastName = currentState.lastName?.trim().orEmpty(),
            phoneNumber = currentState.phoneNumber?.replace(Regex("[- ()]"), "").toString(),
            phoneNumberDialCode = currentState.countryCodeSelected,
            phoneNumberCountryCode = currentState.dialingCountryCodeSelected,
            countryCode = countryCode,
            country = currentState.country.getOrDefault(),
            addressLine1 = currentState.addressLine1?.trim().orEmpty(),
            addressLine2 = currentState.addressLine2?.trim().orEmpty(),
            city = currentState.city?.trim().orEmpty(),
            stateProvince = if (isNorthAmerica(countryCode)) {
                stateSelection.value.getOrDefault()
            } else {
                currentState.stateOrProvince?.trim().orEmpty()
            },
            postalCode = currentState.zipCode?.trim().orEmpty(),
            alternateEmailAddress = currentState.alternateEmail?.orNull(),
            addressTypeCode = addressTypeCodes.getOrNull(
                currentState.addressTypeSelectedIndex.zeroOrNegativeToNull().getOrDefault()
            )
        )
    }

    /**
     * Checking if the country selected is US or Canada
     */
    private fun isNorthAmerica(countryCode: String) =
        countryCode == Locale.US.country || countryCode == Locale.CANADA.country

    private fun String.containsSpecialChar() =
        !ValidationUtils.isInputValid(this, ValidationUtils.REGEX_NAME_VALIDATION)

    /**
     * Updates the Zip/Postal Field based on the country selected
     */
    private fun updateZipCodeFieldType(countryCode: String) {
        updateState {
            copy(
                zipCodeHintLabel = codeHintMsg(countryCode),
                zipCodeInputType = if (countryCode == Locale.US.country) {
                    InputType.TYPE_CLASS_NUMBER
                } else {
                    INTERNATIONAL_ZIP_CODE
                }
            )
        }
    }

    /**
     * Submits Booking error breadcrumb as part of an existing transaction to CrashReporter for remote tracking.
     */
    private fun logInfoGuest(
        methodName: String,
        message: String,
        apiError: ApiError? = null,
        shouldTrackApiError: Boolean = true
    ) {
        if (shouldTrackApiError) {
            sendEvent(GuestInfoEvents.TrackApiError(message))
        }
        CrashReporter.logInfo(
            message = message,
            properties = mutableMapOf<String, Any>().apply {
                this["className"] = GuestInfoViewModel::class.java.simpleName
                this["methodName"] = methodName
                this["errorDescription"] = message
                this["isGuest"] = currentState.isGuest
                this["country"] = currentState.country.getOrDefault()
                putAll(CrashReporter.getErrorInfo(error = apiError))
            }
        )
    }
}
