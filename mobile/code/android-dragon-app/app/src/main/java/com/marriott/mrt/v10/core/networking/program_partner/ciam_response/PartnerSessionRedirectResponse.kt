package com.marriott.mrt.v10.core.networking.program_partner.ciam_response

import com.google.gson.annotations.SerializedName
import com.marriott.mrt.core.network.response.NetworkResponse

data class PartnerSessionRedirectResponse(
        //Redirect URI for Client id
        @SerializedName("redirect_uri")
        val redirectUri: String,

        //Auth Code
        @SerializedName("authorization_code")
        val authCode: String,

        //Identifier to track the subsequent requests for authorization and token
        @SerializedName("state")
        val state: String
) : NetworkResponse()
