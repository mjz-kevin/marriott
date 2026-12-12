package com.marriott.mrt.v10.core.repositories.nightly_upgrade.builders_legacy

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.graphql_services.services_legacy.TripsLegacyService
import javax.inject.Inject

@Deprecated("Use the CancelNUABuilder outside of the builders_legacy package")
class LegacyCancelNUABuilder @Inject constructor(
        private val legacyTripsService: TripsLegacyService
) {
    /**
     * Cancel a NUA Request
     *
     * @param confirmationNumber - the trip id
     * @param itemId - the trip id (base-64 encoded) from the backend
     */
    suspend fun submitCancelNUARequest(
            confirmationNumber: String,
            itemId: String
    ): Either<Unit, ApiError> = when (
        val response = legacyTripsService.cancelNUAOrder(
                confirmationNumber = confirmationNumber,
                itemId = itemId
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
