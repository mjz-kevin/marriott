package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.need_help.view_model

sealed class NeedHelpDialogEvent {
    data object NavigateBackEvent : NeedHelpDialogEvent()
    data object NavigateForgotPasswordEvent : NeedHelpDialogEvent()
    data object NavigateForgotMemberNumberEvent : NeedHelpDialogEvent()
    data class NavigateVisitHelpCenterEvent(val url: String) : NeedHelpDialogEvent()
    data class NavigateToDialerEvent(val phoneNumber: String) : NeedHelpDialogEvent()
}
