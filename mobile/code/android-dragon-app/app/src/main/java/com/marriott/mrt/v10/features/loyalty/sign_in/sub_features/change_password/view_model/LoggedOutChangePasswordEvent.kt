package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.change_password.view_model

sealed class LoggedOutChangePasswordEvent {
    data object NavigateBackEvent : LoggedOutChangePasswordEvent()
    data object NavigateToSignIn : LoggedOutChangePasswordEvent()
    data object NavigateToBiometricDialog : LoggedOutChangePasswordEvent()
    data class UpdateTouchId(val isEnabled: Boolean) : LoggedOutChangePasswordEvent()
    data class ShowErrorEvent(val errorMessage: String?) : LoggedOutChangePasswordEvent()
}
