package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.change_password.view_model

import com.marriott.mrt.R
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.PasswordRulesListWrapper

data class LoggedOutChangePasswordState(
        val showPasswordRules: Boolean = false,
        val passwordRulesWrapper: PasswordRulesListWrapper = PasswordRulesListWrapper(),
        val isValidPassword: Boolean = true,
        val password: String = "",
        val confirmPassword: String = "",
        val confirmPasswordErrorMsg: Int? = R.string.text_empty_string,
        val isSubmitReady: Boolean = false,
        val isSubmitButtonLoading: Boolean = false,
        val apiError: String? = "",
        val isBiometricEnabled: Boolean = false
)
