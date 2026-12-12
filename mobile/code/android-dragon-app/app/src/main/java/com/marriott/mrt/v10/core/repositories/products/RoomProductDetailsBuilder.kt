package com.marriott.mrt.v10.core.repositories.products

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.network.request.IncludeParam
import com.marriott.mrt.core.network.response.NetworkResponse
import com.marriott.mrt.core.network.services.products.request.ProductsDescriptionsRequest
import com.marriott.mrt.core.network.services.products.response.ProductDescriptionsListResponse
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomFeature
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductDetailsModel
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to consume product description for a provided Product Id (rate ID)
 */
@Deprecated("Remove when eAPI is retired APP-41395")
class RoomProductDetailsBuilder @Inject constructor() {

    /**
     * Method to fetch the product descriptions for selected product id via eAPI.
     *
     * @param productId - id of the selected product to get the related room details
     *  Ex. "TllDRVN8UkVHQXxRVUVOfDIwMjQtMDctMzB8MjAyNC0wNy0zM..."
     */
    suspend fun buildRoomProductDetails(
            productId: String
    ): Either<RoomProductDetailsModel, ApiError> = withContext(Dispatchers.IO) {
        val paramList = listOf(ProductsDescriptionsRequest.INCLUDE_PRODUCT_DESCRIPTIONS)

        val paramBuilder = IncludeParam.Builder().setIncludeParamList(paramList).build()

        val request = ProductsDescriptionsRequest.Builder().apply {
            setIncludeParams(paramBuilder)
            setProductId(productId)
        }.build()

        fetchRequest<NetworkResponse>(request).mapToEither(null) {
            processResponse(productId, it as ProductDescriptionsListResponse)
        }
    }

    private fun processResponse(
            rateId: String,
            response: ProductDescriptionsListResponse
    ): RoomProductDetailsModel {
        //take first one, should only ever be 1 item in this response
        val details = response.productsDescriptionResponses.firstOrNull()
                ?.details?.map {
                    RoomFeature(
                            featureTitle = it.type.description,
                            featureDetailList = it.descriptions
                    )
                }
        return RoomProductDetailsModel(
                productId = rateId,
                roomDescriptionList = details.orEmpty()
        )
    }
}
