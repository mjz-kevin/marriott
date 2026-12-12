package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view_model

sealed class ActivateCustomerDialogEvent {
    data object NavigateBackEvent : ActivateCustomerDialogEvent()
    data object NavigateHomeEvent : ActivateCustomerDialogEvent()
    data class NavigateToWebviewActivity(val url: String) : ActivateCustomerDialogEvent()
    data class NavigateToDialer(val phoneNumber: String) : ActivateCustomerDialogEvent()
    data class ShowDialingCode(val dropDownList: List<String>) : ActivateCustomerDialogEvent()
    data class ShowErrorEvent(val errorMessage: String) : ActivateCustomerDialogEvent()
    data class NavigateToJoinVerifyCodeDialogFragment(
            val phone: String,
            val transactionId: String,
            val checkAccountAssociation: Boolean
    ) : ActivateCustomerDialogEvent()
}
