package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view_model

sealed class ChinaChangePasswordEvent {
    data object NavigateBackEvent : ChinaChangePasswordEvent()
    data object NavigateToSignIn : ChinaChangePasswordEvent()
    data class NavigateToDialerEvent(val phoneNumber: String) : ChinaChangePasswordEvent()
    data class ShowErrorEvent(val errorMessage: String?) : ChinaChangePasswordEvent()
    data class ShowResetPasswordSuccessEvent(val successMessage: String?) : ChinaChangePasswordEvent()
    data class ShowSuccessEvent(val successMessage: String?) : ChinaChangePasswordEvent()
    data class NavigateToChangePasswordViaEmail(
        val changePasswordInput: ChangePasswordInput
    ) : ChinaChangePasswordEvent()
}
