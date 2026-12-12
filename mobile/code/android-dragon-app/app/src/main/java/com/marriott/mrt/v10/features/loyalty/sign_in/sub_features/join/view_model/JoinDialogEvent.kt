package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view_model

/**
 * To handle the events related to between JoinDialogFragment and
 * JoinDialogViewModel
 */
sealed class JoinDialogEvent {
    data object NavigateCloseEvent : JoinDialogEvent()
    data object NavigateToApp : JoinDialogEvent()
    data class NavigateToCountryList(
            val selectedCountryCode: String,
            val isRegionCodeSelect: Boolean
    ) : JoinDialogEvent()

    data class NavigateToJoinVerifyCodeDialogFragment(
            val phone: String,
            val transactionId: String
    ) : JoinDialogEvent()

    data object NavigateToBiometricDialog : JoinDialogEvent()
    data object UpdateSignInStatus : JoinDialogEvent()
    data class HandleNamePositionEvent(val isSpecialConsent: Boolean) : JoinDialogEvent()
    data class ShowErrorEvent(val errorMessage: String?) : JoinDialogEvent()
    data class OpenWebViewEvent(val destinationUrl: String) : JoinDialogEvent()
    data class ViewTermsEvent(val termsUrl: String) : JoinDialogEvent()
    data class UpdateTouchId(val isEnabled: Boolean) : JoinDialogEvent()
    data object AccessibilityErrorAnnouncement : JoinDialogEvent()
    data class FirstNameOnFocusEvent(val messageRes: Int) : JoinDialogEvent()
    data class NavigateToDialer(val phoneNumber: String) : JoinDialogEvent()
    data class DuplicatePhoneAndEmailAddressErrorEvent(
            val username: String,
            val errorMessage: String
    ) : JoinDialogEvent()

    data object NavigateToSignIn : JoinDialogEvent()
}
