package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.view_model

data class JoinVerifyCodeDialogState(
        val enableResendOtp: Boolean = true,
        val resendText: String? = null,
        val currentCount: Int = 0,
        val otpCode: String? = null,
        val isLoading: Boolean = false,
        val loadingText: String,
        val checkAccountAssociation: Boolean = true
)
