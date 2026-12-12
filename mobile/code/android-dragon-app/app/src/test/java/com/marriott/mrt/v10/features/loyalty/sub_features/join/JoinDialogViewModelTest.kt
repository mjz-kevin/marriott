package com.marriott.mrt.v10.features.loyalty.sub_features.join

import android.content.SharedPreferences
import android.telephony.PhoneNumberUtils
import android.widget.CompoundButton
import com.google.gson.GsonBuilder
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.network.services.contents.common.models.Rules
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getMobilePasswordRules
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.join.EnrollCustomerModel
import com.marriott.mrt.v10.core.persistence.models.join.PrefillJoinUserInfo
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.persistence.models.signIn.EAASignInModel
import com.marriott.mrt.v10.core.persistence.models.user.TransliterateResponse
import com.marriott.mrt.v10.core.repositories.celebration.CelebrationRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRequestInclude
import com.marriott.mrt.v10.core.repositories.signin.SignInRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.BiometricUtil
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.ValidationUtils
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.AgreementConsentType
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.utils.CnOtpUtils
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view_model.JoinDialogAnalytics
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view_model.JoinDialogEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view_model.JoinDialogState
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view_model.JoinDialogViewModel
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import org.mockito.kotlin.any
import java.util.Locale

class JoinDialogViewModelTest :
    MarriottBaseViewModelTest<JoinDialogState, JoinDialogEvent, JoinDialogViewModel>() {

    private val lookupsRepository: LookupsRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val signInRepository: SignInRepository = mockk(relaxed = true)
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val celebrationRepository: CelebrationRepository = mockk(relaxed = true)
    private val biometricUtil: BiometricUtil = mockk(relaxed = true)
    private val analytics: JoinDialogAnalytics = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val koreanSharedPrefs: SharedPreferences = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val cnOtpUtils: CnOtpUtils = mockk(relaxed = true)

    override fun viewModelProvider(): JoinDialogViewModel = JoinDialogViewModel(
            lookupsRepository = lookupsRepository,
            userRepository = userRepository,
            configRepository = configRepository,
            signInRepository = signInRepository,
            celebrationRepository = celebrationRepository,
            contentResolver = mrtContentResolver,
            biometricUtil = biometricUtil,
            analytics = analytics,
            authManager = authManager,
            koreanSharedPrefs = koreanSharedPrefs,
            featureFlagRepository = featureFlagRepository,
            cnOtpUtils = cnOtpUtils
    )

    override fun setup() {
        super.setup()
        mockkObject(ValidationUtils)
        mockkObject(LocaleUtils)
        mockkStatic(PhoneNumberUtils::class)
    }

    override fun tearDown() {
        super.tearDown()
        unmockkAll()
    }

    //@Test
    fun `given viewmodel is initialized when building initial state then expect default initial state object`() {
        //given
        every { LocaleUtils.isKRLocale() } returns true
        every { LocaleUtils.isJPLocale() } returns true
        every { LocaleUtils.isChineseLocale() } returns true
        setUpLookUpMock()
        setupFeatureFlagMocks()
        setupKrConsentProviderMocks()

        //when
        setupViewModel()

        //then
        currentState.allowChineseInput isEqualTo true
    }

    @Test
    fun `given viewModel is initialized when user name is blank then verify the state`() {
        //given
        every { LocaleUtils.isChineseLocale() } returns true
        setupViewModel()

        //when
        viewModel.firstNameTextWatcher("", true, R.string.EDIT_GUEST_INFO_POSTAL_CODE_TITLE)
        viewModel.isTalkBackTurnedOn = true

        //then
        currentState.firstNameErrorMsg isEqualTo R.string.EDIT_GUEST_INFO_POSTAL_CODE_TITLE
    }

    @Test
    fun `given viewModel is initialized when useName is given then verify the state`() {
        //given
        every { LocaleUtils.isChineseLocale() } returns true
        setupViewModel()

        //when
        viewModel.firstNameTextWatcher("xxxxx", true, null)

        //then
        currentState.firstName isEqualTo "xxxxx"
    }

    @Test
    fun `given viewModel is initialized when lastName is given then verify the state`() {
        //given
        every { LocaleUtils.isChineseLocale() } returns true
        setupViewModel()

        //when
        viewModel.lastNameTextWatcher("xxxxx", true, null)

        //then
        currentState.lastName isEqualTo "xxxxx"
    }

    @Test
    fun `given viewModel is initialized with usa locale when zipCodeTextWatcher is triggered with usa zipCode then verify zipCodeErrorMsg is correct`() {
        //given
        every { LocaleUtils.isChineseLocale() } returns true
        every { LocaleUtils.isUSLocale() } returns true
        setUpLookUpMock()
        setupViewModel()

        //when
        viewModel.zipCodeTextWatcher("8341")

        //then
        currentState.zipCodeErrorMsg isEqualTo R.string.EDIT_GUEST_INFO_ZIPCODE_ERROR_TITLE
    }

    @Test
    fun `given viewModel is initialized with CANADA locale when zipCodeTextWatcher is triggered with CANADA postalCode then verify zipCodeErrorMsg is correct`() {
        //given
        every { LocaleUtils.isChineseLocale() } returns true
        setupViewModel()

        //when
        viewModel.setCountrySelection("CA", "CA", "CA")
        viewModel.zipCodeTextWatcher("G7N0")

        //then
        currentState.zipCodeErrorMsg isEqualTo R.string.EDIT_GUEST_INFO_POSTAL_CODE_ERROR_TITLE
    }

    //@Test
    fun `given viewModel is initialized when passwordTextWatcher is triggered then verify isValidPassword is correct`() {
        //given
        every { LocaleUtils.isChineseLocale() } returns false
        setupConfigModelMocks()
        setupViewModel()

        //when
        viewModel.passwordTextWatcher("Marriott@123")

        //then
        currentState.isValidPassword isEqualTo true
    }

    @Test
    fun `given viewModel is initialized when password and confirmPassword is triggered then verify confirmPasswordErrorMsg is correct`() {
        //given
        every { LocaleUtils.isChineseLocale() } returns false
        setupViewModel()

        //when
        viewModel.passwordTextWatcher("Marriott@123")
        viewModel.confirmPasswordTextWatcher("Marriott@13")

        //then
        currentState.confirmPasswordErrorMsg isEqualTo R.string.JOIN_NOW_CONFIRM_PASSWORD_MATCH_ERROR_TITLE
    }

    //@Test
    fun `given viewModel is initialized when emailTextWatcher is triggered then verify emailErrorMsg is correct`() {
        //given
        every { LocaleUtils.isChineseLocale() } returns false
        setupConfigModelMocks()
        setupViewModel()

        //when
        viewModel.emailTextWatcher("Marriott@gmail")

        //then
        currentState.emailErrorMsg isEqualTo R.string.EDIT_GUEST_INFO_EMAIL_ERROR_TITLE
    }

    //@Test
    fun `given viewModel is initialized with CHINA locale when mobileTextWatcher is triggered with wrong number then verify emailErrorMsg is correct`() {
        //given
        every { LocaleUtils.isChineseLocale() } returns true
        every { LocaleUtils.isMainlandChinaLocale() } returns true
        setUpLookUpMock()
        setupFeatureFlagMocks()
        setupKrConsentProviderMocks()
        setupViewModel()

        //when
        viewModel.setCountrySelection("CN", "CN", "86")
        viewModel.mobileTextWatcher("000000000")

        //then
        currentState.phoneErrorMsg isEqualTo R.string.JOIN_NOW_ENTER_CELL_PHONE_NUMBER
    }

    @Test
    fun `given viewModel is initialized when onConsentTermClicked is triggered and agreeConsentType = KOREAN_JOIN_MAIN_CONSENT_TEXT then verify ViewTermsEvent is triggered`() {
        //given
        every { LocaleUtils.isChineseLocale() } returns true
        setupViewModel()

        //when
        viewModel.onConsentTermClicked(
                AgreementConsentType.KOREAN_JOIN_MAIN_CONSENT_TEXT,
                "https://www.link.terms.collection",
                true
        )

        //then
        verifyEvent(JoinDialogEvent.ViewTermsEvent("https://www.link.terms.collection"))
    }

    @Test
    fun `given viewModel is initialized when onTermAndConditionClicked then verify OpenWebViewEvent is triggered`() {
        //given
        every { LocaleUtils.isChineseLocale() } returns true
        setupViewModel()

        //when
        viewModel.onTermAndConditionClicked("https://www.link.jointerms.use")

        //then
        verifyEvent(JoinDialogEvent.OpenWebViewEvent("https://www.link.jointerms.use"))
    }

    @Test
    fun `given viewModel is initialized when onCloseClicked then verify NavigateCloseEvent is triggered`() {
        //given
        every { LocaleUtils.isChineseLocale() } returns true
        setupViewModel()

        //when
        viewModel.onCloseClicked()

        //then
        verifyEvent(JoinDialogEvent.NavigateCloseEvent)
    }

    @Test
    fun `given viewModel is initialized when setPhoneNumber is triggered with wrong number then verify state is correct`() {
        //given
        every { LocaleUtils.isChineseLocale() } returns true
        every {
            mrtContentResolver.getString(
                    R.string.JOIN_NOW_PHONENUMBER_TITLE
            )
        } returns "Mobile Phone (Optional)"
        setupViewModel()

        //when
        viewModel.setPhoneNumber("12345678999")

        //then
        currentState.phoneHintText isEqualTo "Mobile Phone (Optional)"
    }

    //@Test
    fun `given viewModel is initialized when setPhoneNumber with country code CN then verify state is correct`() {
        //given
        every { LocaleUtils.isKRLocale() } returns false
        every { LocaleUtils.isJPLocale() } returns false
        every { LocaleUtils.isChineseLocale() } returns true
        every { LocaleUtils.isMainlandChinaLocale() } returns true
        every {
            mrtContentResolver.getString(
                    R.string.EDIT_PROFILE_MOBILE_PHONE_TITLE
            )
        } returns "Mobile Phone"
        setUpLookUpMock()
        setupFeatureFlagMocks()
        setupKrConsentProviderMocks()
        setupViewModel()

        //when
        viewModel.setCountrySelection("CN", "CN", "86")
        viewModel.setPhoneNumber("+861234567894")

        //then
        currentState.phoneHintText isEqualTo "Mobile Phone"
    }

    //@Test
    fun `given viewModel is initialized when setPhoneNumber is called empty field and country code CN then verify state is correct`() {
        //given
        every { LocaleUtils.isKRLocale() } returns false
        every { LocaleUtils.isJPLocale() } returns false
        every { LocaleUtils.isChineseLocale() } returns true
        every { LocaleUtils.isMainlandChinaLocale() } returns true
        setUpLookUpMock()
        setupFeatureFlagMocks()
        setupKrConsentProviderMocks()
        setupViewModel()

        //when
        viewModel.setCountrySelection("CN", "CN", "86")
        viewModel.setPhoneNumber("")

        //then
        currentState.phoneErrorMsg isEqualTo R.string.JOIN_NOW_ENTER_CELL_PHONE_NUMBER
    }

    //@Test
    fun `given joinDialog screen is loaded when biometric is available on device and also enabled then user should see the biometric dialog`() {
        //given
        every { biometricUtil.checkBiometricsAvailabilityOnDevice() } returns true
        every { biometricUtil.isBiometricEnabled() } returns true
        every { biometricUtil.isBiometricHardwareAvailable() } returns true
        every { biometricUtil.isBiometricRegistered() } returns true
        every { biometricUtil.createKey() } returns false
        every { authManager.password } returns "password"
        every { biometricUtil.initCipher() } returns true
        every { LocaleUtils.isKRLocale() } returns false
        every { LocaleUtils.isJPLocale() } returns false
        every { LocaleUtils.isChineseLocale() } returns true
        every { LocaleUtils.isMainlandChinaLocale() } returns true
        every {
            mrtContentResolver.getString(
                    R.string.FINGERPRINT_ERROR
            )
        } returns "We were unable to verify your fingerprint."
        setUpLookUpMock()
        setupFeatureFlagMocks()
        setupKrConsentProviderMocks()

        //when
        setupViewModel()
        viewModel.setBiometricOptions()

        //then
        verifyEvent(JoinDialogEvent.ShowErrorEvent("We were unable to verify your fingerprint."))
    }

    //@Test
    fun `given biometric pop-up is displayed when invalid biometric is provided then biometric error should be displayed`() {
        //given
        every { biometricUtil.checkBiometricsAvailabilityOnDevice() } returns true
        every { biometricUtil.isBiometricEnabled() } returns true
        every { biometricUtil.isBiometricHardwareAvailable() } returns false
        every { biometricUtil.isBiometricRegistered() } returns true
        every { biometricUtil.createKey() } returns false
        every { authManager.password } returns "password"
        every { biometricUtil.initCipher() } returns true
        every { LocaleUtils.isKRLocale() } returns false
        every { LocaleUtils.isJPLocale() } returns false
        every { LocaleUtils.isChineseLocale() } returns true
        every { LocaleUtils.isMainlandChinaLocale() } returns true
        every {
            mrtContentResolver.getString(
                    R.string.FINGERPRINT_ERROR
            )
        } returns "We were unable to verify your fingerprint."
        setUpLookUpMock()
        setupFeatureFlagMocks()
        setupKrConsentProviderMocks()

        //when
        setupViewModel()
        viewModel.setBiometricOptions()

        //then
        currentState.isBiometricEnabled isEqualTo false
    }

    //@Test
    fun `given viewModel is initialized when perform join with signInPerformViaEAA returns success then is called then verify UpdateSignInStatus event is triggered`() {
        //given
        every { biometricUtil.checkBiometricsAvailabilityOnDevice() } returns true
        every { biometricUtil.isBiometricEnabled() } returns true
        every { biometricUtil.isBiometricHardwareAvailable() } returns false
        every { biometricUtil.isBiometricRegistered() } returns true
        every { biometricUtil.createKey() } returns false
        every { authManager.password } returns "password"
        every { biometricUtil.initCipher() } returns true
        every { LocaleUtils.isKRLocale() } returns false
        every { LocaleUtils.isJPLocale() } returns false
        every { LocaleUtils.isChineseLocale() } returns true
        every { LocaleUtils.isMainlandChinaLocale() } returns true
        every { PhoneNumberUtils.normalizeNumber("12345678999") } returns "12345678999"
        setUpLookUpMock()
        setupFeatureFlagMocks()
        setupKrConsentProviderMocks()
        setUpEnrollCustomerMockForSuccess()
        setUpSignInUserViaEAASuccess()
        setUpTranslateSuccessMock()

        //when
        setupViewModel()
        viewModel.mobileTextWatcher("12345678999")
        viewModel.onBiometricAuthenticated()

        //then
        verifyEvent(JoinDialogEvent.UpdateSignInStatus)
    }

    //@Test
    fun `given viewModel is initialized when perform join returns error then is called then verify UpdateSignInStatus event is triggered`() {
        //given
        every { biometricUtil.checkBiometricsAvailabilityOnDevice() } returns true
        every { biometricUtil.isBiometricEnabled() } returns true
        every { biometricUtil.isBiometricHardwareAvailable() } returns false
        every { biometricUtil.isBiometricRegistered() } returns true
        every { biometricUtil.createKey() } returns false
        every { authManager.password } returns "password"
        every { biometricUtil.initCipher() } returns true
        every { LocaleUtils.isKRLocale() } returns false
        every { LocaleUtils.isJPLocale() } returns false
        every { LocaleUtils.isChineseLocale() } returns true
        every { LocaleUtils.isMainlandChinaLocale() } returns true
        every { PhoneNumberUtils.normalizeNumber("12345678999") } returns "12345678999"
        setUpLookUpMock()
        setupFeatureFlagMocks()
        setupKrConsentProviderMocks()
        setUpEnrollCustomerMockForError()
        setUpTranslateSuccessMock()

        //when
        setupViewModel()
        viewModel.mobileTextWatcher("12345678999")
        viewModel.onBiometricAuthenticated()

        //then
        verifyEvent(JoinDialogEvent.ShowErrorEvent("Api Error"))
    }

    //@Test
    fun `given viewModel is initialized when perform join returns error with code DUPLICATE_EMAIL_ADDRESS then  is called then verify UpdateSignInStatus event is triggered`() {
        //given
        every { biometricUtil.checkBiometricsAvailabilityOnDevice() } returns true
        every { biometricUtil.isBiometricEnabled() } returns true
        every { biometricUtil.isBiometricHardwareAvailable() } returns false
        every { biometricUtil.isBiometricRegistered() } returns true
        every { biometricUtil.createKey() } returns false
        every { authManager.password } returns "password"
        every { biometricUtil.initCipher() } returns true
        every { LocaleUtils.isKRLocale() } returns false
        every { LocaleUtils.isJPLocale() } returns false
        every { LocaleUtils.isChineseLocale() } returns true
        every { LocaleUtils.isMainlandChinaLocale() } returns true
        every { PhoneNumberUtils.normalizeNumber("12345678999") } returns "12345678999"
        every {
            mrtContentResolver.getString(
                    R.string.JOIN_NOW_EMAIL_ALREADY_IN_USE_ERR_MSG
            )
        } returns "The email address you submitted is already in use by another account. Please log in or call customer support."
        setUpLookUpMock()
        setupFeatureFlagMocks()
        setupKrConsentProviderMocks()
        setUpEnrollCustomerMockForError(code = "DUPLICATE_EMAIL_ADDRESS")
        setUpTranslateSuccessMock()

        //when
        setupViewModel()
        viewModel.mobileTextWatcher("12345678999")
        viewModel.emailTextWatcher("marriott@gmail.com")
        viewModel.onBiometricAuthenticated()

        //then
        verifyEvent(
                JoinDialogEvent.DuplicatePhoneAndEmailAddressErrorEvent(
                        "marriott@gmail.com",
                        "The email address you submitted is already in use by another account. Please log in or call customer support."
                )
        )
    }

    //@Test
    fun `given viewModel is initialized when perform join returns success and signInPerformViaEAA return error then verify ShowErrorEvent event is triggered`() {
        //given
        every { biometricUtil.checkBiometricsAvailabilityOnDevice() } returns true
        every { biometricUtil.isBiometricEnabled() } returns true
        every { biometricUtil.isBiometricHardwareAvailable() } returns false
        every { biometricUtil.isBiometricRegistered() } returns true
        every { biometricUtil.createKey() } returns false
        every { authManager.password } returns "password"
        every { biometricUtil.initCipher() } returns true
        every { LocaleUtils.isKRLocale() } returns false
        every { LocaleUtils.isJPLocale() } returns false
        every { LocaleUtils.isChineseLocale() } returns true
        every { LocaleUtils.isMainlandChinaLocale() } returns true
        every { PhoneNumberUtils.normalizeNumber("12345678999") } returns "12345678999"
        every {
            mrtContentResolver.getString(
                    R.string.JOIN_NOW_EMAIL_ALREADY_IN_USE_ERR_MSG
            )
        } returns "The email address you submitted is already in use by another account. Please log in or call customer support."
        setUpLookUpMock()
        setupFeatureFlagMocks()
        setupKrConsentProviderMocks()
        setUpEnrollCustomerMockForSuccess()
        setUpSignInUserViaEAAError()
        setUpTranslateSuccessMock()

        //when
        setupViewModel()
        viewModel.mobileTextWatcher("12345678999")
        viewModel.onBiometricAuthenticated()

        //then
        verifyEvent(
                JoinDialogEvent.ShowErrorEvent("Api Error")
        )
    }

    //@Test
    fun `given viewModel is initialized when handleJoinButtonClick with areInputsValid = true and initCipher is true verify then verify NavigateToBiometricDialog event is triggered`() {
        //given
        every { biometricUtil.checkBiometricsAvailabilityOnDevice() } returns true
        every { biometricUtil.isBiometricEnabled() } returns true
        every { biometricUtil.isBiometricHardwareAvailable() } returns true
        every { biometricUtil.isBiometricRegistered() } returns true
        every { biometricUtil.createKey() } returns false
        every { authManager.password } returns "password"
        every { biometricUtil.initCipher() } returns true
        every { LocaleUtils.isKRLocale() } returns false
        every { LocaleUtils.isJPLocale() } returns false
        every { LocaleUtils.isChineseLocale() } returns true
        setUpLookUpMock()
        setupFeatureFlagMocks()
        setupConfigModelMocks()
        setUpTranslateSuccessMock()

        //when
        setupViewModel()
        with(viewModel) {
            firstNameTextWatcher("xxxxxx", true, null)
            lastNameTextWatcher("xxxxxx", true, null)
            zipCodeTextWatcher("00000")
            emailTextWatcher("xxxx@gmail.com")
            passwordTextWatcher("Password@123")
            confirmPasswordTextWatcher("Password@123")
            mobileTextWatcher("12345678999")
            handleJoinButtonClick()
        }

        //then
        verifyEvent((JoinDialogEvent.NavigateToBiometricDialog))
    }

    //@Test
    fun `given viewModel is initialized when handleJoinButtonClick with areInputsValid = true and initCipher is false verify then verify NavigateToBiometricDialog event is triggered`() {
        //given
        every { biometricUtil.checkBiometricsAvailabilityOnDevice() } returns true
        every { biometricUtil.isBiometricEnabled() } returns true
        every { biometricUtil.isBiometricHardwareAvailable() } returns true
        every { biometricUtil.isBiometricRegistered() } returns true
        every { biometricUtil.createKey() } returns false
        every { authManager.password } returns "password"
        every { biometricUtil.initCipher() } returns false
        every { LocaleUtils.isKRLocale() } returns false
        every { LocaleUtils.isJPLocale() } returns false
        every { LocaleUtils.isChineseLocale() } returns true
        every {
            mrtContentResolver.getString(
                    R.string.FINGERPRINT_ERROR
            )
        } returns "We were unable to verify your fingerprint."
        setupConfigModelMocks()
        setUpLookUpMock()
        setupFeatureFlagMocks()
        setUpTranslateSuccessMock()

        //when
        setupViewModel()
        with(viewModel) {
            firstNameTextWatcher("xxxxxx", true, null)
            lastNameTextWatcher("xxxxxx", true, null)
            zipCodeTextWatcher("00000")
            emailTextWatcher("xxxx@gmail.com")
            passwordTextWatcher("Password@123")
            confirmPasswordTextWatcher("Password@123")
            mobileTextWatcher("12345678999")
            handleJoinButtonClick()
        }

        //then
        verifyEvent((JoinDialogEvent.ShowErrorEvent("We were unable to verify your fingerprint.")))
    }

    //@Test
    fun `given viewModel is initialized when handleJoinButtonClick with areInputsValid = true  and isBiometricRegistered is false verify then verify ShowErrorEvent is triggered`() {
        //given
        every { biometricUtil.checkBiometricsAvailabilityOnDevice() } returns true
        every { biometricUtil.isBiometricEnabled() } returns true
        every { biometricUtil.isBiometricHardwareAvailable() } returns true
        every { biometricUtil.isBiometricRegistered() } returns false
        every { biometricUtil.createKey() } returns false
        every { authManager.password } returns "password"
        every { LocaleUtils.isKRLocale() } returns false
        every { LocaleUtils.isJPLocale() } returns false
        every { LocaleUtils.isChineseLocale() } returns true
        every {
            mrtContentResolver.getString(
                    R.string.FINGERPRINT_NOT_ENROLLED_ERROR
            )
        } returns "To enable fingerprint ID, add a fingerprint in your phone's Settings menu."
        setupConfigModelMocks()
        setUpLookUpMock()

        //when
        setupViewModel()
        with(viewModel) {
            firstNameTextWatcher("xxxxxx", true, null)
            lastNameTextWatcher("xxxxxx", true, null)
            zipCodeTextWatcher("00000")
            emailTextWatcher("xxxx@gmail.com")
            passwordTextWatcher("Password@123")
            confirmPasswordTextWatcher("Password@123")
            mobileTextWatcher("12345678999")
            handleJoinButtonClick()
        }

        //then
        verifyEvent(
                (
                        JoinDialogEvent.ShowErrorEvent(
                                "To enable fingerprint ID, add a fingerprint in your phone's Settings menu."
                        )
                        )
        )
    }

    //@Test
    fun `given viewModel is initialized when handleJoinButtonClick with areInputsValid = true  and isBiometricEnabled is false verify then verify ShowErrorEvent is triggered`() {
        //given
        every { biometricUtil.checkBiometricsAvailabilityOnDevice() } returns true
        every { biometricUtil.isBiometricEnabled() } returns false
        every { biometricUtil.createKey() } returns false
        every { authManager.password } returns "password"
        every { LocaleUtils.isChineseLocale() } returns true
        every { PhoneNumberUtils.normalizeNumber("12345678999") } returns "12345678999"
        setUpLookUpMock()
        setupConfigModelMocks()
        setUpSignInUserViaEAASuccess()
        setUpEnrollCustomerMockForSuccess()
        setUpTranslateSuccessMock()
        setupViewModel()

        //when
        setupViewModel()
        with(viewModel) {
            firstNameTextWatcher("xxxxxx", true, null)
            lastNameTextWatcher("xxxxxx", true, null)
            zipCodeTextWatcher("00000")
            emailTextWatcher("xxxx@gmail.com")
            passwordTextWatcher("Password@123")
            confirmPasswordTextWatcher("Password@123")
            mobileTextWatcher("12345678999")
            handleJoinButtonClick()
        }

        //then
        verifyEvent(JoinDialogEvent.UpdateSignInStatus)
    }

    @Test
    fun `given viewModel is initialized when prefillUserInfo is called then verify state is correct`() {
        //given
        every { LocaleUtils.isChineseLocale() } returns true
        every {
            mrtContentResolver.getString(
                    R.string.JOIN_NOW_EMAILADDRESS_TITLE
            )
        } returns "Email Address"
        every {
            mrtContentResolver.getString(
                    R.string.JOIN_NOW_PHONENUMBER_TITLE
            )
        } returns "Mobile Phone (Optional)"
        setUpLookUpMock()
        setupViewModel()

        //when
        with(viewModel) {
            prefillUserInfo(
                    defaultData<PrefillJoinUserInfo>().copy(
                            emailAddress = "xxx@gmail.com",
                            firstName = "xxxxxxxx",
                            lastName = "xxxxxxxxx",
                            phoneNumber = "12345678999",
                            countryCode = "US",
                            phoneNumberDialCode = "+1",
                            postalCode = "54637"
                    )
            )
        }

        //then
        with(currentState) {
            firstName isEqualTo "xxxxxxxx"
            lastName isEqualTo "xxxxxxxxx"
            countryCode isEqualTo "US"
            emailHintText isEqualTo "Email Address"
            phoneHintText isEqualTo "Mobile Phone (Optional)"
            phoneErrorMsg isEqualTo null
        }
    }

    @Test
    fun `given viewModel is initialized when onBiometricError is clicked with setEnableBiometric = false then verify ShowErrorEvent is triggered`() {
        //given
        every { LocaleUtils.isChineseLocale() } returns true
        coEvery {
            mrtContentResolver.getString(
                    R.string.FINGERPRINT_ERROR
            )
        } returns "We were unable to verify your fingerprint."
        setupViewModel()

        //when
        viewModel.onBiometricError()

        //then
        verifyEvent(
                JoinDialogEvent.ShowErrorEvent(
                        "We were unable to verify your fingerprint."
                )
        )
    }

    @Test
    fun `given viewModel is initialized when onBiometricCancelled updating state to false is clicked then verify UpdateTouchId event is triggered`() {
        //given
        every { LocaleUtils.isChineseLocale() } returns true
        setupViewModel()

        //when
        viewModel.onBiometricCancelled()

        // then
        verify {
            biometricUtil.setEnableBiometric(false)
        }
    }

    @Test
    fun `given viewModel is initialized when onEnableTouchIdCheckedChanged is clicked then verify UpdateTouchId event is triggered`() {
        //given
        val compoundButton: CompoundButton = mockk(relaxed = true)
        every { LocaleUtils.isChineseLocale() } returns true
        setupViewModel()

        //when
        viewModel.onEnableTouchIdCheckedChanged(compoundButton, true)

        //then
        verifyEvent(
                JoinDialogEvent.UpdateTouchId(
                        true
                )
        )
    }

    //@Test
    fun `given viewModel is initialized when perform join with signInPerformViaEAA returns success then  is called then verify NavigateToApp event is triggered`() {
        //given
        every { authManager.customerIdFlow } returns flowOf("customerId")
        every { LocaleUtils.isChineseLocale() } returns true
        every { PhoneNumberUtils.normalizeNumber("12345678999") } returns "12345678999"
        setUpLookUpMock()
        setupFeatureFlagMocks()
        setupKrConsentProviderMocks()
        setUpEnrollCustomerMockForSuccess()
        setUpSignInUserViaEAASuccess()
        setUpTranslateSuccessMock()

        //when
        setupViewModel()
        viewModel.mobileTextWatcher("12345678999")
        viewModel.onBiometricAuthenticated()
        //then
        verifyEvent(JoinDialogEvent.NavigateToApp)
    }

    @Test
    fun `given viewModel is initialized when performNameTransliteration returns error then is called then verify UpdateSignInStatus event is triggered`() {
        //given
        every { LocaleUtils.isChineseLocale() } returns true
        setUpLookUpMock()
        setUpTranslateErrorMock()

        //when
        setupViewModel()
        viewModel.mobileTextWatcher("12345678999")
        viewModel.firstNameTextWatcher("请重试", true, null)
        viewModel.onBiometricAuthenticated()
        //then
        JoinDialogEvent.ShowErrorEvent("error")
    }

    @Test
    fun `given viewModel is initialized when CountryOrRegion is selected then verify NavigateToCountryList event is triggered`() {
        //given
        every { LocaleUtils.isChineseLocale() } returns true
        setUpLookUpMock()
        setUpTranslateErrorMock()

        //when
        setupViewModel()
        viewModel.onCountryListClick(true)

        //then
        verifyEvent(JoinDialogEvent.NavigateToCountryList("US", true))
    }

    @Test
    fun `given viewModel is initialized when requestVerificationCode returns success then is called then verify UpdateSignInStatus event is triggered`() {
        //given
        val transactionId = "123456"
        every { LocaleUtils.isChineseLocale() } returns true
        every { LocaleUtils.isMainlandChinaLocale() } returns true
        coEvery {
            userRepository.generateOneTimePasswordForPhoneNumber(any())
        } returns LoadingState.Success(transactionId)
        every { PhoneNumberUtils.normalizeNumber("12345678999") } returns "12345678999"
        setUpLookUpMock()
        setupFeatureFlagMocks()
        setUpTranslateSuccessMock()

        //when
        setupViewModel()
        viewModel.mobileTextWatcher("12345678999")
        viewModel.setCountrySelection("CN", "CN", "86")
        viewModel.firstNameTextWatcher("请重试", true, null)
        viewModel.onBiometricAuthenticated()

        //then
        verifyEvent(
                JoinDialogEvent.NavigateToJoinVerifyCodeDialogFragment(
                        "12345678999",
                        transactionId
                )
        )
    }

    @Test
    fun `given viewModel is initialized when requestVerificationCode returns error with DUPLICATE_PHONE_ERROR then is called then verify DuplicatePhoneAndEmailAddressErrorEvent is triggered`() {
        //given
        val errorMsg = "phone.duplicate.marriott.account.already.exists"
        every { LocaleUtils.isChineseLocale() } returns true
        every { LocaleUtils.isMainlandChinaLocale() } returns true
        coEvery {
            userRepository.generateOneTimePasswordForPhoneNumber(any())
        } returns LoadingState.Error(error = ApiError(message = null, code = errorMsg))
        every { PhoneNumberUtils.normalizeNumber("12345678999") } returns "12345678999"
        every {
            mrtContentResolver.getString(
                    R.string.JOIN_NOW_PHONE_ALREADY_IN_USE_ERR_MSG
            )
        } returns "The phone number you submitted is already in use by another account.Please log in or call customer support."
        setUpLookUpMock()
        setupFeatureFlagMocks()
        setUpTranslateSuccessMock()

        //when
        setupViewModel()
        viewModel.mobileTextWatcher("12345678999")
        viewModel.setCountrySelection("CN", "CN", "86")
        viewModel.firstNameTextWatcher("请重试", true, null)
        viewModel.onBiometricAuthenticated()

        //then
        verifyEvent(
                JoinDialogEvent.DuplicatePhoneAndEmailAddressErrorEvent(
                        "12345678999",
                        "The phone number you submitted is already in use by another account.Please log in or call customer support."
                )
        )
    }

    @Test
    fun `given viewModel is initialized when requestVerificationCode returns error with DUPLICATE_PHONE_AND_EMAIL_ERROR then is called then verify DuplicatePhoneAndEmailAddressErrorEvent is triggered`() {
        //given
        val errorMsg = "email.phone.duplicate.marriott.account.already.exists"
        every { LocaleUtils.isChineseLocale() } returns true
        every { LocaleUtils.isMainlandChinaLocale() } returns true
        coEvery {
            userRepository.generateOneTimePasswordForPhoneNumber(any())
        } returns LoadingState.Error(error = ApiError(message = null, code = errorMsg))
        every { PhoneNumberUtils.normalizeNumber("12345678999") } returns "12345678999"
        every {
            mrtContentResolver.getString(
                    R.string.JOIN_NOW_PHONE_AND_EMAIL_ALREADY_IN_USE_ERR_MSG
            )
        } returns "The email address and phone number you submitted is already in use by another account. Please log in or call customer support"
        setUpLookUpMock()
        setupFeatureFlagMocks()
        setUpTranslateSuccessMock()

        //when
        setupViewModel()
        viewModel.mobileTextWatcher("12345678999")
        viewModel.setCountrySelection("CN", "CN", "86")
        viewModel.firstNameTextWatcher("请重试", true, null)
        viewModel.onBiometricAuthenticated()

        //then
        verifyEvent(
                JoinDialogEvent.DuplicatePhoneAndEmailAddressErrorEvent(
                        "12345678999",
                        "The email address and phone number you submitted is already in use by another account. Please log in or call customer support"
                )
        )
    }

    @Test
    fun `given viewModel is initialized when requestVerificationCode returns error with unknown then is called then verify DuplicatePhoneAndEmailAddressErrorEvent is triggered`() {
        //given
        val errorMsg = "unknown"
        every { LocaleUtils.isChineseLocale() } returns true
        every { LocaleUtils.isMainlandChinaLocale() } returns true
        coEvery {
            userRepository.generateOneTimePasswordForPhoneNumber(any())
        } returns LoadingState.Error(error = ApiError(message = errorMsg, code = errorMsg))
        every { PhoneNumberUtils.normalizeNumber("12345678999") } returns "12345678999"
        setUpLookUpMock()
        setupFeatureFlagMocks()
        setUpTranslateSuccessMock()

        //when
        setupViewModel()
        viewModel.mobileTextWatcher("12345678999")
        viewModel.setCountrySelection("CN", "CN", "86")
        viewModel.firstNameTextWatcher("请重试", true, null)
        viewModel.onBiometricAuthenticated()

        //then
        verifyEvent(
                JoinDialogEvent.ShowErrorEvent("unknown")
        )
    }

    private fun setUpLookUpMock() {
        coEvery { lookupsRepository.languageTypes } returns mockModelStateSuccess(
                defaultData<LookupModel>().copy(
                        typeId = LookupsRequestInclude.LANGUAGE_TYPES,
                        dataItemList = buildAccessibilityDataItems(),
                        label = "language"
                )
        )

        val countryDialingCodeLookUpModel = defaultData<LookupModel>().copy(
                typeId = "countryDialingLookup",
                dataItemList = listOf(
                        DataItem("1", "US", "Hawaii")
                ),
                label = "countryDialingLookup"
        )

        every { lookupsRepository.countryDialingCode } returns mockModelStateSuccess(
                countryDialingCodeLookUpModel
        )

    }

    private fun buildAccessibilityDataItems() = listOf(
            buildLookupDataItem(
                    "en",
                    "US",
                    "English"
            ),
    )

    private fun buildLookupDataItem(code: String, label: String, description: String) =
            defaultData<DataItem>().copy(
                    code = code,
                    label = label,
                    description = description
            )

    private fun setupFeatureFlagMocks() {
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_FEATURE
            )
        } returns true
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_ENROLLMENT_FEATURE
            )
        } returns true
    }

    @Suppress("LongMethod")
    private fun setupKrConsentProviderMocks() {
        every { configRepository.config() } returns flowOf(
                defaultData<ConfigModel>().copy(
                        mobileNativeAppLinks = mapOf(
                                Pair(
                                        ConfigModelKeys.KEY_LINK_JOIN_KR_TERMS_AND_CONDITION_URL,
                                        "https://www.marriott.com"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_LINK_JOIN_TERMS_AND_CONDITION_URL,
                                        "https://www.marriott.org.com"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_ABOUT_PRIVACY_URL,
                                        "https://www.marriott"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_YOUR_PRIVACY_RIGHTS,
                                        "https://www.link.privacy"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_LINK_JOIN_TERMS_OF_USE_URL,
                                        "https://www.link.jointerms.use"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_LINK_JOIN_JP_TERMS_CONDITION_MODAL_URL,
                                        "https://www.link.terms.jp"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_LINK_JOIN_JP_TERMS_CONDITION_URL,
                                        "https://www.link.terms.condition.jp"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_LINK_JOIN_JP_PRIVACY_MODAL_URL,
                                        "https://www.link.privacy.jp"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_LINK_JOIN_JP_PRIVACY_MARRIOTT_GROUP_MODAL_URL,
                                        "https://www.link.privacy.jp"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_LINK_JOIN_JP_PPC_URL,
                                        "https://www.link.ppc.jp"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_LINK_VIEW_TERMS_COLLECTION_USER_PERSONAL_DATA_URL,
                                        "https://www.link.terms.collection"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_LINK_VIEW_TERMS_PROVISIONS_PERSONAL_DATA_URL,
                                        "https://www.link.provisions.personal.data"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_LINK_VIEW_TERMS_PERSONAL_DATA_USE_MARKETING_URL,
                                        "https://www.link.personal.marketing"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_LINK_VIEW_TERMS_PROVISION_DATA_USE_MARKETING_URL,
                                        "https://www.link.data"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_LINK_VIEW_TERMS_CROSS_BORDER_PROVISION_DATA_USE_MARKETING_URL,
                                        "https://www.link.cross.boarder"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_LINK_VIEW_TERMS_MARKETING_CHANNEL_URL,
                                        "https://www.link.marketting.channel"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_LINK_VIEW_TERMS_CONSENT_PERSONALIZED_SERVICE_URL,
                                        "https://www.link.consent.personalized.service"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_LINK_VIEW_TERMS_CONSENT_PROVISION_PERSONAL_DATA_PERSONALIZED_SERVICE_URL,
                                        "https://www.link.consent.personalized.url"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_LINK_VIEW_TERMS_CONSENT_PROVISION_CROSS_BORDER_PERSONAL_DATA_PERSONALIZED_SERVICE_URL,
                                        "https://www.link.consent.personalized.cross.personal.data"
                                ),
                                Pair(
                                        ConfigModelKeys.REWARDS_LOGIN_HELP_CN,
                                        "https://www.link.login.help.cn"
                                ),
                                Pair(
                                        ConfigModelKeys.CURRENT_LOCALE + Locale.getDefault().country,
                                        "phoneNumber"
                                )
                        ),
                )
        )

    }

    private fun setupConfigModelMocks() {
        val configModel = defaultData<ConfigModel>()
        val jsonRule = "{\n" +
                "            \"character.requirement.form.text\" : \"^.{8,20}\$\",\n" +
                "            \"upper.case.required.form.text\": \"^(?=.*[A-Z]).*\$\",\n" +
                "            \"lower.case.required.form.text\": \"^(?=.*[a-z]).*\$\",\n" +
                "            \"number.special.character.required.form.text\": \"^(?=.*[0-9\$!#&@?%=_-])[A-Za-z0-9\$!#&@?%=_-]*\$\",\n" +
                "            \"password.matches.number.special.character.required.form.textwith.history\": \"^(?=.*[0-9\$!#&@?%=_-])[A-Za-z0-9\$!#&@?%=_-]*\$\"\n" +
                "        }"
        val gson = GsonBuilder().serializeNulls().create()
        val rules = gson.fromJson(jsonRule, Rules::class.java)
        coEvery { configRepository.config() } returns flowOf(configModel)
        mockkStatic(ConfigModel::getMobilePasswordRules)
        every { configModel.getMobilePasswordRules(any()) } returns rules
    }

    private fun setUpTranslateSuccessMock() {
        coEvery { userRepository.transliterate(any(), any()) } returns
                LoadingState.Success(
                        defaultData<TransliterateResponse>().copy(
                                givenName = "请重试", lastName = "请重试"
                        )
                )
    }

    private fun setUpTranslateErrorMock() {
        coEvery { userRepository.transliterate(any(), any()) } returns
                LoadingState.Error(
                        error = ApiError(
                                message = "Api Error",
                                httpStatus = 400,
                        )
                )
    }

    private fun setUpEnrollCustomerMockForSuccess() {
        coEvery {
            userRepository.enrollCustomer(
                    communicationPreferences = any(), countryCode = any(),
                    currencyCode = any(), emailAddress = any(), enrollmentSource = any(),
                    givenName = any(), password = any(), phone = any(), phoneType = any(),
                    dialingCountryCodeSelected = any(), postalCode = any(), programs = any(),
                    surname = any(), nameTranslated = any(), translatedGivenName = any(),
                    translatedSurName = any(),
                    otpCode = any(), transactionId = any(), privacyConsents = any(),
                    deviceLocale = any()
            )
        } returns
                flowOf(
                        LoadingState.Success(
                                defaultData<EnrollCustomerModel>().copy(
                                        status = "success",
                                        code = "200",
                                        rewardsNumber = any()
                                )
                        )
                )
    }

    private fun setUpSignInUserViaEAASuccess() {
        coEvery {
            signInRepository.signInUserViaEAA(
                    any(),
                    any()
            )
        } returns
                LoadingState.Success(
                        defaultData<EAASignInModel>().copy()
                )
    }

    private fun setUpEnrollCustomerMockForError(code: String = "error") {
        coEvery {
            userRepository.enrollCustomer(
                    communicationPreferences = any(), countryCode = any(),
                    currencyCode = any(), emailAddress = any(), enrollmentSource = any(),
                    givenName = any(), password = any(), phone = any(), phoneType = any(),
                    dialingCountryCodeSelected = any(), postalCode = any(), programs = any(),
                    surname = any(), nameTranslated = any(), translatedGivenName = any(),
                    translatedSurName = any(),
                    otpCode = any(), transactionId = any(), privacyConsents = any(),
                    deviceLocale = any()
            )
        } returns
                flowOf(
                        LoadingState.Error(
                                error = ApiError(
                                        message = "Api Error",
                                        httpStatus = 400,
                                        code = code
                                )
                        )
                )
    }

    private fun setUpSignInUserViaEAAError() {
        coEvery {
            signInRepository.signInUserViaEAA(
                    any(),
                    any()
            )
        } returns
                LoadingState.Error(
                        error = ApiError(
                                message = "Api Error",
                                httpStatus = 400
                        )
                )
    }
}
