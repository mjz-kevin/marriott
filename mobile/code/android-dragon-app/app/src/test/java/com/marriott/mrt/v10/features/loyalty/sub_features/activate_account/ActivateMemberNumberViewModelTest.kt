package com.marriott.mrt.v10.features.loyalty.sub_features.activate_account

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNotEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.user.AccountActivationReadinessModel
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view_model.ActivateMemberNumberAnalytics
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view_model.ActivateMemberNumberDialogEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view_model.ActivateMemberNumberDialogState
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view_model.ActivateMemberNumberViewModel
import com.marriott.mrt.v10.utils.mockModelStateError
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test
import java.util.Locale

class ActivateMemberNumberViewModelTest :
    MarriottBaseViewModelTest<ActivateMemberNumberDialogState, ActivateMemberNumberDialogEvent, ActivateMemberNumberViewModel>() {
    private val lookupsRepository: LookupsRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val activateMemberNumberAnalytics: ActivateMemberNumberAnalytics = mockk(relaxed = true)

    @Before
    override fun setup() {
        mockkObject(LocaleUtils)
        every { contentResolver.getString(R.string.STEP_X_OF_Y) } returns "testString"
    }

    override fun tearDown() {
        unmockkObject(LocaleUtils)
        super.tearDown()
    }

    override fun viewModelProvider(): ActivateMemberNumberViewModel = ActivateMemberNumberViewModel(
            lookupsRepository,
            userRepository,
            contentResolver,
            configRepository,
            activateMemberNumberAnalytics
    )

    @Test
    fun `given view model initialized when build initial state method called then validate initial state`() {
        //given
        setupViewModel()
        //when
        val state = viewModel.buildInitialState()
        //then
        state.memberNumber isEqualTo null
        state.memberNumberErrorMsg isEqualTo null
        state.firstName isEqualTo null
        state.firstNameErrorMsg isEqualTo null
        state.lastName isEqualTo null
        state.lastNameErrorMsg isEqualTo null
        state.selectedCountryCode isEqualTo null
        state.countryList isEqualTo emptyList<String>()
        state.countryErrorMsg isEqualTo null
        state.zipCode isEqualTo null
        state.zipCodeErrorMsg isEqualTo null
        state.isContinueButtonLoading isEqualTo false
        state.activateMemberNumberApiError isEqualTo null
        state.postalCodeLabel isEqualTo null
        state.helpCenterTitle isEqualTo R.string.LOGIN_PAGE_CUSTOMER_SUPPORT_BUTTON_TITLE
        state.helpCenterEndImageIcon isEqualTo null
    }

    @Test
    fun `given view model initialized when build initial state method called then validate country list sets correctly`() {
        //given
        setupLookupInitialMocks()
        //when
        setupViewModel()
        //then
        val state = currentState
        state.countryList isNotEqualTo emptyList<String>()
        currentState.countryErrorMsg isEqualTo null
    }

    @Test
    fun `given view model initialized when build initial state method called then validate country error message shown`() {
        //given
        every { lookupsRepository.sortedCountryList } returns mockModelStateError()
        //when
        setupViewModel()
        //then
        currentState.countryErrorMsg isEqualTo R.string.COUNTRY_REGION_ERROR
    }

    @Test
    fun `igiven view model initialized when build initial state method called then validate help center title and image for english locale`() {
        //given
        every { LocaleUtils.isCNLocale() } returns false
        every { LocaleUtils.isEnglishLocale() } returns true
        setupConfigInitialMocks()
        //when
        setupViewModel()
        //then
        currentState.helpCenterTitle isEqualTo R.string.VISIT_HELP_CENTER_TEXT
        currentState.helpCenterEndImageIcon isEqualTo R.drawable.ic_arrow_right_10

    }

    @Test
    fun `given view model initialized when build initial state method called then validate help center title and image for other than english locale`() {
        //given
        every { LocaleUtils.isCNLocale() } returns false
        every { LocaleUtils.isEnglishLocale() } returns false
        setupConfigInitialMocks()
        //when
        setupViewModel()
        //then
        currentState.helpCenterTitle isEqualTo R.string.LOGIN_PAGE_CUSTOMER_SUPPORT_BUTTON_TITLE
        currentState.helpCenterEndImageIcon isEqualTo R.drawable.ic_call_10
    }

    @Test
    fun `given view model initialized when send event methods called then verify basic events`() {
        //given
        every { LocaleUtils.isEnglishLocale() } returns true
        //when
        setupViewModel()
        viewModel.onBackClicked()
        viewModel.onInfoClicked()
        viewModel.onVisitHelpCenterClicked()
        viewModel.onCustomerSupport()
        viewModel.onDataPrivacyCenterClicked()
        //then
        verifyEvents(
                ActivateMemberNumberDialogEvent.NavigateBackEvent,
                ActivateMemberNumberDialogEvent.OpenTooltipEvent,
                ActivateMemberNumberDialogEvent.NavigateToWebviewActivity(""),
                ActivateMemberNumberDialogEvent.NavigateToDialer(""),
                ActivateMemberNumberDialogEvent.NavigateToWebviewActivity("")
        )
    }

    @Test
    fun `given view model initialized when visit help center method called then verify navigate to dialer event`() {
        //given
        every { LocaleUtils.isEnglishLocale() } returns false
        //when
        setupViewModel()
        viewModel.onVisitHelpCenterClicked()
        //then
        verifyEvents(
                ActivateMemberNumberDialogEvent.NavigateToDialer("")
        )
    }

    @Test
    fun `given first name when onFirstNameChanged invoked then validate first name state set properly`() {
        //given
        setupViewModel()
        //when
        viewModel.onFirstNameChanged("")
        //then
        currentState.firstName isEqualTo ""
        currentState.firstNameErrorMsg isEqualTo R.string.ENTER_FIRST_NAME_ERROR_TITLE
        currentState.activateMemberNumberApiError isEqualTo null
    }

    @Test
    fun `given first name when fonFirstNameChanged invoked with invalid first name then validate first name state set properly`() {
        //given
        setupViewModel()
        //when
        viewModel.onFirstNameChanged("User")
        //then
        currentState.firstName isEqualTo "User"
        currentState.firstNameErrorMsg isEqualTo null
        currentState.activateMemberNumberApiError isEqualTo null
    }

    @Test
    fun `given last name when onLastNameChanged invoked then validate last name state set properly`() {
        //given
        setupViewModel()
        //when
        viewModel.onLastNameChanged("User")
        //then
        currentState.lastName isEqualTo "User"
        currentState.lastNameErrorMsg isEqualTo null
        currentState.activateMemberNumberApiError isEqualTo null
    }

    @Test
    fun `given last name when onLastNameChanged invoked with invalid last name then validate last name state set properly`() {
        //given
        setupViewModel()
        //when
        viewModel.onLastNameChanged("")
        //then
        currentState.lastName isEqualTo ""
        currentState.lastNameErrorMsg isEqualTo R.string.ENTER_LAST_NAME_ERROR_TITLE
        currentState.activateMemberNumberApiError isEqualTo null
    }

    @Test
    fun `given member number when onMemberNumberChanged invoked then validate member number state set properly`() {
        //given
        setupViewModel()
        //when
        viewModel.onMemberNumberChanged("1234")
        //then
        currentState.memberNumber isEqualTo "1234"
        currentState.memberNumberErrorMsg isEqualTo null
        currentState.activateMemberNumberApiError isEqualTo null
    }

    @Test
    fun `given zipcode when onPostalCodeChanged invoked then validate zipcode state set properly`() {
        //given
        setupLookupInitialMocks()
        setupViewModel()
        viewModel.onCountrySelected(2, "")
        //when
        viewModel.onPostalCodeChanged("Zipcode")
        //then
        currentState.zipCode isEqualTo "Zipcode"
        currentState.zipCodeErrorMsg isEqualTo null
        currentState.activateMemberNumberApiError isEqualTo null
    }

    @Test
    fun `given user details to activate account when continue clicked then check the success loading state`() {
        //given
        setupLookupInitialMocks()
        coEvery {
            userRepository.fetchCustomerActivationReadiness(
                    "MRIS",
                    any(),
                    any(),
                    any(),
                    any(),
                    any()
            )
        } returns LoadingState.Success(DataDefaults.defaultData<AccountActivationReadinessModel>())
        setupViewModel()

        viewModel.onCountrySelected(2, "")
        viewModel.onPostalCodeChanged("Zipcode")
        viewModel.onLastNameChanged("User")
        viewModel.onFirstNameChanged("User")
        viewModel.onMemberNumberChanged("1234567")

        //when
        viewModel.onContinueClicked()

        //then
        currentState.isContinueButtonLoading isEqualTo false
        verifyEvent(ActivateMemberNumberDialogEvent.NavigateToCustomerActivation("", ""))
    }

    @Test
    fun `given user details to activate account when continue clicked then check the error loading state`() {
        //given
        setupLookupInitialMocks()
        coEvery {
            userRepository.fetchCustomerActivationReadiness(
                    "MRIS",
                    any(),
                    any(),
                    any(),
                    any(),
                    any()
            )
        } returns LoadingState.Error(
                error = ApiError(
                        code = "PROFILE_ALREADY_ACTIVATED_ERROR",
                        message = "API Error"
                )
        )

        setupViewModel()

        viewModel.onCountrySelected(2, "")
        viewModel.onPostalCodeChanged("Zipcode")
        viewModel.onLastNameChanged("User")
        viewModel.onFirstNameChanged("User")
        viewModel.onMemberNumberChanged("1234567")
        //when
        viewModel.onContinueClicked()

        //then

        verifyEvent(
                ActivateMemberNumberDialogEvent.NavigateToProfileAlreadyActivatedErrorDialog(
                        "1234567"
                )
        )
        currentState.isContinueButtonLoading isEqualTo false
        currentState.activateMemberNumberApiError isEqualTo null
    }

    @Test
    fun `given user details to activate account when continue clicked then check the loading state`() {
        //given
        setupLookupInitialMocks()
        coEvery {
            userRepository.fetchCustomerActivationReadiness(
                    "MRIS",
                    any(),
                    any(),
                    any(),
                    any(),
                    any()
            )
        } returns LoadingState.Loading()

        setupViewModel()


        viewModel.onCountrySelected(2, "")
        viewModel.onPostalCodeChanged("Zipcode")
        viewModel.onLastNameChanged("User")
        viewModel.onFirstNameChanged("User")
        viewModel.onMemberNumberChanged("1234567")

        //when
        viewModel.onContinueClicked()

        //then
        currentState.activateMemberNumberApiError isEqualTo null
        currentState.isContinueButtonLoading isEqualTo true
    }

    @Test
    fun `given user details to activate account when continue not ready then validate empty fields`() {
        //given
        setupLookupInitialMocks()

        setupViewModel()

        viewModel.onLastNameChanged("")
        viewModel.onFirstNameChanged("")
        viewModel.onMemberNumberChanged("")

        //when
        viewModel.onContinueClicked()

        //then
        currentState.memberNumberErrorMsg isEqualTo R.string.MEMBER_NUMBER_ERROR
        currentState.firstNameErrorMsg isEqualTo R.string.ENTER_FIRST_NAME_ERROR_TITLE
        currentState.lastNameErrorMsg isEqualTo R.string.ENTER_LAST_NAME_ERROR_TITLE
    }

    @Test
    fun `given continue request in progress when continue clicked again then readiness is fetched only once`() {
        //given
        setupLookupInitialMocks()
        val readinessResponse = CompletableDeferred<LoadingState<AccountActivationReadinessModel>>()
        coEvery {
            userRepository.fetchCustomerActivationReadiness(
                    "MRIS",
                    any(),
                    any(),
                    any(),
                    any(),
                    any()
            )
        } coAnswers { readinessResponse.await() }
        setupViewModel()
        enterValidActivationDetails()

        //when
        viewModel.onContinueClicked()
        currentState.isContinueButtonLoading isEqualTo true
        viewModel.onContinueClicked()

        //then
        coVerify(exactly = 1) {
            userRepository.fetchCustomerActivationReadiness(
                    "MRIS",
                    any(),
                    any(),
                    any(),
                    any(),
                    any()
            )
        }
        readinessResponse.complete(
                LoadingState.Success(DataDefaults.defaultData<AccountActivationReadinessModel>())
        )
        currentState.isContinueButtonLoading isEqualTo false
        verifyEvent(ActivateMemberNumberDialogEvent.NavigateToCustomerActivation("", ""))
    }

    @Test
    fun `given recoverable activation error when continue clicked again then readiness request is retried`() {
        //given
        setupLookupInitialMocks()
        coEvery {
            userRepository.fetchCustomerActivationReadiness(
                    "MRIS",
                    any(),
                    any(),
                    any(),
                    any(),
                    any()
            )
        } returns LoadingState.Error(
                error = ApiError(
                        code = "GENERIC_ERROR",
                        message = "API Error"
                )
        )
        setupViewModel()
        enterValidActivationDetails()

        //when
        viewModel.onContinueClicked()

        //then
        currentState.isContinueButtonLoading isEqualTo false
        currentState.activateMemberNumberApiError isEqualTo "API Error"

        //when
        coEvery {
            userRepository.fetchCustomerActivationReadiness(
                    "MRIS",
                    any(),
                    any(),
                    any(),
                    any(),
                    any()
            )
        } returns LoadingState.Success(DataDefaults.defaultData<AccountActivationReadinessModel>())
        viewModel.onContinueClicked()

        //then
        currentState.isContinueButtonLoading isEqualTo false
        verifyEvent(ActivateMemberNumberDialogEvent.NavigateToCustomerActivation("", ""))
        coVerify(exactly = 2) {
            userRepository.fetchCustomerActivationReadiness(
                    "MRIS",
                    any(),
                    any(),
                    any(),
                    any(),
                    any()
            )
        }
    }

    private fun enterValidActivationDetails() {
        viewModel.onCountrySelected(2, "")
        viewModel.onPostalCodeChanged("Zipcode")
        viewModel.onLastNameChanged("User")
        viewModel.onFirstNameChanged("User")
        viewModel.onMemberNumberChanged("1234567")
    }

    private fun setupLookupInitialMocks() {
        val successValue = DataDefaults.defaultData<LookupModel>().copy(
                typeId = "countryNameLookup",
                dataItemList = listOf(
                        DataItem("BT", "Bhutan", "Bhutan"),
                        DataItem("CA", "Canada", "Canada"),
                        DataItem("IN", "India", "India"),
                        DataItem("US", "USA", "USA")
                ),
                label = "countryNameLookup"
        )

        every { lookupsRepository.sortedCountryList } returns mockModelStateSuccess(successValue)

    }

    private fun setupConfigInitialMocks() {
        coEvery { configRepository.config() } returns flowOf(
                DataDefaults.defaultData<ConfigModel>().copy(
                        mobileNativeAppLinks = mapOf(
                                ConfigModelKeys.KEY_CONTACT_MEMBER_SUPPORT_URL to "visitHelpCenterUrl",
                                ConfigModelKeys.KEY_ABOUT_PRIVACY_URL to "aboutPrivacyUrl",
                                ConfigModelKeys.CURRENT_LOCALE + Locale.getDefault().country to "phoneNumber"
                        )
                )
        )
    }
}
