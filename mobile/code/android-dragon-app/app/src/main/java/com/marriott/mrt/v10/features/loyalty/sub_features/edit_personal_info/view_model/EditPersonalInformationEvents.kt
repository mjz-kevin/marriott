package com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view_model

sealed class EditPersonalInformationEvents {
    data object DisplayDatePickerEvent : EditPersonalInformationEvents()
    data object DisplayWeddingDate : EditPersonalInformationEvents()
    data class NavigateBackEvent(val hasProfileSaved: Boolean) : EditPersonalInformationEvents()
    data object NavigateToRequestToDelete : EditPersonalInformationEvents()
    data object ShowVerifiedToastMessage : EditPersonalInformationEvents()
    data class ShowErrorEvent(val errorMessage: String?) : EditPersonalInformationEvents()
    data class NavigateToVisitHelpCenter(val url: String) : EditPersonalInformationEvents()
    data class NavigateToDialer(val phoneNumber: String) : EditPersonalInformationEvents()
    data class NavigateToCountryList(
            val selectedCountryCode: String,
            val isRegionCodeSelect: Boolean
    ) : EditPersonalInformationEvents()
    data class NavigateToStateList(val selectedCountryCode: String) : EditPersonalInformationEvents()
}
