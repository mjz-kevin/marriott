package com.marriott.mrt.v10.core.networking.v3.oauth2

import com.marriott.mrt.v10.core.networking.v3.oauth2.response.SSOTokenResponse
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

internal const val V3_ENT_AUTH_SSO_TOKEN_URL: String = "/v3/ent-auth/sso/token"

interface SSOTokenV3Service {

    @FormUrlEncoded
    @POST(V3_ENT_AUTH_SSO_TOKEN_URL)
    suspend fun getToken(
        @Field("grant_type") grantType: String,
        @Field("scope") scope: String
    ): SSOTokenResponse
}
