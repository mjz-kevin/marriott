package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.view_extensions.INTERNATIONAL_ZIP_CODE
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.PasswordRulesListWrapper

/**
 * State for the Join
 */
data class JoinDialogState(
        val firstName: String = "",
        val lastName: String = "",
        val zipCode: String = "",
        val mobile: String = "",
        val email: String = "",
        val phoneErrorMsg: Int? = null,
        val phoneHintText: String = "",
        val emailHintText: String = "",
        val countryCode: String = "",
        val countryNameSelected: String = "",
        val password: String = "",
        val confirmPassword: String = "",
        val firstNameErrorMsg: Int? = null,
        val lastNameErrorMsg: Int? = null,
        val zipCodeTitle: Int = R.string.JOIN_NOW_ZIPCODE_TITLE,
        val zipCodeInputType: Int = INTERNATIONAL_ZIP_CODE,
        val zipCodeErrorMsg: Int? = null,
        val emailErrorMsg: Int? = null,
        val confirmPasswordErrorMsg: Int? = null,
        val isValidPassword: Boolean = true,
        val isSubmitReady: Boolean = false,
        val isJoinButtonLoading: Boolean = false,
        val allowChineseInput: Boolean = false,
        val countryNameList: List<String> = emptyList(),
        val countryCodeOptions: List<String> = emptyList(), // displayed to user in dropdown (ex. "USA +1")
        val countryCodeSelected: String = "",
        val dialingCountryCodeSelected: String = "",
        val joinPrivacyStatement: Int? = null,
        val passwordRulesWrapper: PasswordRulesListWrapper = PasswordRulesListWrapper(),
        val showPasswordRules: Boolean = false,
        val isValidCountrySelection: Boolean = false,
        val isBiometricEnabled: Boolean = false,
        val californiaNoticeAndFinancialIncentives: Int? = null,
        val isAlphanumericEnglishCharsOnlySupported: Boolean = false,
        val consentItemList: List<GenericItem> = emptyList()
)
