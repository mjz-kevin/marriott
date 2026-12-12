package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.view_model

sealed class JoinVerifyCodeDialogEvent {
    data object NavigateBackEvent : JoinVerifyCodeDialogEvent()
    data class NavigateToDialer(val phoneNumber: String) : JoinVerifyCodeDialogEvent()
    data class NavigateVisitHelpCenterEvent(val helpCenterUrl: String) : JoinVerifyCodeDialogEvent()
    data class ShowErrorEvent(val errorMessage: String?) : JoinVerifyCodeDialogEvent()
    data class ShowSuccessEvent(val successMessage: String?) : JoinVerifyCodeDialogEvent()
    data class RegisterMobilePhoneSuccessEvent(val successMessage: String) : JoinVerifyCodeDialogEvent()
    data class RegisterMobilePhoneErrorEvent(val errorMessage: String) : JoinVerifyCodeDialogEvent()
}
