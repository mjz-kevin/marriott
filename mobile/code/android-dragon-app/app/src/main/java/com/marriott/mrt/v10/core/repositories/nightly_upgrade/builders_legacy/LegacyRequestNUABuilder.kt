package com.marriott.mrt.v10.core.repositories.nightly_upgrade.builders_legacy

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.graphql_services.services_legacy.TripsLegacyService
import javax.inject.Inject

/**
 * GQL Builder for Submitting NUA Request
 */
@Deprecated("Use the RequestNUABuilder outside of the builders_legacy package")
class LegacyRequestNUABuilder @Inject constructor(
        private val tripsService: TripsLegacyService,
) {
    /**
     * Submit a NUA request for the trip
     *
     * @param confirmationNumber - the trip id
     * @param itemId - the trip id (base-64) received from the backend
     * @param selectedUpgrades - the list of upgrades
     * @param requestedBy - who requested the NUA (optional)
     */
    suspend fun submitNUATripRequest(
            confirmationNumber: String,
            itemId: String,
            selectedUpgrades: List<String>,
            requestedBy: String? = null
    ): Either<Unit, ApiError> = when (
        val response = tripsService.createNUAOrder(
                confirmationNumber = confirmationNumber,
                itemId = itemId,
                selectedUpgrades = selectedUpgrades,
                requestedBy = requestedBy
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
