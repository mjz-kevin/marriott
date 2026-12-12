package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrEmpty
import com.marriott.mrt.v10.core.networking.graphql_services.services.PropertyGQLService
import com.marriott.mrt.v10.model.property.Fee
import com.marriott.mrt.v10.model.property.PropertyTransportation
import com.marriott.mrt.v10.model.property.PropertyTransportationModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GQLPropertyTransportationBuilder @Inject constructor(
        private val propertyAPIService: PropertyGQLService
) {

    /**
     * Method to fetch the transportation information for a single property code
     */
    suspend fun build(
            propertyCode: String
    ): Either<PropertyTransportationModel, ApiError> = withContext(Dispatchers.IO) {
        val transportationResponse =
                propertyAPIService.fetchPropertyTransportation(propertyCode)

        return@withContext if (transportationResponse is Either.Success &&
                transportationResponse.value.response?.property?.transportation != null
        ) {
            val transports = transportationResponse.value.response?.property?.transportation?.mapNotNull {
                val fees = it?.fees?.map { fee ->
                    Fee(
                            fee = fee?.fee?.toFloat(),
                            code = fee?.type?.code,
                            description = fee?.type?.description
                    )
                }

                PropertyTransportation(
                        transportationId = it?.id,
                        typeCode = it?.type?.code,
                        typeDescription = it?.type?.description,
                        attribute = it?.attribute,
                        name = it?.name,
                        phones = it?.contactInformation?.phones.getOrEmpty(),
                        distance = it?.distance,
                        description = it?.description,
                        url = it?.url,
                        fees = fees ?: emptyList()
                )
            }

            Either.Success(
                    PropertyTransportationModel(propertyCode, transports.orEmpty())
            )
        } else {
            val reason = (transportationResponse as? Either.Failure)?.reason ?: ""
            Either.Failure(ApiError("Failed to fetch transportation information for $propertyCode.$reason"))
        }
    }
}
