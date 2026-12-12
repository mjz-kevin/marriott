package com.marriott.mrt.v10.features.booking.sub_features.guest_info.view_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.view_extensions.INTERNATIONAL_ZIP_CODE
import com.marriott.mrt.R

data class GuestInfoState(
        val bonvoyNumber: String? = null,
        val isGuest: Boolean = true,
        val emailAddress: String? = null,
        val emailAddressErrorMsg: Int? = null,
        val alternateEmail: String? = null,
        val alternateEmailAddressErrorMsg: Int? = null,
        val isEmailRequired: Boolean = true,
        val firstName: String? = null,
        val firstNameErrorMsg: Int? = null,
        val isFirstNameRequired: Boolean = true,
        val lastName: String? = null,
        val lastNameErrorMsg: Int? = null,
        val isLastNameRequired: Boolean = true,
        val phoneNumber: String? = null,
        val phoneNumberErrorMsg: Int? = null,
        val addressLine1HintLabel: Int = R.string.EDIT_GUEST_INFO_STREET_ADDRESS,
        val addressLine1: String? = null,
        val addressLine1ErrorMsg: Int? = null,
        val addressLine2: String? = null,
        val cityHintLabel: Int = R.string.EDIT_GUEST_INFO_CITY_TITLE,
        val city: String? = null,
        val cityErrorMsg: Int? = null,
        val stateOrProvince: String? = null,
        val stateOrProvinceSelectorErrorMsg: Int? = null,
        val zipCode: String? = null,
        val zipCodeErrorMsg: Int? = null,
        val zipCodeHintLabel: Int = R.string.EDIT_GUEST_INFO_ZIPCODE_OPTIONAL_TITLE,
        val zipCodeInputType: Int = INTERNATIONAL_ZIP_CODE,
        val country: String? = null,
        val countryCode: String? = null,
        val countryNameList: List<String> = emptyList(),
        val countryNameSelectionErrorMsg: Int? = null,
        val stateList: List<String> = emptyList(),
        val countryCodeOptions: List<String> = emptyList(), // displayed to user in dropdown (ex. "USA +1")
        val countryCodeSelected: String = "", // displayed to user as selected country code (ex. "+1")
        val dialingCountryCodeSelected: String = "",
        val addressTypes: List<String> = emptyList(),
        val addressTypeSelectedIndex: Int = -1,
        val areInputsValid: Boolean = false,
        val isDoneButtonLoading: Boolean = false,
        val consents: List<GenericItem> = emptyList(),
        val stateListNotEmpty: Boolean = false,
        val requestAccessibilityErrorFocus: Long = 0L,
)
