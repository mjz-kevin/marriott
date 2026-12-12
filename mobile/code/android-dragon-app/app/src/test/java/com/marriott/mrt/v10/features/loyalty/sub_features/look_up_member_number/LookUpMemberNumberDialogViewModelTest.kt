package com.marriott.mrt.v10.features.loyalty.sub_features.look_up_member_number

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isNull
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.persistence.models.member_number.MemberNumberModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.member_number.MemberNumberRepository
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.look_up_member_number.view_model.LookUpMemberNumberAnalytics
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.look_up_member_number.view_model.LookUpMemberNumberDialogEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.look_up_member_number.view_model.LookUpMemberNumberDialogState
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.look_up_member_number.view_model.LookUpMemberNumberDialogViewModel
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.coEvery
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test
import java.util.Locale

class LookUpMemberNumberDialogViewModelTest :
    MarriottBaseViewModelTest<LookUpMemberNumberDialogState, LookUpMemberNumberDialogEvent, LookUpMemberNumberDialogViewModel>() {

    private val lookupsRepository: LookupsRepository = mockk(relaxed = true)
    private val memberNumberRepository: MemberNumberRepository = mockk(relaxed = true)
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val lookUpMemberNumberAnalytics: LookUpMemberNumberAnalytics = mockk(relaxed = true)

    override fun viewModelProvider() = LookUpMemberNumberDialogViewModel(
            lookupsRepository = lookupsRepository,
            memberNumberRepository = memberNumberRepository,
            contentResolver = mrtContentResolver,
            configRepository = configRepository,
            lookUpMemberNumberAnalytics = lookUpMemberNumberAnalytics
    )

    @Before
    override fun setup() {
        mockkObject(LocaleUtils)
    }

    override fun tearDown() {
        unmockkObject(LocaleUtils)
        super.tearDown()
    }

    @Test
    fun `given LookUpMemberNumberDialog loaded when building initial state then current state is correct`() {
        //given
        setupViewModel()

        //when
        val initialState = viewModel.buildInitialState()

        //then
        initialState.countryNameList.isEmpty()
        initialState.rewardOrEmail.isEmpty()
        initialState.firstName.isEmpty()
        initialState.lastName.isEmpty()
        initialState.apiError?.isEmpty()
        initialState.emailErrorMsg.isNull()
        initialState.firstNameErrorMsg.isNull()
        initialState.lastNameErrorMsg.isNull()
        initialState.isSubmitButtonLoading.isFalse()
        initialState.helpCenterTitle.isNull()
        initialState.helpCenterEndImageIcon.isNull()
    }

    @Test
    fun `given LookUpMemberNumberDialog loaded when isEnglishLocale is true then verify state is correct`() {
        //given
        every { LocaleUtils.isEnglishLocale() } returns true
        setupDropdowns()
        setUpInitialMocks()
        setupViewModel()

        //then
        currentState.helpCenterTitle isEqualTo R.string.VISIT_HELP_CENTER_TEXT
        currentState.helpCenterEndImageIcon isEqualTo R.drawable.ic_arrow_right_10
    }

    @Test
    fun `given LookUpMemberNumberDialog loaded when isEnglishLocale is false then verify state is correct`() {
        //given
        every { LocaleUtils.isEnglishLocale() } returns false
        every { LocaleUtils.isCNLocale() } returns true
        setupDropdowns()
        setUpInitialMocks()
        setupViewModel()

        //then
        currentState.helpCenterTitle isEqualTo R.string.LOGIN_PAGE_CUSTOMER_SUPPORT_BUTTON_TITLE
        currentState.helpCenterEndImageIcon isEqualTo R.drawable.ic_call_10
    }

    @Test
    fun `given onBackClicked is clicked then verify NavigateBackEvent is triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onBackClicked()

        //then
        verifyEvent(LookUpMemberNumberDialogEvent.NavigateBackEvent)
    }

    @Test
    fun `given onVisitHelpCenterClicked is clicked when isEnglishLocale is true then verify NavigateBackEvent is triggered`() {
        //given
        every { LocaleUtils.isEnglishLocale() } returns true
        setUpInitialMocks()
        setupViewModel()

        //when
        viewModel.onVisitHelpCenterClicked()

        //then
        verifyEvent(
                LookUpMemberNumberDialogEvent.NavigateVisitHelpCenterEvent(
                        "https://www.marriott.com"
                )
        )
    }

    @Test
    fun `given onVisitHelpCenterClicked is clicked when isEnglishLocale is false then verify NavigateBackEvent is triggered`() {
        //given
        every { LocaleUtils.isEnglishLocale() } returns false
        setUpInitialMocks()
        setupViewModel()

        //when
        viewModel.onVisitHelpCenterClicked()

        //then
        verifyEvent(LookUpMemberNumberDialogEvent.NavigateToDialerEvent("9012345678"))
    }

    @Test
    fun `given onPrivacyStatementClicked then verify NavigatePrivacyStatementEvent is triggered`() {
        //given
        setUpInitialMocks()
        setupViewModel()

        //when
        viewModel.onPrivacyStatementClicked()

        //then
        verifyEvent(LookUpMemberNumberDialogEvent.NavigatePrivacyStatementEvent("www.marriott.com"))
    }

    @Test
    fun `given email is called then verify rewardOrEmail state is updated correctly`() {
        //given
        setupViewModel()

        //when
        viewModel.email("test@mailinator.com")

        //then
        currentState.rewardOrEmail isEqualTo ("test@mailinator.com")
    }

    @Test
    fun `given email is called when email is not valid then verify emailErrorMsg state is LOGIN_PAGE_INVALID_USERNAME`() {
        //given
        setupViewModel()

        //when
        viewModel.email("test")

        //then
        currentState.emailErrorMsg isEqualTo R.string.LOGIN_PAGE_INVALID_USERNAME
    }

    @Test
    fun `given email is called when email is valid then verify emailErrorMsg state is null`() {
        //given
        setupViewModel()

        //when
        viewModel.email("test@mailinator.com")

        //then
        currentState.emailErrorMsg isEqualTo null
    }

    @Test
    fun `given firstName is called then verify firstName is updated correctly`() {
        //given
        setupViewModel()

        //when
        viewModel.firstName("Peter")

        //then
        currentState.firstName isEqualTo ("Peter")
        currentState.firstNameErrorMsg.isNull()
    }

    @Test
    fun `given firstName is called when firstName is empty verify firstNameErrorMsg is ENTER_FIRST_NAME_ERROR_TITLE`() {
        //given
        setupViewModel()

        //when
        viewModel.firstName("")

        //then
        currentState.firstNameErrorMsg isEqualTo R.string.ENTER_FIRST_NAME_ERROR_TITLE
    }

    @Test
    fun `given firstName is called when firstName is not valid verify firstNameErrorMsg is INVALID_CHARACTERS_ERROR`() {
        //given
        setupViewModel()

        //when
        viewModel.firstName("Pete7")

        //then
        currentState.firstNameErrorMsg isEqualTo R.string.INVALID_CHARACTERS_ERROR
    }

    @Test
    fun `given lastName is called then verify lastName is updated correctly`() {
        //given
        setupViewModel()

        //when
        viewModel.lastName("Parker")

        //then
        currentState.lastName isEqualTo ("Parker")
        currentState.lastNameErrorMsg.isNull()
    }

    @Test
    fun `given lastName is called when lastName is empty verify lastNameErrorMsg is ENTER_FIRST_NAME_ERROR_TITLE`() {
        //given
        setupViewModel()

        //when
        viewModel.lastName("")

        //then
        currentState.lastNameErrorMsg isEqualTo R.string.ENTER_LAST_NAME_ERROR_TITLE
    }

    @Test
    fun `given lastName is called when lastName is not valid verify lastNameErrorMsg is INVALID_CHARACTERS_ERROR`() {
        //given
        setupViewModel()

        //when
        viewModel.lastName("Parker7")

        //then
        currentState.lastNameErrorMsg isEqualTo R.string.INVALID_CHARACTERS_ERROR
    }

    @Test
    fun `given lookUpMemberNumberPerform is called when isSubmitReady is false verify trackLookUpMemberNumberClick is triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.lookUpMemberNumberPerform()

        //then
        verify { lookUpMemberNumberAnalytics.trackLookUpMemberNumberClick() }
    }

    @Test
    fun `given lookUpMemberNumberPerform is called when isSubmitReady is true verify event NavigateToSignIn is triggered`() {
        //given
        every {
            mrtContentResolver.getString(R.string.FORGOT_MEMBER_NUMBER_SUCCESS_TITLE)
        } returns "Check your email"
        every {
            mrtContentResolver.getString(R.string.FORGOT_MEMBER_NUMBER_SUCCESS_MESSAGE)
        } returns "success"

        coEvery {
            memberNumberRepository.performLookUpMemberNumber(
                    any(),
                    any(),
                    any(),
                    any()
            )
        } returns LoadingState.Success(defaultData<MemberNumberModel>())
        setupDropdowns()
        setupViewModel()
        justRun {
            viewModel.countrySelection.value = 2
            viewModel.firstName("John")
            viewModel.lastName("Smith")
            viewModel.email("john.smith@xyz.com")
        }

        //when
        viewModel.lookUpMemberNumberPerform()

        //then
        verify { lookUpMemberNumberAnalytics.trackLookUpMemberNumberSuccess() }
        verifyEvent(LookUpMemberNumberDialogEvent.NavigateToSignIn("Check your email "))
    }

    @Test
    fun `given lookUpMemberNumberPerform is called when isSubmitReady is true and performLookUpMemberNumber is error verify trackLookUpMemberNumberApiError is triggered`() {
        //given
        coEvery {
            memberNumberRepository.performLookUpMemberNumber(
                    any(),
                    any(),
                    any(),
                    any()
            )
        } returns LoadingState.Error(
                error = ApiError(
                        code = "500",
                        message = "API Error"
                )
        )
        setupDropdowns()
        setupViewModel()
        justRun {
            viewModel.countrySelection.value = 2
            viewModel.firstName("John")
            viewModel.lastName("Smith")
            viewModel.email("john.smith@xyz.com")
        }

        //when
        viewModel.lookUpMemberNumberPerform()

        //then
        verify { lookUpMemberNumberAnalytics.trackLookUpMemberNumberApiError("API Error") }
    }

    private fun setupDropdowns() {
        val successValue = defaultData<LookupModel>().copy(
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

    private fun setUpInitialMocks() {
        every { configRepository.config() } returns flowOf(
                defaultData<ConfigModel>().copy(
                        mobileNativeAppLinks = mapOf(
                                Pair(
                                        ConfigModelKeys.KEY_ABOUT_PRIVACY_URL,
                                        "www.marriott.com"
                                ),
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
                                        ConfigModelKeys.REWARDS_LOGIN_HELP_CN,
                                        "9123456789"
                                )
                        ),
                )
        )
    }
}
