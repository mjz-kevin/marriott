package com.marriott.mrt.v10.core.networking.program_partner.ciam_request

import com.google.gson.annotations.SerializedName

/**
 * Data holder body Param's for CIAM authentication
 * @param requestUri Which we get from HVMB session API
 * @param accessToken User access token
 */
data class CiamRequestBodyParam(
        @SerializedName("requestUri")
        val requestUri: String,
        @SerializedName("accessToken")
        val accessToken: String
)
