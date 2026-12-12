package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrEmpty
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.networking.graphql_services.services.PropertyGQLService
import com.marriott.mrt.v10.model.property.PropertySwimming
import com.marriott.mrt.v10.model.property.PropertySwimmingModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GQLPropertySwimmingBuilder @Inject constructor(
        private val propertyAPIService: PropertyGQLService
) {

    /**
     * Method to fetch the swimming information for a single property code
     */
    suspend fun build(
            propertyCode: String
    ): Either<PropertySwimmingModel, ApiError> = withContext(Dispatchers.IO) {
        val swimmingResponse =
                propertyAPIService.fetchPropertySwimming(propertyCode)

        return@withContext if (swimmingResponse is Either.Success &&
                swimmingResponse.value.response?.property?.swimming != null
        ) {
            val swimmingInfo = swimmingResponse.value.response?.property?.swimming
            val spas = swimmingInfo?.edges?.mapNotNull { edge ->
                edge?.node?.let {
                    PropertySwimming(
                            swimmingId = it.id,
                            name = it.name,
                            categoryCode = it.category?.code,
                            categoryDescription = it.category?.description,
                            description = it.description,
                            onProperty = it.onProperty.getOrFalse(),
                            detailsList = it.details.getOrEmpty(),
                            operationHours = it.operationHours,
                            phones = it.contactInformation?.phones.getOrEmpty()
                    )
                }
            }
            Either.Success(
                    PropertySwimmingModel(propertyCode, spas.orEmpty(), swimmingInfo?.total.getOrDefault())
            )
        } else {
            val reason = (swimmingResponse as? Either.Failure)?.reason ?: ""
            Either.Failure(ApiError("Failed to fetch swimming information for $propertyCode.$reason"))
        }
    }
}
