package com.marriott.mrt.v10.core.networking.v3.oauth2

import com.marriott.mrt.v10.core.networking.v3.oauth2.request.LoginRequestBody
import com.marriott.mrt.v10.core.networking.v3.oauth2.response.LoginV3Response
import retrofit2.http.Body
import retrofit2.http.POST

interface OAuth2V3Service {

    companion object {
        const val V3_OAUTH2_TOKEN_URL: String = "/v3/oauth2/token"
    }

    @POST(V3_OAUTH2_TOKEN_URL)
    suspend fun login(@Body loginRequestBody: LoginRequestBody): LoginV3Response

}
