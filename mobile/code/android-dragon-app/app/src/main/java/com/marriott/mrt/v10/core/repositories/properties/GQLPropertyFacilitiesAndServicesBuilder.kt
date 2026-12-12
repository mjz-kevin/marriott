package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyFacilitiesAndServicesQuery
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.graphql_services.services.PropertyGQLService
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import com.marriott.mrt.v10.model.property.HOUSEKEEPING_TYPE_CODE
import com.marriott.mrt.v10.model.property.PropertyHousekeeping
import com.marriott.mrt.v10.model.property.PropertyHousekeepingModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GQLPropertyFacilitiesAndServicesBuilder @Inject constructor(
        private val propertyAPIService: PropertyGQLService
) {

    /**
     * Method to fetch the house keeping information for a single property code
     */
    suspend fun build(
            propertyCode: String
    ): Either<PropertyHousekeepingModel, ApiError> = withContext(Dispatchers.IO) {
        val facilitiesAndServicesResponse = propertyAPIService.fetchPropertyFacilitiesAndServices(propertyCode)

        return@withContext facilitiesAndServicesResponse.mapToEither(
                "Failed to fetch facilitiesAndServicesResponse for $propertyCode"
        ) { data ->
            data?.property?.facilitiesAndServices?.firstOrNull {
                it?.categoryType?.code == HOUSEKEEPING_TYPE_CODE && it.details?.isNotEmpty() == true
            }?.details?.let {
                buildPropertyHousekeepingModel(
                        propertyCode,
                        it
                )
            } ?: PropertyHousekeepingModel(propertyCode, emptyList())
        }
    }

    private fun buildPropertyHousekeepingModel(
            propertyCode: String,
            facilitiesAndServicesDetailList: List<AndroidPropertyFacilitiesAndServicesQuery.Detail?>
    ): PropertyHousekeepingModel {
        val housekeepingDetailList = facilitiesAndServicesDetailList.mapNotNull {
            if (!it?.key.isNullOrBlank() &&
                    !it?.value.isNullOrBlank() &&
                    !it?.lookupId.isNullOrBlank()
            ) {
                PropertyHousekeeping(
                        key = it?.key,
                        value = it?.value,
                        lookupId = it?.lookupId
                )
            } else {
                null
            }
        }
        return PropertyHousekeepingModel(propertyCode, housekeepingDetailList)
    }
}
