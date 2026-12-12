package com.marriott.mrt.v10.features.loyalty.sign_in

import android.content.SharedPreferences
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.persistence.SharedPreferencesConstants
import com.marriott.mrt.core.persistence.SharedPreferencesConstants.RewardsNumberPrefs.Keys.EMAIL_OR_REWARDS_NUMBER
import com.marriott.mrt.core.persistence.SharedPreferencesConstants.RewardsNumberPrefs.Keys.REWARDS_NUMBER
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.StringConstants.APIErrorReasonConstants
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNotEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.signIn.EAASignInModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.repositories.quick_login.QuickLoginRepository
import com.marriott.mrt.v10.core.repositories.signin.SignInRepository
import com.marriott.mrt.v10.core.util.BiometricUtil
import com.marriott.mrt.v10.features.common.mfa.utils.MFAUtils
import com.marriott.mrt.v10.features.loyalty.sign_in.view_model.SignInDialogAnalytics
import com.marriott.mrt.v10.features.loyalty.sign_in.view_model.SignInDialogEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.view_model.SignInDialogState
import com.marriott.mrt.v10.features.loyalty.sign_in.view_model.SignInDialogViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.util.Locale
import javax.inject.Named

class SignInDialogViewModelTest :
    MarriottBaseViewModelTest<SignInDialogState, SignInDialogEvent, SignInDialogViewModel>() {
    private val authManager: AuthManager = mockk(relaxed = true)
    private val debugRepository: DebugRepository = mockk(relaxed = true)
    private val signInRepository: SignInRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val mainApplication: MainApplication = mockk(relaxed = true)
    private val quickLoginRepository: QuickLoginRepository = mockk(relaxed = true)

    @Named(
            SharedPreferencesConstants.RewardsNumberPrefs.NAME
    )
    private val rewardSharedPrefs: SharedPreferences = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val biometricUtil: BiometricUtil = mockk(relaxed = true)
    private val analytics: SignInDialogAnalytics = mockk(relaxed = true)
    private val mfaUtils: MFAUtils = mockk(relaxed = true)
    override fun viewModelProvider(): SignInDialogViewModel =
            SignInDialogViewModel(
                    authManager,
                    signInRepository,
                    configRepository,
                    quickLoginRepository,
                    debugRepository,
                    mainApplication,
                    rewardSharedPrefs,
                    contentResolver,
                    biometricUtil, analytics, mfaUtils
            )

    override fun setupViewModel() {
        mockkStatic(MainApplication::class)
        super.setupViewModel()
    }

    override fun setup() {
        testScope.launch {
            coEvery {
                debugRepository.isDebugMenuEnabled
            } returns flowOf(true).stateIn(testScope)
        }
        super.setup()
    }

    override fun tearDown() {
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `check initial state`() = runTest {
        //given
        setupInitialMocks()
        //when
        setupViewModel()
        //then
        currentState.userName isEqualTo ""
        currentState.maskedUserName isEqualTo null
        currentState.password isEqualTo ""
        currentState.userNameHint isEqualTo ""
        currentState.userNameErrorMsg isEqualTo null
        currentState.passErrorMsg isEqualTo null
        currentState.isSubmitReady isEqualTo false
        currentState.isSignInButtonLoading isEqualTo false
        currentState.messageInlineErrorTitle isEqualTo null
        currentState.messageInlineErrorButtonText isEqualTo null
        currentState.sigInApiError isEqualTo null
        currentState.isBiometricEnabled isEqualTo false
    }

    @Test
    fun `given signin screen is loaded, when user had signed out then rewards number should not be empty`() {
        //given
        setupUserDataMocks(rewardNumber = "123456789")
        setupInitialMocks(mockUserData = false)
        //when
        setupViewModel()
        //then
        currentState.userName isEqualTo "123456789"
        currentState.maskedUserName isEqualTo "*****6789"
    }

    @Test
    fun `given signin screen is loaded, when user had signed out and user click on rewards or email then focus should be on rewards`() {
        //given
        setupUserDataMocks(rewardNumber = "123456789")
        setupInitialMocks(mockUserData = false)
        //when
        setupViewModel()
        currentState.userName isEqualTo "123456789"
        currentState.maskedUserName isEqualTo "*****6789"
        viewModel.userNameFocused()
        //then
        verifyEvent(SignInDialogEvent.RequestUserNameFocus)
    }

    @Test
    fun `given signin screen is loaded, when user had signed out then focus should on password`() {
        //given
        setupUserDataMocks(rewardNumber = "123456789")
        setupInitialMocks(mockUserData = false)
        //when
        setupViewModel()
        //then
        verifyEvent(SignInDialogEvent.RequestPasswordFocus)
    }

    @Test
    fun `given signin screen is loaded, when user sends username from any screen to signin screen then focus should on password`() {
        //given
        setupUserDataMocks(rewardNumber = "123456789")
        setupInitialMocks(mockUserData = false)
        //when
        setupViewModel()
        viewModel.initUserName(userName = "123456789")
        //then
        verifyEvent(SignInDialogEvent.RequestPasswordFocus, atLeast = 1, atMost = 2)
    }

    @Test
    fun `given signin screen is loaded, when user enter invalid email then error should be displayed`() {
        //given
        every {
            contentResolver.getString(
                    R.string.LOGIN_PAGE_INVALID_USERNAME
            )
        } returns "Invalid username"
        setupInitialMocks()
        //when
        setupViewModel()
        viewModel.onUsernameChanged("invalidEmail@xyz")
        //then
        currentState.userNameErrorMsg isEqualTo "Invalid username"
    }

    @Test
    fun `given signin screen is loaded, when user enter valid email then error should not be displayed`() {
        //given
        setupInitialMocks()
        //when
        setupViewModel()
        viewModel.onUsernameChanged("validEmail@xyz.com")
        //then
        currentState.userNameErrorMsg isEqualTo null
    }

    @Test
    fun `given signin screen is loaded, when user enter invalid member number then error should be displayed`() {
        //given
        every {
            contentResolver.getString(
                    R.string.LOGIN_PAGE_INVALID_USERNAME
            )
        } returns "Invalid username"
        setupInitialMocks()
        //when
        setupViewModel()
        viewModel.onUsernameChanged("1")
        //then
        currentState.userNameErrorMsg isEqualTo "Invalid username"
    }

    @Test
    fun `given signin screen is loaded, when user enter valid member number then error should not be displayed`() {
        //given
        every {
            contentResolver.getString(
                    R.string.LOGIN_PAGE_INVALID_USERNAME
            )
        } returns "Invalid username"
        setupInitialMocks()
        //when
        setupViewModel()
        viewModel.onUsernameChanged("1")
        //then
        currentState.userNameErrorMsg isEqualTo "Invalid username"
    }

    @Test
    fun `given signin screen is loaded, when user enter password less than 2 char then error should be displayed`() {
        //given
        every {
            contentResolver.getString(
                    R.string.LOGIN_PAGE_INVALID_PASSWORD
            )
        } returns "Password is invalid"
        setupInitialMocks()
        //when
        setupViewModel()
        viewModel.onPasswordChanged("p")
        //then
        currentState.passErrorMsg isEqualTo "Password is invalid"
    }

    @Test
    fun `given signin screen is loaded, when user enter password greater than 2 char then error should not be displayed`() {
        //given
        setupInitialMocks()
        //when
        setupViewModel()
        viewModel.onPasswordChanged("pass")
        //then
        currentState.passErrorMsg isEqualTo null
    }

    @Test
    fun `given signin screen is loaded, when user's locale is US then hint should be email or member number`() {
        //given
        every {
            contentResolver.getString(
                    R.string.LOGIN_PAGE_EMAIL_OR_REWARDS_NUMBER_TITLE
            )
        } returns "Email or Member Number"
        val defaultLocale = Locale.getDefault()
        Locale.setDefault(Locale.US)
        setupInitialMocks()
        //when
        setupViewModel()
        //then
        currentState.userNameHint isEqualTo "Email or Member Number"
        Locale.setDefault(defaultLocale)
    }

    @Test
    fun `given signin screen is loaded, when user's locale is Chinese Mainland then hint should be email or member number`() {
        //given
        every {
            contentResolver.getString(
                    R.string.CN_LOGIN_PAGE_PHONE_OR_EMAIL_OR_REWARDS_NUMBER_TITLE
            )
        } returns "Phone Number, Email Address or Member Number"
        val defaultLocale = Locale.getDefault()
        Locale.setDefault(Locale.CHINA)
        setupInitialMocks()
        //when
        setupViewModel()
        //then
        currentState.userNameHint isEqualTo "Phone Number, Email Address or Member Number"
        Locale.setDefault(defaultLocale)
    }

    @Test
    fun `given signin screen is loaded, when user click on close button then close event should be triggered`() {
        //given
        setupInitialMocks()
        //when
        setupViewModel()
        viewModel.closeDialog(true)
        //then
        verifyEvent(SignInDialogEvent.NavigateBackEvent)
    }

    @Test
    fun `given earlier logged in user with member number masked, when user click on need help then navigate need help event with empty username should be triggered`() {
        //given
        setupUserDataMocks(rewardNumber = "123456789")
        setupInitialMocks(mockUserData = false)
        //when
        setupViewModel()
        viewModel.onNeedHelpClicked()
        //then
        verifyEvent(SignInDialogEvent.NavigateNeedHelpEvent(""))
    }

    @Test
    fun `given signin screen loaded and user enters rewards member, when user click on need help then navigate need help event with username entered should be triggered`() {
        //given
        setupInitialMocks()
        //when
        setupViewModel()
        viewModel.onUsernameChanged("123456789")
        viewModel.onNeedHelpClicked()
        //then
        verifyEvent(SignInDialogEvent.NavigateNeedHelpEvent("123456789"))
    }

    @Test
    fun `given signin screen is loaded when user clicks on Join then navigate join event should be triggered`() {
        //given
        setupInitialMocks()
        //when
        setupViewModel()
        viewModel.onJoinMarriottClicked()
        //then
        verifyEvent(SignInDialogEvent.NavigateJoinEvent)
    }

    @Test
    fun `given signin screen is loaded when user clicks on data privacy center then navigate data privacy center event with url should be triggered`() {
        //given
        setupConfigModelMocks(aboutPrivacyUrl = "https://Marriott")
        setupInitialMocks(mockConfig = false)
        //when
        setupViewModel()
        viewModel.onDataPrivacyCenterClicked()
        //then
        verifyEvent(SignInDialogEvent.NavigateDataPrivacyCenter("https://Marriott"))
    }

    @Test
    fun `given user enters valid credentials and biometric is not available, when user clicks on signin button, then signin should be successful`() {
        //given
        setupInitialMocks()
        every { biometricUtil.isBiometricHardwareAvailable() } returns false
        //when
        setupViewModel()
        viewModel.onUsernameChanged("validEmail@xyz.com")
        viewModel.onPasswordChanged("password")
        viewModel.handleSignInButtonClick()
        //then
        verifyEvent(SignInDialogEvent.DismissKeyboard)
        currentState.sigInApiError isEqualTo null
        currentState.isSignInButtonLoading isEqualTo false
        authManager.customerId isNotEqualTo null
    }

    @Test
    fun `given user enters Invalid credentials and biometric is not available, when user clicks on signin button, then signin should not be successful`() {
        //given
        setupConfigModelMocks()
        every { biometricUtil.isBiometricHardwareAvailable() } returns false
        coEvery {
            signInRepository.signInUserViaEAA(any(), any())
        } returns LoadingState.Error(
                error = ApiError(message = "API error")
        )
        every { authManager.customerIdOrEmpty } returns ""
        every { authManager.customerId } returns null
        //when
        setupViewModel()
        viewModel.onUsernameChanged("validEmail@xyz.com")
        viewModel.onPasswordChanged("password")
        viewModel.handleSignInButtonClick()
        //then
        currentState.sigInApiError isNotEqualTo null
        authManager.customerId isEqualTo null
    }

    @Test
    fun `given user enters credentials that needs force change password, when user clicks on signin button, then pop-up for change password should be displayed`() {
        //given
        setupConfigModelMocks()
        every { biometricUtil.isBiometricHardwareAvailable() } returns false
        coEvery {
            signInRepository.signInUserViaEAA(any(), any())
        } returns LoadingState.Error(
                error = ApiError(
                        message = "Force change Password",
                        code = APIErrorReasonConstants.REASON_FORCE_CHANGE_PASSWORD_WITHOUT_HURDLE
                )
        )
        every { authManager.customerIdOrEmpty } returns ""
        every { authManager.customerId } returns null
        //when
        setupViewModel()
        viewModel.onUsernameChanged("validEmail@xyz.com")
        viewModel.onPasswordChanged("password")
        viewModel.handleSignInButtonClick()
        //then
        currentState.sigInApiError isEqualTo "Force change Password"
        currentState.isSignInButtonLoading isEqualTo false
        authManager.customerId isEqualTo null
    }

    @Test
    fun `given force change password dialog appears on screen, when user clicks on change password button, then navigate to change password screen`() {
        //given
        setupConfigModelMocks()
        every { biometricUtil.isBiometricHardwareAvailable() } returns false
        coEvery {
            signInRepository.signInUserViaEAA(any(), any())
        } returns LoadingState.Error(
                error = ApiError(
                        message = "Force change Password using https://www.marriott.com",
                        code = APIErrorReasonConstants.REASON_FORCE_CHANGE_PASSWORD_WITHOUT_HURDLE
                )
        )
        every { authManager.customerIdOrEmpty } returns ""
        every { authManager.customerId } returns null
        //when
        setupViewModel()
        viewModel.onUsernameChanged("validEmail@xyz.com")
        viewModel.onPasswordChanged("password")
        viewModel.handleSignInButtonClick()
        //then
        currentState.sigInApiError isEqualTo "Force change Password using https://www.marriott.com"
        currentState.isSignInButtonLoading isEqualTo false
        authManager.customerId isEqualTo null
        viewModel.onClickChangePassword()
        verifyEvent(SignInDialogEvent.NavigateToChangePasswordWebView("https://www.marriott.com"))
    }

    @Test
    fun `given user enters valid credentials, when otpRequired is enabled, then navigate to EAASignInFragment`() {
        //given
        setupConfigModelMocks()
        val eaaSignInModel = getFakeEAASignInModel().copy(
                otpRequired = true
        )
        setupUserDataMocks(
                eaaSignInModel = eaaSignInModel
        )
        every { biometricUtil.isBiometricHardwareAvailable() } returns false
        every { authManager.customerIdOrEmpty } returns ""
        every { authManager.customerId } returns null
        //when
        setupViewModel()
        viewModel.onUsernameChanged("validEmail@xyz.com")
        viewModel.onPasswordChanged("password")
        viewModel.handleSignInButtonClick()
        //then
        verifyEvent(SignInDialogEvent.EAASignInDialogFragment(eaaSignInModel, false))
    }

    @Test
    fun `given signin screen is loaded when user enable biometric toggle then biometric signin should be enabled`() {
        //given
        setupInitialMocks()
        //when
        setupViewModel()
        viewModel.updateTouchId(true)
        //then
        currentState.isBiometricEnabled isEqualTo true
    }

    @Test
    fun `given signin screen is loaded when user disable biometric toggle then biometric signin should be disable`() {
        //given
        setupInitialMocks()
        //when
        setupViewModel()
        viewModel.updateTouchId(false)
        //then
        currentState.isBiometricEnabled isEqualTo false
    }

    @Test
    fun `given signin screen is loaded when biometric is available on device and also enabled then user should see the biometric dialog`() {
        //given
        every { biometricUtil.checkBiometricsAvailabilityOnDevice() } returns true
        every { biometricUtil.isBiometricEnabled() } returns true
        every { biometricUtil.isBiometricHardwareAvailable() } returns true
        every { biometricUtil.isBiometricRegistered() } returns true
        every { biometricUtil.createKey() } returns true
        every { authManager.password } returns "password"
        every { biometricUtil.initCipher() } returns true
        setupInitialMocks()
        //when
        setupViewModel()
        viewModel.setBiometricOptions()
        //then
        verifyEvent(SignInDialogEvent.NavigateToBiometricDialog)
    }

    @Test
    fun `given biometric pop-up is displayed when valid biometric is provided then signin should be successful`() {
        //given
        every {
            authManager.customerIdOrEmpty
        } returns "id"
        every { biometricUtil.checkBiometricsAvailabilityOnDevice() } returns true
        every { biometricUtil.isBiometricEnabled() } returns true
        every { biometricUtil.isBiometricHardwareAvailable() } returns true
        every { biometricUtil.isBiometricRegistered() } returns true
        every { biometricUtil.createKey() } returns true
        every { authManager.password } returns "password"
        every { biometricUtil.initCipher() } returns true
        setupInitialMocks()
        //when
        setupViewModel()
        viewModel.setBiometricOptions()
        viewModel.onBiometricAuthenticated("password")
        //then
        authManager.customerIdOrEmpty isEqualTo "id"
    }

    @Test
    fun `given biometric pop-up is displayed when invalid biometric is provided then signin should not be successful and biometric error should be displayed`() {
        //given
        every { biometricUtil.checkBiometricsAvailabilityOnDevice() } returns true
        every { biometricUtil.isBiometricEnabled() } returns true
        every { biometricUtil.isBiometricHardwareAvailable() } returns true
        every { biometricUtil.isBiometricRegistered() } returns true
        every { biometricUtil.createKey() } returns true
        every { authManager.password } returns "password"
        every { biometricUtil.initCipher() } returns true
        every { contentResolver.getString(R.string.FINGERPRINT_AUTH_ERROR) } returns "Biometric Error"
        setupInitialMocks()
        //when
        setupViewModel()
        viewModel.setBiometricOptions()
        viewModel.onBiometricError()
        //then
        currentState.sigInApiError isEqualTo "Biometric Error"
    }

    @Test
    fun `given biometric pop-up is displayed when user cancels the dialog then biometric should be disabled`() {
        //given
        every { biometricUtil.checkBiometricsAvailabilityOnDevice() } returns true
        every { biometricUtil.isBiometricEnabled() } returns true
        every { biometricUtil.isBiometricHardwareAvailable() } returns true
        every { biometricUtil.isBiometricRegistered() } returns true
        every { biometricUtil.createKey() } returns true
        every { authManager.password } returns "password"
        every { biometricUtil.initCipher() } returns true
        setupInitialMocks()
        //when
        setupViewModel()
        viewModel.setBiometricOptions()
        viewModel.onBiometricCancelled()
        //then
        currentState.isBiometricEnabled isEqualTo false
    }

    @Test
    fun `given performAutoSignInCalled then verify signInUserViaEAA called`() {
        //given
        every { authManager.password } returns "password"
        setupInitialMocks()
        setupViewModel()

        //when
        viewModel.performAutoSignIn()

        //then
        coVerify { signInRepository.signInUserViaEAA(any(), any()) }
    }

    private fun setupInitialMocks(
            mockUserData: Boolean = true,
            mockConfig: Boolean = true
    ) {
        MainApplication.instance = mainApplication

        if (mockUserData) {
            setupUserDataMocks()
        }
        if (mockConfig) {
            setupConfigModelMocks()
        }

        every {
            authManager.customerIdOrEmpty
        } returns "id"
    }

    private fun setupConfigModelMocks(
            aboutPrivacyUrl: String = "",
    ) {
        val configModel = defaultData<ConfigModel>().copy(
                primaryKey = ConfigModelKeys.KEY_ABOUT_PRIVACY_URL
        )
        coEvery { configRepository.config() } returns flowOf(configModel)
        mockkStatic(ConfigModel::getFullMobileNativeAppLink)
        every { configModel.getFullMobileNativeAppLink(any(), any()) } returns aboutPrivacyUrl
    }

    private fun setupUserDataMocks(
            eaaSignInModel: EAASignInModel? = null,
            rewardNumber: String? = null
    ) {
        coEvery {
            signInRepository.signInUserViaEAA(any(), any())
        } returns LoadingState.Success(
                eaaSignInModel ?: getFakeEAASignInModel()
        )

        every {
            rewardSharedPrefs.getString(REWARDS_NUMBER, null)
        } returns rewardNumber

        every {
            rewardSharedPrefs.getString(EMAIL_OR_REWARDS_NUMBER, null)
        } returns rewardNumber
    }

    private fun getFakeEAASignInModel() =
            EAASignInModel(
                    accessToken = "accessToken",
                    altCustomerId = "altCustomerId",
                    rewardsNumber = "123456789",
                    expiresIn = 20000,
                    refreshToken = "refreshToken",
                    emailAddress = "emailAddress",
                    phoneNumbers = listOf("phone1", "phone2"),
                    otpRequired = false
            )

}
