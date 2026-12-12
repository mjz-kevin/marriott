package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.look_up_member_number.view_model

/**
 * To handle the events related to between LookUpMemberNumberDialogFragment and LookUpMemberNumberDialogViewModel
 */
sealed class LookUpMemberNumberDialogEvent {
    data object NavigateBackEvent : LookUpMemberNumberDialogEvent()
    data class NavigateToDialerEvent(val phoneNumber: String) : LookUpMemberNumberDialogEvent()
    data class NavigateVisitHelpCenterEvent(val helpCenterUrl: String) : LookUpMemberNumberDialogEvent()
    data class NavigatePrivacyStatementEvent(val destinationUrl: String) : LookUpMemberNumberDialogEvent()
    data class NavigateToSignIn(val successMsg: String) : LookUpMemberNumberDialogEvent()
    data object DismissKeyboard : LookUpMemberNumberDialogEvent()
}
