package com.marriott.mrt.v10.core.networking.program_partner

import com.google.gson.annotations.SerializedName
import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys.TRACE_ID
import com.marriott.mrt.v10.core.networking.program_partner.ciam_response.MiDidiAuthResponse
import com.marriott.mrt.v10.core.networking.program_partner.ciam_response.PartnerSessionRedirectResponse
import com.marriott.mrt.v10.core.networking.program_partner.session_response.McomSessionResponse
import com.marriott.mrt.v10.core.networking.program_partner.session_response.PartnerSessionResponse
import com.marriott.mrt.v10.core.networking.program_partner.session_response.QrvCorporateSessionResponse
import com.marriott.mrt.v10.core.networking.program_partner.session_response.SonderSessionResponse
import com.marriott.mrt.v10.features.web.seamless_auth.MCOM_CLIENT_ID_PAR_HEADER_VALUE
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface PartnerSessionService {

    /**
     * Method for authenticating the user
     * @param xTraceId tracks the service request from mobile to backend channels, useful for analytics
     * @param requestUri the authorized session ID
     * @param accessToken the authenticated access token of the current session
     */
    @FormUrlEncoded
    @POST("v3/auth/token-auth")
    suspend fun authenticateUserForPartnerSession(
        @Header("X-Trace-ID") xTraceId: String,
        @Header("Client-Id") clientId: String,
        @Field("requestUri") requestUri: String,
        @Field("accessToken") accessToken: String
    ): Response<PartnerSessionRedirectResponse>

    @POST("api/auth/v1/seamless-auth/authorize")
    suspend fun authenticateMiDidiSession(
        @Header("client_id") clientId: String = MCOM_CLIENT_ID_PAR_HEADER_VALUE,
        @Body bodyParams: MiDidiAuthBodyParams
    ): Response<MiDidiAuthResponse>

    /**
     * Authenticate HVMB session using the v1/sso-auth/par API
     * @param traceId The traceId  associated with the session.
     * @param channel The session channel always "MOBILE"
     * @return A [PartnerSessionResponse] containing the result of the session authentication
     */
    @FormUrlEncoded
    @POST("v1/sso-auth/par")
    suspend fun getHvmbSession(
        @Header(TRACE_ID) traceId: String,
        @Field("channel") channel: String
    ): Response<PartnerSessionResponse>

    /**
     * Authenticate Sonder session using v3/auth/par API
     * @param traceId The traceId  associated with the session.
     * @param bodyParams takes the channel and redirectUri
     * @return A [PartnerSessionResponse] containing the result of the session authentication
     */
    @POST("v1/par/request")
    suspend fun getSonderSession(
        @Header(TRACE_ID) traceId: String,
        @Body bodyParams: SonderBodyParams
    ): Response<SonderSessionResponse>

    /**
     * Authenticate a Mcom session
     *
     * @param redirectUrl MUST BE URL ENCODED. The url the user originally tried to navigate to
     * @param requestId Random uuid
     */
    @GET("/mi/phoenix-account-auth/v1/seamless-sso-init")
    suspend fun getMcomSession(
        @Query("webPageRedirectionUrl") redirectUrl: String,
        @Header("client_id") clientId: String = MCOM_CLIENT_ID_PAR_HEADER_VALUE
    ): Response<McomSessionResponse>

    /**
     * Authenticate a qrv corporate partner session
     *
     * This should be called from the NetworkEndpointModule QRV_CORPORATE_ENDPOINT
     */
    @GET("/api/auth/par")
    suspend fun getQrvCorporateSession(): Response<QrvCorporateSessionResponse>
}

data class SonderBodyParams(
    @SerializedName("channel")
    val channel: String,
    @SerializedName("redirect_uri")
    val redirectUri: String = AppConfig.SONDER_REDIRECT_URL
)

data class MiDidiAuthBodyParams(
    @SerializedName("webPageRedirectionUrl")
    val webPageRedirectionUrl: String,
    @SerializedName("accessToken")
    val accessToken: String,
    @SerializedName("clientId")
    val clientId: String
)
