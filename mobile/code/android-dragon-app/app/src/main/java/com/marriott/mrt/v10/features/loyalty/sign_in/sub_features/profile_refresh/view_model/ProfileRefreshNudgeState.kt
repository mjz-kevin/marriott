package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.view_model

data class ProfileRefreshNudgeState(
        val phoneNumberText: String = "",
        val emailAddressText: String = "",
        val title: String = "",
        val body: String = "",
        val buttonText: String = "",
        val showPhoneNumber: Boolean = true,
        val showEmailAddress: Boolean = true,
        val showPersonalInformationTitle: Boolean = true,
        val showEditPersonalInformationButton: Boolean = true,
        val isPhoneNumberAuthEnabled: Boolean = true,
)
