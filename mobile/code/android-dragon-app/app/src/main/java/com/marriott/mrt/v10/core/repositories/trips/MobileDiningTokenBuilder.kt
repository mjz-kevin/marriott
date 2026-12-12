package com.marriott.mrt.v10.core.repositories.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCrmType
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Retrieves a token from the Mobile Dining CRM System
 */
class MobileDiningTokenBuilder @Inject constructor(
        private val tripsService: TripsService,
        private val authManager: AuthManager
) {
    suspend fun build(propertyCode: String): Either<String, ApiError> =
            withContext(Dispatchers.IO) {
                return@withContext tripsService.fetchCRMToken(
                        customerId = authManager.customerIdOrEmpty,
                        type = HotelOpsCrmType.MOBILE_DINING,
                        propertyCode = propertyCode
                ).mapToEither("Failed to retrieve new token") {
                    it?.hotelOperations?.guestServices?.crmToken?.onHotelOpsCrmToken?.token.orEmpty()
                }
            }
}
