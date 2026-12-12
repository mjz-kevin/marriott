package com.marriott.mrt.v10.features.common.mfa.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * View State Parameters to verify and update all UI
 * @property otpViaTypeList - authenticationMethods, masked data
 * @property noneVisible - if no authentication method is available
 * @property isOTPViewEnabled - if OTP layout should be shown
 * @property isResendOtp true if user is requesting an OTP again, else false
 * @property isSkippable - if OTP can be skipped
 * @property transactionId - transactionID obtained  from server
 * @property verificationCode - OTP text entered by user
 * @property codeSentViaText - header displayed in OTP screen
 * @property showErrorMessage - Error message for entering invalid OTP
 * @property isVerifyButtonLoading - Loader when verifying OTP
 * @property helpCenterTitle - Help center link text
 * @property helpCenterEndImageIcon - Help center icon
 */
data class MFAViewState(
        val otpViaTypeList: List<GenericItem> = emptyList(),
        val noneVisible: Boolean = false,
        val isOTPViewEnabled: Boolean = false,
        val isResendOtp: Boolean = false,
        val isSkippable: Boolean = false,
        val transactionId: String? = null,
        val verificationCode: String = "",
        val codeSentViaText: String = "",
        val errorMessage: String? = null,
        val isVerifyButtonLoading: Boolean = false,
        val isSubmitButtonLoading: Boolean = false,
        @StringRes val headerTitle: Int = R.string.OTP_OPTIONS_SCREEN_TITLE_TEXT,
        @StringRes val helpCenterTitle: Int? = null,
        @DrawableRes val helpCenterEndImageIcon: Int? = null
)
