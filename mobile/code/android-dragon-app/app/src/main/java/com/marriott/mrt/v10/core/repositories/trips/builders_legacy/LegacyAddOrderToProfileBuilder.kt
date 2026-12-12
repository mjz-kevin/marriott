package com.marriott.mrt.v10.core.repositories.trips.builders_legacy

import com.marriott.mrt.bonvoy_api.apollo.marriott.type.AddOrderToProfileInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderByOrderIdInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.networking.graphql_services.services_legacy.TripsLegacyService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to add an existing order (trip/reservation) when not signed in,
 * to one's profile (or rewards number) usually after leaving
 * Review Confirmation screen
 */
@Deprecated("Use the AddOrderToProfileBuilder outside of the builders_legacy package")
class LegacyAddOrderToProfileBuilder @Inject constructor(
        private val tripsAPIService: TripsLegacyService
) {
    /**
     * Method to post an existing order to a new or existing customer Profile
     */
    suspend fun build(
            orderId: String,
            lineItemId: String,
            rewardsNumber: String,
            firstName: String,
            lastName: String,
            checkInDate: String
    ): Either<String, ApiError> = withContext(Dispatchers.IO) {
        val getOrderRequestedByIdResponse = buildRequestBy(
                firstName,
                lastName,
                orderId,
                checkInDate
        ).mapToLoadingState()

        return@withContext if (getOrderRequestedByIdResponse.isSuccess) {
             when (
                val addOrderToProfileResponse = tripsAPIService.addOrderToProfile(
                        AddOrderToProfileInput(
                                orderId = orderId,
                                lineItemId = lineItemId,
                                rewardsNumber = rewardsNumber,
                                requestedBy = getOrderRequestedByIdResponse.value().orEmpty()
                        )
                )
            ) {
                is Either.Success -> {
                    addOrderToProfileResponse.value.response?.addOrderToProfile?.order?.id?.let {
                        Either.Success(it)
                    } ?: Either.Failure(ApiError("Null response for Order Id"))
                }

                is Either.Failure -> {
                    Either.Failure(addOrderToProfileResponse.reason.toApiError())
                }
            }
        } else {
            Either.Failure(ApiError("Null response body for GetOrderRequestedById"))
        }
    }

    /**
     * Method to get the requestBy id from a particular order based on
     * the firstname, last, order number, and booking start date.
     */
    internal suspend fun buildRequestBy(
            firstName: String,
            lastName: String,
            confirmationNumber: String,
            checkInDate: String
    ): Either<String, ApiError> = withContext(Dispatchers.IO) {
        return@withContext when (
            val getOrderRequestedByIdResponse = tripsAPIService.getOrderRequestedById(
                    OrderByOrderIdInput(
                            firstName = firstName,
                            lastName = lastName,
                            orderId = confirmationNumber.getOrDefault(),
                            startDate = checkInDate
                    )
            )
        ) {
            is Either.Success -> {
                getOrderRequestedByIdResponse.value.response?.orderByOrderId?.let {
                    Either.Success(
                            it.items?.firstOrNull()?.requestedBy.orEmpty()
                    )
                } ?: Either.Failure(ApiError("Null response body for GetOrderRequestedById"))
            }

            is Either.Failure -> {
                Either.Failure(getOrderRequestedByIdResponse.reason.toApiError())
            }
        }
    }
}
