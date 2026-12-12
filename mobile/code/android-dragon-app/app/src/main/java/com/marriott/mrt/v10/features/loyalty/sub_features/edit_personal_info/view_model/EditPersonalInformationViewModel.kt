package com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view_model

import android.content.res.Resources
import android.telephony.PhoneNumberUtils
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asFlow
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ConsumerFeatureTypes
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.aggregateLoadingsCalls
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.ValidationUtils
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.EditMemberProfileScreen
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppPhoneNumbers
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.persistence.models.user.FeaturesByGroupModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.primaryOrFirst
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.lookups.observeLookup
import com.marriott.mrt.v10.core.repositories.user.CustomerFeatureInput
import com.marriott.mrt.v10.core.repositories.user.EditedPersonalInformation
import com.marriott.mrt.v10.core.repositories.user.GQLEditPersonalInformationBuilder.Companion.PHONE_BUSINESS_CODE
import com.marriott.mrt.v10.core.repositories.user.GQLEditPersonalInformationBuilder.Companion.PHONE_CODE_MOBILE
import com.marriott.mrt.v10.core.repositories.user.GQLEditPersonalInformationBuilder.Companion.PHONE_HOME_CODE
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.util.ProfileRefreshEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.util.ProfileRefreshUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view.EditPersonalInformationFragmentArgs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class EditPersonalInformationViewModel @Inject constructor(
        private val userInfoRepository: UserRepository,
        val lookupsRepository: LookupsRepository,
        val configRepository: ConfigRepository,
        private val dateResolver: MRTDateResolver,
        private val contentResolver: MRTContentResolver,
        private val featureFlagRepository: FeatureFlagRepository,
        private val profileRefreshUtils: ProfileRefreshUtils,
        analytics: EditPersonalInformationAnalytics
) : MarriottBaseViewModel<EditPersonalInformationViewState, EditPersonalInformationEvents>(
        analytics
) {

    companion object {
        private const val ZIP_CODE_LENGTH_USA = 5
        private const val ZIP_CODE_LENGTH_CANADA = 6
        private const val GENDER_MALE_CODE = "M"
        private const val GENDER_FEMALE_CODE = "F"
        private const val WEDDING_ANNIVERSARY = "wedding-anniversary"
        private const val SPACE_STRING = " "
        private const val AUSTRALIA_COUNTRY_CODE = "AU"
        private const val MEXICO_COUNTRY_CODE = "MX"
        private const val REGION_CODE_OF_CHINA = "+86"
        private const val CN_LENGTH_OF_PHONE_NUMBER = 11
        const val COUNTRY_CODE_OF_CHINA = "CN"
    }

    private val selectedDateFormat by lazy {
        dateResolver.getDateFormatterWithTimeZone(R.string.DOB_MONTH_DATE_SHORT, timeZone = "UTC")
    }
    private val selectedWeddingDateFormat by lazy {
        dateResolver.getDateFormatterWithTimeZone(R.string.API_DEFAULT_FORMAT, timeZone = "UTC")
    }

    private var dialingCountryCodeList = emptyList<DataItem>()

    var selectedGenderPosition = MutableLiveData(0)
    private val countryCodeSelection = MutableLiveData("")
    private val stateSelection = MutableLiveData("")
    private var visitHelpCenterUrl: String? = null
    private var phoneNumber: String = ""
    private var weddingDate: String? = ""
    private var birthDate: String = ""
    private var gender: Int? = -1
    private var initialEditPersonalInfoData: EditedPersonalInformation? = null
    private var dropdownTitleId = Resources.ID_NULL
    private var shouldTriggerProfileRefresh: Boolean = false
    private var filteredStateList = emptyList<DataItem>()
    private var countryRegionList: List<DataItem>? = null

    val genderArray = contentResolver.getStringArray(R.array.EDIT_PROFILE_GENDER_ARRAY)
            .toCollection(ArrayList())
    private var stateListCodes: List<String> = emptyList()

    private val stateListModelCall: Deferred<LookupModel?> = viewModelScope.async {
        lookupsRepository.countryRegionList.observeLookup().filterTerminalValues().first().let {
            if (it.isSuccess) {
                it.value()
            } else {
                null
            }
        }
    }

    private val countryRegionListLookUpData =
            lookupsRepository.countryRegionList.observeLookup().filterTerminalValues()

    private var isHrtEnabled = FeatureFlagEntry.MRT_HRT_403_HANDLING.defaultValueAsBoolean

    override fun buildInitialState(): EditPersonalInformationViewState =
            EditPersonalInformationViewState()

    /**
     * For handling the postalCode changed
     *
     * For USA, postal code is mandatory and length should be greater
     * than 5 For Canada, postal code is mandatory and length should be
     * greater than 6
     */
    val onZipCodeChanged = fun(zipCode: String) {
        val countryCode = currentState.countryCode

        updateState {
            copy(
                    zipCodeErrorMsg = when {
                        countryCode == Locale.US.country &&
                                zipCode.length < ZIP_CODE_LENGTH_USA -> {
                            R.string.EDIT_GUEST_INFO_ZIPCODE_ERROR_TITLE
                        }

                        countryCode == Locale.CANADA.country && zipCode.length < ZIP_CODE_LENGTH_CANADA -> {
                            R.string.ERROR_ENTER_POSTAL_CODE_LABEL
                        }

                        else -> {
                            null
                        }
                    },
                    zipCode = zipCode,
                    codeMsgType = codeHintMsg(countryCode)
            )
        }
    }

    /**
     * Handling email address changes. Validation is done for the same.
     */
    val onEmailChanged = fun(email: String) {
        updateState {
            copy(
                    userEmailErrorMsg = if (!ValidationUtils.isEmailValidFormat(email)) {
                        R.string.EDIT_GUEST_INFO_EMAIL_ERROR_TITLE
                    } else {
                        null
                    },
                    userEmail = email
            )
        }
    }

    /**
     * Handling confirm email address . Validation is done for the same.
     */
    val onReEnterEmailChanged = fun(email: String) {
        updateState {
            copy(
                    userReEnterEmailErrorMsg = if (currentState.userEmail.contentEquals(
                                email,
                                true
                        ).not()
                    ) {
                        R.string.EDIT_PROFILE_RE_ENTER_EMAIL_ERROR
                    } else {
                        null
                    },
                    userReEnterEmail = email
            )
        }
    }

    val onAddressLine1Changed = fun(addressLine1: String) {
        updateState {
            copy(
                    streetAddressLine1 = addressLine1
            )
        }
    }

    val onAddressLine2Changed = fun(addressLine2: String) {
        updateState {
            copy(
                    streetAddressLine2 = addressLine2
            )
        }
    }

    val onCityChanged = fun(cityName: String) {
        updateState {
            copy(
                    cityErrorMsg = if (cityName.isBlank()) {
                        R.string.EDIT_GUEST_INFO_CITY_ERROR_TITLE
                    } else {
                        null
                    },
                    city = cityName
            )
        }
    }

    /** Handling phone number changes. Its a mandatory field. */
    val onPhoneNumberChanged = fun(phoneNumber: String) {
        updateState {
            copy(
                userPhoneNumber = phoneNumber,
                userPhoneErrorMessage = getPhoneErrorMsg(phoneNumber)
            )
        }
    }

    /** Handling Home phone number changes. Its a mandatory field. */
    val onHomePhoneNumberChanged = fun(phoneNumber: String) {
        updateState {
            copy(
                    userHomePhoneNumber = phoneNumber
            )
        }
    }

    /** Handling phone number changes. Its a mandatory field. */
    val onBusinessPhoneNumberChanged = fun(phoneNumber: String) {
        updateState {
            copy(
                    userBusinessPhoneNumber = phoneNumber
            )
        }
    }

    init {
        handleCountryNameSelectionChanged()
        viewModelScope.launch {
            isHrtEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_HRT_403_HANDLING
            )
            if (isHrtEnabled) {
                CrashReporter.startTransaction(EditMemberProfileScreen.TRANSACTION)
            }
            val userInfoModel =
                    userInfoRepository.userInfo.observeUser().filterSuccessfulValues().first()
            updateCountryRegionList(userInfoModel.addresses.firstOrNull()?.countryCode)

            selectedGenderPosition.value =
                    Gender.byCode(userInfoModel.gender?.code.getOrDefault("")).index

            weddingDate = userInfoModel.featuresByGroup?.ancillaryFeatures?.find {
                it.feature?.code.equals(WEDDING_ANNIVERSARY, true)
            }?.value
            birthDate = userInfoModel.birthday
            gender = selectedGenderPosition.value

            updateState {
                copy(
                        userName = getUserNameByLocal(userInfoModel),
                        streetAddressLine1 = userInfoModel.addresses.firstOrNull()?.addressLine1.getOrDefault(),
                        streetAddressLine2 = userInfoModel.addresses.firstOrNull()?.addressLine2.getOrDefault(),
                        city = userInfoModel.addresses.firstOrNull()?.city,
                        stateCode = userInfoModel.addresses.firstOrNull()?.state,
                        country = userInfoModel.addresses.firstOrNull()?.country,
                        countryCode = userInfoModel.addresses.firstOrNull()?.countryCode,
                        zipCode = userInfoModel.addresses.firstOrNull()?.postalCode.orEmpty(),
                        userEmail = userInfoModel.emails.primaryOrFirst()?.emailAddress.getOrDefault(),
                        userReEnterEmail = userInfoModel.emails.primaryOrFirst()?.emailAddress.getOrDefault(),
                        userPhoneNumber = getPhoneNumberForType(userInfoModel, PHONE_CODE_MOBILE),
                        userHomePhoneNumber = getPhoneNumberForType(userInfoModel, PHONE_HOME_CODE),
                        userBusinessPhoneNumber = getPhoneNumberForType(userInfoModel, PHONE_BUSINESS_CODE),
                        dateOfBirth = userInfoModel.birthday,
                        selectedStateValue = getStateNameForStateCode(
                                userInfoModel.addresses.firstOrNull()?.state.orEmpty()
                        ),
                        stateName = getStateNameForStateCode(
                                userInfoModel.addresses.firstOrNull()?.state.orEmpty()
                        ),
                        codeMsgType = codeHintMsg(
                                userInfoModel.addresses.firstOrNull()?.countryCode
                        ),
                        weddingDate = userInfoModel.featuresByGroup?.ancillaryFeatures?.find {
                            it.feature?.code.equals(WEDDING_ANNIVERSARY, true)
                        }?.value,
                        cancelAndDeleteTitle = R.string.CANCEL_DELETE_ACCOUNT_TITLE,
                        isBirthdayEditable = userInfoModel.birthday.getOrDefault("").isEmpty(),
                        userPhoneHint = getPhoneHintText(userInfoModel.addresses.firstOrNull()?.countryCode.orEmpty())
                )
            }

            val lookUpModel =
                    lookupsRepository.countryDialingCode.observeLookup().filterSuccessfulValues()
                            .first()

            dialingCountryCodeList =
                    lookUpModel.dataItemList.filter { it.description != null }.map {
                        it.copy(code = it.code.filter { c -> c.isDigit() }) // removes the extra + returned by API for +0
                    }

            val dialingCountryItem =
                    dialingCountryCodeList.find { it.label == currentState.countryCode }

            initializeDialingCountryCodeSelection(
                    dialingCountryItem?.code.orEmpty(),
                    dialingCountryItem?.label.orEmpty()
            )

            initializePhoneErrorMsg(
                countryCode = userInfoModel.addresses.firstOrNull()?.countryCode.orEmpty(),
                regionCode = "+${dialingCountryItem?.code.orEmpty()}",
                mobile = getPhoneNumberForType(userInfoModel, PHONE_CODE_MOBILE).getOrDefault()
            )

            //update country name selection
            countryCodeSelection.value = userInfoModel.addresses.firstOrNull()?.countryCode.orEmpty()
            showVerifiedToast()
        }

        viewModelScope.launch {
            val configModel = configRepository.config().first()
            val customerCarePhoneNumber = configModel.getGenericMobileNativeAppPhoneNumbers(
                    key = ConfigModelKeys.KEY_ONE_TIME_PASSWORD_SUPPORT,
                    contentResolver = contentResolver
            )

            updateState {
                copy(
                        headerNoticeText = String.format(
                                contentResolver.getString(
                                        R.string.EDIT_PROFILE_NOTICE_PART_TWO_LABEL_TEXT,
                                        customerCarePhoneNumber
                                )
                        ),
                        customerCarePhoneNumberText = customerCarePhoneNumber
                )
            }
        }

        viewModelScope.launch { configRepository.config().collect(::onModelChanged) }
    }

    private suspend fun updateCountryRegionList(countryCode: String?) {
        countryCode?.let {
            countryRegionList = countryRegionListLookUpData.first()
                    .value()?.dataItemList?.filter { dataItem -> dataItem.country == countryCode }
        }
    }

    private fun getPhoneNumberForType(
            userInfoModel: UserInfoModel,
            phoneType: String
    ) =
            userInfoModel.phones.firstOrNull { userPhoneModel -> userPhoneModel.phoneCode == phoneType }?.phoneNumber

    private fun getStateNameForStateCode(stateCode: String): String {
        var stateName = stateCode
        countryRegionList?.let {
            stateName =
                    countryRegionList?.firstOrNull { state ->
                        state.code == stateCode
                    }?.description.getOrDefault(
                            stateCode
                    )
        }
        return stateName
    }

    fun setArgs(args: EditPersonalInformationFragmentArgs) {
        this.shouldTriggerProfileRefresh = args.shouldTriggerProfileRefresh
    }

    fun onSaveClicked() {
        if (isHrtEnabled) {
            onEditPersonalInformationHrtCall()
        } else {
            onEditPersonalInformationCall()
        }
    }

    private fun showVerifiedToast() {
        if (isHrtEnabled.not()) {
            sendEvent(EditPersonalInformationEvents.ShowVerifiedToastMessage)
        }
    }

    private fun getUserNameByLocal(userInfoModel: UserInfoModel): String {
        val isChinaLocal = LocaleUtils.isChineseLocale()
        return if (isChinaLocal) {
            userInfoModel.getUserLastName() + SPACE_STRING + userInfoModel.getUserFirstName()
        } else {
            userInfoModel.getUserFirstName() + SPACE_STRING + userInfoModel.getUserLastName()
        }.replaceFirstChar {
            if (it.isLowerCase()) {
                it.titlecase(
                        Locale.getDefault()
                )
            } else {
                it.toString()
            }
        }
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

    private fun handleCountryNameSelectionChanged() {
        viewModelScope.launch {
            countryCodeSelection
                    .asFlow()
                    .distinctUntilChanged()
                    .filterNot(String::isNullOrBlank)
                    .collect { countryCode ->
                        loadStateOrRegion(
                                countryCode = countryCode,
                                firstDataInitialize = true
                        )
                        if (currentState.countryCode?.isNotEmpty() == true) {
                            updateState {
                                copy(
                                        country = dialingCountryCodeList.find {
                                            it.label?.equals(countryCode) == true
                                        }?.description
                                )
                            }
                        }
                    }
        }

        viewModelScope.launch {
            stateSelection
                    .asFlow()
                    .distinctUntilChanged()
                    .filterNot(String::isNullOrBlank)
                    .collect {
                        updateState {
                            copy(stateErrorMsg = null)
                        }
                    }
        }
    }

    private fun loadStateOrRegion(countryCode: String, firstDataInitialize: Boolean = false) {
        if (isStateDropdownSupportedCountry(countryCode)) {
            viewModelScope.launch {
                stateListModelCall.await()?.let {
                    onStateListLoaded(it, firstDataInitialize)
                }
            }
        } else {
            if (firstDataInitialize) {
                initialEditPersonalInfoData = buildEditPersonalInformation()
            }
            updateState {
                copy(
                        stateList = emptyList()
                )
            }

        }
        onZipCodeChanged.invoke(currentState.zipCode)
    }

    private fun onStateListLoaded(lookupModel: LookupModel, firstDataInitialize: Boolean) {
        val countryCode = currentState.countryCode

        countryCode?.let {
            filteredStateList = lookupModel.dataItemList.filter {
                it.country.contentEquals(countryCode)
            }
            stateListCodes = filteredStateList.map { it.code }

            updateState {
                copy(
                        stateList = filteredStateList.mapNotNull { it.description }
                )
            }
        }

        stateSelection.value = currentState.stateCode.orEmpty()
        if (firstDataInitialize) {
            initialEditPersonalInfoData = buildEditPersonalInformation()
        }
    }

    /** Checking if the country code is US or Canada */
    private fun isStateDropdownSupportedCountry(countryCode: String) =
            countryCode == Locale.US.country || countryCode == Locale.CANADA.country ||
                    countryCode == AUSTRALIA_COUNTRY_CODE || countryCode == MEXICO_COUNTRY_CODE || countryCode == Locale.CHINA.country

    /** Click listeners for the back click action */
    fun onBackClicked() {
        if (isHrtEnabled) {
            CrashReporter.cancelledTransaction(EditMemberProfileScreen.TRANSACTION)
            if (shouldTriggerProfileRefresh) {
                profileRefreshUtils.sendProfileRefreshEvent(
                        ProfileRefreshEvent.ShowProfileRefreshNudge
                )
            }
        }
        sendEvent(EditPersonalInformationEvents.NavigateBackEvent(hasProfileSaved = false))
    }

    fun onDateOfBirthClicked() {
        sendEvent(EditPersonalInformationEvents.DisplayDatePickerEvent)
    }

    /**Click listeners for displaying Date picker*/
    fun onDateOfWeddingClicked() {
        sendEvent(EditPersonalInformationEvents.DisplayWeddingDate)
    }

    /** Handling state changes */
    val onStateChanged = fun(stateName: String) {
        if (countryRegionList?.isEmpty() == true) {
            updateState {
                copy(
                        stateCode = stateName,
                        stateName = stateName
                )
            }
        }
    }

    private fun validateUserDetails() {
        onEmailChanged.invoke(currentState.userEmail)
        onReEnterEmailChanged.invoke(currentState.userReEnterEmail)
        onAddressLine1Changed.invoke(currentState.streetAddressLine1)
        onAddressLine2Changed.invoke(currentState.streetAddressLine2)
        onCityChanged.invoke(currentState.city.orEmpty())
        onZipCodeChanged.invoke(currentState.zipCode)
        validateStateOrProvinceSelection()
        validateUserPhone()
    }

    private fun onEditPersonalInformationCall() {
        validateUserDetails()
        if (areInputsValid()) {
            viewModelScope.launch {
                updateState {
                    copy(isSaveButtonLoading = true)
                }

                var editPersonalInfoJob: Deferred<LoadingState<Unit>>? = null
                val editPersonalInfoData = buildEditPersonalInformation()
                if (initialEditPersonalInfoData != editPersonalInfoData) {
                    editPersonalInfoJob = async {
                        userInfoRepository.updateEditPersonalInformation(editPersonalInfoData)
                                .filterTerminalValues().first()
                    }
                }

                var editGenderInfoJob: Deferred<LoadingState<Unit>>? = null
                val genderCode = if (selectedGenderPosition.value.getOrDefault() > -1) {
                    Gender.bySelectedId(
                            selectedGenderPosition.value.getOrDefault()
                    )?.code.getOrDefault()
                } else {
                    ""
                }
                if (gender != selectedGenderPosition.value) {
                    editGenderInfoJob = async {
                        userInfoRepository.updateGenderPersonalInformation(
                                genderCode
                        ).filterTerminalValues().first()
                    }
                }

                var birthdayInfoJob: Deferred<LoadingState<Unit>>? = null
                if (birthDate != currentState.dateOfBirth) {
                    birthdayInfoJob = async {
                        val dateOfBirth = currentState.dateOfBirth.getOrDefault()
                        userInfoRepository.updateBirthDayPersonalInformation(
                                dateOfBirth
                        ).filterTerminalValues().first()
                    }
                }

                var weddingDateInfoJob: Deferred<LoadingState<FeaturesByGroupModel>>? = null
                if (weddingDate != currentState.weddingDate) {
                    weddingDateInfoJob = async {
                        val featuresByGroupList = createFeaturesByList()
                        userInfoRepository.updateCustomerFeatures(featuresByGroupList)
                                .filterTerminalValues().first()
                    }
                }
                jobBuilder(
                        editPersonalInfoJob,
                        weddingDateInfoJob,
                        birthdayInfoJob,
                        editGenderInfoJob
                )
            }
        }
    }

    private suspend fun jobBuilder(
            editPersonalInfoJob: Deferred<LoadingState<Unit>>?,
            weddingDateInfoJob: Deferred<LoadingState<FeaturesByGroupModel>>?,
            birthdayInfoJob: Deferred<LoadingState<Unit>>?,
            editGenderInfoJob: Deferred<LoadingState<Unit>>?
    ) {
        val jobList: MutableList<Deferred<LoadingState<Unit>>> = ArrayList()
        editPersonalInfoJob?.let {
            jobList.add(editPersonalInfoJob)
        }
        weddingDateInfoJob?.let {
            jobList.add(weddingDateInfoJob as Deferred<LoadingState<Unit>>)
        }
        birthdayInfoJob?.let {
            jobList.add(birthdayInfoJob)
        }
        editGenderInfoJob?.let {
            jobList.add(editGenderInfoJob)
        }

        jobList
                .awaitAll()
                .aggregateLoadingsCalls(
                        onSuccessCallback = { handleSuccess() },
                        onFailureCallback = { apiError -> handleFailure(apiError) }
                )

    }

    private fun handleFailure(
            apiError: List<ApiError?>
    ) {
        if (isHrtEnabled) {
            apiError.first()?.message?.let {
                sendErrorEvent(apiError)
                CrashReporter.leaveBreadCrumb(
                        EditPersonalInformationViewModel::class.java,
                        "jobBuilder",
                        it
                )
            }
        } else {
            sendErrorEvent(apiError)
        }
        updateState {
            copy(isSaveButtonLoading = false)
        }
    }

    private fun handleSuccess() {
        viewModelScope.launch {
            updateState {
                copy(isSaveButtonLoading = false)
            }
            if (isHrtEnabled) {
                CrashReporter.endTransaction(EditMemberProfileScreen.TRANSACTION)
            }
            profileRefreshUtils.sendProfileRefreshEvent(ProfileRefreshEvent.ProfileRefreshSuccess)
            sendEvent(EditPersonalInformationEvents.NavigateBackEvent(hasProfileSaved = true))
        }
    }

    private fun sendErrorEvent(
            apiError: List<ApiError?>
    ) {
        sendEvent(
                EditPersonalInformationEvents.ShowErrorEvent(
                        apiError.mapNotNull { it?.message }.joinToString(
                                "\n"
                        ) { it }
                )
        )
    }

    private fun onEditPersonalInformationHrtCall() {
        validateUserDetails()
        if (areInputsValid()) {
            viewModelScope.launch {
                updateState {
                    copy(isSaveButtonLoading = true)
                }

                var hrtEditPersonalInfoJob: Deferred<LoadingState<Unit>>? = null
                val editPersonalInfoData = buildEditPersonalInformation()
                if (initialEditPersonalInfoData != editPersonalInfoData) {
                    hrtEditPersonalInfoJob = async {
                        userInfoRepository.updatePersonalContactInformationWithHrt(
                                editPersonalInfoData
                        ).filterTerminalValues().first()
                    }
                }

                var hrtEditGenderInfoJob: Deferred<LoadingState<Unit>>? = null
                val genderCode = if (selectedGenderPosition.value.getOrDefault() > -1) {
                    Gender.bySelectedId(
                            selectedGenderPosition.value.getOrDefault()
                    )?.code.getOrDefault()
                } else {
                    ""
                }
                if (gender != selectedGenderPosition.value) {
                    hrtEditGenderInfoJob = async {
                        userInfoRepository.updateGenderPersonalInformation(
                                genderCode
                        ).filterTerminalValues().first()
                    }
                }

                var birthdayInfoJob: Deferred<LoadingState<Unit>>? = null
                // if currentState.dateOfBirth is not null and is not same as
                // birthDate, go ahead and update
                currentState.dateOfBirth?.takeIf { it != birthDate }?.let {
                    birthdayInfoJob = async {
                        userInfoRepository.updateBirthDayPersonalInformation(
                                it
                        ).filterTerminalValues().first()
                    }
                }

                var weddingDateInfoJob: Deferred<LoadingState<FeaturesByGroupModel>>? = null
                if (weddingDate != currentState.weddingDate) {
                    weddingDateInfoJob = async {
                        val featuresByGroupList = createFeaturesByList()
                        userInfoRepository.updateCustomerFeatures(featuresByGroupList)
                                .filterTerminalValues().first()
                    }
                }
                jobBuilder(
                        hrtEditPersonalInfoJob,
                        weddingDateInfoJob,
                        birthdayInfoJob,
                        hrtEditGenderInfoJob
                )
            }
        }
    }

    /**
     * This method is called from fragment to set the state selected
     */
    fun setStateSelection(stateCode: String, stateName: String) {
        updateState {
            copy(
                    stateCode = stateCode,
                    stateName = stateName
            )
        }
        stateSelection.value = stateCode
    }

    /**
     * This method is called from fragment to set the country/region code selected
     */
    fun setCountrySelection(countryCode: String, countryName: String, regionCode: String) {
        when (dropdownTitleId) {
            R.string.JOIN_NOW_COUNTRY_TITLE -> {
                updateState {
                    copy(
                            country = countryName,
                            countryCode = countryCode,
                            stateName = "",
                            stateCode = "",
                            userPhoneHint = getPhoneHintText(countryCode),
                            userPhoneErrorMessage = getPhoneErrorMsg(countryCode = countryCode)
                    )
                }
                loadStateOrRegion(
                        countryCode = countryCode,
                        firstDataInitialize = false
                )
            }
            R.string.JOIN_NOW_PHONENUMBER_TITLE, R.string.EDIT_PROFILE_MOBILE_PHONE_TITLE -> {
                updateState {
                    copy(
                            countryCodeSelectedText = "+$regionCode",
                            dialingCountryCodeSelectedValue = countryCode,
                            userPhoneErrorMessage = getPhoneErrorMsg(regionCode = "+$regionCode")
                    )
                }
            }
            R.string.EDIT_PROFILE_HOME_PHONE_TITLE_OPTIONAL -> {
                updateState {
                    copy(
                            homeCountryCodeSelectedText = "+$regionCode",
                            dialingHomeCountryCodeSelectedValue = countryCode
                    )
                }

            }
            R.string.EDIT_PROFILE_BUSINESS_PHONE_TITLE_OPTIONAL -> {
                updateState {
                    copy(
                            businessCountryCodeSelectedText = "+$regionCode",
                            dialingBusinessCountryCodeSelectedValue = countryCode
                    )
                }

            }
        }
        //Reset back the dropdownTitleId to avoid unwanted update
        dropdownTitleId = Resources.ID_NULL
        viewModelScope.launch {
            if (isStateDropdownSupportedCountry(countryCode)) {
                updateCountryRegionList(countryCode)
            } else {
                countryRegionList = emptyList()
                stateSelection.value = ""
            }
        }
    }

    /**
     * This method is the onClick listener for State Dropdown click
     */
    fun onStateDropdownClicked(titleId: Int) {
        this.dropdownTitleId = titleId
        sendEvent(
                EditPersonalInformationEvents.NavigateToStateList(
                        currentState.countryCode.orEmpty()
                )
        )
    }

    /**
     * This method is the onClick listener for Country/RegionCode dropdown click
     */
    fun onCountryDropdownClicked(isRegionCodeSelect: Boolean, titleId: Int) {
        this.dropdownTitleId = titleId
        sendEvent(
                EditPersonalInformationEvents.NavigateToCountryList(
                        currentState.countryCode.orEmpty(),
                        isRegionCodeSelect
                )
        )
    }

    private fun initializeDialingCountryCodeSelection(regionCode: String, countryCode: String) {
        updateState {
            copy(
                    countryCodeSelectedText = "+$regionCode",
                    dialingCountryCodeSelectedValue = countryCode,

                    homeCountryCodeSelectedText = "+$regionCode",
                    dialingHomeCountryCodeSelectedValue = countryCode,

                    businessCountryCodeSelectedText = "+$regionCode",
                    dialingBusinessCountryCodeSelectedValue = countryCode

            )
        }
    }
    private fun initializePhoneErrorMsg(countryCode: String, regionCode: String, mobile: String) {
        updateState {
            copy(
                userPhoneErrorMessage = getPhoneErrorMsg(
                    mobile = mobile,
                    countryCode = countryCode,
                    regionCode = regionCode
                )
            )
        }
    }
    private fun validateUserPhone() {
        updateState {
            copy(
                userPhoneErrorMessage = getPhoneErrorMsg()
            )
        }
    }

    private fun validateStateOrProvinceSelection() {
        val countryCode = currentState.countryCode.orEmpty()

        updateState {
            copy(
                    stateErrorMsg = if (isStateDropdownSupportedCountry(
                                countryCode
                        ) && stateSelection.value?.isEmpty() == true
                    ) {
                        R.string.EDIT_PROFILE_STATE_OR_PROVINCE_ERROR_TITLE
                    } else {
                        null
                    }
            )
        }
    }

    private fun buildEditPersonalInformation(): EditedPersonalInformation {
        val countryCode = currentState.countryCode.orEmpty()

        return EditedPersonalInformation(
                userEmail = currentState.userEmail,
                streetAddressLine1 = currentState.streetAddressLine1.trim(),
                streetAddressLine2 = currentState.streetAddressLine2.trim(),
                zipCode = currentState.zipCode.trim(),
                city = currentState.city.getOrDefault().trim(),
                phoneNumber = PhoneNumberUtils.normalizeNumber(
                        currentState.userPhoneNumber.getOrDefault()
                ),
                userPhoneNumberCode = currentState.countryCodeSelectedText,
                userHomePhoneNumber = PhoneNumberUtils.normalizeNumber(
                        currentState.userHomePhoneNumber.getOrDefault()
                ),
                userHomePhoneNumberCode = currentState.homeCountryCodeSelectedText,
                userBusinessPhoneNumber = PhoneNumberUtils.normalizeNumber(
                        currentState.userBusinessPhoneNumber.getOrDefault()
                ),
                userBusinessPhoneNumberCode = currentState.businessCountryCodeSelectedText,
                country = currentState.country.getOrDefault(),
                countryCode = countryCode,
                state = if (isStateDropdownSupportedCountry(countryCode)) {
                    stateSelection.value.orEmpty()
                } else {
                    currentState.stateCode.orEmpty().trim()
                }

        )
    }

    private fun isChineseRegionUser(
        countryCode: String
    ): Boolean = LocaleUtils.isMainlandChinaLocale() && COUNTRY_CODE_OF_CHINA == countryCode

    private fun getPhoneHintText(
        countryCode: String
    ): String = if (isChineseRegionUser(countryCode)) {
        contentResolver.getString(R.string.EDIT_PROFILE_MOBILE_PHONE_TITLE)
    } else {
        contentResolver.getString(R.string.JOIN_NOW_PHONENUMBER_TITLE)
    }

    private fun getPhoneErrorMsg(
        mobile: String = currentState.userPhoneNumber.orEmpty(),
        countryCode: String = currentState.countryCode.orEmpty(),
        regionCode: String = currentState.countryCodeSelectedText
    ): String? {
        val phoneLength = mobile.replace(" ", "").length
        return when {
            !isChineseRegionUser(countryCode) -> null
            regionCode != REGION_CODE_OF_CHINA && phoneLength > 0 -> null
            regionCode != REGION_CODE_OF_CHINA -> contentResolver.getString(
                R.string.EDIT_PROFILE_ENTER_CELL_PHONE_NUMBER
            )
            phoneLength == CN_LENGTH_OF_PHONE_NUMBER -> null
            else -> contentResolver.getString(
                R.string.JOIN_NOW_ENTER_CELL_PHONE_NUMBER
            )
        }
    }

    private fun areInputsValid(): Boolean =
            currentState.userEmailErrorMsg == null &&
                    currentState.userReEnterEmailErrorMsg == null &&
                    currentState.cityErrorMsg == null &&
                    currentState.zipCodeErrorMsg == null &&
                    currentState.stateErrorMsg == null &&
                    currentState.userPhoneErrorMessage == null

    fun setDOB(it: Date) {
        updateState {
            copy(dateOfBirth = selectedDateFormat.format(it))
        }
    }

    fun onDialPhoneNumber(phoneNumber: String) {
        sendEvent(EditPersonalInformationEvents.NavigateToDialer(phoneNumber))
    }

    /** navigate to help center link*/
    fun onVisitHelpCenterClicked() {
        if (LocaleUtils.isEnglishLocale()) {
            visitHelpCenterUrl?.let {
                sendEvent(EditPersonalInformationEvents.NavigateToVisitHelpCenter(it))
            }
        } else {
            sendEvent(EditPersonalInformationEvents.NavigateToDialer(phoneNumber))
        }
    }

    /** navigate to cancel and delete screen */
    fun openCancelAndDelete() {
        sendEvent(EditPersonalInformationEvents.NavigateToRequestToDelete)
    }

    private fun onModelChanged(model: ConfigModel) {
        visitHelpCenterUrl = model.getFullMobileNativeAppLink(
                key = ConfigModelKeys.KEY_CONTACT_MEMBER_SUPPORT_URL,
                contentResolver = contentResolver
        )
        phoneNumber = if (LocaleUtils.isCNLocale()) {
            model.getGenericMobileNativeAppPhoneNumbers(
                    key = ConfigModelKeys.REWARDS_LOGIN_HELP_CN,
                    contentResolver = contentResolver
            )
        } else {
            val currentLocale = ConfigModelKeys.CURRENT_LOCALE + Locale.getDefault().country
            model.getGenericMobileNativeAppPhoneNumbers(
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

    /**
     * Function to  format date into date string
     * and update UI
     */
    fun setWeddingDate(it: Date) {
        updateState {
            copy(weddingDate = selectedWeddingDateFormat.format(it))
        }
    }

    private fun createFeaturesByList(): List<CustomerFeatureInput> {
        return listOf(
                CustomerFeatureInput(
                        code = ConsumerFeatureTypes.WEDDING_ANNIVERSARY.rawValue,
                        value = currentState.weddingDate.toString()
                )
        )

    }

    enum class Gender(val code: String?, val index: Int) {
        MALE(GENDER_MALE_CODE, 1),
        FEMALE(GENDER_FEMALE_CODE, 2),
        OTHER(null, 0);

        companion object {
            private val codeMap = entries.associateBy(Gender::code)
            fun byCode(code: String?): Gender = codeMap[code] ?: OTHER

            private val indexMap = entries.associateBy(Gender::index)
            fun bySelectedId(selectionId: Int) = indexMap[selectionId]
        }
    }
}
