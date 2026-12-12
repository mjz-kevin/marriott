package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.view_model

sealed class AccountActivityHotelBillEvents {
    data class OnLocationClicked(
            val latitude: Double,
            val longitude: Double,
            val name: String,
            val address: String,
            val countryCode: String
    ) : AccountActivityHotelBillEvents()

    data class OnPhoneNumberClicked(val phoneNumber: String) : AccountActivityHotelBillEvents()
    data class NavigateToWebView(val url: String) : AccountActivityHotelBillEvents()
    data class OnShareClicked(val path: String) : AccountActivityHotelBillEvents()
    object NavigateBack : AccountActivityHotelBillEvents()
}
