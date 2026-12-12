package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrEmpty
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.networking.graphql_services.services.PropertyGQLService
import com.marriott.mrt.v10.model.property.PropertyFitness
import com.marriott.mrt.v10.model.property.PropertyFitnessModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GQLPropertyFitnessBuilder @Inject constructor(
        private val propertyAPIService: PropertyGQLService
) {

    /**
     * Method to fetch the fitness information for a single property code
     */
    suspend fun build(
            propertyCode: String
    ): Either<PropertyFitnessModel, ApiError> = withContext(Dispatchers.IO) {
        val fitnessResponse =
                propertyAPIService.fetchPropertyFitness(propertyCode)

        return@withContext if (fitnessResponse is Either.Success &&
                fitnessResponse.value.response?.property?.fitness != null
        ) {
            val fitnessInfo = fitnessResponse.value.response?.property?.fitness
            val fitnessOptions = fitnessInfo?.edges?.mapNotNull { edge ->
                edge?.node?.let { fitness ->
                    val details = fitness.fitnessDetails?.first()
                    PropertyFitness(
                            fitnessId = fitness.id,
                            name = fitness.name,
                            categoryCode = fitness.category?.code,
                            categoryDescription = fitness.category?.description,
                            description = fitness.description,
                            onProperty = fitness.onProperty.getOrFalse(),
                            url = fitness.url,
                            freeWeights = details?.freeWeights,
                            cardioEquip = details?.cardioEquip,
                            equipment = details?.equipment,
                            classes = details?.classes,
                            services = details?.services,
                            guestPrivileges = details?.guestPriv,
                            distanceUnitCode = details?.distanceDetails?.unit?.code,
                            distanceDescription = details?.distanceDetails?.description,
                            distanceUnitDescription = details?.distanceDetails?.unit?.description,
                            operationHours = details?.operationHours,
                            phones = details?.contactInformation?.phones.getOrEmpty()
                    )
                }
            }
            Either.Success(
                    PropertyFitnessModel(propertyCode, fitnessOptions.orEmpty(), fitnessInfo?.total.getOrDefault())
            )
        } else {
            val reason = (fitnessResponse as? Either.Failure)?.reason?.toString() ?: ""
            Either.Failure(ApiError("Failed to fetch fitness information for $propertyCode.$reason"))
        }
    }
}
