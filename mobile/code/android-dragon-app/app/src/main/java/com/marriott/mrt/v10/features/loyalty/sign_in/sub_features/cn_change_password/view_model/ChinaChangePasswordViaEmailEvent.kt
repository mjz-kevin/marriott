package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view_model

sealed class ChinaChangePasswordViaEmailEvent {
    data object NavigateBackEvent : ChinaChangePasswordViaEmailEvent()
    data class ShowErrorEvent(val errorMessage: String?) : ChinaChangePasswordViaEmailEvent()
    data class ShowSuccessEvent(val successMessage: String?) : ChinaChangePasswordViaEmailEvent()
}
