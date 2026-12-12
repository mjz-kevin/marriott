package com.marriott.mrt.v10.core.networking.v3.oauth2.response

import com.google.gson.annotations.SerializedName

data class SSOTokenResponse(
    @SerializedName("access_token") val accessToken: String? = null,
    @SerializedName("token_type") val tokenType: String? = null,
    @SerializedName("id_token") val idToken: String? = null,
    @SerializedName("expires_in") val expiresIn: Int? = null,
    @SerializedName("scope") val scope: String? = null
)
