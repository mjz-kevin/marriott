package com.marriott.mrt.v10.features.common.mfa.view_model

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ConsumerFeatureTypes
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isNull
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppPhoneNumbers
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.hrt.HrtRequiredModel
import com.marriott.mrt.v10.core.persistence.models.hrt.Phone
import com.marriott.mrt.v10.core.persistence.models.user.FeatureDetailModel
import com.marriott.mrt.v10.core.persistence.models.user.FeatureModel
import com.marriott.mrt.v10.core.persistence.models.user.FeaturesByGroupModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.repositories.assess_customer_risks.GQLAssessCustomerRiskInfoBuilder.OneTimePasswordErrorCodes.OTP_MAX_ATTEMPTS_EXCEEDED
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.signin.SignInRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.features.common.mfa.utils.MFAUtils
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.util.ProfileRefreshEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.util.ProfileRefreshUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.CONSENT_YES
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.NudgeUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.view.adapter.model.mfa.MFAEditPersonalInfoChangePasswordListItemActions
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.MFACheckInEvent
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.MFASecureYourAccountAnalytics
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import io.mockk.coEvery
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Ignore
import org.junit.Test
import org.mockito.kotlin.any
import kotlin.time.Duration.Companion.milliseconds

class MFAViewModelTest : MarriottBaseViewModelTest<MFAViewState, MFAEvents, MFAViewModel>() {

    private val userRepository: UserRepository = mockk(relaxed = true)
    private val signInRepository: SignInRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val mfaAnalytics: MFAAnalytics = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val mfaSecureYourAccountAnalytics: MFASecureYourAccountAnalytics = mockk(relaxed = true)
    private val nudgeUtils: NudgeUtils = mockk(relaxed = true)
    private val mfaUtils: MFAUtils = mockk(relaxed = true)
    private val profileRefreshUtils: ProfileRefreshUtils = mockk(relaxed = true)
    private var userInfoModel: UserInfoModel = mockk(relaxed = true)

    private val nudgeDelayTimeMillis = 1500L

    override fun viewModelProvider() = MFAViewModel(
            userRepository = userRepository,
            signInRepository = signInRepository,
            contentResolver = contentResolver,
            configRepository = configRepository,
            mfaAnalytics = mfaAnalytics,
            authManager = authManager,
            featureFlagRepository = featureFlagRepository,
            tripsRepository = tripsRepository,
            mfaSecureYourAccountAnalytics = mfaSecureYourAccountAnalytics,
            nudgeUtils = nudgeUtils,
            mfaUtils = mfaUtils,
            profileRefreshUtils = profileRefreshUtils,
    )

    override fun setup() {
        super.setup()
        mockkObject(LocaleUtils)
        setUpInitialMocks()
    }

    override fun tearDown() {
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `given viewmodel is initialized verify initial state is built correctly`() {
        //given
        setupViewModel()

        //when
        val viewState = viewModel.buildInitialState()

        //then
        with(viewState) {
            otpViaTypeList isEqualTo listOf(
                    SkeletonLoaderItem(R.layout.loyalty_item_confirm_your_identity_skeleton_view_10)
            )
            noneVisible.isFalse()
            isOTPViewEnabled.isFalse()
            isResendOtp.isFalse()
            isSkippable.isFalse()
            transactionId.isNull()
            verificationCode.isEmpty()
            codeSentViaText.isEmpty()
            errorMessage.isNull()
            isVerifyButtonLoading.isFalse()
            isSubmitButtonLoading.isFalse()
            headerTitle isEqualTo R.string.OTP_OPTIONS_SCREEN_TITLE_TEXT
            helpCenterTitle.isNull()
            helpCenterEndImageIcon.isNull()
        }
    }

    @Test
    fun `given viewmodel is initialized when verificationCodeText is called then verify verificationCode is updated correctly`() {
        //given
        setupViewModel()

        //when
        viewModel.verificationCodeText("123456")

        //then
        currentState.verificationCode isEqualTo "123456"
    }

    @Test
    fun `given viewmodel is initialized when onCantAccessCodeInfoPressed then verify ShowMessageDialog is triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onCantAccessCodeInfoPressed()

        //then
        verifyEvent(
                MFAEvents.ShowMessageDialog(
                        title = R.string.OTP_CANT_ACCESS_CODE_TITLE,
                        body = R.string.OTP_CANT_ACCESS_CODE_BODY,
                        button = R.string.CONTACT_US_LABEL
                )
        )
    }

    @Test
    fun `given viewmodel is initialized and CheckInFragment when onClickBackButton then verify NavigateBackEvent is triggered`() {
        //given
        setupViewModel()
        justRun {
            tripsRepository.sendCheckInMFAEvent(MFACheckInEvent.Cancelled)
        }
        //when
        viewModel.onClickBackButton()
        viewModel.setArgs(
                navigateTo = "CheckInFragment",
                isMFAEnabled = true,
                shouldUpdateAuthPref = true,
                hrtRequiredModel = null
        )

        //then
        verifyEvents(MFAEvents.NavigateBackEvent())
    }

    @Test
    fun `given viewmodel is initialized and ProfileRefreshNudgeFragment when onClickBackButton then verify NavigateBackEvent is triggered`() {
        //given
        setupViewModel()
        justRun {
            profileRefreshUtils.sendProfileRefreshEvent(ProfileRefreshEvent.ShowProfileRefreshNudge)
        }
        //when
        viewModel.onClickBackButton()
        viewModel.setArgs(
                navigateTo = "ProfileRefreshNudgeFragment",
                isMFAEnabled = true,
                shouldUpdateAuthPref = true,
                hrtRequiredModel = null
        )

        //then
        verifyEvents(MFAEvents.NavigateBackEvent())
    }

    @Test
    fun `given hrtRequiredModel is null and navigateTo is CheckInFragment when setArgs is called then verify isSkippable is set true`() {
        runTest {
            //given
            setupViewModel()

            //when
            viewModel.setArgs(
                    navigateTo = "CheckInFragment",
                    isMFAEnabled = true,
                    shouldUpdateAuthPref = true,
                    hrtRequiredModel = null
            )

            //then
            currentState.isSkippable isEqualTo true
        }
    }

    @Test
    fun `given hrtRequiredModel is not null when setArgs is called then verify state is updated properly`() {
        runTest {
            //given
            setupViewModel()

            //when
            viewModel.setArgs(
                    navigateTo = "SecurityHubFragment",
                    isMFAEnabled = true,
                    shouldUpdateAuthPref = true,
                    hrtRequiredModel = hrtRequiredModelMock()
            )

            //then
            currentState.noneVisible isEqualTo hrtRequiredModelMock().mfaOptions?.isEmpty()
                    .getOrDefault()
            currentState.helpCenterTitle isEqualTo R.string.VISIT_HELP_CENTER_TEXT
            currentState.helpCenterEndImageIcon isEqualTo R.drawable.ic_arrow_right_10
        }
    }

    @Ignore("Disabling due to flaky test, will address in APP-41663")
    @Test
    fun `given viewmodel is initialized when onClickTermsAndConditions then verify NavigateToWebView event is triggered with KEY_SMS_TERMS_CONDITION_PAGE_URL`() {
        runTest {
            //given
            val termsAndConditionsURL = "https://www.marriott.com"
            val configModel = mockConfigModel(ConfigModelKeys.KEY_SMS_TERMS_CONDITION_PAGE_URL)
            mockkStatic(ConfigModel::getFullMobileNativeAppLink)
            every {
                configModel.getFullMobileNativeAppLink(
                        any(), any()
                )
            } returns termsAndConditionsURL

            setupViewModel()

            //when
            viewModel.onClickTermsAndConditions()

            //then
            verifyEvent(MFAEvents.NavigateToWebView(termsAndConditionsURL))
        }
    }

    @Ignore("Disabling due to flaky test, will address in APP-41663")
    @Test
    fun `given viewmodel is initialized when onClickContactCustomerCareButton then verify NavigateToWebView event is triggered`() {
        runTest {
            //given
            val phoneNumber = "18500001111"
            val configModel = mockConfigModel(ConfigModelKeys.KEY_ABOUT_PRIVACY_URL)
            mockkStatic(ConfigModel::getGenericMobileNativeAppPhoneNumbers)
            every {
                configModel.getGenericMobileNativeAppPhoneNumbers(
                        any(), any(), any()
                )
            } returns phoneNumber

            setupViewModel()

            //when
            viewModel.onClickContactCustomerCareButton()

            //then
            verifyEvent(MFAEvents.OpenNativePhoneDialer(phoneNumber))
        }
    }

    @Test
    fun `given selectedOtpType is empty when onClickSendCode is called then DisplayOTPOptionsErrorMessage event is triggered`() {
        //given
        every {
            contentResolver.getString(R.string.STAY_SERVICES_SELECT_ITEM_ERROR)
        } returns "Please select an item before submitting"
        setupViewModel()

        //when
        viewModel.onClickSendCode()

        //then
        verifyEvent(
                MFAEvents.DisplayOTPOptionsErrorMessage("Please select an item before submitting")
        )
    }

    @Test
    fun `given selectedOtpType is not empty when onClickSendCode is called then ADAVerifyCodeFocus event is triggered`() {
        //given
        coEvery {
            userRepository.generateCustomerOneTimePassword(
                    transactionId = any(),
                    authenticationMethod = any(),
                    maskedValue = any()
            )
        } returns LoadingState.Success(defaultData())
        every {
            contentResolver.getString(
                    R.string.OTP_VERIFY_SCREEN_LABEL_TEXT_DESCRIPTION,
                    contentResolver.getString(R.string.OTP_OPTIONS_TEXT_LABEL)
            )
        } returns "text"

        val action: MFAEditPersonalInfoChangePasswordListItemActions = mockk()
        justRun {
            action.onOTPRadioButtonClicked(any())
        }

        setupViewModel()
        viewModel.setArgs(
                navigateTo = "SecurityHubFragment",
                isMFAEnabled = true,
                shouldUpdateAuthPref = true,
                hrtRequiredModel = hrtRequiredModelMock()
        )

        //when
        viewModel.onClickSendCode()

        //then
        with(currentState) {
            isOTPViewEnabled isEqualTo true
            codeSentViaText isEqualTo "text"
            headerTitle isEqualTo R.string.OTP_VERIFY_SCREEN_TITLE_TEXT
            isSubmitButtonLoading isEqualTo false
        }
        verifyEvent(MFAEvents.ADAVerifyCodeFocus)
    }

    @Test
    fun `given selectedOtpType is not empty and generateCustomerOneTimePassword returns error when onClickSendCode is called then ADAVerifyCodeFocus event is triggered`() {
        //given
        coEvery {
            userRepository.generateCustomerOneTimePassword(
                    transactionId = any(),
                    authenticationMethod = any(),
                    maskedValue = any()
            )
        } returns LoadingState.Error(error = ApiError(message = "Error response"))
        every {
            contentResolver.getString(R.string.OTP_TROUBLE_SENDING_YOUR_CODE)
        } returns "We’re having trouble sending your code. Please try again."

        val action: MFAEditPersonalInfoChangePasswordListItemActions = mockk()
        justRun {
            action.onOTPRadioButtonClicked(any())
        }

        setupViewModel()
        viewModel.setArgs(
                navigateTo = "CheckInFragment",
                isMFAEnabled = true,
                shouldUpdateAuthPref = true,
                hrtRequiredModel = hrtRequiredModelMock()
        )

        //when
        viewModel.onClickSendCode()

        //then
        currentState.isSubmitButtonLoading isEqualTo false
        verifyEvent(
                MFAEvents.DisplayOTPOptionsErrorMessage(
                        "We’re having trouble sending your code. Please try again."
                )
        )
    }

    @Test
    fun `given isHrt and signInOTPChallenge returns success when onClickSendCode is called then ADAVerifyCodeFocus event is triggered`() {
        runTest {
            //given
            coEvery {
                userRepository.generateCustomerOneTimePassword(
                        transactionId = any(),
                        authenticationMethod = any(),
                        maskedValue = any()
                )
            } returns LoadingState.Success(defaultData())
            every {
                contentResolver.getString(
                        R.string.OTP_VERIFY_SCREEN_LABEL_TEXT_DESCRIPTION,
                        contentResolver.getString(R.string.OTP_OPTIONS_TEXT_LABEL)
                )
            } returns "text"

            val action: MFAEditPersonalInfoChangePasswordListItemActions = mockk()
            justRun {
                action.onOTPRadioButtonClicked(any())
            }
            val hrtRequiredModel = hrtRequiredModelMock()

            every { authManager.signInStatusFlow } returns MutableStateFlow(
                    AuthStatus.ElevatedTokenRequired(hrtRequiredModel)
            )

            coEvery {
                signInRepository.signInOTPChallenge(
                        sessionId = hrtRequiredModel.sessionId.getOrDefault(),
                        mfaOptionType = any(),
                        phoneNumber = any(),
                        emailAddress = hrtRequiredModel.emailAddress.getOrDefault(),
                        isResendOtp = false,
                        isElevatedToken = true
                )
            } returns LoadingState.Success(defaultData())

            setupViewModel()
            viewModel.setArgs(
                    navigateTo = "CheckInFragment",
                    isMFAEnabled = true,
                    shouldUpdateAuthPref = true,
                    hrtRequiredModel = hrtRequiredModel
            )

            //when
            viewModel.onClickSendCode()

            //then
            with(currentState) {
                isOTPViewEnabled isEqualTo true
                codeSentViaText isEqualTo "text"
                headerTitle isEqualTo R.string.OTP_VERIFY_SCREEN_TITLE_TEXT
            }
            verifyEvent(MFAEvents.ADAVerifyCodeFocus)
        }
    }

    @Test
    fun `given isHrt and signInOTPChallenge returns error when onClickSendCode is called then ADAVerifyCodeFocus event is triggered`() {
        runTest {
            //given
            coEvery {
                userRepository.generateCustomerOneTimePassword(
                        transactionId = any(),
                        authenticationMethod = any(),
                        maskedValue = any()
                )
            } returns LoadingState.Success(defaultData())
            every {
                contentResolver.getString(R.string.OTP_TROUBLE_SENDING_YOUR_CODE)
            } returns "error text"

            val action: MFAEditPersonalInfoChangePasswordListItemActions = mockk()
            justRun {
                action.onOTPRadioButtonClicked(any())
            }
            val hrtRequiredModel = hrtRequiredModelMock()

            every { authManager.signInStatusFlow } returns MutableStateFlow(
                    AuthStatus.ElevatedTokenRequired(hrtRequiredModel)
            )

            coEvery {
                signInRepository.signInOTPChallenge(
                        sessionId = hrtRequiredModel.sessionId.getOrDefault(),
                        mfaOptionType = any(),
                        phoneNumber = any(),
                        emailAddress = hrtRequiredModel.emailAddress.getOrDefault(),
                        isResendOtp = true,
                        isElevatedToken = true
                )
            } returns LoadingState.Error(error = ApiError(message = "Error in signInOTPChallenge"))

            setupViewModel()
            viewModel.setArgs(
                    navigateTo = "CheckInFragment",
                    isMFAEnabled = true,
                    shouldUpdateAuthPref = true,
                    hrtRequiredModel = hrtRequiredModel
            )

            //when
            viewModel.onClickSendCode()

            //then
            currentState.isSubmitButtonLoading isEqualTo false
            verifyEvent(MFAEvents.DisplayOTPOptionsErrorMessage("error text"))
        }
    }

    @Test
    fun `given viewmodel is initialized when onClickSkip is called then DisplaySkipConfirmationDialog event is triggered`() {
        //given
        setupViewModel()
        viewModel.setArgs(
                navigateTo = "CheckInFragment",
                isMFAEnabled = true,
                shouldUpdateAuthPref = true,
                hrtRequiredModel = hrtRequiredModelMock()
        )
        justRun {
            mfaSecureYourAccountAnalytics.trackMFA2StepAuthDeclineModalPageLoad()
        }
        //when
        viewModel.onClickSkip()

        //then
        verifyEvent(MFAEvents.DisplaySkipConfirmationDialog)
    }

    @Test
    fun `given viewmodel is initialized when onSkipConfirmed is called then NavigateBackEvent is called`() {
        //given
        setupViewModel()
        viewModel.setArgs(
                navigateTo = "CheckInFragment",
                isMFAEnabled = true,
                shouldUpdateAuthPref = true,
                hrtRequiredModel = hrtRequiredModelMock()
        )
        justRun {
            mfaSecureYourAccountAnalytics.trackMFA2StepAuthDeclineSelected()
            tripsRepository.sendCheckInMFAEvent(MFACheckInEvent.Skipped)
        }

        //when
        viewModel.onSkipConfirmed()

        //then
        verifyEvents(MFAEvents.NavigateBackEvent())
    }

    @Test
    fun `given verificationCodeText is empty when onClickVerify is called then state is correctly updated`() {
        //given
        every { authManager.signInStatusFlow } returns MutableStateFlow(
                AuthStatus.ElevatedTokenRequired(hrtRequiredModelMock())
        )
        setupViewModel()

        //when
        viewModel.verificationCodeText("")
        viewModel.onClickVerify()

        //then
        currentState.errorMessage?.isNotEmpty()
        currentState.isVerifyButtonLoading isEqualTo false
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `given verifyCustomerOneTimePassword returns success and isDualNudgeEnabled when onClickVerify is called then NavigateToNotificationModalFragment is triggered`() {
        runTest {
            //given
            coEvery {
                userRepository.verifyCustomerOneTimePassword(
                        any(),
                        any(),
                        any(),
                        any()
                )
            } returns LoadingState.Success(defaultData())
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_SHOW_DUAL_NUDGE
                )
            } returns true
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_SHOW_MARKETING_NUDGE
                )
            } returns false
            setupViewModel()

            viewModel.setArgs(
                    navigateTo = "NudgeScreen",
                    isMFAEnabled = true,
                    shouldUpdateAuthPref = false,
                    hrtRequiredModel = null
            )

            //when
            viewModel.verificationCodeText("123456")
            viewModel.onClickVerify()

            advanceTimeBy(nudgeDelayTimeMillis.milliseconds)

            //then
            verifyEvent(MFAEvents.NavigateToNotificationModalFragment)
        }
    }

    @Test
    fun `given verificationCodeText and verifyCustomerOneTimePassword returns success when onClickVerify is called then state is correctly updated`() {
        runTest {
            //given
            coEvery {
                userRepository.verifyCustomerOneTimePassword(
                        any(),
                        any(),
                        "123456",
                        false
                )
            } returns LoadingState.Success(defaultData())
            setupViewModel()

            //when
            viewModel.verificationCodeText("123456")
            viewModel.onClickVerify()

            //then
            currentState.errorMessage.isNull()
            currentState.isVerifyButtonLoading isEqualTo false
        }
    }

    @Test
    fun `given verifyCustomerOneTimePassword returns success and updateCustomerAuthPreference returns success when onClickVerify is called then state is correctly updated`() {
        runTest {
            //given
            coEvery {
                userRepository.verifyCustomerOneTimePassword(
                        any(),
                        any(),
                        "123456",
                        false
                )
            } returns LoadingState.Success(defaultData())

            coEvery {
                userRepository.updateCustomerAuthPreference(
                        customerId = any(),
                        isMFAEnabled = true
                )
            } returns flowOf(LoadingState.Success(defaultData()))

            every {
                contentResolver.getString(R.string.MFA_TWO_STEP_VERIFICATION_TURNED_ON)
            } returns "Display Message"
            setupViewModel()
            viewModel.setArgs(
                    navigateTo = "SecurityHubFragment",
                    isMFAEnabled = true,
                    shouldUpdateAuthPref = true,
                    hrtRequiredModel = hrtRequiredModelMock()
            )

            //when
            viewModel.verificationCodeText("123456")
            viewModel.onClickVerify()

            //then
            verifyEvent(
                    MFAEvents.NavigateBackEvent(
                            displayMessage = "Display Message"
                    )
            )
        }
    }

    @Test
    fun `given isCheckInMFA verifyCustomerOneTimePassword returns success and updateCustomerAuthPreference returns error when onClickVerify is called then state is correctly updated`() {
        runTest {
            //given
            coEvery {
                userRepository.verifyCustomerOneTimePassword(
                        any(),
                        any(),
                        "123456",
                        false
                )
            } returns LoadingState.Success(defaultData())

            coEvery {
                userRepository.updateCustomerAuthPreference(
                        customerId = any(),
                        isMFAEnabled = true
                )
            } returns flowOf(LoadingState.Error(error = ApiError(message = "Error Response")))

            setupViewModel()
            viewModel.setArgs(
                    navigateTo = "CheckInFragment",
                    isMFAEnabled = true,
                    shouldUpdateAuthPref = true,
                    hrtRequiredModel = hrtRequiredModelMock()
            )

            //when
            viewModel.verificationCodeText("123456")
            viewModel.onClickVerify()

            //then
            verifyEvent(MFAEvents.DisplayOTPOptionsErrorMessage("Error Response"))
        }
    }

    @Test
    fun `given verifyCustomerOneTimePassword returns success and updateCustomerAuthPreference returns error when onClickVerify is called then state is correctly updated`() {
        runTest {
            //given
            coEvery {
                userRepository.verifyCustomerOneTimePassword(
                        any(),
                        any(),
                        "123456",
                        false
                )
            } returns LoadingState.Success(defaultData())

            coEvery {
                userRepository.updateCustomerAuthPreference(
                        customerId = any(),
                        isMFAEnabled = true
                )
            } returns flowOf(LoadingState.Error(error = ApiError(message = "Error Response")))

            setupViewModel()
            viewModel.setArgs(
                    navigateTo = "SecurityHubFragment",
                    isMFAEnabled = true,
                    shouldUpdateAuthPref = true,
                    hrtRequiredModel = hrtRequiredModelMock()
            )

            //when
            viewModel.verificationCodeText("123456")
            viewModel.onClickVerify()

            //then
            verifyEvent(MFAEvents.DisplayOTPOptionsErrorMessage("Error Response"))
        }
    }

    @Test
    fun `given verificationCodeText and verifyCustomerOneTimePassword returns error when onClickVerify is called then state is correctly updated`() {
        runTest {
            //given
            coEvery {
                userRepository.verifyCustomerOneTimePassword(
                        any(),
                        any(),
                        "123456",
                        false
                )
            } returns LoadingState.Error(error = ApiError("Error verifying..."))
            setupViewModel()

            //when
            viewModel.verificationCodeText("123456")
            viewModel.onClickVerify()

            //then
            currentState.errorMessage isEqualTo "Error verifying..."
            currentState.isVerifyButtonLoading isEqualTo false
            verifyEvent(MFAEvents.ADAInvalidCodeFocus)
        }
    }

    @Test
    fun `given verificationCodeText and verifyCustomerOneTimePassword returns error with OTP_MAX_ATTEMPTS_EXCEEDED when onClickVerify is called then state is correctly updated`() {
        runTest {
            //given
            coEvery {
                userRepository.verifyCustomerOneTimePassword(
                        any(),
                        any(),
                        "123456",
                        false
                )
            } returns LoadingState.Error(
                    error = ApiError(
                            message = "Error OTP max attempts Exceeded",
                            field = OTP_MAX_ATTEMPTS_EXCEEDED
                    )
            )
            setupViewModel()

            //when
            viewModel.verificationCodeText("123456")
            viewModel.onClickVerify()

            //then
            currentState.errorMessage isEqualTo "Error OTP max attempts Exceeded"
            currentState.isVerifyButtonLoading isEqualTo false
            verifyEvent(MFAEvents.NavigateBackEvent("Error OTP max attempts Exceeded"))
        }
    }

    @Test
    fun `given CheckInFragment and verifyOtpAdaptive returns success when onClickVerify is called then verify state and NavigateBackEvent is triggered`() {
        //given
        val hrtRequiredModel = hrtRequiredModelMock()
        coEvery {
            userRepository.verifyOtpAdaptive(
                    isElevatedToken = true,
                    otpValue = "123456",
                    sessionId = hrtRequiredModel.sessionId.getOrDefault()
            )
        } returns LoadingState.Success(defaultData())

        every { authManager.signInStatusFlow } returns MutableStateFlow(
                AuthStatus.ElevatedTokenRequired(hrtRequiredModel)
        )

        setupViewModel()

        viewModel.setArgs(
                navigateTo = "CheckInFragment",
                isMFAEnabled = true,
                shouldUpdateAuthPref = true,
                hrtRequiredModel = hrtRequiredModel
        )

        //when
        viewModel.verificationCodeText("123456")
        viewModel.onClickVerify()

        //then
        currentState.errorMessage.isNull()
        currentState.isVerifyButtonLoading isEqualTo false
        verifyEvent(MFAEvents.NavigateBackEvent())
    }

    @Test
    fun `given CheckInFragment and verifyOtpAdaptive returns error when onClickVerify is called then verify state and ADAInvalidCodeFocus event is triggered`() {
        //given
        val hrtRequiredModel = hrtRequiredModelMock()
        coEvery {
            userRepository.verifyOtpAdaptive(
                    isElevatedToken = true,
                    otpValue = "123456",
                    sessionId = hrtRequiredModel.sessionId.getOrDefault()
            )
        } returns LoadingState.Error(error = ApiError(message = "Error"))

        every { authManager.signInStatusFlow } returns MutableStateFlow(
                AuthStatus.ElevatedTokenRequired(hrtRequiredModel)
        )

        setupViewModel()
        viewModel.setArgs(
                navigateTo = "CheckInFragment",
                isMFAEnabled = true,
                shouldUpdateAuthPref = true,
                hrtRequiredModel = hrtRequiredModel
        )

        //when
        viewModel.verificationCodeText("123456")
        viewModel.onClickVerify()

        //then
        currentState.errorMessage isEqualTo "Error"
        currentState.isVerifyButtonLoading isEqualTo false
        verifyEvent(MFAEvents.ADAInvalidCodeFocus)
    }

    @Test
    fun `given CheckInFragment and verifyOtpAdaptive returns loading state when onClickVerify is called then isVerifyButtonLoading is set to true`() {
        //given
        val hrtRequiredModel = hrtRequiredModelMock()
        coEvery {
            userRepository.verifyOtpAdaptive(
                    isElevatedToken = true,
                    otpValue = "123456",
                    sessionId = hrtRequiredModel.sessionId.getOrDefault()
            )
        } returns LoadingState.Loading()

        every { authManager.signInStatusFlow } returns MutableStateFlow(
                AuthStatus.ElevatedTokenRequired(hrtRequiredModel)
        )

        setupViewModel()
        viewModel.setArgs(
                navigateTo = "CheckInFragment",
                isMFAEnabled = true,
                shouldUpdateAuthPref = true,
                hrtRequiredModel = hrtRequiredModel
        )

        //when
        viewModel.verificationCodeText("123456")
        viewModel.onClickVerify()

        //then
        currentState.isVerifyButtonLoading isEqualTo true
        currentState.errorMessage.isNull()
    }

    @Test
    fun `given viewmodel is initialized when onClickRequestANewOne is called then state is updated properly`() {
        runTest {
            //given
            setupViewModel()

            //when
            viewModel.onClickRequestANewOne()

            //then
            with(currentState) {
                isOTPViewEnabled isEqualTo false
                errorMessage.isNull()
                verificationCode isEqualTo ""
                headerTitle isEqualTo R.string.OTP_OPTIONS_SCREEN_TITLE_TEXT
                isResendOtp isEqualTo true
            }
        }
    }

    @Test
    fun `given isHrt when onClickRequestANewOne is called then state is updated properly`() {
        runTest {
            //given
            every { LocaleUtils.isEnglishLocale() } returns true
            val hrtRequiredModel = hrtRequiredModelMock()

            //when
            setupViewModel()
            viewModel.setArgs(
                    navigateTo = "ProfileRefreshNudgeFragment",
                    isMFAEnabled = true,
                    shouldUpdateAuthPref = true,
                    hrtRequiredModel = hrtRequiredModel
            )
            viewModel.onClickRequestANewOne()

            //then
            with(currentState) {
                noneVisible isEqualTo hrtRequiredModel.mfaOptions?.isEmpty().getOrDefault()
                helpCenterTitle isEqualTo R.string.VISIT_HELP_CENTER_TEXT
                helpCenterEndImageIcon isEqualTo R.drawable.ic_arrow_right_10
            }
        }
    }

    private fun setUpInitialMocks() {
        every { authManager.customerId } returns "customerId"
        coEvery {
            userRepository.userInfo.observeUser()
        } returns flowOf(
                LoadingState.Success(buildUserInfoModelMock())
        )
        coEvery {
            userRepository.assessRisk()
        } returns LoadingState.Success(defaultData())
        mockConfigModel()
    }

    private fun buildUserInfoModelMock(): UserInfoModel {
        userInfoModel = defaultData<UserInfoModel>().copy(
                customerId = "id",
                featuresByGroup = defaultData<FeaturesByGroupModel>().copy(
                    privacyConsentFeatures = listOf(buildFeatureModelMock())
                ),
                givenName = "user",
                lastName = "last"
        )
        return userInfoModel
    }

    private fun buildFeatureModelMock() = FeatureModel(
            FeatureDetailModel(
                    code = "opted-out-personalization",
                    enumCode = ConsumerFeatureTypes.OPTED_OUT_PERSONALIZATION.toString(),
                    description = "Opted out personalization"
            ),
            CONSENT_YES
    )

    private fun hrtRequiredModelMock(): HrtRequiredModel {
        return defaultData<HrtRequiredModel>().copy(
                mfaOptions = listOf("OTP_EMAIL", "OOB_SMS"),
                sessionId = "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9",
                emailAddress = "DEVTEST144@MAILINATOR.COM",
                phones = listOf(Phone(number = any(), type = null))
        )
    }

    private fun mockConfigModel(primaryKey: String = ""): ConfigModel {
        val configModel = defaultData<ConfigModel>().copy(
                primaryKey = primaryKey,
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
                )
        )
        coEvery { configRepository.config() } returns flowOf(configModel)
        return configModel
    }
}
