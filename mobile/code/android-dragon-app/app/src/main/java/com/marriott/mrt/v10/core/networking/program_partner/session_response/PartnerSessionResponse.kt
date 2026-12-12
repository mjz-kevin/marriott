package com.marriott.mrt.v10.core.networking.program_partner.session_response

import com.google.gson.annotations.SerializedName
import com.marriott.mrt.v10.core.persistence.models.hvmb.PartnerSession

data class PartnerSessionResponse(
    @SerializedName("requestUri")
    val requestUri: String,
    @SerializedName("expiresIn")
    val expiresIn: Int
)

data class SonderSessionResponse(
    @SerializedName("request_uri")
    val requestUri: String,
    @SerializedName("expires_in")
    val expiresIn: Int,
    @SerializedName("client_id")
    val clientId: String
)

data class McomSessionResponse(
    @SerializedName("requestUri")
    val requestUri: String
)

data class QrvCorporateSessionResponse(
    @SerializedName("request_uri")
    val requestUri: String?,
    @SerializedName("expires_in")
    val expiresIn: Int?,
)

fun PartnerSessionResponse.toPartnerSession(): PartnerSession =
    PartnerSession(
        requestUri = requestUri,
        expiresIn = expiresIn
    )

fun SonderSessionResponse.toPartnerSession(): PartnerSession =
    PartnerSession(
        requestUri = requestUri,
        expiresIn = expiresIn
    )

// We do no expect to receive an expiresIn, so default to -1
fun McomSessionResponse.toPartnerSession(): PartnerSession =
    PartnerSession(
        requestUri = requestUri,
        expiresIn = -1
    )
