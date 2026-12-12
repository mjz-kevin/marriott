package com.marriott.mrt.v10.core.repositories.nightly_upgrade

import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCancelOrderLineItemAwardRequestInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.models.trips.ProductRateSource
import com.marriott.mrt.v10.core.persistence.models.trips.toNuaSpecialRequestCode
import javax.inject.Inject

/**
 * Builder responsible to make cancel NUA request GQL call
 */
class CancelNUABuilder @Inject constructor(
        private val tripsService: TripsService
) {
    /**
     * Cancel a NUA Request
     * @param confirmationNumber - confirmation number received from marsha when reservation was successful.
     * @param propertyId - property code for the reservation.
     * @param orderRevisionNumber - revision number of the trip order on which modification is being done.
     * @param reservationRevisionNumber - revision number of the confirmation (item) on which modification is being done.
     * @param sourceOfRate - productRateSource from tripDetails
     */
    suspend fun submitCancelNUARequest(
            confirmationNumber: String,
            propertyId: String,
            orderRevisionNumber: Int,
            reservationRevisionNumber: Int,
            sourceOfRate: ProductRateSource?,
            uxlMigrationStatus: String?
    ): Either<Unit, ApiError> = when (
        val response = tripsService.cancelNUAOrder(
                CommerceCancelOrderLineItemAwardRequestInput(
                        confirmationNumber = confirmationNumber,
                        propertyId = propertyId,
                        orderRevisionNumber = orderRevisionNumber,
                        reservationRevisionNumber = reservationRevisionNumber,
                        nuaSpecialRequestCode = sourceOfRate.toNuaSpecialRequestCode()
                ),
                uxlMigrationStatus = uxlMigrationStatus
        )
    ) {
        is Either.Success -> Either.Success(Unit)
        is Either.Failure -> Either.Failure(response.reason.toApiError())
    }
}
