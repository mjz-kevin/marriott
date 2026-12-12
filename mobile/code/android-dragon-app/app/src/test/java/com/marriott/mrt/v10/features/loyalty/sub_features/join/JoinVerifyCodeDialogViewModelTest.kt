package com.marriott.mrt.v10.features.loyalty.sub_features.join

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppPhoneNumbers
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.utils.CnOtpEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.utils.CnOtpUtils
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.view.JoinVerifyCodeDialogFragmentArgs
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.view_model.JoinVerifyCodeDialogEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.view_model.JoinVerifyCodeDialogState
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.view_model.JoinVerifyCodeDialogViewModel
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.util.ProfileRefreshEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.util.ProfileRefreshUtils
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import java.util.Locale

class JoinVerifyCodeDialogViewModelTest : MarriottBaseViewModelTest<JoinVerifyCodeDialogState, JoinVerifyCodeDialogEvent, JoinVerifyCodeDialogViewModel>() {

    private val userRepository: UserRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val cnOtpUtils: CnOtpUtils = mockk(relaxed = true)
    private val profileRefreshUtils: ProfileRefreshUtils = mockk(relaxed = true)

    override fun viewModelProvider(): JoinVerifyCodeDialogViewModel = JoinVerifyCodeDialogViewModel(
            userRepository = userRepository,
            configRepository = configRepository,
            contentResolver = contentResolver,
            authManager = authManager,
            cnOtpUtils = cnOtpUtils,
            profileRefreshUtils = profileRefreshUtils
    )

    @Test
    fun `initial state check`() {
        setupViewModel()
        viewModel.buildInitialState() isEqualTo JoinVerifyCodeDialogState(
                resendText = contentResolver.getString(R.string.MOBILE_KEY_SHARING_RESEND_INVITATION),
                loadingText = contentResolver.getString(R.string.JOIN_LOADING_TITLE)
        )
    }

    @Test
    fun `verify basic events`() {
        setupViewModel()

        viewModel.onBackClicked()
        verifyEvents(
                JoinVerifyCodeDialogEvent.NavigateBackEvent,
        )
    }

    @Test
    fun `Given source from profile refresh page when clicks navigate back icon then sent show profile refresh nudge event`() {
        setupViewModel()

        viewModel.onBackClicked()

        verify {
            profileRefreshUtils.sendProfileRefreshEvent(
                    ProfileRefreshEvent.ShowProfileRefreshNudge
            )
        }
    }

    @Test
    fun `given entrance verify code page true when registerMobilePhone parameter is true then check loadingText`() {
        setupViewModel()

        val transactionId = "123456"
        val phone = "18566668888"
        val args = JoinVerifyCodeDialogFragmentArgs(
                transactionId = transactionId,
                phone = phone,
                registerMobilePhone = true
        )
        viewModel.initArgs(args)

        currentState.loadingText isEqualTo contentResolver.getString(R.string.GENERAL_VERIFYING_BUTTON)
    }

    @Test
    fun `given call registerMobilePhone() when request success then check event`() {
        //Given
        every { contentResolver.getString(R.string.EDIT_PERSONAL_INFORMATION_PROFILE) } returns "success"
        coEvery { userRepository.registerMobilePhone(any(), any(), any(), any()) } returns LoadingState.Success(true)
        every { userRepository.rewards.observeUser() } returns flowOf(
                LoadingState.Success(
                        FakeModels.userRewardsModel(rewardsNumber = "55567778")
                )
        )
        every { authManager.customerIdOrEmpty } returns "customerId"

        val transactionId = "123456"
        val phone = "18566668888"
        val args = JoinVerifyCodeDialogFragmentArgs(
                transactionId = transactionId,
                phone = phone,
                registerMobilePhone = true
        )
        setupViewModel()
        viewModel.initArgs(args)
        viewModel.otpCodeWatcher("666666")

        //When
        viewModel.onVerifyCode()

        //Then
        verifyEvent(
                JoinVerifyCodeDialogEvent.RegisterMobilePhoneSuccessEvent(
                        contentResolver.getString(
                                R.string.EDIT_PERSONAL_INFORMATION_PROFILE
                        )
                ),
                1
        )
    }

    @Test
    fun `given call registerMobilePhone() when request error then check event`() {
        //Given
        every { contentResolver.getString(R.string.EDIT_PERSONAL_INFORMATION_PROFILE) } returns "success"

        val errorMsg = "error"
        coEvery {
            userRepository.registerMobilePhone(any(), any(), any(), any())
        } returns LoadingState.Error(error = ApiError(errorMsg))

        every { userRepository.rewards.observeUser() } returns flowOf(
                LoadingState.Success(
                        FakeModels.userRewardsModel(rewardsNumber = "55567778")
                )
        )

        every { authManager.customerIdOrEmpty } returns "customerId"

        val transactionId = "123456"
        val phone = "18566668888"
        val args = JoinVerifyCodeDialogFragmentArgs(
                transactionId = transactionId,
                phone = phone,
                registerMobilePhone = true
        )
        setupViewModel()
        viewModel.initArgs(args)
        viewModel.otpCodeWatcher("666666")

        //When
        viewModel.onVerifyCode()

        //Then
        verifyEvent(
                JoinVerifyCodeDialogEvent.RegisterMobilePhoneErrorEvent(errorMsg),
                1
        )
    }

    @Test
    fun `verify verify code success events`() {
        setupViewModel()

        val transactionId = "123456"
        viewModel.initArgs(
                JoinVerifyCodeDialogFragmentArgs(
                        transactionId = transactionId,
                        phone = "18500001111"
                )
        )

        val otpCode = "999888"
        viewModel.otpCodeWatcher(otpCode)

        viewModel.onVerifyCode()

        verify {
            cnOtpUtils.sendCnOtpEvent(
                    CnOtpEvent.NotifyToEnrollCustomer(
                            otpCode,
                            transactionId
                    )
            )
        }
    }

    @Test
    fun `verify verify code error events`() {
        setupViewModel()

        viewModel.otpCodeWatcher("1")

        val errorMsg = "error"
        every { contentResolver.getString(R.string.OTP_SUBMIT_TEXTFIELD_ERROR_MESSAGE) } returns errorMsg

        viewModel.onVerifyCode()

        verifyEvent(
                JoinVerifyCodeDialogEvent.ShowErrorEvent(errorMsg),
                1
        )
    }

    @Test
    fun `verify request code success events`() {
        setupViewModel()

        val transactionId = "123456"
        viewModel.initArgs(
                JoinVerifyCodeDialogFragmentArgs(
                        transactionId = transactionId,
                        phone = "18500001111"
                )
        )

        val successMsg = "success"
        every { contentResolver.getString(R.string.VERIFICATION_CODE_RESEND_RESEND_SUCCESS) } returns successMsg
        coEvery {
            userRepository.generateOneTimePasswordForPhoneNumber(any())
        } returns LoadingState.Success(transactionId)

        viewModel.onRequestCode()

        verifyEvent(
                JoinVerifyCodeDialogEvent.ShowSuccessEvent(successMsg),
                1
        )
    }

    @Test
    fun `verify request code error events`() {
        setupViewModel()

        viewModel.initArgs(
                JoinVerifyCodeDialogFragmentArgs(
                        transactionId = "123456",
                        phone = "18500001111"
                )
        )

        val errorMsg = "error"
        coEvery {
            userRepository.generateOneTimePasswordForPhoneNumber(any())
        } returns LoadingState.Error(error = ApiError(errorMsg))

        viewModel.onRequestCode()

        verifyEvent(
                JoinVerifyCodeDialogEvent.ShowErrorEvent(errorMsg),
                1
        )
    }

    @Test
    fun `verify visit help center events`() {
        val nativeAppLink = "https://Marriott"
        val phoneNumber = "18500001111"
        val configModel = FakeModels.configModel()
        coEvery { configRepository.config() } returns flowOf(configModel)
        mockkStatic(ConfigModel::getFullMobileNativeAppLink)
        mockkStatic(ConfigModel::getGenericMobileNativeAppPhoneNumbers)
        every { configModel.getGenericMobileNativeAppLink(any(), any()) } returns nativeAppLink
        every {
            configModel.getGenericMobileNativeAppPhoneNumbers(
                    key = any(),
                    contentResolver = contentResolver
            )
        } returns phoneNumber

        setupViewModel()

        val defaultLocale = Locale.getDefault()

        Locale.setDefault(Locale.ENGLISH)
        viewModel.onVisitHelpCenterClicked()
        verifyEvent(
                JoinVerifyCodeDialogEvent.NavigateVisitHelpCenterEvent(nativeAppLink),
                1
        )

        Locale.setDefault(Locale.CHINESE)
        viewModel.onVisitHelpCenterClicked()
        verifyEvent(
                JoinVerifyCodeDialogEvent.NavigateToDialer(phoneNumber),
                1
        )

        Locale.setDefault(defaultLocale)
    }
}
