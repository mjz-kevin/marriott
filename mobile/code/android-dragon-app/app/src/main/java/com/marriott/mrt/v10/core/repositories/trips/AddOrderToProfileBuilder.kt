package com.marriott.mrt.v10.core.repositories.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceAddOrderToProfileInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to Add an existing reservation to one's profile
 */
class AddOrderToProfileBuilder @Inject constructor(
        private val tripsAPIService: TripsService,
) {
    /**
     * Method to post an existing order to a new or existing customer Profile
     */
    suspend fun build(
        params: DTTAddOrderToProfileParams
    ): Either<String, ApiError> = withContext(Dispatchers.IO) {
        when (
            val addOrderToProfileResponse = tripsAPIService.addOrderToProfile(
                CommerceAddOrderToProfileInput(
                    orderId = params.orderIds.orderId,
                    confirmationNumber = params.orderIds.orderTransactionTripId,
                    givenName = params.firstAndLastName.first,
                    surname = params.firstAndLastName.second,
                    customerId = params.customerId.toOptional(),
                    propertyId = params.propertyId,
                    orderRevisionNumber = params.orderRevisionNumber,
                    reservationRevisionNumber = params.reservationRevisionNumber,
                    requestedBy = params.requestedBy.toOptional(),
                    rewardsNumber = params.rewardsNumber.toOptional()
                ),
                uxlMigrationStatus = params.uxlMigrationStatus
            )
        ) {
            is Either.Success -> {
                addOrderToProfileResponse.value.response?.commerce?.order?.addOrderToProfile
                    ?.onCommerceOrder?.id?.let {
                        Either.Success(it)
                    } ?: Either.Failure(ApiError("Null response for Order Id"))
            }
            is Either.Failure -> Either.Failure(addOrderToProfileResponse.reason.toApiError())
        }
    }
}

data class DTTAddOrderToProfileParams(
    val orderIds: OrderIds,
    val firstAndLastName: Pair<String, String>,
    val customerId: String,
    val propertyId: String,
    val orderRevisionNumber: Int,
    val reservationRevisionNumber: Int,
    val uxlMigrationStatus: String? = null,
    val requestedBy: String,
    val rewardsNumber: String
)
