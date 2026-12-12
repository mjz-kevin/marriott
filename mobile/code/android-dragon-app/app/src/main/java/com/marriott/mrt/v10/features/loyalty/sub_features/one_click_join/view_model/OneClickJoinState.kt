package com.marriott.mrt.v10.features.loyalty.sub_features.one_click_join.view_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.view_extensions.INTERNATIONAL_ZIP_CODE
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.PasswordRulesListWrapper

data class OneClickJoinState(
        val pointText: String = "",
        val username: String = "",
        val contactInformation: String = "",
        val otpCode: String = "",
        val zipCode: String = "",
        val password: String = "",
        val confirmPassword: String = "",
        val confirmPasswordErrorMsg: Int? = null,
        val zipCodeErrorMsg: Int? = null,
        val zipCodeTitle: Int = R.string.JOIN_NOW_ZIPCODE_TITLE,
        val zipCodeInputType: Int = INTERNATIONAL_ZIP_CODE,
        val passwordRulesWrapper: PasswordRulesListWrapper = PasswordRulesListWrapper(),
        val displayCnCompliance: Boolean = false,
        val displayZipCodeInput: Boolean = false,
        val isJoinButtonLoading: Boolean = false,
        val isValidPassword: Boolean = true,
        val isSubmitReady: Boolean = false,
        val showPasswordRules: Boolean = false,
        val resendText: String? = "",
        val currentCount: Int? = null,
        val consentItemList: List<GenericItem> = emptyList(),
)
