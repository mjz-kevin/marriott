package com.marriott.mrt.v10.core.networking.v3.oauth2.response

import com.google.gson.annotations.SerializedName
import com.marriott.mrt.core.network.common.models.Type

data class LoginV3Response(
        @SerializedName("access_token") val accessToken: String? = null,
        @SerializedName("expires_in") val expiresIn: Int? = null,
        @SerializedName("refresh_token") val refreshToken: String? = null,
        @SerializedName("customerID") val customerID: String? = null,
        @SerializedName("number") val number: String? = null,
        @SerializedName("program") val program: List<Type> = ArrayList(),
        @SerializedName("otpRequired") val otpRequired: Boolean? = null,
        @SerializedName("id_token") val idToken: String? = null
)
