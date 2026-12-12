package com.marriott.mrt.v10.features.booking.sub_features.guest_info.view_model

sealed interface GuestInfoIntent {
    data object OnBackClicked : GuestInfoIntent
    data object OnSaveClicked : GuestInfoIntent
    data class OnEmailChanged(val value: String?) : GuestInfoIntent
    data class OnAlternateEmailChanged(val value: String) : GuestInfoIntent
    data class OnFirstNameChanged(val value: String) : GuestInfoIntent
    data class OnLastNameChanged(val value: String) : GuestInfoIntent
    data class OnAddressLine1Changed(val value: String) : GuestInfoIntent
    data class OnAddressLine2Changed(val value: String) : GuestInfoIntent
    data class OnCityChanged(val value: String) : GuestInfoIntent
    data class OnStateChanged(val value: String) : GuestInfoIntent
    data class OnPhoneNumberChanged(val value: String) : GuestInfoIntent
    data class OnZipCodeChanged(val value: String) : GuestInfoIntent
    data class OnCountryDropdownClicked(val isRegionCodeSelect: Boolean) : GuestInfoIntent
    data object OnStateDropdownClicked : GuestInfoIntent
    data class OnAddressTypeSelected(val index: Int) : GuestInfoIntent
}

typealias GuestInfoIntentLambda = (GuestInfoIntent) -> Unit
