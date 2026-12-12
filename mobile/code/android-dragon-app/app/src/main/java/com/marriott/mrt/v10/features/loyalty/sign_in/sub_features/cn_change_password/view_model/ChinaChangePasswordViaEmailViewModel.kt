package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OtpPreference
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.EmailUtils
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view.ChinaChangePasswordViaEmailFragmentArgs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChinaChangePasswordViaEmailViewModel @Inject constructor(
        private val contentResolver: MRTContentResolver,
        private val userRepository: UserRepository
) : MarriottBaseViewModel<ChinaChangePasswordViaEmailState, ChinaChangePasswordViaEmailEvent>() {

    private var args: ChinaChangePasswordViaEmailFragmentArgs? = null
    private var otpPreference: OtpPreference = OtpPreference.EMAIL

    override fun buildInitialState(): ChinaChangePasswordViaEmailState = ChinaChangePasswordViaEmailState()

    /***
     * Initialize data from ChinaChangePasswordFragmentArgs
     */
    fun initData(navArgs: ChinaChangePasswordViaEmailFragmentArgs) {
        this.args = navArgs
    }

    /***
     * handler back click
     */
    fun onBackClicked() = sendEvent(ChinaChangePasswordViaEmailEvent.NavigateBackEvent)

    /***
     * Function to  handel change password via email click
     */
    fun onContinueClick() {
        viewModelScope.launch {
            userRepository.resetCustomerPassword(
                    userName = args?.changePasswordInput?.phone.orEmpty(),
                    firstName = args?.changePasswordInput?.firstName.orEmpty(),
                    lastName = args?.changePasswordInput?.lastName.orEmpty(),
                    countryCode = args?.changePasswordInput?.countryCode.orEmpty(),
                    otpPreference = otpPreference
            ).let {
                if (it.isSuccess) {
                    sendEvent(
                        ChinaChangePasswordViaEmailEvent.ShowSuccessEvent(getSuccessMsg(it.successValue()?.email))
                    )
                } else if (it.isError) {
                    sendEvent(ChinaChangePasswordViaEmailEvent.ShowErrorEvent(it.getApiError()?.message))
                }
            }
        }
    }

    private fun getSuccessMsg(email: String?): String? {
        val maskEmail = EmailUtils.getMaskedEmail(email)
        if (maskEmail.isEmpty()) {
            return null
        }
        return contentResolver.getString(R.string.FORGOT_PASSWORD_RESET_PASSWORD_TO_EMAIL, maskEmail)
    }

}
