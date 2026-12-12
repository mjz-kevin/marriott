package com.marriott.mrt.v10.features.loyalty.sub_features.reset_password

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidResetCustomerPasswordMutation
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view_model.ChinaChangePasswordViaEmailEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view_model.ChinaChangePasswordViaEmailState
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view_model.ChinaChangePasswordViaEmailViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import org.junit.Test

class ChinaChangePasswordViaEmailViewModelTest : MarriottBaseViewModelTest<ChinaChangePasswordViaEmailState, ChinaChangePasswordViaEmailEvent, ChinaChangePasswordViaEmailViewModel>() {

    private val userRepository: UserRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)

    override fun viewModelProvider() = ChinaChangePasswordViaEmailViewModel(
            userRepository = userRepository,
            contentResolver = contentResolver,
    )

    @Test
    fun `verify basic events`() {
        setupViewModel()
        viewModel.onBackClicked()
        verifyEvent(
                ChinaChangePasswordViaEmailEvent.NavigateBackEvent,
                exactly = 1
        )
    }

    @Test
    fun `given load error when click continue then checked the event`() {
        // given
        val errorMsg = "error"
        mockUserRepoError(errorMsg)

        setupViewModel()

        // when
        viewModel.onContinueClick()

        // then
        verifyEvent(ChinaChangePasswordViaEmailEvent.ShowErrorEvent(errorMsg), 1)
    }

    @Test
    fun `given load success when click continue then checked the event`() {
        val maskEmail = "te...@qq.com"
        every { contentResolver.getString(R.string.FORGOT_PASSWORD_RESET_PASSWORD_TO_EMAIL, maskEmail) } returns maskEmail

        // given
        mockUserRepoSuccess()

        setupViewModel()

        // when
        viewModel.onContinueClick()

        // then
        verifyEvent(ChinaChangePasswordViaEmailEvent.ShowSuccessEvent(maskEmail), 1)
    }

    private fun mockUserRepoSuccess() {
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
    }

    private fun mockUserRepoError(errorMsg: String) {
        coEvery { userRepository.resetCustomerPassword(any(), any(), any(), any(), any()) } returns
                LoadingState.Error(
                        error = ApiError(errorMsg)
                )
    }

}
