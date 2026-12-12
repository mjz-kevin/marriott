package com.marriott.mrt.v10.core.repositories.products

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.networking.graphql_services.services.PropertyGQLService
import com.marriott.mrt.v10.core.persistence.models.booking.PropertyReservationSystemModel
import javax.inject.Inject

/**
 * Used to get the Property type information. To be used to determine what the property type
 * is and if it is a DTT property.  This replaces the need to use a custom property JSON file.
 */
class DTTPropertyReservationSystemBuilder @Inject constructor(
    private val propertyGQLService: PropertyGQLService
) {

    /**
     * Returns the Reservation System used for Booking the property with [propertyID].
     * This informs which backend we should be hitting.
     * TODO: Error handling in APP-46939
     */
    suspend fun build(
        propertyID: String
    ): Either<PropertyReservationSystemModel, ApiError> {
        // Check if the property code is empty. if yes return from here
        if (propertyID.isEmpty()) {
            return Either.Failure(ApiError("Property code is empty"))
        }
        return when (val propertyByIdResponse = propertyGQLService.fetchPropertyByCRS(propertyID)) {
            is Either.Failure -> {
                Either.Failure(
                    propertyByIdResponse.reason.toApiError()
                )
            }

            is Either.Success -> {
                propertyByIdResponse.value.response?.catalog?.propertyById?.androidPropertyHotel?.otherPropertyInformation?.let {
                    Either.Success(
                        PropertyReservationSystemModel(
                            propertyId = propertyID,
                            crsSystem = it.crsSystem,
                            isDTT = it.isDtt.getOrFalse()
                        )
                    )
                } ?: run {
                    Either.Failure(
                        ApiError("Failed to fetch Property Reservation System for $propertyID")
                    )
                }
            }
        }
    }
}
