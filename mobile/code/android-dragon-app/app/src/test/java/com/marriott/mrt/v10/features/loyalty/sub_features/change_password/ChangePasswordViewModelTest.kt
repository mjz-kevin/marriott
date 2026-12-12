package com.marriott.mrt.v10.features.loyalty.sub_features.change_password

import android.widget.CompoundButton
import com.google.gson.GsonBuilder
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCustomerPasswordMutation
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.network.services.contents.common.models.Rules
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.getMobilePasswordRules
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.signIn.EAASignInModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.signin.SignInRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.BiometricUtil
import com.marriott.mrt.v10.core.util.ValidationUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.change_password.view_model.ChangePasswordEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.change_password.view_model.ChangePasswordViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.change_password.view_model.ChangePasswordViewState
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkObject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChangePasswordViewModelTest :
    MarriottBaseViewModelTest<ChangePasswordViewState, ChangePasswordEvent, ChangePasswordViewModel>() {

    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val biometricUtil: BiometricUtil = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val signInRepository: SignInRepository = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)

    override fun viewModelProvider(): ChangePasswordViewModel =
            ChangePasswordViewModel(
                    contentResolver = contentResolver,
                    configRepository = configRepository,
                    userRepository = userRepository,
                    biometricUtil = biometricUtil,
                    authManager = authManager,
                    signInRepository = signInRepository,
                    featureFlagRepository = featureFlagRepository
            )

    override fun setup() {
        super.setup()
        mockkObject(ValidationUtils)
        setupUserDataMocks()
        setupHrtFFMock()
        setupConfigModelMocks()
    }

    override fun tearDown() {
        super.tearDown()
        unmockkObject(ValidationUtils)
    }

    @Test
    fun `given viewmodel initiated then verify initial state`() {
        // given
        setupViewModel()

        // then
        viewModel.buildInitialState() isEqualTo ChangePasswordViewState()
    }

    @Test
    fun `given viewmodel initiated when close button is clicked then verify send close event`() {
        // given
        setupViewModel()

        // when
        viewModel.onCloseClicked()

        // then
        verifyEvent(ChangePasswordEvent.NavigateCloseEvent)
    }

    @Test
    fun `given viewmodel initiated when password is blank then verify password state is blank and currentPasswordErrorMsg is VALID_CURRENT_PASSWORD_ERROR`() {
        // given
        setupViewModel()

        // when
        viewModel.currentPasswordTextWatcher("")

        // then
        currentState.currentPassword.isEqualTo("")
        currentState.currentPasswordErrorMsg.isEqualTo(R.string.VALID_CURRENT_PASSWORD_ERROR)
    }

    @Test
    fun `given viewmodel initiated when new password is blank then verify newPasswordErrorMsg is VALID_NEW_PASSWORD_ERROR`() {
        // given
        setupViewModel()

        // when
        viewModel.newPasswordTextWatcher("")

        // then
        currentState.newPasswordErrorMsg.isEqualTo(R.string.VALID_NEW_PASSWORD_ERROR)
    }

    @Test
    fun `given viewmodel initiated when confirm password is blank then verify confirmPasswordErrorMsg is VALID_CONFIRM_PASSWORD_ERROR`() {
        // given
        setupViewModel()

        // when
        viewModel.confirmPasswordTextWatcher("")

        // then
        currentState.confirmPasswordErrorMsg.isEqualTo(R.string.VALID_CONFIRM_PASSWORD_ERROR)
    }

    @Test
    fun `given viewmodel initiated when new password is not same with confirm password then verify confirmPasswordErrorMsg is JOIN_NOW_CONFIRM_PASSWORD_MATCH_ERROR_TITLE`() {
        // given
        setupViewModel()

        // when
        viewModel.newPasswordTextWatcher("Password1")
        viewModel.confirmPasswordTextWatcher("Password2")

        // then
        currentState.confirmPasswordErrorMsg.isEqualTo(
                R.string.JOIN_NOW_CONFIRM_PASSWORD_MATCH_ERROR_TITLE
        )
    }

    @Test
    fun `given viewmodel initiated when new password is same with confirm password then verify confirmPasswordErrorMsg is NULL`() {
        // given
        setupViewModel()

        // when
        viewModel.newPasswordTextWatcher("Password1")
        viewModel.confirmPasswordTextWatcher("Password1")

        // then
        currentState.confirmPasswordErrorMsg.isEqualTo(null)
    }

    @Test
    fun `given viewmodel initiated when confirm password is same with new password then verify confirmPasswordErrorMsg is NULL`() {
        // given
        setupViewModel()

        // when
        viewModel.confirmPasswordTextWatcher("Password1")
        viewModel.newPasswordTextWatcher("Password1")

        // then
        currentState.confirmPasswordErrorMsg.isEqualTo(null)
    }

    @Test
    fun `given viewmodel initiated when confirm password is not same with new password then verify confirmPasswordErrorMsg is JOIN_NOW_CONFIRM_PASSWORD_MATCH_ERROR_TITLE`() {
        // given
        setupViewModel()

        // when
        viewModel.confirmPasswordTextWatcher("Password2")
        viewModel.newPasswordTextWatcher("Password1")

        // then
        currentState.confirmPasswordErrorMsg.isEqualTo(
                R.string.JOIN_NOW_CONFIRM_PASSWORD_MATCH_ERROR_TITLE
        )
    }

    @Test
    fun `given viewmodel initiated when newPasswordFocused is hit then verify showNewPasswordRules is TRUE`() {
        // given
        setupViewModel()

        // when
        viewModel.newPasswordFocused()

        // then
        currentState.showNewPasswordRules.isEqualTo(true)
    }

    @Test
    fun `given viewmodel initiated when perform change password with loading state then verify isSaveButtonLoading is TRUE`() {
        // given
        setupChangePasswordWithHrtMock(
                state = LoadingState.Loading("Loading")
        )
        setupViewModel()

        // when
        viewModel.newPasswordTextWatcher("Password1")
        viewModel.confirmPasswordTextWatcher("Password1")
        viewModel.performChangePassword()

        // then
        currentState.isSaveButtonLoading.isEqualTo(true)
    }

    @Test
    fun `given viewmodel initiated when perform change password with success state then verify isSaveButtonLoading is FALSE and expect ShowSuccessEvent`() {
        // given
        setupChangePasswordWithHrtMock(
                state = LoadingState.Success("Success")
        )
        setupViewModel()

        // when
        runTest {
            viewModel.newPasswordTextWatcher("Password1")
            viewModel.confirmPasswordTextWatcher("Password1")
            viewModel.performChangePassword()
            signInDelayInMs()
            // then
            currentState.isSaveButtonLoading.isEqualTo(false)
            verifyEvent(
                    ChangePasswordEvent.ShowSuccessEvent(
                            successMessage = R.string.VALID_CHANGE_PASSWORD_SUCCESS
                    )
            )
            verifyEvent(ChangePasswordEvent.NavigateCloseEvent)
        }
    }

    @Test
    fun `given viewmodel initiated when perform change password with error state then verify isSaveButtonLoading is FALSE and expect ShowErrorEvent`() {
        // given
        setupChangePasswordWithHrtMock(
                state = LoadingState.Error(
                        value = "Error",
                        error = ApiError(
                                message = "Change password error"
                        )
                )
        )
        setupViewModel()

        // when
        viewModel.newPasswordTextWatcher("Password1")
        viewModel.confirmPasswordTextWatcher("Password1")
        viewModel.performChangePassword()

        // then
        currentState.isSaveButtonLoading.isEqualTo(false)
        verifyEvent(
                ChangePasswordEvent.ShowErrorEvent(
                        "Change password error"
                )
        )
    }

    @Test
    fun `given mfaOptIn is false when perform change password with success state then verify isSaveButtonLoading is FALSE and expect ShowSuccessEvent`() {
        // given
        setupHrtFFMock(isHrtEnabled = false)
        setupUserDataMocks(mfaOptIn = false)
        setupSignInUserViaEAAMock()
        setupChangePasswordMock()
        setupViewModel()

        // when
        viewModel.newPasswordTextWatcher("Password1")
        viewModel.confirmPasswordTextWatcher("Password1")
        viewModel.performChangePassword()

        // then
        currentState.isSaveButtonLoading.isEqualTo(false)
        verifyEvent(
                ChangePasswordEvent.ShowSuccessEvent(
                        successMessage = R.string.VALID_CHANGE_PASSWORD_SUCCESS
                )
        )
        verifyEvent(ChangePasswordEvent.NavigateCloseEvent)
    }

    @Test
    fun `given mfaOptIn is false when perform change password with loading state then verify isSaveButtonLoading is FALSE`() {
        // given
        setupUserDataMocks(mfaOptIn = false)
        setupSignInUserViaEAAMock()
        setupChangePasswordMock(
                state = LoadingState.Loading()
        )
        setupViewModel()

        // when
        viewModel.newPasswordTextWatcher("Password1")
        viewModel.confirmPasswordTextWatcher("Password1")
        viewModel.performChangePassword()

        // then
        currentState.isSaveButtonLoading.isEqualTo(false)
    }

    @Test
    fun `given mfaOptIn is false when perform change password in error state then verify isSaveButtonLoading is FALSE`() {
        // given
        setupHrtFFMock(isHrtEnabled = false)
        setupUserDataMocks(mfaOptIn = false)
        setupSignInUserViaEAAMock()
        setupChangePasswordMock(
                state = LoadingState.Error(
                        error = ApiError(
                                message = "change password error"
                        )
                )
        )
        setupViewModel()

        // when
        viewModel.newPasswordTextWatcher("Password1")
        viewModel.confirmPasswordTextWatcher("Password1")
        viewModel.performChangePassword()

        // then
        currentState.isSaveButtonLoading.isEqualTo(false)
        verifyEvent(
                ChangePasswordEvent.ShowErrorEvent(
                        "change password error"
                )
        )
    }

    @Test
    fun `given viewModel is initialized when on EnableTouchIdCheckedChanged then verify event is UpdateTouchId`() {
        // given
        val compoundButton: CompoundButton = mockk(relaxed = true)
        setupViewModel()

        // when
        viewModel.onEnableTouchIdCheckedChanged(
                compoundButton,
                true
        )

        // then
        verifyEvent(
                ChangePasswordEvent.UpdateTouchId(
                        true
                )
        )
    }

    @Test
    fun `given biometric hardware is not available when handle Submit Button Click then verify isSaveButtonLoading is FALSE and expect ShowSuccessEvent`() {
        //given
        every { authManager.password } returns "Password1"
        every { biometricUtil.isBiometricHardwareAvailable() } returns false
        setupChangePasswordWithHrtMock(
                state = LoadingState.Success("Success")
        )

        //when
        setupViewModel()

        // then
        runTest {
            viewModel.newPasswordTextWatcher("Password1")
            viewModel.confirmPasswordTextWatcher("Password1")
            viewModel.handleSubmitButtonClick()
            signInDelayInMs()
            // then
            currentState.isSaveButtonLoading.isEqualTo(false)
            verifyEvent(
                    ChangePasswordEvent.ShowSuccessEvent(
                            successMessage = R.string.VALID_CHANGE_PASSWORD_SUCCESS
                    )
            )
            verifyEvent(ChangePasswordEvent.NavigateCloseEvent)
        }

    }

    @Test
    fun `given biometric hardware is available and biometric is disabled when handle Submit Button Click then verify isSaveButtonLoading is FALSE and expect ShowSuccessEvent`() {
        //given
        every { authManager.password } returns "Password1"
        every { biometricUtil.isBiometricHardwareAvailable() } returns true
        every { biometricUtil.isBiometricEnabled() } returns false
        setupChangePasswordWithHrtMock(
                state = LoadingState.Success("Success")
        )

        //when
        setupViewModel()

        // then
        runTest {
            viewModel.newPasswordTextWatcher("Password1")
            viewModel.confirmPasswordTextWatcher("Password1")
            viewModel.handleSubmitButtonClick()
            signInDelayInMs()
            // then
            currentState.isSaveButtonLoading.isEqualTo(false)
            verifyEvent(
                    ChangePasswordEvent.ShowSuccessEvent(
                            successMessage = R.string.VALID_CHANGE_PASSWORD_SUCCESS
                    )
            )
            verifyEvent(ChangePasswordEvent.NavigateCloseEvent)
        }

    }

    @Test
    fun `given biometric hardware is available and biometric is enabled when handle Submit Button Click then expect NavigateToBiometricDialog event`() {
        //given
        every { biometricUtil.isBiometricHardwareAvailable() } returns true
        every { biometricUtil.isBiometricEnabled() } returns true
        every { biometricUtil.isBiometricRegistered() } returns true
        every { biometricUtil.initCipher() } returns true

        //when
        setupViewModel()
        viewModel.handleSubmitButtonClick()
        // then
        verifyEvent(ChangePasswordEvent.NavigateToBiometricDialog)

    }

    @Test
    fun `given biometric hardware is available and initCipher is false when handle Submit Button Click then expect ShowErrorEvent event`() {
        //given
        every { biometricUtil.isBiometricHardwareAvailable() } returns true
        every { biometricUtil.isBiometricEnabled() } returns true
        every { biometricUtil.isBiometricRegistered() } returns true
        every { biometricUtil.initCipher() } returns false
        every {
            contentResolver.getString(
                    R.string.FINGERPRINT_ERROR
            )
        } returns "We were unable to verify your fingerprint."
        //when
        setupViewModel()
        viewModel.handleSubmitButtonClick()

        // then
        verifyEvent(
                ChangePasswordEvent.ShowErrorEvent(
                        "We were unable to verify your fingerprint."
                )
        )
    }

    @Test
    fun `given biometric hardware is available and Biometric is not Registered is enabled when handle Submit Button Click then expect NavigateToBiometricDialog event`() {
        //given
        every { biometricUtil.isBiometricHardwareAvailable() } returns true
        every { biometricUtil.isBiometricEnabled() } returns true
        every { biometricUtil.isBiometricRegistered() } returns false
        every {
            contentResolver.getString(
                    R.string.FINGERPRINT_NOT_ENROLLED_ERROR
            )
        } returns "FINGERPRINT IS NOT ENROLLED ERROR"
        //when
        setupViewModel()
        viewModel.handleSubmitButtonClick()

        // then
        verifyEvent(
                ChangePasswordEvent.ShowErrorEvent(
                        "FINGERPRINT IS NOT ENROLLED ERROR"
                )
        )

    }

    @Test
    fun `given viewModel is initialized when onBiometricAuthenticated then verify isSaveButtonLoading is FALSE and expect ShowSuccessEvent`() {
        //given
        every { authManager.password } returns "Password1"
        setupChangePasswordWithHrtMock(
                state = LoadingState.Success("Success")
        )

        //when
        setupViewModel()

        // then
        runTest {
            viewModel.newPasswordTextWatcher("Password1")
            viewModel.confirmPasswordTextWatcher("Password1")
            viewModel.onBiometricAuthenticated()
            signInDelayInMs()
            // then
            currentState.isSaveButtonLoading.isEqualTo(false)
            verifyEvent(
                    ChangePasswordEvent.ShowSuccessEvent(
                            successMessage = R.string.VALID_CHANGE_PASSWORD_SUCCESS
                    )
            )
            verifyEvent(ChangePasswordEvent.NavigateCloseEvent)
        }
    }

    @Test
    fun `given viewModel is initialized when onBiometricCancelled then verify isBiometricEnabled is FALSE`() {
        //given
        setupViewModel()

        //when
        viewModel.onBiometricCancelled()

        // then
        currentState.isBiometricEnabled.isEqualTo(false)
    }

    @Test
    fun `given viewModel is initialized when onBiometricError then verify isBiometricEnabled is FALSE and expect ShowErrorEvent`() {
        //given
        every { contentResolver.getString(R.string.FINGERPRINT_ERROR) } returns "Fingerprint Error"
        setupViewModel()

        //when
        viewModel.onBiometricError()

        // then
        currentState.isBiometricEnabled.isEqualTo(false)
        verifyEvent(
                ChangePasswordEvent.ShowErrorEvent(
                        "Fingerprint Error"
                )
        )
    }

    @Test
    fun `given biometric hardware is not available when setBiometricOptions then verify isBiometricEnabled is FALSE`() {
        //given
        every { biometricUtil.checkBiometricsAvailabilityOnDevice() } returns true
        every { biometricUtil.isBiometricHardwareAvailable() } returns false

        //when
        setupViewModel()
        viewModel.setBiometricOptions()

        // then
        currentState.isBiometricEnabled.isEqualTo(false)
    }

    @Test
    fun `given biometric hardware is available when setBiometricOptions then expect ShowErrorEvent and verify isBiometricEnabled is FALSE`() {
        //given
        every { contentResolver.getString(R.string.FINGERPRINT_ERROR) } returns "Fingerprint Error"
        every { biometricUtil.checkBiometricsAvailabilityOnDevice() } returns true
        every { biometricUtil.isBiometricHardwareAvailable() } returns true
        every { biometricUtil.isBiometricRegistered() } returns true
        every { biometricUtil.createKey() } returns false

        //when
        setupViewModel()
        viewModel.setBiometricOptions()

        // then
        verifyEvent(
                ChangePasswordEvent.ShowErrorEvent(
                        "Fingerprint Error"
                )
        )
        currentState.isBiometricEnabled.isEqualTo(false)
    }

    private fun setupConfigModelMocks() {
        val configModel = defaultData<ConfigModel>()
        val rulesJson =
                "{\n" + "            \"character.requirement.form.text\" : \"^.{8,20}\$\",\n" + "            \"upper.case.required.form.text\": \"^(?=.*[A-Z]).*\$\",\n" + "            \"lower.case.required.form.text\": \"^(?=.*[a-z]).*\$\",\n" + "            \"number.special.character.required.form.text\": \"^(?=.*[0-9\$!#&@?%=_-])[A-Za-z0-9\$!#&@?%=_-]*\$\",\n" + "            \"password.matches.number.special.character.required.form.textwith.history\": \"^(?=.*[0-9\$!#&@?%=_-])[A-Za-z0-9\$!#&@?%=_-]*\$\"\n" + "        }"
        val gson = GsonBuilder().serializeNulls().create()
        val rules = gson.fromJson(rulesJson, Rules::class.java)
        coEvery { configRepository.config() } returns flowOf(configModel)
        mockkStatic(ConfigModel::getMobilePasswordRules)
        every { configModel.getMobilePasswordRules(any()) } returns rules
    }

    private fun setupHrtFFMock(
            isHrtEnabled: Boolean = true
    ) {
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_HRT_403_HANDLING
            )
        } returns isHrtEnabled
    }

    private fun setupSignInUserViaEAAMock() {
        coEvery {
            signInRepository.signInUserViaEAA(
                    userName = "12345678",
                    password = "Password1"
            )
        } returns LoadingState.Success(
                defaultData<EAASignInModel>()
        )
    }

    private fun setupUserDataMocks(
            mfaOptIn: Boolean = true
    ) {
        coEvery { userRepository.rewards.observeUser() } returns flowOf(
                LoadingState.Success(
                        defaultData<UserRewardsModel>().copy(
                                altCustomerId = "customerId",
                                rewardsNumber = "12345678"
                        )
                )
        )

        every {
            userRepository.userInfo.observeUser()
        } returns flowOf(
                LoadingState.Success(
                        defaultData<UserInfoModel>().copy(
                                mfaOptIn = mfaOptIn
                        )
                )
        )
    }

    private fun setupChangePasswordWithHrtMock(
            state: LoadingState<String> = LoadingState.Success("Success")
    ) {
        every { authManager.password } returns "Password1"
        coEvery {
            userRepository.changePasswordWithHrt(
                    customerId = "12345678",
                    newPassword = "Password1",
                    oldPassword = "Password1"
            )
        } returns state
    }

    private fun setupChangePasswordMock(
            state: LoadingState<AndroidUpdateCustomerPasswordMutation.Data> =
                    LoadingState.Success(defaultData<AndroidUpdateCustomerPasswordMutation.Data>())
    ) {
        every { authManager.password } returns "Password1"
        coEvery {
            userRepository.changePassword(
                    customerId = "12345678",
                    newPassword = "Password1",
                    oldPassword = "Password1"
            )
        } returns state
    }

    /**
     * show the sign in screen after a short delay so that the current screen
     * can display password success and reason to show sign in screen.
     *
     * In tests, this value is used with advanceTimeBy to simulate the passage of time and validate that
     * the sign in screen is displayed after the expected delay.
     */
    private fun TestScope.signInDelayInMs() {
        advanceTimeBy(1200L)
    }
}
