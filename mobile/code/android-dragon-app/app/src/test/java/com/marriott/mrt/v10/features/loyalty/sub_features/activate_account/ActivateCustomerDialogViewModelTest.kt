package com.marriott.mrt.v10.features.loyalty.sub_features.activate_account

import com.google.gson.GsonBuilder
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.network.services.config.response.ContentResponse
import com.marriott.mrt.core.network.services.contents.common.models.Rules
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isNull
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.models.activate_account.ActivateCustomerModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.persistence.models.signIn.EAASignInModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.signin.SignInRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view_model.ActivateCustomerAnalytics
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view_model.ActivateCustomerDialogEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view_model.ActivateCustomerDialogState
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view_model.ActivateCustomerViewModel
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.utils.CnOtpUtils
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import java.util.Locale
import java.util.regex.Pattern

class ActivateCustomerDialogViewModelTest :
    MarriottBaseViewModelTest<ActivateCustomerDialogState, ActivateCustomerDialogEvent, ActivateCustomerViewModel>() {
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val signInRepository: SignInRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val activateCustomerAnalytics: ActivateCustomerAnalytics = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val lookupsRepository: LookupsRepository = mockk(relaxed = true)
    private val cnOtpUtils: CnOtpUtils = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)

    override fun viewModelProvider(): ActivateCustomerViewModel = ActivateCustomerViewModel(
            userRepository,
            signInRepository,
            configRepository,
            contentResolver,
            activateCustomerAnalytics,
            authManager,
            Pattern.compile(
                "[a-zA-Z0-9+._%\\-]{1,256}" +
                        "@" +
                        "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}" +
                        "(" +
                        "\\." +
                        "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25}" +
                        ")+"
        ),
            lookupsRepository,
            cnOtpUtils,
            featureFlagRepository
    )

    override fun setup() {
        mockkObject(LocaleUtils)
    }

    override fun tearDown() {
        super.tearDown()
        unmockkAll()
    }

    @Test
    fun `given viewmodel initialized when building initial state then check initial state built correctly`() {
        // given
        setupViewModel()

        // when
        val viewState = viewModel.buildInitialState()

        // then
        viewState.firstName isEqualTo ""
        viewState.surname isEqualTo ""
        viewState.memberNumber isEqualTo ""
        viewState.countryCode isEqualTo ""
        viewState.zipCode.isNull()
        viewState.emailAddress isEqualTo ""
        viewState.emailAddressErrorMsg.isNull()
        viewState.password isEqualTo ""
        viewState.confirmPassword isEqualTo ""
        viewState.confirmPasswordErrorMsg.isNull()
        viewState.isSubmitButtonLoading.isFalse()
        viewState.activateCustomerApiError.isNull()
        viewState.helpCenterTitle.isEqualTo(R.string.LOGIN_PAGE_CUSTOMER_SUPPORT_BUTTON_TITLE)
        viewState.helpCenterEndImageIcon.isNull()
    }

    @Test
    fun `given viewmodel initialized when locale is english then check helpCenterTitle and helpCenterEndImageIcon are initialized correctly`() {
        // given
        every { LocaleUtils.isEnglishLocale() } returns true
        setupMockData()
        setupViewModel()

        // then
        currentState.helpCenterTitle.isEqualTo(R.string.VISIT_HELP_CENTER_TEXT)
        currentState.helpCenterEndImageIcon.isEqualTo(R.drawable.ic_arrow_right_10)
    }

    @Test
    fun `given viewmodel initialized when locale is not english then check helpCenterTitle and helpCenterEndImageIcon are initialized correctly`() {
        // given
        every { LocaleUtils.isEnglishLocale() } returns false
        every { LocaleUtils.isCNLocale() } returns true
        setupMockData()
        setupViewModel()

        // then
        currentState.helpCenterTitle isEqualTo R.string.LOGIN_PAGE_CUSTOMER_SUPPORT_BUTTON_TITLE
        currentState.helpCenterEndImageIcon isEqualTo R.drawable.ic_call_10
    }

    @Test
    fun `given when on back clicked then verify onBackClicked event triggered`() {
        // given
        setupViewModel()

        // when
        viewModel.onBackClicked()

        // then
        verifyEvent(ActivateCustomerDialogEvent.NavigateBackEvent)
    }

    @Test
    fun `given visit help center clicked when locale is english then verify NavigateToWebviewActivity event triggered`() {
        // given
        every { LocaleUtils.isEnglishLocale() } returns true
        setupMockData()
        setupViewModel()

        // when
        viewModel.onVisitHelpCenterClicked()

        // then
        verifyEvent(ActivateCustomerDialogEvent.NavigateToWebviewActivity("www.marriott.com"))
    }

    @Test
    fun `given visit help center clicked when locale is not english then verify NavigateToDialer event triggered`() {
        // given
        every { LocaleUtils.isEnglishLocale() } returns false
        setupMockData()
        setupViewModel()

        // when
        viewModel.onVisitHelpCenterClicked()

        // then
        verifyEvent(ActivateCustomerDialogEvent.NavigateToDialer("9012345678"))
    }

    @Test
    fun `given when data privacy center clicked then verify NavigateToWebviewActivity event triggered`() {
        // given
        setupMockData()
        setupViewModel()

        // when
        viewModel.onDataPrivacyCenterClicked()

        // then
        verifyEvent(
                ActivateCustomerDialogEvent.NavigateToWebviewActivity("https://www.marriott.com")
        )
    }

    @Test
    fun `given emailAddressTextWatcher is called when email is valid then verify state updated correctly`() {
        // given
        setupMockData()
        setupViewModel()

        // when
        viewModel.onEmailAddressChanged("test@mailinator.com")

        // then
        currentState.emailAddressErrorMsg.isNull()
        currentState.emailAddress.isEqualTo("test@mailinator.com")
        currentState.activateCustomerApiError.isEqualTo("")
    }

    @Test
    fun `given emailAddressTextWatcher is called when email is not valid then verify state updated correctly`() {
        // given
        setupViewModel()

        // when
        viewModel.onEmailAddressChanged(
                "test@mailinator",
        )

        // then
        currentState.emailAddressErrorMsg.isEqualTo(R.string.EDIT_GUEST_INFO_EMAIL_ERROR_TITLE)
        currentState.emailAddress.isEqualTo("test@mailinator")
        currentState.activateCustomerApiError.isEqualTo("")
    }

    @Test
    fun `given passwordCallback is called when password is valid then verify password state is updated correctly`() {
        // given
        setupViewModel()

        // when
        viewModel.onPasswordChanged("Password1")

        // then
        currentState.password.isEqualTo("Password1")
    }

    @Test
    fun `given passwordCallback is called when password and confirmPassword are same then verify password state is updated correctly`() {
        // given
        setupViewModel()
        viewModel.onPasswordChanged("Password1")

        // when
        viewModel.onConfirmPasswordChanged("Password1")

        // then
        currentState.confirmPasswordErrorMsg.isNull()
    }

    @Test
    fun `given onPasswordChanged is called when password and confirmPassword are not same then verify confirmPasswordErrorMsg state is updated correctly`() {
        // given
        setupViewModel()
        viewModel.onPasswordChanged("Password1")

        // when
        viewModel.onConfirmPasswordChanged("Password2")

        // then
        currentState.confirmPasswordErrorMsg.isEqualTo(
                R.string.JOIN_NOW_CONFIRM_PASSWORD_MATCH_ERROR_TITLE
        )
    }

    @Test
    fun `given onConfirmPasswordChanged called when password and confirmPassword are not same then verify state is updated correctly`() {
        // given
        setupViewModel()
        viewModel.onPasswordChanged("Password1")

        // when
        viewModel.onConfirmPasswordChanged("Password2")

        // then
        currentState.confirmPasswordErrorMsg.isEqualTo(
                R.string.JOIN_NOW_CONFIRM_PASSWORD_MATCH_ERROR_TITLE,
        )
        currentState.confirmPassword.isEqualTo("Password2")
        currentState.activateCustomerApiError.isEqualTo(null)
    }

    @Test
    fun `given confirmPasswordCallback called when password and confirmPassword are the same then verify state is updated correctly`() {
        // given
        setupViewModel()

        // when
        viewModel.onConfirmPasswordChanged("Password1")
        viewModel.onPasswordChanged("Password1")

        // then
        currentState.confirmPasswordErrorMsg.isNull()
        currentState.confirmPassword.isEqualTo("Password1")
        currentState.activateCustomerApiError.isEqualTo(null)
    }

    @Test
    fun `given areInputsValid called when password is empty then verify it returns false `() {
        // given
        setupViewModel()

        // when
        val areInputsValid = viewModel.areInputsValid()

        // then
        areInputsValid.isFalse()
    }

    @Test
    fun `given areInputsValid called when password and confirmPassword are not same then verify it returns false `() {
        // given
        setupViewModel()
        viewModel.onPasswordChanged("Password1")
        viewModel.onConfirmPasswordChanged("Password2")

        // when
        val areInputsValid = viewModel.areInputsValid()

        // then
        areInputsValid.isFalse()
    }

    @Test
    fun `given areInputsValid called when isValidNewPassword is false then verify it returns false `() {
        // given
        setupViewModel()
        viewModel.onPasswordChanged("password")
        viewModel.onConfirmPasswordChanged("password")

        // when
        val areInputsValid = viewModel.areInputsValid()

        // then
        areInputsValid.isFalse()
    }

    @Test
    fun `given areInputsValid called when password and confirmPassword are same then verify it returns true `() {
        // given
        setupMockData()
        setupViewModel()
        viewModel.onEmailAddressChanged("valid@email.com")
        viewModel.onConfirmPasswordChanged("Password1")
        viewModel.onPasswordChanged("Password1")

        // when
        val areInputsValid = viewModel.areInputsValid()

        // then
        areInputsValid.isTrue()
    }

    @Test
    fun `given onSubmitClicked clicked when all fields valid is true then verify isSubmitButtonLoading is true`() {
        // given
        coEvery {
            userRepository.activateCustomer(
                    "MRIS", any(), any(), any(), any(), any(), any(), any()
            )
        } returns LoadingState.Loading(null)
        setupMockData()
        setupViewModel()
        viewModel.onEmailAddressChanged("valid@email.com")
        viewModel.onConfirmPasswordChanged("Password1")
        viewModel.onPasswordChanged("Password1")

        // when
        viewModel.onSubmitClicked()

        // then
        currentState.isSubmitButtonLoading.isTrue()
    }

    @Test
    fun `given onSubmitClicked clicked when all fields are valid and activateCustomer is success then verify trackActivateAccountClick is triggered`() {
        // given
        setupActivateCustomerMockData()
        setupMockData()
        setupViewModel()
        viewModel.onEmailAddressChanged("valid@email.com")
        viewModel.onConfirmPasswordChanged("Password1")
        viewModel.onPasswordChanged("Password1")
        // when
        viewModel.onSubmitClicked()

        // then
        currentState.isSubmitButtonLoading.isFalse()
        verify {
            activateCustomerAnalytics.trackActivateAccountClick()
        }
    }

    @Test
    fun `given onSubmitClicked clicked when all fields are valid and activateCustomer is Error then verify isSubmitButtonLoading is false`() {
        // given
        coEvery {
            userRepository.activateCustomer(
                    "MRIS", any(), any(), any(), any(), any(), any(), any()
            )
        } returns LoadingState.Error(error = ApiError(message = "error", httpStatus = 401))

        setupMockData()
        setupViewModel()
        viewModel.onConfirmPasswordChanged("Password1")
        viewModel.onPasswordChanged("Password1")

        // when
        viewModel.onSubmitClicked()

        // then
        currentState.isSubmitButtonLoading.isFalse()
    }

    @Test
    fun `given onSubmitClicked clicked when signInPerformViaEAA is called and signInUserViaEAA is success then verify NavigateHomeEvent triggered`() {
        // given
        coEvery {
            signInRepository.signInUserViaEAA(any(), any())
        } returns LoadingState.Success(
                defaultData<EAASignInModel>()
        )

        setupActivateCustomerMockData()
        setupMockData()
        setupViewModel()
        viewModel.onEmailAddressChanged("valid@email.com")
        viewModel.onConfirmPasswordChanged("Password1")
        viewModel.onPasswordChanged("Password1")

        // when
        viewModel.onSubmitClicked()

        // then
        verifyEvent(ActivateCustomerDialogEvent.NavigateHomeEvent)
    }

    @Test
    fun `given onSubmitClicked clicked when signInPerformViaEAA is called and signInUserViaEAA is success then verify authmanager saveEaaSignInInfo triggered`() {
        // given
        coEvery {
            signInRepository.signInUserViaEAA(any(), any())
        } returns LoadingState.Success(
                defaultData<EAASignInModel>().copy(
                        altCustomerId = "customer_id"
                )
        )

        setupActivateCustomerMockData()
        setupMockData()
        setupViewModel()
        viewModel.onEmailAddressChanged("valid@email.com")
        viewModel.onConfirmPasswordChanged("Password1")
        viewModel.onPasswordChanged("Password1")

        // when
        viewModel.onSubmitClicked()

        // then
        verify { authManager.saveEaaSignInInfo(any(), any()) }
    }

    @Test
    fun `given onSubmitClicked clicked when signInPerformViaEAA is called and signInUserViaEAA is error then verify state is updated correctly`() {
        // given
        coEvery {
            signInRepository.signInUserViaEAA(any(), any())
        } returns LoadingState.Error(
                error = ApiError(
                        message = "Error",
                        code = "INVALID_PASSWORD_ERROR"
                )
        )

        setupActivateCustomerMockData()
        setupMockData()
        setupViewModel()
        viewModel.onEmailAddressChanged("valid@email.com")
        viewModel.onConfirmPasswordChanged("Password1")
        viewModel.onPasswordChanged("Password1")

        // when
        viewModel.onSubmitClicked()

        // then
        currentState.isSubmitButtonLoading.isFalse()
        currentState.activateCustomerApiError.isEqualTo("Error")
    }

    @Test
    fun `given onSubmitClicked clicked when all fields are valid but emailAddress is empty then verify state is updated correctly`() {
        // given
        setupMockData()
        setupViewModel()

        // when
        viewModel.onSubmitClicked()

        // then
        currentState.emailAddressErrorMsg.isEqualTo(R.string.EDIT_GUEST_INFO_EMAIL_ERROR_TITLE)
    }

    @Test
    fun `given onSubmitClicked clicked when all fields are valid but Password is empty then verify state is updated correctly`() {
        // given
        setupMockData()
        setupViewModel()
        viewModel.updateUserData(
                firstName = "FirstName",
                lastName = "LastName",
                countryCode = "US",
                zipCode = "50123",
                memberNumber = "71234567",
                emailAddress = "test@mailinator.com",
                phone = ""
        )

        // when
        viewModel.onSubmitClicked()

        // then
        currentState.showPasswordRules.isTrue()
    }

    @Test
    fun `given onSubmitClicked clicked when all fields are valid but password is empty and confirmPassword is not empty then verify state is updated correctly`() {
        // given
        setupMockData()
        setupViewModel()
        viewModel.updateUserData(
                firstName = "FirstName",
                lastName = "LastName",
                countryCode = "US",
                zipCode = "50123",
                memberNumber = "71234567",
                emailAddress = "test@mailinator.com",
                phone = ""
        )
        viewModel.onConfirmPasswordChanged("Password1")

        // when
        viewModel.onSubmitClicked()

        // then
        currentState.confirmPasswordErrorMsg.isEqualTo(R.string.JOIN_NOW_CONFIRM_PASSWORD_MATCH_ERROR_TITLE)
    }

    @Test
    fun `given updateUserData called then verify state updated correctly`() {
        // given
        setupViewModel()

        // when
        viewModel.updateUserData(
                firstName = "FirstName",
                lastName = "LastName",
                countryCode = "US",
                zipCode = "50123",
                memberNumber = "71234567",
                emailAddress = "test@mailinator.com",
                phone = "+123456789"
        )

        // then
        currentState.firstName.isEqualTo("FirstName")
        currentState.surname.isEqualTo("LastName")
        currentState.countryCode.isEqualTo("US")
        currentState.zipCode.isEqualTo("50123")
        currentState.memberNumber.isEqualTo("71234567")
        currentState.emailAddress.isEqualTo("test@mailinator.com")
        currentState.mobile.isEqualTo("+123456789")
    }

    @Test
    fun `given cn user activated account when open the activated page then display the ui correctly`() {
        // given
        setupViewModel()
        val originalLocale = Locale.getDefault()
        Locale.setDefault(Locale.CHINA)
        val countryDialingCodeLookUpModel = defaultData<LookupModel>().copy(
                typeId = "countryDialingLookup",
                dataItemList = listOf(
                        DataItem("CN", "China", "China"),
                ),
                label = "countryDialingLookup"
        )
        coEvery {
            contentResolver.getString(
                    R.string.JOIN_NOW_EMAIL_ADDRESS_TITLE_FOR_CHINA
            )
        } returns "email(optional)"
        coEvery {
            contentResolver.getString(
                    R.string.EDIT_PROFILE_MOBILE_PHONE_TITLE
            )
        } returns "phone"
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_FEATURE
            )
        } returns true
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_ACTIVATED_FEATURE
            )
        } returns true
        every { lookupsRepository.countryDialingCode } returns mockModelStateSuccess(
                countryDialingCodeLookUpModel
        )

        // when
        viewModel.updateUserData(
                firstName = "FirstName",
                lastName = "LastName",
                countryCode = "CN",
                zipCode = "50123",
                memberNumber = "71234567",
                emailAddress = "test@mailinator.com",
                phone = "+123456789"
        )

        //then
        currentState.countryCode.isEqualTo("CN")
        currentState.mobile.isEqualTo("+123456789")
        currentState.emailHintText.isEqualTo(R.string.JOIN_NOW_EMAIL_ADDRESS_TITLE_FOR_CHINA)
        currentState.mobileTitle.isEqualTo(R.string.EDIT_PROFILE_MOBILE_PHONE_TITLE)
        currentState.isChineseLocal.isEqualTo(true)
        Locale.setDefault(originalLocale)
    }

    private fun setupMockData() {
        Locale.setDefault(Locale.US)

        val key = ContentResponse.KEY_LINK_SIGNUP + ("_en")
        val json = "{\n" +
                "            \"character.requirement.form.text\" : \"^.{8,20}\$\",\n" +
                "            \"upper.case.required.form.text\": \"^(?=.*[A-Z]).*\$\",\n" +
                "            \"lower.case.required.form.text\": \"^(?=.*[a-z]).*\$\",\n" +
                "            \"number.special.character.required.form.text\": \"^(?=.*[0-9\$!#&@?%=_-])[A-Za-z0-9\$!#&@?%=_-]*\$\",\n" +
                "            \"password.matches.number.special.character.required.form.textwith.history\": \"^(?=.*[0-9\$!#&@?%=_-])[A-Za-z0-9\$!#&@?%=_-]*\$\"\n" +
                "        }"
        val gson = GsonBuilder().serializeNulls().create()
        val rules = gson.fromJson(json, Rules::class.java)

        every { configRepository.config() } returns flowOf(
                defaultData<ConfigModel>().copy(
                        mobilePasswordRulesHashMap = mapOf(
                                Pair(key, rules)
                        ),
                        mobileNativeAppLinks = mapOf(
                                Pair(
                                        ConfigModelKeys.KEY_CONTACT_MEMBER_SUPPORT_URL,
                                        "www.marriott.com"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_ABOUT_PRIVACY_URL,
                                        "https://www.marriott.com"
                                ),
                        ),
                        mNativeAppPhoneNumbers = mapOf(
                                Pair(
                                        "${ConfigModelKeys.CURRENT_LOCALE}${Locale.getDefault().country}",
                                        "9012345678"
                                )
                        ),
                )
        )
    }

    private fun setupActivateCustomerMockData() {
        coEvery {
            userRepository.activateCustomer(
                    "MRIS", any(), any(), any(), any(), any(), any(), any()
            )
        } returns LoadingState.Success(
                defaultData<ActivateCustomerModel>().copy(
                        rewardsNumber = "71124678",
                        status = "Account is activated\n"
                )
        )
    }

}
