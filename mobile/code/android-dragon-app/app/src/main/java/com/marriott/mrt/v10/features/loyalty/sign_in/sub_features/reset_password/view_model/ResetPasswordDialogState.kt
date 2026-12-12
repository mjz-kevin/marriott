package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.reset_password.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem

data class ResetPasswordDialogState(
        val countryList: List<DataItem> = emptyList(),
        val selectedCountryIndex: Int? = null,
        val userName: String? = null,
        val memberNumberErrorMsg: Int? = null,
        val firstName: String? = null,
        val firstNameErrorMsg: Int? = null,
        val lastName: String? = null,
        val lastNameErrorMsg: Int? = null,
        val isSubmitButtonLoading: Boolean = false,
        val apiError: String? = null,
        val userNameHint: String? = null,
        @StringRes val helpCenterTitle: Int = R.string.LOGIN_PAGE_CUSTOMER_SUPPORT_BUTTON_TITLE,
        @DrawableRes val helpCenterEndImageIcon: Int = R.drawable.ic_call_10,
        val showMemberNumberInfoBottomSheet: Boolean = false
) {
    val selectedCountryName: String?
        get() = selectedCountryIndex?.let {
            countryList.getOrNull(it)?.description
        }

    val selectedCountryCode: String?
        get() = selectedCountryIndex?.let {
            countryList.getOrNull(it)?.code
        }
}
