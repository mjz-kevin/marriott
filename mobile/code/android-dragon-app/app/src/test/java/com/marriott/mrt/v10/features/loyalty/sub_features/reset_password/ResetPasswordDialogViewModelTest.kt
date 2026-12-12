package com.marriott.mrt.v10.features.loyalty.sub_features.reset_password

import android.content.SharedPreferences
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidResetCustomerPasswordMutation
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isNull
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view_model.ChangePasswordInput
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.reset_password.view_model.ResetPasswordDialogEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.reset_password.view_model.ResetPasswordDialogState
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.reset_password.view_model.ResetPasswordDialogViewModel
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test
import java.util.Locale
import java.util.regex.Pattern

class ResetPasswordDialogViewModelTest :
    MarriottBaseViewModelTest<ResetPasswordDialogState, ResetPasswordDialogEvent, ResetPasswordDialogViewModel>() {

    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val lookupsRepository: LookupsRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val rewardsSharedPrefs: SharedPreferences = mockk(relaxed = true)

    override fun viewModelProvider() = ResetPasswordDialogViewModel(
            lookupsRepository = lookupsRepository,
            configRepository = configRepository,
            userRepository = userRepository,
            contentResolver = contentResolver,
            featureFlagRepository = featureFlagRepository,
            rewardSharedPrefs = rewardsSharedPrefs,
            emailPattern = Pattern.compile(
                    "[a-zA-Z0-9+._%\\-]{1,256}" +
                            "@" +
                            "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}" +
                            "(" +
                            "\\." +
                            "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25}" +
                            ")+"
            )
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
    fun `given ResetPasswordDialog loaded when building initial state then current state is correct`() {
        //given
        setupViewModel()

        //when
        val initialState = viewModel.buildInitialState()

        //then
        initialState.countryList.isEmpty()
        initialState.userName.isNull()
        initialState.firstName.isNull()
        initialState.lastName.isNull()
        initialState.apiError.isNull()
        initialState.firstNameErrorMsg.isNull()
        initialState.lastNameErrorMsg.isNull()
        initialState.memberNumberErrorMsg.isNull()
        initialState.userNameHint.isNull()
        initialState.isSubmitButtonLoading.isFalse()
        initialState.helpCenterTitle.isEqualTo(R.string.LOGIN_PAGE_CUSTOMER_SUPPORT_BUTTON_TITLE)
        initialState.helpCenterEndImageIcon.isEqualTo(R.drawable.ic_call_10)
    }

    @Test
    fun `given ResetPasswordDialog loaded when isEnglishLocale is true then verify state is correct`() {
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
    fun `given ResetPasswordDialog loaded when isEnglishLocale is false then verify state is correct`() {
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
    fun `given ResetPasswordDialog loaded when handleCountrySelectionChanged is called then verify state is correct`() {
        //given
        every { LocaleUtils.isEnglishLocale() } returns false
        every { LocaleUtils.isCNLocale() } returns true
        every {
            contentResolver.getString(R.string.FORGOT_PASSWORD_EMAIL_PHONE_OR_REWARDS_NUMBER)
        } returns "Email, Phone or Member Number"
        setupDropdowns()
        setUpInitialMocks(false)
        setupViewModel()
        viewModel.onCountrySelected(2, "")

        //then
        currentState.apiError isEqualTo null
        currentState.userNameHint isEqualTo "Email, Phone or Member Number"
    }

    @Test
    fun `given ResetPasswordDialog loaded when handleCountrySelectionChanged is called and isChineseRegionUser true then verify state is correct`() {
        //given
        Locale.setDefault(Locale.CHINA)
        every { LocaleUtils.isMainlandChinaLocale() } returns true
        every {
            contentResolver.getString(R.string.FORGOT_PASSWORD_EMAIL_PHONE_OR_REWARDS_NUMBER)
        } returns "Email, Phone or Member Number"
        setupDropdowns()
        setUpInitialMocks()
        setupViewModel()
        viewModel.onCountrySelected(2, "")

        //then
        currentState.apiError isEqualTo null
        currentState.userNameHint isEqualTo "Email, Phone or Member Number"
    }

    @Test
    fun `given onBackClicked is clicked then verify NavigateBackEvent is triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onBackClicked()

        //then
        verifyEvent(ResetPasswordDialogEvent.NavigateBackEvent)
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
                ResetPasswordDialogEvent.NavigateVisitHelpCenterEvent(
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
        verifyEvent(ResetPasswordDialogEvent.NavigateToDialer("9012345678"))
    }

    @Test
    fun `given endIconClickListener is called then verify OpenTooltipEvent is triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onInfoClicked()

        //then
        verifyEvent(ResetPasswordDialogEvent.NavigateToMemberNumberLookUp)
    }

    @Test
    fun `given memberNumberTextWatcher is called then verify state is updated correctly`() {
        //given
        setupViewModel()

        //when
        viewModel.onMemberNumberChanged("72035352")

        //then
        currentState.userName isEqualTo "72035352"
        currentState.memberNumberErrorMsg.isNull()
        currentState.apiError isEqualTo null
    }

    @Test
    fun `given firstNameTextWatcher is called then verify state is updated correctly`() {
        //given
        setupViewModel()

        //when
        viewModel.onFirstNameChanged("Test")

        //then
        currentState.firstName isEqualTo "Test"
        currentState.firstNameErrorMsg.isNull()
        currentState.apiError isEqualTo null
    }

    @Test
    fun `given lastNameTextWatcher is called then verify state is updated correctly`() {
        //given
        setupViewModel()

        //when
        viewModel.onLastNameChanged("Test")

        //then
        currentState.lastName isEqualTo "Test"
        currentState.lastNameErrorMsg.isNull()
        currentState.apiError isEqualTo null
    }

    @Test
    fun `given performResetPassword is called when isSubmitReady is false then verify state is updated correctly`() {
        //given
        setupViewModel()

        //when
        viewModel.performResetPassword()

        //then
        currentState.memberNumberErrorMsg isEqualTo R.string.LOGIN_PAGE_INVALID_USERNAME
        currentState.firstNameErrorMsg isEqualTo R.string.ENTER_FIRST_NAME_ERROR_TITLE
        currentState.lastNameErrorMsg isEqualTo R.string.ENTER_LAST_NAME_ERROR_TITLE
    }

    @Test
    fun `given performResetPassword is called when isSubmitReady is true then verify state is updated correctly`() {
        //given
        Locale.setDefault(Locale.CHINA)
        every { LocaleUtils.isMainlandChinaLocale() } returns true
        every {
            contentResolver.getString(R.string.FORGOT_PASSWORD_EMAIL_PHONE_OR_REWARDS_NUMBER)
        } returns "Email, Phone or Member Number"
        coEvery { userRepository.resetCustomerPassword(any(), any(), any(), any(), any()) } returns
                LoadingState.Loading(null)

        setupDropdowns()
        setUpInitialMocks()
        setupViewModel()
        viewModel.onCountrySelected(0, "")

        viewModel.onMemberNumberChanged("01234567")
        viewModel.onFirstNameChanged("firstName")
        viewModel.onLastNameChanged("lastName")

        //when
        viewModel.performResetPassword()

        //then
        coVerify { userRepository.resetCustomerPassword(any(), any(), any(), "CN", null) }
        currentState.isSubmitButtonLoading.isTrue()
    }

    @Test
    fun `given performResetPassword is called when isSubmitReady is true and resetCustomerPassword is success then verify NavigationToChangePassword is triggered`() {
        //given
        Locale.setDefault(Locale.CHINA)
        every { LocaleUtils.isMainlandChinaLocale() } returns true
        every {
            contentResolver.getString(R.string.FORGOT_PASSWORD_EMAIL_PHONE_OR_REWARDS_NUMBER)
        } returns "Email, Phone or Member Number"
        coEvery { userRepository.resetCustomerPassword(any(), any(), any(), any(), any()) } returns
                LoadingState.Success(
                        AndroidResetCustomerPasswordMutation.ResetCustomerPassword(
                                email = "test@qq.com",
                                phone = "18511112222",
                                token = "asadjsljaldjas",
                                transactionId = "3282198e7982179",
                                isEmailExists = null,
                                isPhoneExists = true,
                                status = null

                        )
                )
        setupDropdowns()
        setUpInitialMocks()
        setupViewModel()
        viewModel.onCountrySelected(0, "")

        viewModel.onMemberNumberChanged("01234567")
        viewModel.onFirstNameChanged("firstName")
        viewModel.onLastNameChanged("lastName")

        //when
        viewModel.performResetPassword()

        //then
        verifyEvent(
                ResetPasswordDialogEvent.NavigationToChangePassword(
                        ChangePasswordInput(
                                "firstName",
                                "lastName",
                                "CN",
                                "18511112222",
                                "asadjsljaldjas",
                                "3282198e7982179"
                        ),
                        false
                )
        )
    }

    @Test
    fun `given performResetPassword is called when resetCustomerPassword is success and isChineseRegionUser false then verify SuccessMessageEvent is triggered`() {
        //given
        coEvery { userRepository.resetCustomerPassword(any(), any(), any(), any(), any()) } returns
                LoadingState.Success(
                        AndroidResetCustomerPasswordMutation.ResetCustomerPassword(
                                email = "test@qq.com",
                                phone = "18511112222",
                                token = "asadjsljaldjas",
                                transactionId = "3282198e7982179",
                                isEmailExists = null,
                                isPhoneExists = true,
                                status = null

                        )
                )
        setupDropdowns()
        setUpInitialMocks(false)
        setupViewModel()
        viewModel.onCountrySelected(0, "")

        viewModel.onMemberNumberChanged("01234567")
        viewModel.onFirstNameChanged("firstName")
        viewModel.onLastNameChanged("lastName")

        //when
        viewModel.performResetPassword()

        //then
        verifyEvent(ResetPasswordDialogEvent.SuccessMessageEvent)
    }

    @Test
    fun `given performResetPassword is called when resetCustomerPassword is error then verify state is updated correctly`() {
        //given
        Locale.setDefault(Locale.CHINA)
        every { LocaleUtils.isMainlandChinaLocale() } returns true
        every {
            contentResolver.getString(R.string.FORGOT_PASSWORD_EMAIL_PHONE_OR_REWARDS_NUMBER)
        } returns "Email, Phone or Member Number"
        coEvery { userRepository.resetCustomerPassword(any(), any(), any(), any(), any()) } returns
                LoadingState.Error(
                        error = ApiError(message = "error", httpStatus = 401)
                )
        setupDropdowns()
        setUpInitialMocks()
        setupViewModel()
        viewModel.onCountrySelected(0, "")

        viewModel.onMemberNumberChanged("01234567")
        viewModel.onFirstNameChanged("firstName")
        viewModel.onLastNameChanged("lastName")

        //when
        viewModel.performResetPassword()

        //then
        currentState.apiError isEqualTo "error"
    }

    @Test
    fun `given performResetPassword is called when resetCustomerPassword is error and isGatedOfferErrorStatus true then verify PhoneNumberUnverifiedEvent is triggered`() {
        //given
        Locale.setDefault(Locale.CHINA)
        every { LocaleUtils.isMainlandChinaLocale() } returns true
        every {
            contentResolver.getString(R.string.FORGOT_PASSWORD_EMAIL_PHONE_OR_REWARDS_NUMBER)
        } returns "Email, Phone or Member Number"
        coEvery { userRepository.resetCustomerPassword(any(), any(), any(), any(), any()) } returns
                LoadingState.Error(
                        error = ApiError(message = "error", code = "422")
                )
        setupDropdowns()
        setUpInitialMocks()
        setupViewModel()
        viewModel.onCountrySelected(0, "")

        viewModel.onMemberNumberChanged("01234567")
        viewModel.onFirstNameChanged("firstName")
        viewModel.onLastNameChanged("lastName")

        //when
        viewModel.performResetPassword()

        //then
        verifyEvent(ResetPasswordDialogEvent.PhoneNumberUnverifiedEvent)
    }

    private fun setUpInitialMocks(enableFlag: Boolean = true) {
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_FEATURE
            )
        } returns enableFlag

        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_RESETPASSWORD_FEATURE
            )
        } returns enableFlag

        every { configRepository.config() } returns flowOf(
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
                                        ConfigModelKeys.REWARDS_LOGIN_HELP_CN,
                                        "9012345678"
                                )
                        ),
                )
        )
    }

    private fun setupDropdowns() {
        val countryDialingCodeList = defaultData<LookupModel>().copy(
                "countryDialingLookup",
                listOf(
                        DataItem("1", "US", "USA"),
                        DataItem("374", "ZW", "Armenia"),
                        DataItem("63", "ZW", "Philippines"),
                        DataItem("963", "ZW", "Syrian Arab Republic"),
                        DataItem("91", "IN", "India"),
                        DataItem("1", "CA", "Canada")
                ),
                "countryDialingLookup"
        )
        every { lookupsRepository.countryDialingCodeList } returns mockModelStateSuccess(
                countryDialingCodeList
        )

        val countryCodeList = defaultData<LookupModel>().copy(
                typeId = "countryNameLookup",
                dataItemList = listOf(
                        DataItem("CN", "China", "China"),
                        DataItem("BT", "Bhutan", "Bhutan"),
                        DataItem("CA", "Canada", "Canada"),
                        DataItem("IN", "India", "India"),
                        DataItem("US", "USA", "USA"),
                ),
                label = "countryNameLookup"
        )

        every { lookupsRepository.sortedCountryList } returns mockModelStateSuccess(countryCodeList)

    }

}
