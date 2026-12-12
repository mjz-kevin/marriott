package com.marriott.mrt.v10.features.loyalty.sub_features.settings.change_password.view_model

import androidx.annotation.StringRes

sealed class ChangePasswordEvent {
    data object NavigateCloseEvent : ChangePasswordEvent()
    data object NavigateToBiometricDialog : ChangePasswordEvent()
    data class UpdateTouchId(val isEnabled: Boolean) : ChangePasswordEvent()
    data class ShowErrorEvent(val errorMessage: String?) : ChangePasswordEvent()
    data class ShowSuccessEvent(@StringRes val successMessage: Int) : ChangePasswordEvent()
}
