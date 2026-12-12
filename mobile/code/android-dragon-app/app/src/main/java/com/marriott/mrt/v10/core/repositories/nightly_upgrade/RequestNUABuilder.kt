package com.marriott.mrt.v10.core.repositories.nightly_upgrade

import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCreateOrderLineItemAwardRequestInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.models.trips.ProductRateSource
import com.marriott.mrt.v10.core.persistence.models.trips.toNuaSpecialRequestCode
import javax.inject.Inject

class RequestNUABuilder @Inject constructor(
        private val tripsService: TripsService
) {
    /**
     * Submit a NUA request for the trip
     *
     * @param tripId - Confirmation number for the trip
     * @param propertyId - ID for the associated property
     * @param reservationRevisionNumber - Number of times the times the line item has been updated Start value for it is 1
     * @param orderRevisionNumber - Number of times the order has been updated, starts with 1, this has to be provided in update order request
     * @param sourceOfRate - productRateSource from tripDetails
     * @param selectedUpgrades - the upgrades requested for SNA
     */
    suspend fun submitNUATripRequest(
            tripId: String,
            propertyId: String,
            reservationRevisionNumber: Int?,
            orderRevisionNumber: Int?,
            sourceOfRate: ProductRateSource?,
            selectedUpgrades: List<String>,
            uxlMigrationStatus: String?
    ): Either<Unit, ApiError> = when (
        val response = tripsService.createNUAOrder(
                CommerceCreateOrderLineItemAwardRequestInput(
                        confirmationNumber = tripId,
                        propertyId = propertyId,
                        nuaSpecialRequestCode = sourceOfRate.toNuaSpecialRequestCode(),
                        orderRevisionNumber = orderRevisionNumber.getOrDefault(),
                        reservationRevisionNumber = reservationRevisionNumber.getOrDefault(1),
                        roomTypes = selectedUpgrades
                ),
                uxlMigrationStatus
        )
    ) {
        is Either.Success -> {
            Either.Success(Unit)
        }

        is Either.Failure -> {
            Either.Failure(response.reason.toApiError())
        }
    }
}
