package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_details.view_model

data class AccountDetailsState(
        val title: String? = null,
        val date: String? = null,
        val numberOfNights: Int? = null,
        val baseEarning: String? = null,
        val eliteEarning: String? = null,
        val extraEarning: String? = null,
        val points: Int = 0,
        val propertyId: String? = null,
        val isExtraEarningAvailable: Boolean = false,
        val propertyIsFavourite: Boolean? = null,
        val hotelBillList: List<AccountActivityHotelBillItem>? = null,
        val address: AccountActivityAddressItem? = null
)

data class AccountActivityHotelBillItem(
        val id: String,
        val confirmationNumber: String,
        val amount: String,
        val propertyId: String
)

class AccountActivityAddressItem(
        val address: String? = null,
        val latitude: Double = 0.0,
        val longitude: Double = 0.0,
        val phone: String? = null,
        val brandCode: String? = null,
        val propertyName: String? = null,
        val propertyCountryCode: String? = null
)