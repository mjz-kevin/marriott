package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.quick_login.view_model

data class QuickLoginAddUserState(
        val userName: String = "",
        val password: String = "",
        val descriptionSelected: String = "",
        val passwordErrorMsg: String = "",
        val descriptionErrorMsg: String? = "",
        val userNameErrorMsg: String? = "",
)
