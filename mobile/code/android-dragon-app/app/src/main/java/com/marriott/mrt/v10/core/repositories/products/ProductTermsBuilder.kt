package com.marriott.mrt.v10.core.repositories.products

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.titleCase
import com.marriott.mrt.core.network.request.IncludeParam
import com.marriott.mrt.core.network.response.NetworkResponse
import com.marriott.mrt.core.network.services.products.request.GetProductsByIdRequest
import com.marriott.mrt.core.network.services.products.response.ProductsResponse
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductReward
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermRules
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermsModel
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to consume Terms & Conditions for a provided Product ID.
 */
@Deprecated("Remove when eAPI is retired APP-41395")
class ProductTermsBuilder @Inject constructor() {

    /**
     * Method to fetch the terms and conditions for selected product id via eAPI.
     *
     * @param productId - id of the selected product to get the related terms and conditions
     *  Ex. "TllDRVN8UkVHQXxRVUVOfDIwMjQtMDctMzB8MjAyNC0wNy0zM..."
     */
    suspend fun buildProductTerms(
            productId: String
    ): Either<ProductTermsModel, ApiError> = withContext(Dispatchers.IO) {
        val paramList = listOf(
                GetProductsByIdRequest.INCLUDE_TERMS_AND_CONDITIONS,
        )

        val paramBuilder = IncludeParam.Builder().setIncludeParamList(paramList).build()

        val request = GetProductsByIdRequest.Builder(null).apply {
            setIncludeParams(paramBuilder)
            setProductId(productId)
        }.build()

        val response = fetchRequest<NetworkResponse>(request)
        if ((response as? ProductsResponse)?.productsTermsAndConditionsList?.firstOrNull() == null) {
            return@withContext Either.Failure(
                    ApiError("Empty productsTermsAndConditionsList for product ID: [$productId]")
            )
        }

        response.mapToEither(null) { it.processResponse(productId) }
    }

    private fun ProductsResponse.processResponse(productId: String): ProductTermsModel {
        // take first one, there should only ever be 1 item in this response
        val terms = productsTermsAndConditionsList?.firstOrNull()!!

        val termRules = terms.rulesList?.map {
            ProductTermRules(
                    ruleId = it.type?.code.orEmpty(),
                    ruleTitle = it.type?.description.titleCase(),
                    ruleDescriptions = it.descriptions,
                    nonRefundable = it.isNonRefundable,
                    mustAccept = it.mustAcceptTermsAndConditions,
                    dateTime = it.dateTime
            )
        }

        val productReward = terms.rewardBenefit?.let {
            ProductReward(
                    isApplied = it.isInvoked,
                    description = it.descriptions
            )
        }

        return ProductTermsModel(
                productId = productId,
                mustAccept = terms.isMustAcceptTermsAndConditions,
                verificationRequired = terms.isVerificationRequired,
                productRules = termRules.orEmpty(),
                productReward = productReward,
                freeCancellationUntil = null // for non-DTT the free cancellation date comes from rules
        )
    }
}
