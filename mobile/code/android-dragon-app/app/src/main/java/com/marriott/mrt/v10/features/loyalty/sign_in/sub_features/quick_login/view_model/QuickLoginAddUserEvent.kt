package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.quick_login.view_model

sealed class QuickLoginAddUserEvent {
    data object CloseDialog : QuickLoginAddUserEvent()
    data object DisplayError : QuickLoginAddUserEvent()
}
