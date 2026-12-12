package com.marriott.mrt.v10.core.networking.lookups

import retrofit2.http.GET
import retrofit2.http.Query

interface LookupsService {
    @GET("/v2/lookups")
    suspend fun getLookups(@Query("include") include: String?): LookupsResponse
}
