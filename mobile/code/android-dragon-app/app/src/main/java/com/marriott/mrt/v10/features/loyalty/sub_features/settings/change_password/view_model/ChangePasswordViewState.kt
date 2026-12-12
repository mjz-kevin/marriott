package com.marriott.mrt.v10.features.loyalty.sub_features.settings.change_password.view_model

import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.PasswordRulesListWrapper

data class ChangePasswordViewState(
        val newPasswordRulesWrapper: PasswordRulesListWrapper = PasswordRulesListWrapper(),
        val showNewPasswordRules: Boolean = false,
        val isNewValidPassword: Boolean = false,
        val changePassword: String = "",
        val newPassword: String = "",
        val currentPassword: String = "",
        val confirmPassword: String = "",
        val confirmPasswordErrorMsg: Int? = null,
        val currentPasswordErrorMsg: Int? = null,
        val newPasswordErrorMsg: Int? = null,
        val isSaveButtonLoading: Boolean = false,
        val isBiometricEnabled: Boolean = false
)
