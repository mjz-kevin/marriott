package com.marriott.mrt.v10.core.repositories.products

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.network.request.IncludeParam
import com.marriott.mrt.core.network.response.NetworkResponse
import com.marriott.mrt.core.network.services.products.request.GetProductsByIdRequest
import com.marriott.mrt.core.network.services.products.request.ProductsRequest
import com.marriott.mrt.core.network.services.products.response.ProductsResponse
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.persistence.models.reservation.toRateSegment
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductRateDetailsModel
import com.marriott.mrt.v10.core.repositories.rooms_rates.getId
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to consume Rate Details for a provided Product ID.
 * Used on the nightly breakdown for Summary of Charges.
 */
@Deprecated("Remove when eAPI is retired APP-41395")
class ProductRateDetailsBuilder @Inject constructor() {

    /**
     * Method to fetch the rate details for selected product id from eAPI
     * Used on the nightly breakdown for Summary of Charges
     *
     * @param productId - id of the selected product to get the related addOns and accepted payment methods
     *  Ex. "TllDRVN8UkVHQXxRVUVOfDIwMjQtMDctMzB8MjAyNC0wNy0zM..."
     */
    suspend fun buildProductRateDetails(
            productId: String
    ): Either<ProductRateDetailsModel, ApiError> = withContext(Dispatchers.IO) {
        val paramList = listOf(
                ProductsRequest.INCLUDE_RATE_DETAILS,
        )

        val paramBuilder = IncludeParam.Builder().setIncludeParamList(paramList).build()

        val request = GetProductsByIdRequest.Builder(null).apply {
            setIncludeParams(paramBuilder)
            setProductId(productId)
        }.build()

        val response = fetchRequest<NetworkResponse>(request)
        if ((response as? ProductsResponse)?.rateDetailsList?.firstOrNull() == null) {
            return@withContext Either.Failure(
                    ApiError("Empty rateDetailsList for product ID: [$productId]")
            )
        }

        response.mapToEither(null) { it.processResponse(productId) }
    }

    private fun ProductsResponse.processResponse(rateId: String): ProductRateDetailsModel {
        // take first one, should only ever be 1 item in this response
        val rateSegments = this.rateDetailsList?.firstOrNull { it.id.getId() == rateId }
                ?.rateDetailsList?.map { it.toRateSegment() }.orEmpty()

        return ProductRateDetailsModel(
                productId = rateId,
                rateSegments = rateSegments
        )
    }
}
