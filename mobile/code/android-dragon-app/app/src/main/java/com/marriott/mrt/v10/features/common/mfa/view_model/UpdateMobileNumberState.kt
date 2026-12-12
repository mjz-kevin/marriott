package com.marriott.mrt.v10.features.common.mfa.view_model

data class UpdateMobileNumberState(
        val countryCodeOptions: List<String> = emptyList(), // displayed to user in dropdown (ex. "USA +1")
        val countryCodeSelected: String = "",
        val dialingCountryCodeSelected: String = "",
        val mobilePhoneNumber: String = "",
        val phoneNumberErrorMsg: Int? = null,
        val areInputsValid: Boolean = false,
        val isDoneButtonLoading: Boolean = false,
        val countryCode: String = "",
        val countryNameList: List<String> = emptyList(),
        val transactionId: String? = null,
        val maskedPhoneNumber: String = "",
)
