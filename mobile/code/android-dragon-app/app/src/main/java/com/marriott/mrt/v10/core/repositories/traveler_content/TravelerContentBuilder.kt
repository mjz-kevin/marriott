package com.marriott.mrt.v10.core.repositories.traveler_content

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.RetrofitEndpoint
import com.marriott.mrt.core.network.services.traveler_content.TravelerContentService
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule.DSAPCONFIG_ENDPOINT
import com.marriott.mrt.v10.core.networking.executeModelProviderRequest
import com.marriott.mrt.v10.core.networking.traveler_content.TravelerContentResponse
import com.marriott.mrt.v10.core.persistence.models.traveler_content.DestinationType
import com.marriott.mrt.v10.core.persistence.models.traveler_content.TravelerDestinationModel
import javax.inject.Inject
import javax.inject.Named

class TravelerContentBuilder @Inject constructor(
        @Named(DSAPCONFIG_ENDPOINT) val endpoint: RetrofitEndpoint
) {

    suspend fun build(): Either<List<TravelerDestinationModel>, ApiError> = when (
        val response = executeModelProviderRequest {
            endpoint.service<TravelerContentService>().getTravelerConfig()
        }
    ) {
        is Either.Success -> {
            Either.Success(response.value.body().toTravelerContentModels())
        }

        is Either.Failure -> {
            Either.Failure(reason = ApiError(message = "Failed to get Traveler Content."))
        }
    }

    /**
     * Take response and filter by [searchEnabled] and transform to
     * list of [TravelerDestinationModel]
     */
    private fun TravelerContentResponse?.toTravelerContentModels() = this?.destinations
            ?.mapNotNull { response ->
                if (response.searchEnabled) {
                    val location = response.location
                    TravelerDestinationModel(
                            name = response.categoryName,
                            imageUrl = response.imageURL,
                            linkUrl = response.actionURL,
                            searchRadius = response.searchRadiusMeters,
                            destinationType = DestinationType.byType(response.type),
                            latitude = location.latitude,
                            longitude = location.longitude,
                            city = location.city,
                            regionCode = location.regionCode,
                            countryCode = location.countryCode
                    )
                } else {
                    null
                }
            }.orEmpty()

}
