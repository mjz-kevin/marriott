package com.marriott.mrt.v10.features.common.mfa.view_model

sealed class UpdateMobileNumberEvent {
    data class ShowDialingCode(val dropDownList: List<String>) : UpdateMobileNumberEvent()
    data class ShowErrorEvent(val errorMessage: String?) : UpdateMobileNumberEvent()
    data class NavigateCloseEvent(
            val confirmationMessage: String
    ) : UpdateMobileNumberEvent()
}
