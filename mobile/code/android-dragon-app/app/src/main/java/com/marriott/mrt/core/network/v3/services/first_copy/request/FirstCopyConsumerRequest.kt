package com.marriott.mrt.core.network.v3.services.first_copy.request

import com.google.gson.annotations.SerializedName

/**
 * Request Body for FirstCopy Consumer Request
 * performed on new enrollment.
 */
data class FirstCopyConsumerRequest(
        @SerializedName("bookingChannel")
        val bookingChannel: String = "mobile",

        @SerializedName("termConditionTimestamp")
        val termConditionTimestamp: String,

        @SerializedName("crossBorderTimestamp")
        val crossBorderTimestamp: String,

        @SerializedName("enrollmentTimestamp")
        val enrollmentTimestamp: String,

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

        @SerializedName("communicationPreferences")
        val communicationPreferences: String,
)
