package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrEmpty
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.networking.graphql_services.services.PropertyGQLService
import com.marriott.mrt.v10.model.property.PropertySpa
import com.marriott.mrt.v10.model.property.PropertySpaModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GQLPropertySpaBuilder @Inject constructor(
        private val propertyAPIService: PropertyGQLService
) {

    /**
     * Method to fetch the spa information for a single property code
     */
    suspend fun build(
            propertyCode: String
    ): Either<PropertySpaModel, ApiError> = withContext(Dispatchers.IO) {
        val propertySpaResponse =
                propertyAPIService.fetchPropertySpa(propertyCode)

        return@withContext if (propertySpaResponse is Either.Success &&
                propertySpaResponse.value.response?.property?.spa != null
        ) {
            val spaInfo = propertySpaResponse.value.response?.property?.spa
            val spas = spaInfo?.edges?.mapNotNull { edge ->
                edge?.node?.let { spa ->
                    PropertySpa(
                            spaId = spa.id,
                            name = spa.name,
                            description = spa.description,
                            appointmentRequired = spa.appointmentRequired.getOrFalse(),
                            spaServicesList = spa.spaServices.getOrEmpty(),
                            bookNowURL = spa.bookNowURL,
                            url = spa.url,
                            operationHours = spa.operationHours,
                            phones = spa.contactInformation?.phones.getOrEmpty(),
                            emails = spa.contactInformation?.emails.getOrEmpty(),
                            onProperty = spa.onProperty.getOrFalse(),
                            distanceDetailsValue = spa.distanceDetails?.value?.toFloat(),
                            distanceUnitCode = spa.distanceDetails?.unit?.code,
                            distanceUnitDescription = spa.distanceDetails?.unit?.description,
                            distanceDirection = spa.distanceDetails?.description,
                            distanceDescription = spa.distanceDetails?.description
                    )
                }
            }

            Either.Success(
                    PropertySpaModel(propertyCode, spas.orEmpty(), spaInfo?.total.getOrDefault())
            )
        } else {
            val reason = (propertySpaResponse as? Either.Failure)?.reason ?: ""
            Either.Failure(ApiError("Failed to fetch spa information for $propertyCode.$reason"))
        }
    }
}
