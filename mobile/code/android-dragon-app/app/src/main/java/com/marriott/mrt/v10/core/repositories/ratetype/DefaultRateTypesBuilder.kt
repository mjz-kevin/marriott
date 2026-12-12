package com.marriott.mrt.v10.core.repositories.ratetype

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.network.services.rate_types.request.DefaultRateTypesRequest
import com.marriott.mrt.core.network.services.rate_types.response.DefaultRateTypesResponse
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.persistence.models.rate_type.DefaultRateTypesModel
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to get the default rate types - user on the rate code options screen
 */
class DefaultRateTypesBuilder @Inject constructor() {

    /**
     * Method to get default rate types
     */
    suspend fun buildDefaultRateTypes(
            locale: String
    ): Either<DefaultRateTypesModel, ApiError> = withContext(Dispatchers.IO) {
        val rateResponse = fetchRequest<DefaultRateTypesResponse>(DefaultRateTypesRequest())

        rateResponse.mapToEither("Failed to populate default rate type codes") {
            it.toDefaultRateTypesModel(locale)
        }
    }

    private fun DefaultRateTypesResponse.toDefaultRateTypesModel(locale: String): DefaultRateTypesModel =
            DefaultRateTypesModel(locale, rateTypes)

}
