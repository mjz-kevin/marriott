package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.view

data class AccountActivityHotelBillLineItem(
        val descriptionSummary: String,
        val referenceSummary: String,
        val amount: String,
        val isCredit: Boolean
)
