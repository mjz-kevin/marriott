package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.view

data class AccountActivityHotelBillDateSection(
        val date: String?,
        val lineItems: List<AccountActivityHotelBillLineItem>
)
