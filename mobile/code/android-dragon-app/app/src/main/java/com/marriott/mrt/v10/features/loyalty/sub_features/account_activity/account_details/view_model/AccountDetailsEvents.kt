package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_details.view_model

sealed class AccountDetailsEvents {
    data class OnHotelBillClicked(val folioId: String, val propertyId: String) : AccountDetailsEvents()
    data class OnLocationClicked(
            val latitude: Double,
            val longitude: Double,
            val name: String,
            val address: String,
            val countryCode: String
    ) : AccountDetailsEvents()

    data class OnStayAgainClicked(val propertyId: String) : AccountDetailsEvents()
    data class OnPhoneNumberClicked(val phoneNumber: String) : AccountDetailsEvents()
    data class DisplayErrorMessage(val errorMessage: String) : AccountDetailsEvents()
    data class DisplayMessage(val message: String) : AccountDetailsEvents()
    data class DisplayFullScreenProgressLoader(val isVisible: Boolean) : AccountDetailsEvents()
    data class NavigateToCreateWishList(val propertyId: String) : AccountDetailsEvents()
    data class DisplayConfirmationMessage(
            val defaultWishList: String,
            val propertyId: String
    ) : AccountDetailsEvents()

    data object NavigateBack : AccountDetailsEvents()
}
