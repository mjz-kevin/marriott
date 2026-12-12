package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyPoliciesQuery
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.v10.core.networking.graphql_services.services.PropertyGQLService
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GQLPropertyPoliciesBuilder @Inject constructor(
        private val propertyAPIService: PropertyGQLService
) {
    /**
     * Method to fetch the property policies for a single property code
     */
    suspend fun build(
            propertyCode: String
    ): Either<PropertyPoliciesModel, ApiError> = withContext(Dispatchers.IO) {
        val policiesResponse =
                propertyAPIService.fetchPropertyPolicies(propertyCode)

        return@withContext if (policiesResponse is Either.Success &&
                policiesResponse.value.response?.property?.policies != null
        ) {
            Either.Success(
                    buildPolicyAttribute(propertyCode, policiesResponse.value.response?.property?.policies)
            )
        } else {
            val reason = (policiesResponse as? Either.Failure)?.reason ?: ""
            Either.Failure(ApiError("Failed to fetch property policies for $propertyCode.$reason"))
        }
    }

    /**
     * Method to build single [PropertyPoliciesModel] model object
     */
    private fun buildPolicyAttribute(
            propertyCode: String,
            propertyPolicy: AndroidPropertyPoliciesQuery.Policies?
    ): PropertyPoliciesModel {
        val petPolicy = propertyPolicy?.petsPolicyDetails?.firstOrNull()
        return PropertyPoliciesModel(
                propertyCode = propertyCode,
                checkInTime = propertyPolicy?.checkInTime,
                checkOutTime = propertyPolicy?.checkOutTime,
                petsAllowed = propertyPolicy?.petsAllowed.getOrFalse(),
                petsPolicyDescription = propertyPolicy?.petsPolicyDescription?.orNull(),
                petsPolicyRefundableFee = petPolicy?.refundableFee,
                petsPolicyNonRefundableFee = petPolicy?.nonRefundableFee,
                petsPolicyAdditionalFee = petPolicy?.additionalPetFee,
                petsPolicyNumberAllowed = petPolicy?.numberAllowed
        )
    }
}
