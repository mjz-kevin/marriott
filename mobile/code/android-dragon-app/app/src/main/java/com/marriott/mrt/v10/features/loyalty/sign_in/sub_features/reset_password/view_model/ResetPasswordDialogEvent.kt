package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.reset_password.view_model

import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view_model.ChangePasswordInput

sealed class ResetPasswordDialogEvent {
    data object NavigateBackEvent : ResetPasswordDialogEvent()
    data class NavigateToDialer(val phoneNumber: String) : ResetPasswordDialogEvent()
    data class NavigateVisitHelpCenterEvent(val helpCenterUrl: String) : ResetPasswordDialogEvent()
    data class NavigationToChangePassword(
        val changePasswordInput: ChangePasswordInput,
        val showViaEmailChangePassword: Boolean
    ) : ResetPasswordDialogEvent()
    data object NavigateToMemberNumberLookUp : ResetPasswordDialogEvent()
    data object SuccessMessageEvent : ResetPasswordDialogEvent()
    data object DismissKeyboardEvent : ResetPasswordDialogEvent()
    data object PhoneNumberUnverifiedEvent : ResetPasswordDialogEvent()
}
