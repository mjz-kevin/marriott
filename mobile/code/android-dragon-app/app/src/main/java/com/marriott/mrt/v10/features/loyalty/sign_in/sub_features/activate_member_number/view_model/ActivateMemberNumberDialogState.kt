package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem

data class ActivateMemberNumberDialogState(
        val memberNumber: String? = null,
        val memberNumberErrorMsg: Int? = null,
        val firstName: String? = null,
        val firstNameErrorMsg: Int? = null,
        val lastName: String? = null,
        val lastNameErrorMsg: Int? = null,
        val selectedCountryIndex: Int? = null,
        val countryList: List<DataItem> = emptyList(),
        val countryErrorMsg: Int? = null,
        val zipCode: String? = null,
        val zipCodeErrorMsg: Int? = null,
        val isContinueButtonLoading: Boolean = false,
        val activateMemberNumberApiError: String? = null,
        val postalCodeLabel: Int? = null,
        @StringRes val helpCenterTitle: Int = R.string.LOGIN_PAGE_CUSTOMER_SUPPORT_BUTTON_TITLE,
        @DrawableRes val helpCenterEndImageIcon: Int? = null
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
