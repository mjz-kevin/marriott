package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view_model

sealed class ActivateMemberNumberDialogEvent {
    object NavigateBackEvent : ActivateMemberNumberDialogEvent()
    object OpenTooltipEvent : ActivateMemberNumberDialogEvent()
    data class NavigateToWebviewActivity(val url: String) : ActivateMemberNumberDialogEvent()
    data class NavigateToDialer(val phoneNumber: String) : ActivateMemberNumberDialogEvent()
    data class NavigateToCustomerActivation(val email: String, val phone: String) : ActivateMemberNumberDialogEvent()
    data class NavigateToProfileAlreadyActivatedErrorDialog(val userName: String) : ActivateMemberNumberDialogEvent()
}
