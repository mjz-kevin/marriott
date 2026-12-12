package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.eaa.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.v10.features.loyalty.sub_features.view.adapter.model.mfa.MFAEditPersonalInfoChangePasswordListItem

/**
 * View state for EAA MFA screen
 * @property otpViaTypeList - OTP options list
 * @property noneVisible - visibility of layout if Email and Phone options are not available
 * @property isOTPViewEnabled - this view will be enabled when OTP text field is shown
 * @property sessionId - session Id used for session identifier
 * @property verificationCode - OTP value holder
 * @property codeSentViaText - Copy displayed on screen
 * @property errorMessage - Error message to be displayed
 * @property isVerifyButtonLoading - Loading indicator for Verify button
 * @property helpCenterTitle - Copy for help center
 * @property helpCenterEndImageIcon - Icon for help center image
 */
data class EAAMFAViewState(
        val otpViaTypeList: List<MFAEditPersonalInfoChangePasswordListItem> = emptyList(),
        val noneVisible: Boolean = false,
        val isOTPViewEnabled: Boolean = false,
        val isResendOtp: Boolean = false,
        val sessionId: String? = null,
        val verificationCode: String = "",
        val codeSentViaText: String = "",
        val codeSentTipText: String = "",
        val codeSentViaColon: String = "",
        val errorMessage: String? = null,
        val isVerifyButtonLoading: Boolean = false,
        @StringRes val helpCenterTitle: Int? = null,
        @DrawableRes val helpCenterEndImageIcon: Int? = null
)
