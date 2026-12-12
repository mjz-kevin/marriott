package com.marriott.mrt.core.network.services.traveler_content

import com.marriott.mrt.v10.core.networking.traveler_content.TravelerContentResponse
import retrofit2.Response
import retrofit2.http.GET

interface TravelerContentService {
    companion object {
        const val TRAVELER_CONFIG = "traveler_config_cn.json"
    }

    @GET(TRAVELER_CONFIG)
    suspend fun getTravelerConfig(): Response<TravelerContentResponse>
}
