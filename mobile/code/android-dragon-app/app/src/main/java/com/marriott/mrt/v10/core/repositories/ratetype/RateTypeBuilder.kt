package com.marriott.mrt.v10.core.repositories.ratetype

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.network.response.NetworkResponse
import com.marriott.mrt.core.network.services.rate_types.common.models.rate_collections.request.RateCollectionRequest
import com.marriott.mrt.core.network.services.rate_types.common.models.rate_collections.response.RateCollectionsResponse
import com.marriott.mrt.core.network.services.rate_types.request.RateTypeRequest
import com.marriott.mrt.core.network.services.rate_types.response.RateTypeResponse
import com.marriott.mrt.v10.core.networking.HttpResponseStatus
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.persistence.models.booking.RateTypeModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class RateTypeBuilder @Inject constructor() {

    /**
     * Uses the [rateCode] to get a RateTypeModel.
     * A call is made to the RateCollection endpoint, if it fails with
     * a 404 or 500, an attempt will be made to use the older
     * RateType endpoint
     *
     */
    suspend fun buildRateTypeCollection(
            rateCode: String,
            customerId: String
    ): Either<RateTypeModel, ApiError> = withContext(Dispatchers.IO) {
        val rateResponse = fetchRequest<RateCollectionsResponse>(
                RateCollectionRequest
                        .Builder()
                        .setRateTypeId(rateCode).build()
        )

        if (rateResponse.isHttpStatusCodeSuccess) {
            Either.Success(
                    rateTypeForRateCollectionsResponse(
                            rateCode,
                            customerId,
                            rateResponse
                    )
            )
        } else if (rateResponse.httpStatusCode == HttpResponseStatus.ERROR_NOT_FOUND ||
                rateResponse.httpStatusCode == HttpResponseStatus.ERROR_INTERNAL_SERVER_ERROR
        ) {
            // Try getting rate description from the old rates endpoint.
            buildRateType(rateCode, customerId)
        } else {
            Either.Failure(ApiError("Failed to fetch rate collection for $rateCode"))
        }
    }

    private fun rateTypeForRateCollectionsResponse(
            rateCode: String,
            customerId: String,
            response: RateCollectionsResponse
    ) = response.clusterCodeDescription?.let { description ->
        val clusterCode = response.clusterCode
        if (rateCode.equals(clusterCode, true) ||
                (
                        rateCode.equals(response.setNumber, true) ||
                                rateCode.equals(response.iidCode, true) ||
                                rateCode.equals(response.promoCode, true)
                        )
        ) {
            val displayName = if (description.equals(clusterCode, true)) {
                clusterCode
            } else {
                "$description ($clusterCode)"
            }
            RateTypeModel(clusterCode, displayName, expiredCode = rateCode, customerId = customerId)
        } else {
            RateTypeModel(rateCode, rateCode, customerId = customerId)
        }
    } ?: RateTypeModel(rateCode, rateCode, customerId = customerId)

    /**
     * Older endpoint for getting Rate Type. This is only called if the
     * main [RateCollectionRequest] fails.
     */
    private suspend fun buildRateType(
            rateCode: String,
            customerId: String
    ): Either<RateTypeModel, ApiError> {
        val rateResponse = fetchRequest<NetworkResponse>(
                RateTypeRequest
                        .Builder(null)
                        .setRateTypeId(rateCode).build()
        )

        return if (rateResponse.isHttpStatusCodeSuccess) {
            val rateType =
                    rateTypeForRateTypeResponse(rateCode, customerId, rateResponse as RateTypeResponse)
            if (rateType != null) {
                Either.Success(rateType)
            } else {
                Either.Failure(ApiError("Failed to process rate type response for $rateCode"))
            }
        } else {
            Either.Success(RateTypeModel(rateCode, rateCode, customerId = customerId))
        }
    }

    private fun rateTypeForRateTypeResponse(
            rateCode: String,
            customerId: String,
            response: RateTypeResponse
    ): RateTypeModel? {
        val id: String? = response.id
        val name: String? = response.name
        return if (!id.isNullOrEmpty() && !name.isNullOrEmpty()) {
            if (rateCode != name) {
                RateTypeModel(id, "$name ($rateCode)", customerId = customerId)
            } else {
                RateTypeModel(rateCode, rateCode, customerId = customerId)
            }
        } else {
            null
        }
    }
}
