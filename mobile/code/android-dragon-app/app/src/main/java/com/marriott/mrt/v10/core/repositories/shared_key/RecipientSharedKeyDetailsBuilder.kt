package com.marriott.mrt.v10.core.repositories.shared_key

import androidx.annotation.VisibleForTesting
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSharedDigitalKeyQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttResponseStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSharedDigitalKeyGuestProfileInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSharedDigitalKeyInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSharedDigitalKeyStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSourceChannel
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.v10.core.networking.HttpResponseStatus
import com.marriott.mrt.v10.core.networking.graphql_services.services.SharedKeyService
import com.marriott.mrt.v10.core.persistence.models.mobile_key.DeviceRegistrationStatus
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKeyDetailsModel
import com.marriott.mrt.v10.core.repositories.mobile_key.toHotelOpsActiveStayReservationInput
import com.marriott.mrt.v10.core.repositories.mobile_key.toMobileKeyStatus
import com.marriott.mrt.v10.core.repositories.mobile_key.toMobileKeyVendor
import com.marriott.mrt.v10.core.util.NetworkExtensions.toApiError
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder responsible for fetching the recipient's shared key details.
 */
class RecipientSharedKeyDetailsBuilder @Inject constructor(
        private val sharedKeyService: SharedKeyService,
) {

    companion object {
        // Domain service error when shared key token is not found, eg. Room change scenario
        @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
        const val API_ERROR_TOKEN_NOT_FOUND = "Share_Token_Not_Found"

        // Domain service error when associated reservation is not found, eg. Sender cancels reservation
        @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
        const val API_ERROR_RESERVATION_NOT_FOUND = "Reservation_Not_Found"
    }

    /**
     * Fetches details of individual shared key during recipient flow.
     *
     * @param params the params
     */
    suspend fun build(
            params: RecipientSharedKeyDetailsParams
    ): Either<RecipientSharedKeyDetailsModel, ApiError> = withContext(Dispatchers.IO) {
        return@withContext when (val result = sharedKeyService.sharedDigitalKey(params.toInput())) {
            is Either.Success -> {
                // Unwrap the query result
                val hotelOpsResult = result.value.response
                        ?.hotelOperations?.guestServices?.sharedDigitalKey?.onHotelOpsSharedDigitalKey

                // Check for GQL response errors or an empty result
                if (result.value.hasError || hotelOpsResult == null) {
                    val apiError = mapToNotFoundError(result.value)
                            ?: result.value.toApiError()
                    // We return early when there's an API error
                    return@withContext Either.Failure(apiError)
                }

                // Try to map query result to our model
                val recipientSharedKeyDetails = mapToRecipientSharedKeyDetails(
                        token = hotelOpsResult.token?.orNull(),
                        status = hotelOpsResult.status,
                        key = hotelOpsResult.key,
                        isRoomNumberHidden = params.isRoomNumberHidden
                )

                if (recipientSharedKeyDetails != null) {
                    Either.Success(recipientSharedKeyDetails)
                } else {
                    Either.Failure(ApiError("Failed to map result to RecipientSharedKey"))
                }

            }
            is Either.Failure -> {
                Either.Failure(result.reason.toApiError())
            }
        }
    }

    /**
     * Maps the response to an API error if it contains at least one of two specific errors we need to handle uniquely.
     * These two errors are related to scenarios when the shared key token or reservation are not found by MGP domain services.
     *
     * @param value the [GQLResponse] containing the error.
     * @return an [ApiError] if this response contains one of the specific not found errors. Otherwise, returns null.
     */
    private fun mapToNotFoundError(value: GQLResponse<AndroidSharedDigitalKeyQuery.Data>): ApiError? {
        // Unwrap the query errors
        val hotelOpsErrors = value.response
                ?.hotelOperations?.guestServices?.sharedDigitalKey?.onHotelOpsSharedDigitalKeyErrors

        // Search for two specific not found errors we need to handle
        val errorNotFound = hotelOpsErrors?.errors?.firstOrNull { error ->
            error.androidDttResponseStatus.httpStatus == HttpResponseStatus.ERROR_NOT_FOUND &&
                    error.androidDttResponseStatus.errors?.containsNotFoundErrorCode().getOrFalse()
        }

        return errorNotFound?.let {
            ApiError(
                    httpStatus = errorNotFound.androidDttResponseStatus.httpStatus,
                    message = API_ERROR_TOKEN_NOT_FOUND,
                    system = value.operationName
            )
        }
    }

    /**
     * Checks [this] list for two specific MGP domain service errors that can occur when the shared key token or reservation are not found.
     * @see [API_ERROR_TOKEN_NOT_FOUND]
     * @see [API_ERROR_RESERVATION_NOT_FOUND]
     */
    private fun List<AndroidDttResponseStatus.Error>.containsNotFoundErrorCode(): Boolean =
            any { error ->
                error.code == API_ERROR_TOKEN_NOT_FOUND || error.code == API_ERROR_RESERVATION_NOT_FOUND
            }

    /**
     * Maps a sharedDigitalKey query result to [RecipientSharedKeyDetailsModel].
     */
    private fun mapToRecipientSharedKeyDetails(
            token: String?,
            status: HotelOpsSharedDigitalKeyStatus?,
            key: AndroidSharedDigitalKeyQuery.Key?,
            isRoomNumberHidden: Boolean
    ): RecipientSharedKeyDetailsModel? {
        if (token == null || status == null || key == null) {
            return null
        }

        val sharedKeyStatus = status.toSharedKeyStatus()
        val lockVendor = key.lockVendor?.toMobileKeyVendor()

        return if (sharedKeyStatus == null || lockVendor == null) {
            null
        } else {
            val registrationStatus = if (key.guestStay?.eligibilityInfo?.isDeviceRegistered.getOrFalse()) {
                DeviceRegistrationStatus.REGISTERED
            } else {
                DeviceRegistrationStatus.NOT_REGISTERED
            }
            val nonRoomAccessInformation = key.additionalAccessInformation?.mapNotNull {
                it?.name?.orNull()
            }

            val primaryRoom = key.guestStay?.digitalRooms?.firstOrNull { it?.isPrimary.getOrFalse() }

            RecipientSharedKeyDetailsModel(
                    sharedKeyToken = token,
                    roomNumber = primaryRoom?.roomNumber?.orNull(),
                    lockVendor = lockVendor,
                    digitalKeyStatus = key.status?.toMobileKeyStatus(),
                    keyIssuedTimestamp = key.issuedAt.toString(),
                    sharedKeyRegistrationStatus = registrationStatus,
                    sharedKeyStatus = sharedKeyStatus,
                    isPhotoIdRequired = key.isPhotoIdRequired.getOrFalse(),
                    isRoomNumberHidden = isRoomNumberHidden,
                    nonRoomAccessInformation = nonRoomAccessInformation.orEmpty(),
                    directions = primaryRoom?.directionsToElevatorsFromFrontEntrance?.orNull(),
            )
        }
    }

    /**
     * Batch call to fetch list of shared key details.
     * @param params the list of params for each shared key to fetch details for
     */
    suspend fun buildList(
            params: List<RecipientSharedKeyDetailsParams>
    ): Either<List<RecipientSharedKeyDetailsModel>, ApiError> =
            withContext(Dispatchers.IO) {
                // Create list of deferred shared key detail results
                val sharedKeyDetailsDeferredResponses = params.map { param ->
                    async {
                        build(params = param)
                    }
                }
                // Wait for each result to complete
                val responses = sharedKeyDetailsDeferredResponses.awaitAll()

                // Get the successful values, ignore failed results
                val sharedKeyDetailModels = responses.mapNotNull {
                    (it as? Either.Success)?.value
                }

                return@withContext if (sharedKeyDetailModels.isEmpty() && params.isNotEmpty()) {
                    // The API will return token not found error when you attempt to fetch
                    // the details for shared key that is not longer valid. This can occur
                    // when the key expires, eg. room number change or after checkout
                    val failure = responses.firstOrNull() as? Either.Failure
                    if (failure?.reason?.message.equals(API_ERROR_TOKEN_NOT_FOUND)) {
                        // Return the empty list so any existing models are deleted from DB.
                        Either.Success(sharedKeyDetailModels)
                    } else {
                        val apiError = failure?.reason
                                ?: ApiError("Failed to get Recipient Shared Key Details List for $params")
                        Either.Failure(apiError)
                    }
                } else {
                    Either.Success(sharedKeyDetailModels)
                }
            }

    /**
     * The function maps the builder parameters to the GQL service input for this query.
     */
    private fun RecipientSharedKeyDetailsParams.toInput() = HotelOpsSharedDigitalKeyInput(
            deviceId = deviceId,
            orderId = orderId.toOptional(),
            token = sharedKeyToken,
            customer = HotelOpsSharedDigitalKeyGuestProfileInput(rewardsNumber),
            reservation = toHotelOpsActiveStayReservationInput(
                    startDate = arrivalDate,
                    confirmationNumber = confirmationNumber,
                    endDate = departureDate,
                    propertyCode = propertyCode
            ),
            source = HotelOpsSourceChannel.MOBILE
    )
}

/**
 * The builder parameters required to fetch the shared key details.
 */
data class RecipientSharedKeyDetailsParams(
        val deviceId: String,
        val orderId: String?,
        val rewardsNumber: String,
        val sharedKeyToken: String,
        val confirmationNumber: String,
        val propertyCode: String,
        val arrivalDate: String,
        val departureDate: String,
        val isRoomNumberHidden: Boolean
)
