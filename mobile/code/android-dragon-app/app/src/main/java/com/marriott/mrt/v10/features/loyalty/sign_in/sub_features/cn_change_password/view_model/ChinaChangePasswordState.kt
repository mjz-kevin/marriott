package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view_model

import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.PasswordRulesListWrapper

data class ChinaChangePasswordState(
        val verifyCode: String = "",
        var resendText: String = "",
        val isEnableWithResent: Boolean = true,
        val isEnableWithVerify: Boolean = false,
        val isLoadingWithVerify: Boolean = false,
        val newPasswordRulesWrapper: PasswordRulesListWrapper = PasswordRulesListWrapper(),
        val showViaEmailChangePassword: Boolean = false,
        val showNewPasswordRules: Boolean = false,
        val isNewValidPassword: Boolean = false,
        val newPassword: String = "",
        val confirmPassword: String = "",
        val confirmPasswordErrorMsg: Int? = null,
        val newPasswordErrorMsg: Int? = null
)
