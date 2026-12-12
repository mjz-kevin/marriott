package com.marriott.mrt.v10.core.repositories.shared_key

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDeviceSharedKeyStaysQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDeviceSharedKeyStaysInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSourceChannel
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.v10.core.networking.graphql_services.services.SharedKeyService
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKey
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKeysModel
import com.marriott.mrt.v10.core.util.NetworkExtensions.toApiError
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * The builder responsible for fetching the shared keys accepted by this recipient.
 *
 * Shared keys are associated by device ID. This call returns the shared keys associated to the
 * recipient's device ID for trips that are currently active. Once a shared key is accepted by
 * recipient, it will be returned here until the associated trip ends. This includes key's whose
 * status are accepted, denied, approved, or deleted by the sender; If the sender ends up denying
 * or deleting the shared key it will still be returned here until the trip ends.
 */
class RecipientSharedKeyTokensBuilder @Inject constructor(
        private val sharedKeyService: SharedKeyService,
        private val dateResolver: MRTDateResolver
) {

    /**
     * Fetches the recipient's shared keys for active trips.
     *
     * @param deviceId the recipient's device ID
     * @return the recipient's shared keys
     */
    suspend fun build(deviceId: String): Either<RecipientSharedKeysModel, ApiError> = withContext(Dispatchers.IO) {
        val input = HotelOpsDeviceSharedKeyStaysInput(
                deviceId = deviceId,
                source = HotelOpsSourceChannel.MOBILE
        )

        return@withContext when (val result = sharedKeyService.sharedDigitalKeyTokens(input)) {
            is Either.Success -> {
                // Unwrap the query result
                val hotelOpsResult = result.value.response?.hotelOperations?.guestServices
                        ?.deviceSharedKeyStays?.onHotelOpsDeviceSharedKeyStaysConnection

                // Unwrap shared key items which are returned nested in edge object
                val items = hotelOpsResult?.edges?.mapNotNull { it.node }.orEmpty()
                val recipientSharedKeysModel = mapToRecipientSharedKeys(
                        items = items,
                        total = hotelOpsResult?.total.getOrDefault()
                )

                if (hotelOpsResult != null) {
                    Either.Success(recipientSharedKeysModel)
                } else {
                    Either.Failure(result.value.toApiError())
                }
            }

            is Either.Failure -> {
                Either.Failure(result.reason.toApiError())
            }
        }
    }

    /**
     * This function maps deviceSharedKeyStays query result to [RecipientSharedKeysModel].
     *
     * @param items the list of nodes containing shared keys
     * @param total the total nodes
     */
    private fun mapToRecipientSharedKeys(
            items: List<AndroidDeviceSharedKeyStaysQuery.Node>,
            total: Int
    ) = RecipientSharedKeysModel(
            sharedKeys = items.mapNotNull {
                it.toRecipientSharedKey()
            }.sortedByDescending { dateResolver.stringToCalendar(it.startDate)?.timeInMillis },
            count = total
    )

    /**
     * This function maps a shared key result node to [RecipientSharedKey].
     */
    private fun AndroidDeviceSharedKeyStaysQuery.Node.toRecipientSharedKey(): RecipientSharedKey? {
        val sharedKeyToken = token?.orNull()
        val startDate = reservation?.arrivalDate?.toString()?.orNull()
        val endDate = reservation?.departureDate?.toString()?.orNull()
        val propertyCode = reservation?.propertyCode?.orNull()
        val tripId = reservation?.confirmationNumber?.orNull()

        return if (sharedKeyToken == null || startDate == null || endDate == null || tripId == null || propertyCode == null) {
            null
        } else {
            RecipientSharedKey(
                    sharedKeyToken = sharedKeyToken,
                    tripId = tripId,
                    // TODO: Add order ID when UXL updates schema to support MRB
                    itemId = "",
                    propertyCode = propertyCode,
                    startDate = startDate,
                    endDate = endDate
            )
        }
    }
}
