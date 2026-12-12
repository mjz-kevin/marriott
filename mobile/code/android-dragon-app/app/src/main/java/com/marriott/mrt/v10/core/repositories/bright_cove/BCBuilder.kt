package com.marriott.mrt.v10.core.repositories.bright_cove

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.RetrofitEndpoint
import com.marriott.mrt.v10.core.config.EndpointConstants
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import com.marriott.mrt.v10.core.networking.bright_cove.BCService
import com.marriott.mrt.v10.core.networking.bright_cove.BCVideoModel
import com.marriott.mrt.v10.core.networking.executeModelProviderRequest
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/**
 * Builder to retrieve all the Video Information for a specific Bright Cove Video ID.
 */
@Singleton
class BCBuilder @Inject constructor(
        @Named(NetworkEndpointModule.BRIGHTCOVE_ENDPOINT)
        private val brightCoveEndpoint: RetrofitEndpoint
) {

    /**
     * Make http request via Retrofit to BC to retrieve the video data
     */
    suspend fun build(videoId: String): Either<BCVideoModel, ApiError> = executeModelProviderRequest {
        //because we are using the API Response as the real model and it gets created with reflection we need to manually add base model data after cloning.
        brightCoveEndpoint.service<BCService>().getVideoContent(
                EndpointConstants.BrightCove.BRIGHT_COVE_ACCOUNT_ID,
                videoId,
                EndpointConstants.BrightCove.BRIGHT_COVE_POLICY_TOKEN
        ).copy().addDefaultModelData()
    }
}
