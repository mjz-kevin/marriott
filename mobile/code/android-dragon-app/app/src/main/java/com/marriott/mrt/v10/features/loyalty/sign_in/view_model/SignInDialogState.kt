package com.marriott.mrt.v10.features.loyalty.sign_in.view_model

import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.quick_login.QuickLoginItem

data class SignInDialogState(
        val userName: String = "",
        val password: String = "",
        val userNameHint: String = "",
        val userNameErrorMsg: String? = null,
        val passErrorMsg: String? = null,
        val isSubmitReady: Boolean = false,
        val isSignInButtonLoading: Boolean = false,
        val messageInlineErrorTitle: String? = null,
        val messageInlineErrorButtonText: String? = null,
        val sigInApiError: String? = null,
        val maskedUserName: String? = null,
        val isBiometricEnabled: Boolean = false,
        val isAutoSignIn: Boolean = false,
        val quickLoginEnabled: Boolean = false,
        val quickLogins: List<QuickLoginItem> = emptyList(),
        val quickLoginDescriptions: List<String> = emptyList()
)
