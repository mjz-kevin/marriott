package com.marriott.mrt.v10.core.repositories.shared_key

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDigitalKeyShareTokenQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDigitalKeyShareTokenInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSourceChannel
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.v10.core.networking.graphql_services.services.SharedKeyService
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKey
import com.marriott.mrt.v10.core.util.NetworkExtensions.toApiError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder responsible for validating a shared key token during the recipient flow.
 */
class ValidateSharedKeyTokenBuilder @Inject constructor(
        private val sharedKeyService: SharedKeyService
) {

    /**
     * Validates a shared key token during the recipient flow.
     *
     * A shared key token will become invalid after it's been accepted or its expiry time has passed.
     * When this call is made using a valid token, it will also return relevant trip data, such as the
     * trip's confirmation number.
     *
     * @param deviceId the recipient's device id
     * @param token the token provided in the shared key invitation
     */
    suspend fun validateToken(
            deviceId: String,
            token: String
    ): Either<RecipientSharedKey, ApiError> = withContext(Dispatchers.IO) {
        val input = HotelOpsDigitalKeyShareTokenInput(
                deviceId = deviceId,
                token = token,
                source = HotelOpsSourceChannel.MOBILE
        )

        when (val result = sharedKeyService.digitalKeyShareToken(input)) {
            is Either.Success -> {
                // Unwrap the query result
                val hotelOpsResult = result.value.response
                        ?.hotelOperations?.guestServices?.digitalKeyShareToken?.onHotelOpsDigitalKeyShareToken

                // Check for GQL response errors or an empty result
                if (result.value.hasError || hotelOpsResult == null) {
                    return@withContext Either.Failure(result.value.toApiError())
                }

                val recipientSharedKey = mapToRecipientSharedKey(
                        token = hotelOpsResult.token,
                        reservation = hotelOpsResult.reservation,
                        orderId = hotelOpsResult.orderId
                )
                if (recipientSharedKey != null) {
                    return@withContext Either.Success(recipientSharedKey)
                } else {
                    return@withContext Either.Failure(
                            ApiError("Failed to map result to RecipientSharedKey")
                    )
                }
            }

            is Either.Failure -> {
                return@withContext Either.Failure(result.reason.toApiError())
            }
        }
    }

    /**
     * This function maps the key share validation result to [RecipientSharedKey].
     *
     * @param token the shared key token
     * @param reservation contains additional trip data, e.g., confirmation number
     */
    private fun mapToRecipientSharedKey(
            token: String?,
            orderId: String?,
            reservation: AndroidDigitalKeyShareTokenQuery.Reservation?
    ): RecipientSharedKey? {
        // Verify the token and reservation are not null or empty
        if (token?.orNull() == null || reservation == null) {
            return null
        }

        // Verify the reservation data is not null or empty
        val tripId = reservation.confirmationNumber?.orNull()
        val propertyCode = reservation.propertyCode?.orNull()
        val startDate = reservation.arrivalDate?.toString()?.orNull()
        val endDate = reservation.departureDate?.toString()?.orNull()

        return if (tripId == null || propertyCode == null || startDate == null || endDate == null) {
            null
        } else {
            RecipientSharedKey(
                    sharedKeyToken = token,
                    itemId = orderId.orEmpty(),
                    tripId = tripId,
                    propertyCode = propertyCode,
                    startDate = startDate,
                    endDate = endDate
            )
        }
    }
}
