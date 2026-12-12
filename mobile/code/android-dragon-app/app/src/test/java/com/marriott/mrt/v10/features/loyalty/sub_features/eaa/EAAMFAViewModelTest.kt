package com.marriott.mrt.v10.features.loyalty.sub_features.eaa

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isNull
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.signIn.ChallengeUserSignInModel
import com.marriott.mrt.v10.core.persistence.models.signIn.EAASignInModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.signin.SignInRepository
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.features.common.mfa.view_model.MFAAnalytics
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.eaa.view.EAAMFAFragmentArgs
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.eaa.view_model.EAAMFAEvents
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.eaa.view_model.EAAMFAViewModel
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.eaa.view_model.EAAMFAViewState
import com.marriott.mrt.v10.features.loyalty.sub_features.view.adapter.model.mfa.MFAEditPersonalInfoChangePasswordListItemActions
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import io.mockk.unmockkObject
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import java.util.Locale

class EAAMFAViewModelTest :
    MarriottBaseViewModelTest<EAAMFAViewState, EAAMFAEvents, EAAMFAViewModel>() {

    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val signInRepository: SignInRepository = mockk(relaxed = true)
    private val mfaAnalytics: MFAAnalytics = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)

    override fun viewModelProvider() = EAAMFAViewModel(
            configRepository = configRepository,
            contentResolver = contentResolver,
            signInRepository = signInRepository,
            mfaAnalytics = mfaAnalytics,
            authManager = authManager
    )

    override fun setup() {
        mockkObject(LocaleUtils)
    }

    override fun tearDown() {
        super.tearDown()
        unmockkAll()
        unmockkObject(LocaleUtils)
    }

    @Test
    fun `given viewmodel initialized when building initial state then check initial state built correctly`() {
        // given
        setupViewModel()

        // when
        val viewState = viewModel.buildInitialState()

        //then
        viewState.otpViaTypeList.isEmpty()
        viewState.noneVisible.isFalse()
        viewState.isOTPViewEnabled.isFalse()
        viewState.isResendOtp.isFalse()
        viewState.sessionId.isNull()
        viewState.verificationCode.isEmpty()
        viewState.codeSentViaText.isEmpty()
        viewState.codeSentTipText.isEmpty()
        viewState.codeSentViaColon.isEmpty()
        viewState.errorMessage.isNull()
        viewState.isVerifyButtonLoading.isFalse()
        viewState.helpCenterTitle.isNull()
        viewState.helpCenterEndImageIcon.isNull()
    }

    @Test
    fun `given viewmodel initialized when isEnglishLocale is true then check initial state built correctly`() {
        // given
        every { LocaleUtils.isEnglishLocale() } returns true
        setUpInitialMocks()
        setupViewModel()

        //then
        currentState.codeSentViaColon isEqualTo ":"
        currentState.helpCenterTitle isEqualTo R.string.VISIT_HELP_CENTER_TEXT
        currentState.helpCenterEndImageIcon isEqualTo R.drawable.ic_arrow_right_10
    }

    @Test
    fun `given viewmodel initialized when isEnglishLocale is false then check initial state built correctly`() {
        // given
        every { LocaleUtils.isEnglishLocale() } returns false
        setUpInitialMocks()
        setupViewModel()

        //then
        currentState.codeSentViaColon isEqualTo ":"
        currentState.helpCenterTitle isEqualTo R.string.LOGIN_PAGE_CUSTOMER_SUPPORT_BUTTON_TITLE
        currentState.helpCenterEndImageIcon isEqualTo R.drawable.ic_call_10
    }

    @Test
    fun `given setEAAMFAArgs is called then verify state is updated correctly`() {
        //given
        setUpInitialMocks()
        setupViewModel()

        //when
        val eaaMFAArgs = EAAMFAFragmentArgs(
                eaaModel = EAASignInModel(
                        accessToken = "accessToken",
                        altCustomerId = "altCustomerId",
                        rewardsNumber = "123456789",
                        expiresIn = 5,
                        refreshToken = "refreshToken",
                        emailAddress = "test@mailinator.com",
                        phoneNumbers = listOf("1234567890"),
                        sessionId = "sessionId",
                        mfaOptions = listOf("OOB_SMS"),
                        otpRequired = true
                )
        )
        viewModel.setEAAMFAArgs(eaaMFAArgs)
        TLogger.d("TAG", "Bharathi TEST: ${currentState.otpViaTypeList}")
        //then
        currentState.sessionId isEqualTo "sessionId"
        currentState.noneVisible isEqualTo false
    }

    @Test
    fun `given viewModel initialized when verificationCodeText is called then verify verificationCode is updated correctly`() {
        //given
        setupViewModel()

        //when
        viewModel.onVerificationCodeTextChanged("123456")

        //then
        currentState.verificationCode.isEqualTo("123456")
    }

    @Test
    fun `given viewModel initialized when onClickBackButton is called then verify NavigateBackEvent event is triggered`() {
        //given
        every {
            authManager.isFirstSignIn
        } returns false
        setupViewModel()

        //when
        viewModel.onClickBackButton()

        //then
        verifyEvent(EAAMFAEvents.NavigateBackEvent(isFirstSignIn = false))
    }

    @Test
    fun `given viewModel initialized when onClickVisitHelpCenter is called and isEnglishLocale is true then verify NavigateVisitHelpCenterEvent event is triggered`() {
        //given
        every { LocaleUtils.isEnglishLocale() } returns true
        setUpInitialMocks()
        setupViewModel()

        //when
        viewModel.onClickVisitHelpCenter()

        //then
        verifyEvent(EAAMFAEvents.NavigateVisitHelpCenterEvent("https://www.marriott.com"))
    }

    @Test
    fun `given viewModel initialized when onClickVisitHelpCenter is called and isEnglishLocale is false then verify OpenNativePhoneDialer event is triggered`() {
        //given
        every { LocaleUtils.isEnglishLocale() } returns false
        setUpInitialMocks()
        setupViewModel()

        //when
        viewModel.onClickVisitHelpCenter()

        //then
        verifyEvent(EAAMFAEvents.OpenNativePhoneDialer("9012345678"))
    }

    @Test
    fun `given viewModel initialized when onClickTermsAndConditions is called then verify NavigateToTermsAndConditions event is triggered`() {
        //given
        setUpInitialMocks()
        setupViewModel()

        //when
        viewModel.onClickTermsAndConditions()

        //then
        verifyEvent(EAAMFAEvents.NavigateToTermsAndConditions("www.marriott.com"))
    }

    @Test
    fun `given viewModel initialized when onClickContactCustomerCareButton is called then verify NavigateToTermsAndConditions event is triggered`() {
        //given
        setUpInitialMocks()
        setupViewModel()

        //when
        viewModel.onClickContactCustomerCareButton()

        //then
        verifyEvent(EAAMFAEvents.OpenNativePhoneDialer("9123456789"))
    }

    @Test
    fun `given viewModel initialized when onClickRequestANewOne is called then verify state is updated correctly`() {
        //given
        setupViewModel()

        //when
        viewModel.onClickRequestANewOne()

        //then
        currentState.isOTPViewEnabled.isFalse()
        currentState.errorMessage.isNull()
        currentState.verificationCode.isEmpty()
        currentState.isResendOtp.isTrue()
    }

    @Test
    fun `given viewModel initialized when onCantAccessCodeInfoPressed is called then verify ShowMessageDialog event is triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onCantAccessCodeInfoPressed()

        //then
        verifyEvent(
                EAAMFAEvents.ShowMessageDialog(
                        R.string.OTP_CANT_ACCESS_CODE_TITLE,
                        R.string.OTP_CANT_ACCESS_CODE_BODY,
                        R.string.CONTACT_US_LABEL
                )
        )
    }

    @Test
    fun `given handleMessage is called when buttonPressed is true then verify NavigateToWebView event is not triggered`() {
        //given
        setUpInitialMocks()
        setupViewModel()

        //when
        viewModel.handleMessage(
                buttonPressed = true,
                buttonRes = R.string.OTP_SEND_CODE_BUTTON_TITLE
        )

        //then
        verifyEvent(EAAMFAEvents.NavigateToWebView("https://www.marriott.com"), exactly = 0)
    }

    @Test
    fun `given handleMessage is called when buttonPressed is false then verify NavigateToWebView event is not triggered`() {
        //given
        setUpInitialMocks()
        setupViewModel()

        //when
        viewModel.handleMessage(buttonPressed = false, buttonRes = R.string.CONTACT_US_LABEL)

        //then
        verifyEvent(EAAMFAEvents.NavigateToWebView("https://www.marriott.com"), exactly = 0)
    }

    @Test
    fun `given handleMessage is called when buttonPressed is false and buttonRes is not CONTACT_US_LABEL then verify NavigateToWebView event is not triggered`() {
        //given
        setUpInitialMocks()
        setupViewModel()

        //when
        viewModel.handleMessage(
                buttonPressed = false,
                buttonRes = R.string.OTP_SEND_CODE_BUTTON_TITLE
        )

        //then
        verifyEvent(EAAMFAEvents.NavigateToWebView("https://www.marriott.com"), exactly = 0)
    }

    @Test
    fun `given handleMessage is called when buttonPressed is true and buttonRes is CONTACT_US_LABEL then verify NavigateToWebView event is not triggered`() {
        //given
        setUpInitialMocks()
        setupViewModel()

        //when
        viewModel.handleMessage(buttonPressed = true, buttonRes = R.string.CONTACT_US_LABEL)

        //then
        verifyEvent(EAAMFAEvents.NavigateToWebView("https://www.marriott.com"))
    }

    @Test
    fun `given onClickVerify is called when verificationCode is empty then verify state is updated correctly`() {
        //given
        setUpInitialMocks()
        setupViewModel()

        //when
        viewModel.onClickVerify()

        //then
        currentState.errorMessage?.isNotEmpty()
        currentState.isVerifyButtonLoading.isFalse()
    }

    @Test
    fun `given onClickVerify is called when signInUserEAAWithOTP is called with Loading State is Loading then verify state is updated correctly`() {
        //given
        coEvery {
            signInRepository.signInUserEAAWithOTP(
                    "123456", ""
            )
        } returns LoadingState.Loading(null)
        setUpInitialMocks()
        setupViewModel()
        viewModel.onVerificationCodeTextChanged("123456")

        //when
        viewModel.onClickVerify()

        //then
        currentState.errorMessage.isNull()
        currentState.isVerifyButtonLoading.isTrue()
    }

    @Test
    fun `given onClickVerify is called when signInUserEAAWithOTP is called with Loading State Success then verify NavigateToApp event is triggered`() {
        //given
        coEvery {
            signInRepository.signInUserEAAWithOTP(
                    "123456", ""
            )
        } returns LoadingState.Success(
                defaultData<EAASignInModel>().copy(
                        accessToken = "accessToken",
                        altCustomerId = "altCustomerId",
                        rewardsNumber = "123456789",
                        expiresIn = 5,
                        refreshToken = "refreshToken",
                        emailAddress = "test@mailinator.com",
                        phoneNumbers = listOf("1234567890", "9123456789"),
                        sessionId = "sessionId",
                        mfaOptions = listOf("OOB_SMS", "OTP_EMAIL"),
                        otpRequired = true
                )
        )
        setUpInitialMocks()
        setupViewModel()
        viewModel.onVerificationCodeTextChanged("123456")

        //when
        viewModel.onClickVerify()

        //then
        verify { authManager.saveEaaSignInOtpCompleteInfo("accessToken", 5, "refreshToken", "123456789") }
        verifyEvent(EAAMFAEvents.NavigateToApp)
    }

    @Test
    fun `given onClickVerify is called when signInUserEAAWithOTP is called with Loading State is Error then verify ADAInvalidCodeFocus event is triggered`() {
        //given
        coEvery {
            signInRepository.signInUserEAAWithOTP(
                    "123456", ""
            )
        } returns LoadingState.Error(
                error = ApiError(
                        message = "Error",
                        code = "400"
                )
        )
        setUpInitialMocks()
        setupViewModel()
        viewModel.onVerificationCodeTextChanged("123456")

        //when
        viewModel.onClickVerify()

        //then
        currentState.errorMessage?.isNotEmpty()
        currentState.isVerifyButtonLoading.isFalse()
        verifyEvent(EAAMFAEvents.ADAInvalidCodeFocus)
    }

    @Test
    fun `given signInUserEAAWithOTP is called with Loading State and is throwing Maximum OTP attempts Error when clicked on VerifyOTP button then verify NavigateBackEvent event is triggered`() {
        //given
        coEvery {
            signInRepository.signInUserEAAWithOTP(
                    "123456", ""
            )
        } returns LoadingState.Error(
                error = ApiError(
                        message = "Maximum attempts exceeded. One-time password revoked.",
                        field = "max.otp.attempts.exceeded",
                        code = "400"
                )
        )
        every {
            authManager.isFirstSignIn
        } returns false
        setUpInitialMocks()
        setupViewModel()
        viewModel.onVerificationCodeTextChanged("123456")

        //when
        viewModel.onClickVerify()

        //then
        currentState.errorMessage?.isNotEmpty()
        currentState.isVerifyButtonLoading.isFalse()
        verifyEvent(
            EAAMFAEvents.NavigateBackEvent(
                    isFirstSignIn = false,
                    displayMessage = "Maximum attempts exceeded. One-time password revoked."
            )
        )
    }

    @Test
    fun `given signInUserEAAWithOTP is called with Loading State and is throwing Invalid OTP Error when clicked on VerifyOTP button then verify NavigateBackEvent event is triggered`() {
        //given
        coEvery {
            signInRepository.signInUserEAAWithOTP(
                    "123456", ""
            )
        } returns LoadingState.Error(
                error = ApiError(
                        message = "Invalid OTP",
                        field = "invalid.otp.attempt",
                        code = "400"
                )
        )
        setUpInitialMocks()
        setupViewModel()
        viewModel.onVerificationCodeTextChanged("123456")

        //when
        viewModel.onClickVerify()

        //then
        verifyEvent(EAAMFAEvents.DisplayOTPOptionsErrorMessage("Invalid OTP"))
        currentState.isVerifyButtonLoading.isFalse()
        verifyEvent(EAAMFAEvents.ADAInvalidCodeFocus)
    }

    @Test
    fun `given signInUserEAAWithOTP is called with Loading State and is throwing Error as null when clicked on VerifyOTP button then verify NavigateBackEvent event is triggered`() {
        //given
        coEvery {
            signInRepository.signInUserEAAWithOTP(
                    "123456", ""
            )
        } returns LoadingState.Error(
                error = ApiError(
                        message = null,
                        field = null,
                        code = "400"
                )
        )
        every {
            contentResolver.getString(R.string.GENERAL_RETRY_MESSAGE)
        } returns "RetryMessage"
        setUpInitialMocks()
        setupViewModel()
        viewModel.onVerificationCodeTextChanged("123456")

        //when
        viewModel.onClickVerify()

        //then
        verifyEvent(EAAMFAEvents.DisplayOTPOptionsErrorMessage("RetryMessage"))
        currentState.isVerifyButtonLoading.isFalse()
        verifyEvent(EAAMFAEvents.ADAInvalidCodeFocus)
    }

    @Test
    fun `given onClickSubmit is called when selectedOtpType is null then verify DisplayOTPOptionsErrorMessage event is triggered`() {
        //given
        every {
            contentResolver.getString(
                    R.string.STAY_SERVICES_SELECT_ITEM_ERROR
            )
        } returns "Please select an item before submitting"
        setUpInitialMocks()
        setupViewModel()

        //when
        viewModel.onClickSubmit()

        //then
        verifyEvent(
                EAAMFAEvents.DisplayOTPOptionsErrorMessage(
                        "Please select an item before submitting"
                )
        )
    }

    @Test
    fun `given onClickSubmit is called when selectedOtpType is not null then verify signInOTPChallenge is called`() {
        // given
        val action: MFAEditPersonalInfoChangePasswordListItemActions = mockk()
        justRun {
            action.onOTPRadioButtonClicked(any())
        }

        coEvery {
            signInRepository.signInOTPChallenge(
                    sessionId = "sessionId",
                    mfaOptionType = "OOB_SMS",
                    phoneNumber = "1234567890",
                    emailAddress = "test@mailinator.com",
                    isResendOtp = false,
                    isElevatedToken = false
            )
        } returns LoadingState.Loading()

        val eaaMFAArgs = EAAMFAFragmentArgs(
                eaaModel = EAASignInModel(
                        accessToken = "accessToken",
                        altCustomerId = "altCustomerId",
                        rewardsNumber = "123456789",
                        expiresIn = 5,
                        refreshToken = "refreshToken",
                        emailAddress = "test@mailinator.com",
                        phoneNumbers = listOf("1234567890"),
                        sessionId = "sessionId",
                        mfaOptions = listOf("OOB_SMS"),
                        otpRequired = true
                )
        )

        setUpInitialMocks()
        setupViewModel()
        viewModel.setEAAMFAArgs(eaaMFAArgs)

        //when
        viewModel.onClickSubmit()

        //then
        coVerify {
            signInRepository.signInOTPChallenge(
                    sessionId = "sessionId",
                    mfaOptionType = "OOB_SMS",
                    phoneNumber = "1234567890",
                    emailAddress = "test@mailinator.com",
                    isResendOtp = false,
                    isElevatedToken = false
            )
        }
        currentState.errorMessage.isNull()
        currentState.isVerifyButtonLoading.isTrue()
    }

    @Test
    fun `given onClickSubmit is called when signInOTPChallenge is called and is success then verify state is updated correctly and ADAVerifyCodeFocus event is triggered`() {
        // given
        val action: MFAEditPersonalInfoChangePasswordListItemActions = mockk()
        justRun {
            action.onOTPRadioButtonClicked(any())
        }

        coEvery {
            signInRepository.signInOTPChallenge(
                    sessionId = "sessionId",
                    mfaOptionType = "OOB_SMS",
                    phoneNumber = "1234567890",
                    emailAddress = "test@mailinator.com",
                    isResendOtp = false,
                    isElevatedToken = false
            )
        } returns LoadingState.Success(defaultData<ChallengeUserSignInModel>())

        val eaaMFAArgs = EAAMFAFragmentArgs(
                eaaModel = EAASignInModel(
                        accessToken = "accessToken",
                        altCustomerId = "altCustomerId",
                        rewardsNumber = "123456789",
                        expiresIn = 5,
                        refreshToken = "refreshToken",
                        emailAddress = "test@mailinator.com",
                        phoneNumbers = listOf("1234567890"),
                        sessionId = "sessionId",
                        mfaOptions = listOf("OOB_SMS"),
                        otpRequired = true
                )
        )

        setUpInitialMocks()
        setupViewModel()
        viewModel.setEAAMFAArgs(eaaMFAArgs)

        //when
        viewModel.onClickSubmit()

        //then
        currentState.isOTPViewEnabled.isTrue()
        currentState.errorMessage.isNull()
        currentState.isVerifyButtonLoading.isFalse()
        verify { mfaAnalytics.trackState(MFAAnalytics.PAGE_OTP_SUBMIT) }
        verifyEvent(EAAMFAEvents.ADAVerifyCodeFocus)
    }

    @Test
    fun `given onClickSubmit is called when signInOTPChallenge is called and is error then verify state is updated correctly and DisplayOTPOptionsErrorMessage event is triggered`() {
        // given
        val action: MFAEditPersonalInfoChangePasswordListItemActions = mockk()
        justRun {
            action.onOTPRadioButtonClicked(any())
        }

        coEvery {
            signInRepository.signInOTPChallenge(
                    sessionId = "sessionId",
                    mfaOptionType = "OOB_SMS",
                    phoneNumber = "1234567890",
                    emailAddress = "test@mailinator.com",
                    isResendOtp = false,
                    isElevatedToken = false
            )
        } returns LoadingState.Error(
                defaultData<ChallengeUserSignInModel>().copy(
                        statusMessage = "Wrong OTP"
                )
        )

        val eaaMFAArgs = EAAMFAFragmentArgs(
                eaaModel = EAASignInModel(
                        accessToken = "accessToken",
                        altCustomerId = "altCustomerId",
                        rewardsNumber = "123456789",
                        expiresIn = 5,
                        refreshToken = "refreshToken",
                        emailAddress = "test@mailinator.com",
                        phoneNumbers = listOf("1234567890"),
                        sessionId = "sessionId",
                        mfaOptions = listOf("OOB_SMS"),
                        otpRequired = true
                )
        )

        setUpInitialMocks()
        setupViewModel()
        viewModel.setEAAMFAArgs(eaaMFAArgs)

        //when
        viewModel.onClickSubmit()

        //then
        currentState.isVerifyButtonLoading.isFalse()
    }

    @Test
    fun `given onDialogDismiss is called when signInSuccessful is true then verify postSignInStatus is triggered`() {
        //given
        coEvery {
            signInRepository.signInUserEAAWithOTP(
                    "123456", ""
            )
        } returns LoadingState.Success(
                defaultData<EAASignInModel>().copy(
                        accessToken = "accessToken",
                        altCustomerId = "altCustomerId",
                        expiresIn = 5,
                        refreshToken = "refreshToken",
                        emailAddress = "test@mailinator.com",
                        phoneNumbers = listOf("1234567890", "9123456789"),
                        sessionId = "sessionId",
                        mfaOptions = listOf("OOB_SMS", "OTP_EMAIL"),
                        otpRequired = true
                )
        )
        setUpInitialMocks()
        setupViewModel()
        viewModel.onVerificationCodeTextChanged("123456")
        viewModel.onClickVerify()

        //when
        viewModel.onDialogDismiss()

        //then
        verify { authManager.postSignInStatus(AuthStatus.UserSignedInSuccess) }
    }

    @Test
    fun `given onDialogDismiss is called when signInSuccessful is false then verify cancelledTransaction is triggered`() {
        //given

        setUpInitialMocks()
        setupViewModel()

        //when
        viewModel.onDialogDismiss()

        //then
        verify(exactly = 0) { authManager.postSignInStatus(AuthStatus.UserSignedInSuccess) }
    }

    private fun setUpInitialMocks() {
        every { configRepository.config() } returns flowOf(
                defaultData<ConfigModel>().copy(
                        mobileNativeAppLinks = mapOf(
                                Pair(
                                        ConfigModelKeys.KEY_SMS_TERMS_CONDITION_PAGE_URL,
                                        "www.marriott.com"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_CONTACT_MEMBER_SUPPORT_URL,
                                        "https://www.marriott.com"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_LOYALTY_PROGRAM_CUSTOMER_SUPPORT_MARRIOTT_URL,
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
}
