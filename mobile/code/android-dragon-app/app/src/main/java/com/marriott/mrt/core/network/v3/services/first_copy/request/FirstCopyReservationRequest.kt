package com.marriott.mrt.core.network.v3.services.first_copy.request

import com.google.gson.annotations.SerializedName

data class FirstCopyReservationRequest(
        @SerializedName("bookingChannel")
        val bookingChannel: String = "mobile",

        @SerializedName("termConditionTimestamp")
        val termConditionTimestamp: String,

        @SerializedName("crossBorderTimestamp")
        val crossBorderTimestamp: String,

        @SerializedName("bookingTimestamp")
        val bookingTimestamp: String,

        @SerializedName("lastName")
        val lastName: String,

        @SerializedName("firstName")
        val firstName: String,

        @SerializedName("phone")
        val phone: String,

        @SerializedName("email")
        val email: String,

        @SerializedName("addressLine1")
        val addressLine1: String,

        @SerializedName("addressLine2")
        val addressLine2: String,

        @SerializedName("city")
        val city: String,

        @SerializedName("stateProvince")
        val stateProvince: String,

        @SerializedName("postalCode")
        val postalCode: String,

        @SerializedName("country")
        val country: String,

        @SerializedName("other")
        val other: String,

        @SerializedName("propertyCode")
        val propertyCode: String,

        @SerializedName("arrivalDate")
        val arrivalDate: String,

        @SerializedName("departureDate")
        val departureDate: String,

        @SerializedName("altCustID")
        val altCustID: String,

        @SerializedName("roomPoolCode")
        val roomPoolCode: String,

        @SerializedName("ratePlanCode")
        val ratePlanCode: String,

        @SerializedName("marketCode")
        val marketCode: String,

        @SerializedName("currencyCode")
        val currencyCode: String,

        @SerializedName("grossRevenue")
        val grossRevenue: String,

        @SerializedName("lastFourDigitsCC")
        val lastFourDigitsCC: String,

        @SerializedName("cardHolderName")
        val cardHolderName: String,

        @SerializedName("paymentIssuerType")
        val paymentIssuerType: String,

        @SerializedName("isRedemption")
        val isRedemption: String,

        @SerializedName("totalPointUsed")
        val totalPointUsed: String,

        @SerializedName("totalCashUsed")
        val totalCashUsed: String,

        @SerializedName("certificateUsed")
        val certificateUsed: String, //FNA Certificate not used in 9.x currently.
)
