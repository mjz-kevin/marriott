package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.PasswordRulesListWrapper

data class ActivateCustomerDialogState(
        val firstName: String = "",
        val surname: String = "",
        val memberNumber: String = "",
        val countryCode: String = "",
        val zipCode: String? = null,
        val emailAddressIsFocusable: Boolean = false,
        val mobile: String = "",
        val emailAddress: String = "",
        val emailAddressErrorMsg: Int? = null,
        val emailHintText: Int = R.string.EDIT_GUEST_INFO_EMAIL_ADDRESS_TITLE,
        val password: String = "",
        val passwordRulesWrapper: PasswordRulesListWrapper = PasswordRulesListWrapper(),
        val confirmPassword: String = "",
        val confirmPasswordErrorMsg: Int? = null,
        val showPasswordRules: Boolean = false,
        val isSubmitButtonLoading: Boolean = false,
        val activateCustomerApiError: String? = null,
        @StringRes val helpCenterTitle: Int = R.string.LOGIN_PAGE_CUSTOMER_SUPPORT_BUTTON_TITLE,
        @DrawableRes val helpCenterEndImageIcon: Int? = null,
        @StringRes val emailTitle: Int = R.string.EDIT_GUEST_INFO_EMAIL_ADDRESS_TITLE,
        @StringRes val mobileTitle: Int = R.string.EDIT_PROFILE_MOBILE_PHONE_TITLE,
        val mobileError: Int? = null,
        val isPhoneRequired: Boolean = false,
        val dialingCodeSelected: String = "",
        val countryCodeOptions: List<String> = emptyList(),
        val isChineseLocal: Boolean = false,
)
