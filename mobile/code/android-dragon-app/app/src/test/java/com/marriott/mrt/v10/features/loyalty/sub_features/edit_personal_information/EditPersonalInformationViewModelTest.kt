package com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_information

import android.telephony.PhoneNumberUtils
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.persistence.models.user.FeatureDetailModel
import com.marriott.mrt.v10.core.persistence.models.user.FeatureModel
import com.marriott.mrt.v10.core.persistence.models.user.FeaturesByGroupModel
import com.marriott.mrt.v10.core.persistence.models.user.UserAddressModel
import com.marriott.mrt.v10.core.persistence.models.user.UserEmailModel
import com.marriott.mrt.v10.core.persistence.models.user.UserGenderModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPhoneModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.util.ProfileRefreshEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.util.ProfileRefreshUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.CONSENT_YES
import com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view.EditPersonalInformationFragmentArgs
import com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view_model.EditPersonalInformationAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view_model.EditPersonalInformationEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view_model.EditPersonalInformationViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view_model.EditPersonalInformationViewState
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkObject
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import org.mockito.kotlin.any
import java.util.Locale

class EditPersonalInformationViewModelTest : MarriottBaseViewModelTest<
        EditPersonalInformationViewState,
        EditPersonalInformationEvents,
        EditPersonalInformationViewModel
        >() {

    private val userInfoRepository: UserRepository = mockk(relaxed = true)
    private val lookupsRepository: LookupsRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val profileRefreshUtils: ProfileRefreshUtils = mockk(relaxed = true)
    private val analytics: EditPersonalInformationAnalytics = mockk(relaxed = true)
    private val userInfoModelState: MRTCustomerModelState<UserInfoModel> = mockk(relaxed = true)

    override fun viewModelProvider() = EditPersonalInformationViewModel(
            userInfoRepository,
            lookupsRepository,
            configRepository,
            dateResolver,
            contentResolver,
            featureFlagRepository,
            profileRefreshUtils,
            analytics
    )

    override fun setup() {
        super.setup()
        mockkStatic(PhoneNumberUtils::class)
        mockkObject(LocaleUtils)
        mockkStatic(ConfigModel::getFullMobileNativeAppLink)
        setUpInitialMocks()
    }

    override fun tearDown() {
        super.tearDown()
        unmockkStatic(PhoneNumberUtils::class)
        unmockkObject(LocaleUtils)
        unmockkStatic(ConfigModel::getFullMobileNativeAppLink)
    }

    @Test
    fun `given viewModel is initialized with countryCode as US and state as Hawaii when phone number is changed then verify codeMsgType = {ZIP Code} and event ShowVerifiedToastMessage should be triggered`() {
        //given
        setupUserPreferencesMocks(countryCode = "US", state = "Hawaii")
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns false
        every { LocaleUtils.isChineseLocale() } returns false

        //when
        setupViewModel()
        viewModel.onPhoneNumberChanged("7777777777")

        //then
        with(currentState) {
            city isEqualTo "Hawaii"
            stateCode isEqualTo "Hawaii"
            countryCode isEqualTo "US"
            codeMsgType isEqualTo R.string.EDIT_GUEST_INFO_ZIPCODE_TITLE
            cancelAndDeleteTitle isEqualTo R.string.CANCEL_DELETE_ACCOUNT_TITLE
        }

        verifyEvent(EditPersonalInformationEvents.ShowVerifiedToastMessage)
    }

    @Test
    fun `given viewModel is initialized when countryCode as IN and state as Bangalore then verify codeMsgType = {Postal Code (Optional)} and event ShowVerifiedToastMessage is triggered`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns false
        every { LocaleUtils.isChineseLocale() } returns false
        setupUserPreferencesMocks(countryCode = "IN", "Bangalore")

        //when
        setupViewModel()
        viewModel.onPhoneNumberChanged("7777777777")

        //then
        with(currentState) {
            stateCode isEqualTo "Bangalore"
            countryCode isEqualTo "IN"
            codeMsgType isEqualTo R.string.EDIT_GUEST_INFO_ZIPCODE_OPTIONAL_TITLE
        }

        verifyEvent(EditPersonalInformationEvents.ShowVerifiedToastMessage)
    }

    @Test
    fun `given viewModel is initialized when countryCode as CA and state as Hawaii then verify codeMsgType = {Postal Code} and event ShowVerifiedToastMessage is triggered`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns false
        every { LocaleUtils.isChineseLocale() } returns false
        setupUserPreferencesMocks(countryCode = "CA", "Ontario")

        //when
        setupViewModel()
        viewModel.onPhoneNumberChanged("7777777777")

        //then
        with(currentState) {
            stateCode isEqualTo "Ontario"
            countryCode isEqualTo "CA"
            codeMsgType isEqualTo R.string.EDIT_GUEST_INFO_POSTAL_CODE_TITLE
        }

        verifyEvent(EditPersonalInformationEvents.ShowVerifiedToastMessage)
    }

    @Test
    fun `given viewModel is initialized when onPhoneNumberChanged is triggered then expect phone number correctly updated on state`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns true
        every { LocaleUtils.isChineseLocale() } returns false
        setupUserPreferencesMocks(countryCode = "US", "Hawaii")

        //when
        setupViewModel()
        viewModel.onPhoneNumberChanged("7777777777")

        //then
        currentState.userPhoneNumber isEqualTo "7777777777"
    }

    @Test
    fun `given viewModel is initialized when isHrtEnabled ={false} then expect NavigateBackEvent for navigating back`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns false
        every { LocaleUtils.isChineseLocale() } returns false
        setupUserPreferencesMocks(countryCode = "US", "Hawaii")
        setupViewModel()

        //when
        viewModel.onBackClicked()

        //then
        verifyEvent(EditPersonalInformationEvents.NavigateBackEvent(hasProfileSaved = false))
    }

    @Test
    fun `given viewModel is initialized and the arg shouldTriggerProfileRefresh is true when isHrtEnabled ={true} then expect ShowProfileRefreshNudge event to show the Profile refresh nudge`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns true
        every { LocaleUtils.isChineseLocale() } returns false

        setupUserPreferencesMocks(countryCode = "US", "Hawaii")
        setupViewModel()
        viewModel.setArgs(EditPersonalInformationFragmentArgs(shouldTriggerProfileRefresh = true))

        viewModel.setArgs(EditPersonalInformationFragmentArgs(true))
        //when
        viewModel.onBackClicked()

        //then

        verify {
            profileRefreshUtils.sendProfileRefreshEvent(
                    ProfileRefreshEvent.ShowProfileRefreshNudge
            )
        }
    }

    @Test
    fun `given viewModel is initialized when onDateOfBirthClicked then expect DisplayDatePickerEvent event to show the DatePickerDialog`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns true
        every { LocaleUtils.isChineseLocale() } returns false
        setupUserPreferencesMocks(countryCode = "US", "Hawaii")
        setupViewModel()

        //when
        viewModel.onDateOfBirthClicked()

        //then
        verifyEvent(
                EditPersonalInformationEvents.DisplayDatePickerEvent
        )
    }

    @Test
    fun `given viewModel is initialized when onDateOfWeddingClicked then expect DisplayWeddingDate event to show the DatePickerDialog for select the Wedding date`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns true
        every { LocaleUtils.isChineseLocale() } returns false
        setupUserPreferencesMocks(countryCode = "US", "Hawaii")
        setupViewModel()

        //when
        viewModel.onDateOfWeddingClicked()

        //then
        verifyEvent(
                EditPersonalInformationEvents.DisplayWeddingDate
        )
    }

    @Test
    fun `given viewModel is initialized when onStateChanged is triggered then expect state correctly updated in currentState`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns true
        every { LocaleUtils.isChineseLocale() } returns false
        setupUserPreferencesMocks(countryCode = "US", "Hawaii")
        setupViewModel()

        //when
        viewModel.onStateChanged("USA")

        //then
        currentState.stateCode isEqualTo "USA"
    }

    @Test
    fun `given viewModel is initialized when setStateSelection triggered then expect state is correctly updated in currentState`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns true
        every { LocaleUtils.isChineseLocale() } returns false
        setupUserPreferencesMocks(countryCode = "US", "Hawaii")
        setupViewModel()

        //when
        viewModel.setStateSelection("MD", "Maryland")

        //then
        currentState.stateCode isEqualTo "MD"
        currentState.stateName isEqualTo "Maryland"
    }

    @Test
    fun `given viewModel is initialized when setCountrySelection  then event is triggered`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns true
        every { LocaleUtils.isChineseLocale() } returns false
        setupUserPreferencesMocks(countryCode = "US", "Hawaii")
        setupViewModel()

        //when
        viewModel.setStateSelection("MD", "Maryland")

        //then
        currentState.stateCode isEqualTo "MD"
        currentState.stateName isEqualTo "Maryland"
    }

    @Test
    fun `given viewModel is initialized when onStateDropdownClicked then expect NavigateToStateList event is triggered`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns true
        every { LocaleUtils.isChineseLocale() } returns false
        setupUserPreferencesMocks(countryCode = "US", "Hawaii")
        setupViewModel()

        //when
        viewModel.onStateDropdownClicked(R.string.EDIT_PROFILE_STATE_TITLE)

        //then
        verifyEvent(
                EditPersonalInformationEvents.NavigateToStateList(
                        "US"
                )
        )
    }

    @Test
    fun `given viewModel is initialized when onCountryDropdownClicked then expect NavigateToCountryList event is triggered`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns true
        every { LocaleUtils.isChineseLocale() } returns false
        setupUserPreferencesMocks(countryCode = "US", "Hawaii")
        setupViewModel()

        //when
        viewModel.onCountryDropdownClicked(false, R.string.JOIN_NOW_COUNTRY_TITLE)

        //then
        verifyEvent(
                EditPersonalInformationEvents.NavigateToCountryList(
                        "US",
                        false
                )
        )
    }

    @Test
    fun `given viewModel is initialized when onCountryDropdownClicked then check state is updated`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns true
        every { LocaleUtils.isChineseLocale() } returns false
        setupUserPreferencesMocks(countryCode = "US", "Hawaii")
        setupViewModel()

        //when
        viewModel.onCountryDropdownClicked(false, R.string.JOIN_NOW_COUNTRY_TITLE)
        viewModel.setCountrySelection(countryCode = "+1", countryName = "USA", regionCode = "USA")

        //then
        currentState.country isEqualTo "USA"
        currentState.countryCode isEqualTo "+1"
    }

    @Test
    fun `given viewModel is initialized when onCountryDropdownClicked = {Mobile Phone (Optional)} then check state is updated`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns true
        every { LocaleUtils.isChineseLocale() } returns false
        setupUserPreferencesMocks(countryCode = "US", "Hawaii")
        setupViewModel()

        //when
        viewModel.onCountryDropdownClicked(false, R.string.JOIN_NOW_PHONENUMBER_TITLE)
        viewModel.setCountrySelection(countryCode = "USA", countryName = "USA", regionCode = "1")

        //then
        currentState.countryCodeSelectedText isEqualTo "+1"
        currentState.dialingCountryCodeSelectedValue isEqualTo "USA"
    }

    @Test
    fun `given viewModel is initialized when onCountryDropdownClicked = {Home Phone (Optional)} then check state is updated`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns true
        every { LocaleUtils.isChineseLocale() } returns false
        setupUserPreferencesMocks(countryCode = "US", "Hawaii")
        setupViewModel()

        //when
        viewModel.onCountryDropdownClicked(false, R.string.EDIT_PROFILE_HOME_PHONE_TITLE_OPTIONAL)
        viewModel.setCountrySelection(countryCode = "USA", countryName = "USA", regionCode = "1")

        //then
        currentState.homeCountryCodeSelectedText isEqualTo "+1"
        currentState.dialingHomeCountryCodeSelectedValue isEqualTo "USA"
    }

    @Test
    fun `given viewModel is initialized when onCountryDropdownClicked = {Business Phone (Optional)} then check state is updated`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns true
        every { LocaleUtils.isChineseLocale() } returns false
        setupUserPreferencesMocks(countryCode = "US", "Hawaii")
        setupViewModel()

        //when
        viewModel.onCountryDropdownClicked(
                false,
                R.string.EDIT_PROFILE_BUSINESS_PHONE_TITLE_OPTIONAL
        )
        viewModel.setCountrySelection(countryCode = "USA", countryName = "USA", regionCode = "1")

        //then
        currentState.businessCountryCodeSelectedText isEqualTo "+1"
        currentState.dialingBusinessCountryCodeSelectedValue isEqualTo "USA"
    }

    @Test
    fun `given viewModel is initialized and local ={english} when onVisitHelpCenterClicked then expect NavigateToVisitHelpCenter event is triggered`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns true
        every { LocaleUtils.isChineseLocale() } returns false
        every { LocaleUtils.isEnglishLocale() } returns true
        setupUserPreferencesMocks(countryCode = "US", "Hawaii")
        setupViewModel()

        //when
        viewModel.onVisitHelpCenterClicked()

        //then
        verifyEvent(
                EditPersonalInformationEvents.NavigateToVisitHelpCenter("https://www.marriott.com")
        )
    }

    @Test
    fun `given viewModel is initialized and local ={cn} when onVisitHelpCenterClicked then expect NavigateToDialer event is triggered`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns true
        every { LocaleUtils.isChineseLocale() } returns true
        every { LocaleUtils.isEnglishLocale() } returns false
        every { LocaleUtils.isCNLocale() } returns true
        setupUserPreferencesMocks(countryCode = "US", "Hawaii")
        setupViewModel()

        //when
        viewModel.onVisitHelpCenterClicked()

        //then
        verifyEvent(EditPersonalInformationEvents.NavigateToDialer("9123456789"))
    }

    @Test
    fun `given viewModel is initialized when openCancelAndDelete is clicked then expect NavigateToRequestToDelete event is triggered`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns true
        every { LocaleUtils.isChineseLocale() } returns true
        every { LocaleUtils.isEnglishLocale() } returns false
        every { LocaleUtils.isCNLocale() } returns true
        setupUserPreferencesMocks(countryCode = "US", "Hawaii")
        setupViewModel()

        //when
        viewModel.openCancelAndDelete()

        //then
        verifyEvent(EditPersonalInformationEvents.NavigateToRequestToDelete)
    }

    @Test
    fun `given viewModel is initialized when onSaveClicked and validate validateStateOrProvinceSelection is called then error message should be null`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns true
        every { LocaleUtils.isChineseLocale() } returns true
        setupUserPreferencesMocks(countryCode = "US", "Hawaii")
        setupViewModel()

        //when
        viewModel.onSaveClicked()

        //then
        currentState.stateErrorMsg isEqualTo null
    }

    @Test
    fun `given city is empty when onSaveClicked is triggered then expect city error message and save is blocked`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns false
        every { LocaleUtils.isChineseLocale() } returns true
        setupUserPreferencesMocks(countryCode = "US", "Hawaii")
        setupViewModel()

        //when
        viewModel.onCityChanged("")
        viewModel.onSaveClicked()

        //then
        currentState.cityErrorMsg isEqualTo R.string.EDIT_GUEST_INFO_CITY_ERROR_TITLE
        coVerify(exactly = 0) {
            userInfoRepository.updateEditPersonalInformation(any())
        }
        coVerify(exactly = 0) {
            userInfoRepository.updatePersonalContactInformationWithHrt(any())
        }
    }

    @Test
    fun `given state selection value is empty when onSaveClicked is triggered then expect Enter valid state or province error message correctly updated in state`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns true
        every { LocaleUtils.isChineseLocale() } returns true
        setupUserPreferencesMocks(countryCode = "US", "")
        setupViewModel()

        //when
        viewModel.onSaveClicked()

        //then
        currentState.stateErrorMsg isEqualTo R.string.EDIT_PROFILE_STATE_OR_PROVINCE_ERROR_TITLE
    }

    @Test
    fun `given validInput when MRT_HRT_403_HANDLING ={true} when onSaveClicked is called then personalInformation state is saved and NavigateBack event is triggered`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns true
        every { LocaleUtils.isChineseLocale() } returns true
        coEvery {
            userInfoRepository.updatePersonalContactInformationWithHrt(
                    any()
            )
        } returns flowOf(LoadingState.Success(any()))
        setupUserPreferencesMocks(countryCode = "US", "california")
        setupViewModel()

        //when
        viewModel.onEmailChanged("asd45@gmail.com")
        viewModel.onReEnterEmailChanged("asd45@gmail.com")
        viewModel.onCityChanged("Texas")
        viewModel.onZipCodeChanged("74645111")
        viewModel.onSaveClicked()

        //then
        verify {
            profileRefreshUtils.sendProfileRefreshEvent(
                    ProfileRefreshEvent.ProfileRefreshSuccess
            )
        }
        verifyEvent(EditPersonalInformationEvents.NavigateBackEvent(hasProfileSaved = true))

    }

    @Test
    fun `given validInput HrtFF ={true} and updateGenderPersonalInformation returns error when onSaveClicked then show error message`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns true
        every { LocaleUtils.isChineseLocale() } returns true
        coEvery {
            userInfoRepository.updatePersonalContactInformationWithHrt(
                    any()
            )
        } returns flowOf(LoadingState.Error(error = ApiError("API Error message")))
        setupUserPreferencesMocks(countryCode = "US", "california")
        setupViewModel()

        //when
        viewModel.onEmailChanged("asd45@gmail.com")
        viewModel.onReEnterEmailChanged("asd45@gmail.com")
        viewModel.onCityChanged("Texas")
        viewModel.onZipCodeChanged("74645111")
        viewModel.onSaveClicked()

        //then
        verifyEvent(EditPersonalInformationEvents.ShowErrorEvent("API Error message"))

    }

    @Test
    fun `given validInput when MRT_HRT_403_HANDLING ={false} and updateGenderPersonalInformation returns error when onSaveClicked then show error message`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns false
        every { LocaleUtils.isChineseLocale() } returns true
        coEvery {
            userInfoRepository.updateEditPersonalInformation(
                    any()
            )
        } returns flowOf(LoadingState.Error(error = ApiError("API Error message")))
        setupUserPreferencesMocks(countryCode = "US", "california")
        setupViewModel()

        //when
        viewModel.onEmailChanged("asd45@gmail.com")
        viewModel.onReEnterEmailChanged("asd45@gmail.com")
        viewModel.onCityChanged("Texas")
        viewModel.onZipCodeChanged("74645111")
        viewModel.onSaveClicked()

        //then
        verifyEvent(EditPersonalInformationEvents.ShowErrorEvent("API Error message"))

    }

    @Test
    fun `given validInput when MRT_HRT_403_HANDLING ={false} onSaveClicked is called then personalInformation state is saved and NavigateBack event is triggered`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        } returns false
        every { LocaleUtils.isChineseLocale() } returns true
        coEvery {
            userInfoRepository.updateEditPersonalInformation(
                    any()
            )
        } returns flowOf(LoadingState.Success(any()))
        setupUserPreferencesMocks(countryCode = "US", "california")
        setupViewModel()

        //when
        viewModel.onEmailChanged("asd45@gmail.com")
        viewModel.onReEnterEmailChanged("asd45@gmail.com")
        viewModel.onCityChanged("Texas")
        viewModel.onZipCodeChanged("74645111")
        viewModel.onSaveClicked()

        //then
        verify {
            profileRefreshUtils.sendProfileRefreshEvent(
                    ProfileRefreshEvent.ProfileRefreshSuccess
            )
        }
        verifyEvent(EditPersonalInformationEvents.NavigateBackEvent(hasProfileSaved = true))

    }

    private fun setupUserPreferencesMocks(countryCode: String, state: String) {
        coEvery { userInfoRepository.userInfo } returns userInfoModelState
        every {
            userInfoModelState.observeUser()
        } returns flowOf(
                LoadingState.Success(buildUserInfoModel(countryCode = countryCode, state = state))
        )
    }

    private fun buildUserInfoModel(
            givenName: String = "First",
            lastName: String = "Last",
            countryCode: String,
            state: String
    ) = defaultData<UserInfoModel>().copy(
            customerId = "customerId",
            givenName = givenName,
            lastName = lastName,
            gender = UserGenderModel("male", "label", "description"),
            birthday = "19-12-1993",
            localizedGivenName = givenName,
            localizedLastName = lastName,
            phones = listOf(
                    UserPhoneModel("USA", "MT", "mobile", "7777777777"),
                    UserPhoneModel("USA", "HT", "mobile", "8888888888"),
                    UserPhoneModel("USA", "BT", "mobile", "9999999999")
            ),
            featuresByGroup = FeaturesByGroupModel(
                    preferencesFeatures = null,
                    privacyConsentFeatures = null,
                    ancillaryFeatures = listOf(
                            FeatureModel(
                                    FeatureDetailModel(
                                            "wedding-anniversary",
                                            "wedding-anniversary",
                                            "description"
                                    ),
                                    CONSENT_YES
                            )
                    )
            ),
            addresses = listOf(
                    UserAddressModel(
                            addressCode = "Hawaii",
                            state = state,
                            countryCode = countryCode,
                            postalCode = "31217",
                            country = "USA",
                            isMailingAddress = true,
                            isPrimaryAddress = true,
                            addressType = "home",
                            addressLine1 = "maryland, cross 2",
                            addressLine2 = "maryland",
                            city = "Hawaii"
                    )

            ),
            emails = listOf(
                    UserEmailModel("asd@gmail.com", true)
            )
    )

    private fun setUpLookUpMocks() {
        val stateNamesList = defaultData<LookupModel>().copy(
                typeId = "stateNamesLookup",
                dataItemList = listOf(
                        DataItem("1", "Hawaii", "Hawaii", country = "USA")
                ),
                label = "Country Regions"
        )
        every { lookupsRepository.countryRegionList } returns mockModelStateSuccess(stateNamesList)

        val countryDialingCodeLookUpModel = defaultData<LookupModel>().copy(
                typeId = "countryDialingLookup",
                dataItemList = listOf(
                        DataItem("1", "USA", "Hawaii")
                ),
                label = "countryDialingLookup"
        )

        every { lookupsRepository.countryDialingCode } returns mockModelStateSuccess(
                countryDialingCodeLookUpModel
        )
    }

    private fun setupConfigModelMocks() {
        coEvery {
            configRepository.config()
        } returns flowOf(
                defaultData<ConfigModel>().copy(
                        mobileNativeAppLinks = mapOf(
                                Pair(
                                        ConfigModelKeys.KEY_CONTACT_MEMBER_SUPPORT_URL,
                                        "https://www.marriott.com"
                                ),
                        ),
                        mNativeAppPhoneNumbers = mapOf(
                                Pair(
                                        "${ConfigModelKeys.CURRENT_LOCALE}${Locale.getDefault().country}",
                                        "9012345678"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_ONE_TIME_PASSWORD_SUPPORT,
                                        "9123456789"
                                ),
                                Pair(
                                        ConfigModelKeys.REWARDS_LOGIN_HELP_CN,
                                        "9123456789"
                                )
                        ),
                )
        )
    }

    private fun setUpInitialMocks() {
        setUpLookUpMocks()
        setupConfigModelMocks()
        every { PhoneNumberUtils.normalizeNumber("7777777777") } returns "7777777777"
        every { PhoneNumberUtils.normalizeNumber("8888888888") } returns "8888888888"
        every { PhoneNumberUtils.normalizeNumber("9999999999") } returns "9999999999"
    }
}
