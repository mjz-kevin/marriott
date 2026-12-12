package com.marriott.mrt.v10.core.networking.program_partner.ciam_response

import com.google.gson.annotations.SerializedName
import com.marriott.mrt.core.network.response.NetworkResponse

/**
 * Response from MI-DIDI Seamless Auth /v1/seamless-auth/authorize endpoint
 *
 * Example response:
 * {
 *   "redirectUrl": "https://travelpartner-dev.marriott.com.cn/didi/api/auth/callback/didi?code=xxx&iss=...&state=...&client_id=marriott_mcom&callback=..."
 * }
 */
data class MiDidiAuthResponse(
    @SerializedName("redirectUrl")
    val redirectUrl: String
) : NetworkResponse()
