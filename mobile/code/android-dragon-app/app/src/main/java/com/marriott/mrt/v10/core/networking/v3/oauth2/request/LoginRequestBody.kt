package com.marriott.mrt.v10.core.networking.v3.oauth2.request

import com.google.gson.annotations.SerializedName

data class LoginRequestBody(
        @SerializedName("username") val username: String? = null,
        @SerializedName("password") val password: String? = null,
        @SerializedName("scope") val scope: String? = null,
        @SerializedName("refresh_token") val refreshToken: String? = null,
        @SerializedName("grant_type") val grantType: String? = null
) {

    companion object {
        const val GRANT_TYPE_PASSWORD: String = "password"
        const val GRANT_TYPE_REFRESH_TOKEN: String = "refresh_token"
        const val GRANT_TYPE_CUSTOMER_ID: String = "customer_id"
        const val GRANT_TYPE_CLIENT_CREDENTIALS: String = "client_credentials"
        const val GRANT_TYPE_SCOPE: String =
                "INVOKE_GRAPH_QRY_B READ_CONSUMERS WRITE_CONSUMERS READ_LOCATIONS READ_STAYS WRITE_STAYS READ_TRIPS WRITE_TRIPS MANAGE_ACCT_AUTH_E"
    }
}
