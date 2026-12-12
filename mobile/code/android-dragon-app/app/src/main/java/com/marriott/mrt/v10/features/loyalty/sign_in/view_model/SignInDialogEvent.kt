package com.marriott.mrt.v10.features.loyalty.sign_in.view_model

import com.marriott.mrt.v10.core.persistence.models.signIn.EAASignInModel

sealed class SignInDialogEvent {
    data object NavigateBackEvent : SignInDialogEvent()
    data object NavigateJoinEvent : SignInDialogEvent()
    data object RequestPasswordFocus : SignInDialogEvent()
    data object RequestUserNameFocus : SignInDialogEvent()
    data object NavigateToBiometricDialog : SignInDialogEvent()
    data object DismissKeyboard : SignInDialogEvent()
    data class NavigateNeedHelpEvent(val userName: String) : SignInDialogEvent()
    data class NavigateToChangePasswordWebView(val changePasswordUrl: String) : SignInDialogEvent()
    data class NavigateDataPrivacyCenter(val destinationUrl: String) : SignInDialogEvent()
    data class NavigateToMFAFragment(
            val emailAddress: String?,
            val phoneNumber: String?,
            val navigateTo: String?
    ) : SignInDialogEvent()
    data class QuickLoginImportFailure(val message: String) : SignInDialogEvent()
    data object NavigateToAddCustomerEvent : SignInDialogEvent()
    data object NavigateToImportQuickLoginList : SignInDialogEvent()
    data object NavigateToExportQuickLoginList : SignInDialogEvent()
    data class EAASignInDialogFragment(val eaaModel: EAASignInModel, val hasUserTapped: Boolean) : SignInDialogEvent()
    data object QuickLoginImportSuccess : SignInDialogEvent()
    data object NavigateActivateAccountEvent : SignInDialogEvent()
}
