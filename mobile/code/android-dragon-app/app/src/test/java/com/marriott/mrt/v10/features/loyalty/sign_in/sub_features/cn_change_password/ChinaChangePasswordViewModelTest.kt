package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password

import com.google.gson.GsonBuilder
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidResetCustomerPasswordMutation
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.network.services.contents.common.models.Rules
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppPhoneNumbers
import com.marriott.mrt.v10.core.persistence.models.config.getMobilePasswordRules
import com.marriott.mrt.v10.core.persistence.models.signIn.EAASignInModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.signin.SignInRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.PhoneUtils.cnMaskPhoneNumberWithPrefix
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view_model.ChinaChangePasswordEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view_model.ChinaChangePasswordState
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view_model.ChinaChangePasswordViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verifyOrder
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import java.util.Locale

class ChinaChangePasswordViewModelTest :
    MarriottBaseViewModelTest<ChinaChangePasswordState, ChinaChangePasswordEvent, ChinaChangePasswordViewModel>() {

    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val signInRepository: SignInRepository = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)

    override fun viewModelProvider(): ChinaChangePasswordViewModel = ChinaChangePasswordViewModel(
            configRepository,
            contentResolver,
            userRepository,
            signInRepository,
            featureFlagRepository,
            authManager,
    )

    override fun setup() {
        super.setup()
        mockkObject(LocaleUtils)
        setupConfigModelMocks()
    }

    override fun tearDown() {
        super.tearDown()
        unmockkAll()
    }

    @Test
    fun `given viewmodel initiated then verify initial state`() {
        // given
        setupViewModel()

        // then
        viewModel.buildInitialState() isEqualTo ChinaChangePasswordState(
                resendText = contentResolver.getString(
                        R.string.MOBILE_KEY_SHARING_RESEND_INVITATION
                )
        )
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
    fun `given viewmodel initiated when onBackClicked is hit then verify NavigateBackEvent is triggered`() {
        // given
        setupViewModel()

        // when
        viewModel.onBackClicked()

        // then
        verifyEvent(ChinaChangePasswordEvent.NavigateBackEvent)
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
    fun `given viewmodel initiated and local ={cn} when onVisitHelpCenterClicked then verify NavigateToDialerEvent is triggered`() {
        //given
        every { LocaleUtils.isCNLocale() } returns true
        setupViewModel()

        //when
        viewModel.onVisitHelpCenterClicked()

        //then
        verifyEvent(ChinaChangePasswordEvent.NavigateToDialerEvent("9123456789"))

    }

    @Test
    fun `given viewmodel initiated when onVisitHelpCenterClicked then verify NavigateToDialerEvent is triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onVisitHelpCenterClicked()

        //then
        verifyEvent(ChinaChangePasswordEvent.NavigateToDialerEvent("phoneNumber"))

    }

    @Test
    fun `given viewmodel initiated when onResendClick and resetCustomerPassword is success then verify ShowSuccessEvent is triggered`() {
        //given
        every {
            contentResolver.getString(
                    R.string.FORGOT_PASSWORD_PHONE_CODE_HAS_BEEN_SENT,
                    cnMaskPhoneNumberWithPrefix("")
            )
        } returns "A new code was sent to the phone you’ve provided."

        every {
            authManager.tempCustomerId
        } returns "id"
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
        setupViewModel()

        //when
        viewModel.onResendClick()

        verifyEvent(
                ChinaChangePasswordEvent.ShowSuccessEvent(
                        "A new code was sent to the phone you’ve provided."
                )
        )
    }

    @Test
    fun `given viewmodel initiated when onResendClick and resetCustomerPassword is error then verify ShowErrorEvent is triggered`() {
        //given
        coEvery { userRepository.resetCustomerPassword(any(), any(), any(), any(), any()) } returns
                LoadingState.Error(
                        error = ApiError(message = "error", code = "422")
                )

        setupViewModel()

        //when
        viewModel.onResendClick()

        //then
        verifyEvent(
                ChinaChangePasswordEvent.ShowErrorEvent(
                        "error"
                )
        )
    }

    @Test
    fun `given viewmodel initiated when submit is clicked and signInUserViaEAA is success then verify saveEaaSignInInfo and NavigateToApp`() {
        //given
        val responseEmail = "user@gmail.com"
        every {
            contentResolver.getString(R.string.CHANGE_PASSWORD_SUCCESS_ALERT)
        } returns "Password changed successfully"
        coEvery {
            userRepository.completeCustomerPasswordReset(
                    otpCode = any(),
                    token = any(),
                    password = any(),
                    transactionId = any()
            )
        } returns LoadingState.Success(responseEmail)

        coEvery {
            signInRepository.signInUserViaEAA(any(), any())
        } returns LoadingState.Success(
                defaultData<EAASignInModel>()
        )
        setupViewModel()

        //when
        viewModel.verifyCodeWatcher("123456")
        viewModel.newPasswordTextWatcher("Password1")
        viewModel.confirmPasswordTextWatcher("Password1")
        viewModel.onVerifyCode()

        //then
        verifyOrder {
            authManager.saveEaaSignInInfo(any(), any())
            authManager.postSignInStatus(AuthStatus.UserSignedInSuccess)
        }
        verifyEvents(
            ChinaChangePasswordEvent.ShowResetPasswordSuccessEvent("Password changed successfully"),
            ChinaChangePasswordEvent.NavigateToSignIn,
        )
    }

    @Test
    fun `given viewmodel initiated when submit is clicked signInUserViaEAA is error then verify ShowErrorEvent triggered`() {
        //given
        val responseEmail = "user@gmail.com"
        coEvery {
            userRepository.completeCustomerPasswordReset(
                    otpCode = any(),
                    token = any(),
                    password = any(),
                    transactionId = any()
            )
        } returns LoadingState.Success(responseEmail)

        coEvery {
            signInRepository.signInUserViaEAA(any(), any())
        } returns LoadingState.Error(
                error = ApiError(message = "API error")
        )
        setupViewModel()

        //when
        viewModel.verifyCodeWatcher("123456")
        viewModel.newPasswordTextWatcher("Password1")
        viewModel.confirmPasswordTextWatcher("Password1")
        viewModel.onVerifyCode()

        //then
        verifyEvent(ChinaChangePasswordEvent.ShowErrorEvent("API error"))

    }

    @Test
    fun `given viewmodel initiated when submit is clicked and completeCustomerPasswordReset is error with httpStatus 422 verify ShowErrorEvent triggered`() {
        //given
        val errorRes = "Token expired"
        every {
            contentResolver.getString(
                    R.string.FORGOT_PASSWORD_INPUT_VERIFICATION_CODE_IS_INVALID
            )
        } returns "The input verification code is invalid."
        coEvery {
            userRepository.completeCustomerPasswordReset(
                    otpCode = any(),
                    token = any(),
                    password = any(),
                    transactionId = any()
            )
        } returns (LoadingState.Error(error = ApiError(message = errorRes, httpStatus = 422)))
        setupViewModel()

        //when
        viewModel.verifyCodeWatcher("123456")
        viewModel.newPasswordTextWatcher("Password1")
        viewModel.confirmPasswordTextWatcher("Password1")
        viewModel.onVerifyCode()

        //then
        verifyEvent(
                ChinaChangePasswordEvent.ShowErrorEvent("The input verification code is invalid.")
        )
    }

    @Test
    fun `given viewmodel initiated when submit is clicked and completeCustomerPasswordReset is error with httpsStatus 400 verify ShowErrorEvent triggered`() {
        //given
        val errorRes = "Token expired"
        coEvery {
            userRepository.completeCustomerPasswordReset(
                    otpCode = any(),
                    token = any(),
                    password = any(),
                    transactionId = any()
            )
        } returns (LoadingState.Error(error = ApiError(message = errorRes, httpStatus = 400)))
        setupViewModel()

        //when
        viewModel.verifyCodeWatcher("123456")
        viewModel.newPasswordTextWatcher("Password1")
        viewModel.confirmPasswordTextWatcher("Password1")
        viewModel.onVerifyCode()

        //then
        verifyEvent(ChinaChangePasswordEvent.ShowErrorEvent(errorRes))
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
        every {
            configModel.getGenericMobileNativeAppPhoneNumbers(
                    key = ConfigModelKeys.REWARDS_LOGIN_HELP_CN,
                    contentResolver = contentResolver
            )
        } returns "9123456789"

        every {
            configModel.getGenericMobileNativeAppPhoneNumbers(
                    key = ConfigModelKeys.CURRENT_LOCALE + Locale.getDefault().country,
                    contentResolver = contentResolver
            )

        } returns "phoneNumber"
    }
}
