package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.networking.graphql_services.services.PropertyGQLService
import com.marriott.mrt.v10.model.property.AirportFee
import com.marriott.mrt.v10.model.property.PropertyAirport
import com.marriott.mrt.v10.model.property.PropertyAirportModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GQLPropertyAirportBuilder @Inject constructor(
        private val propertyAPIService: PropertyGQLService
) {

    /**
     * Method to fetch the property airports for a single property code
     */
    suspend fun build(
            propertyCode: String
    ): Either<PropertyAirportModel, ApiError> = withContext(Dispatchers.IO) {
        val airportResponse =
                propertyAPIService.fetchPropertyAirport(propertyCode)

        return@withContext if (airportResponse is Either.Success &&
                airportResponse.value.response?.property?.airports != null
        ) {
            val airports = airportResponse.value.response?.property?.airports?.map { airport ->

                val fees = airport?.fees?.map {
                    AirportFee(
                            code = it?.type?.code,
                            value = it?.details?.amount?.value,
                            valueDecimalPoint = it?.details?.amount?.valueDecimalPoint,
                            frequency = it?.details?.frequency,
                            description = it?.details?.description
                    )
                }

                PropertyAirport(
                        id = airport?.id,
                        name = airport?.name,
                        alternativeTransport = airport?.alternativeTransport,
                        attribute = airport?.attribute,
                        complimentaryShuttle = airport?.complimentaryShuttle.getOrFalse(),
                        phoneNumber = airport?.contactNumber?.number,
                        distanceValue = airport?.distanceDetails?.value?.toFloat(),
                        distanceUnitCode = airport?.distanceDetails?.unit?.code,
                        distanceUnitDescription = airport?.distanceDetails?.unit?.description,
                        distanceDescription = airport?.distanceDetails?.description,
                        drivingDirections = airport?.drivingDirections,
                        fees = fees ?: emptyList(),
                        hasCourtesyPhone = airport?.hasCourtesyPhone.getOrFalse(),
                        url = airport?.url,
                        primaryAirport = airport?.primaryAirport.getOrFalse(),
                        shuttlePhone = airport?.shuttlePhone,
                        shuttleOperationHours = airport?.shuttleOperationHours,
                        vacationsByMarriottAirport = airport?.vacationsByMarriottAirport.getOrFalse()
                )
            }
            Either.Success(
                    PropertyAirportModel(
                            propertyCode,
                            airports = airports.orEmpty()
                    )
            )

        } else {
            val reason = (airportResponse as? Either.Failure)?.reason ?: ""
            Either.Failure(ApiError("Failed to fetch property airports for $propertyCode.$reason"))
        }
    }
}
