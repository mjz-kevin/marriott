package com.marriott.mrt.v10.core.networking.bright_cove

import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path

/**
 * Retrofit service used to serve up API calls for BrightCove Videos.
 */
fun interface BCService {

    @GET("playback/v1/accounts/{accountId}/videos/{videoId}")
    suspend fun getVideoContent(
            @Path("accountId") accountId: String,
            @Path("videoId") videoId: String,
            @Header("BCOV-Policy") policyKey: String
    ): BCVideoModel
}
