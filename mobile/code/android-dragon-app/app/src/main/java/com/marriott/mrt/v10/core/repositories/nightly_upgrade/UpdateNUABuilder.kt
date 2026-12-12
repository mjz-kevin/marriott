package com.marriott.mrt.v10.core.repositories.nightly_upgrade

import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceUpdateOrderLineItemAwardRequestInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import javax.inject.Inject

/**
 * Builder class for update NUA request.
 */
class UpdateNUABuilder @Inject constructor(
        private val tripsService: TripsService
) {
    /**
     * Submit a NUA update order for the trip
     *
     * @param tripId - Confirmation number for the trip
     * @param propertyId - ID for the associated property
     * @param reservationRevisionNumber - Number of times the times the line item has been updated Start value for it is 1
     * @param orderRevisionNumber - Number of times the order has been updated, starts with 1, this has to be provided in update order request
     * @param selectedUpgrades - the upgrades requested for NUA
     */
    suspend fun submitTripNUAUpdateOrder(
            tripId: String,
            propertyId: String,
            reservationRevisionNumber: Int?,
            orderRevisionNumber: Int?,
            selectedUpgrades: List<String>,
            uxlMigrationStatus: String?
    ): Either<Unit, ApiError> = when (
        val response = tripsService.updateNUAOrder(
                CommerceUpdateOrderLineItemAwardRequestInput(
                        confirmationNumber = tripId,
                        propertyId = propertyId,
                        orderRevisionNumber = orderRevisionNumber.getOrDefault(),
                        reservationRevisionNumber = reservationRevisionNumber.getOrDefault(1),
                        roomTypes = selectedUpgrades,
                ),
                uxlMigrationStatus
        )
    ) {
        is Either.Success -> Either.Success(Unit)
        is Either.Failure -> Either.Failure(response.reason.toApiError())
    }
}
