package com.marriott.mrt.v10.core.repositories.products

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidTermsAndConditions
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.extensions.titleCase
import com.marriott.mrt.v10.core.networking.graphql_services.extensions.toApiError
import com.marriott.mrt.v10.core.networking.graphql_services.services.BookingGQLService
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductReward
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermRules
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermsModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to consume Terms & Conditions for a provided Product ID.
 */
class DTTProductTermsBuilder @Inject constructor(
        private val bookingGQLService: BookingGQLService,
) {

    /**
     * Method to fetch the terms and conditions for selected product id via GQL.
     *
     * @param productId - id of the selected product to get the related terms and conditions
     *  Ex. "TllDRVN8UkVHQXxRVUVOfDIwMjQtMDctMzB8MjAyNC0wNy0zM..."
     */
    suspend fun buildProductTerms(
            productId: String
    ): Either<ProductTermsModel, ApiError> = withContext(Dispatchers.IO) {
        when (val response = bookingGQLService.getProductByIdTermsAndConditions(productId)) {
            is Either.Failure -> {
                Either.Failure(response.reason.toApiError())
            }

            is Either.Success -> {
                val error =
                        response.value.response?.commerce?.product?.productById?.androidDttResponseStatus?.toApiError()
                val termsAndConditions =
                        response.value.response?.commerce?.product?.productById?.androidTermsAndConditions?.termsAndConditions

                if (error != null || termsAndConditions == null) {
                    //TODO APP-34645 Add Embrace Logging
                    //TODO APP-42612 Reevaluate strictness once Subgraph is stable
                }

                Either.Success(
                        buildProductTermsModel(
                                productId = productId,
                                termsAndConditions = termsAndConditions
                        )
                )
            }
        }
    }

    private fun buildProductTermsModel(
            productId: String,
            termsAndConditions: AndroidTermsAndConditions.TermsAndConditions?
    ): ProductTermsModel {
        val termRules = termsAndConditions?.rules?.mapNotNull { rule ->
            rule?.type?.let { type ->
                ProductTermRules(
                        ruleId = type.androidLookup.code,
                        ruleTitle = type.androidLookup.description.titleCase(),
                        ruleDescriptions = rule.descriptions?.mapNotNull { it }.orEmpty(),
                        nonRefundable = rule.nonRefundable.getOrFalse(),
                        mustAccept = termsAndConditions.mustAcceptTermsAndConditions.getOrFalse(), // for DTT mustAccept comes from T&C instead of within the rule
                        dateTime = rule.dateTime?.toString()
                )
            }
        }

        val productReward = termsAndConditions?.rewardBenefit?.let { rewardBenefit ->
            ProductReward(
                    isApplied = rewardBenefit.invoked.getOrFalse(),
                    description = rewardBenefit.descriptions?.mapNotNull { it }.orEmpty()
            )
        }

        return ProductTermsModel(
                productId = productId,
                mustAccept = termsAndConditions?.mustAcceptTermsAndConditions.getOrFalse(),
                verificationRequired = termsAndConditions?.verificationRequired.getOrFalse(),
                productRules = termRules.orEmpty(),
                productReward = productReward,
                freeCancellationUntil = termsAndConditions?.freeCancellationUntil?.toString()
                        ?.orNull()
        )
    }
}
