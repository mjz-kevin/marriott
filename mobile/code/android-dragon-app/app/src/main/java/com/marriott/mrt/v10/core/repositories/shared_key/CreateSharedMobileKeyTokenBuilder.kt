package com.marriott.mrt.v10.core.repositories.shared_key

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateDigitalKeyShareTokenMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsActiveStayReservationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCreateDigitalKeyShareTokenInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSourceChannel
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.graphql_services.services.SharedKeyService
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyTokenData
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * The builder responsible for creating a shared key token during sender flow.
 */
class CreateSharedMobileKeyTokenBuilder @Inject constructor(
        private val sharedKeyService: SharedKeyService
) {
    /**
     * Creates a shared key token.
     * @param params: The parameters required to build the createSharedKeyToken mutation input.
     */
    suspend fun createDigitalKeyShareToken(
            params: CreateDigitalKeyShareTokenParams
    ): Either<SharedKeyTokenData, ApiError> = withContext(Dispatchers.IO) {
        return@withContext when (
            val createSharedKeyTokenResponse = sharedKeyService.createDigitalKeyShareToken(
                    HotelOpsCreateDigitalKeyShareTokenInput(
                            deviceId = params.deviceId,
                            orderId = params.orderId.toOptional(),
                            reservation = HotelOpsActiveStayReservationInput(
                                    confirmationNumber = params.confirmationNumber,
                                    arrivalDate = params.arrivalDate,
                                    departureDate = params.departureDate.toOptional(),
                                    creationDate = null.toOptional(),
                                    propertyCode = params.propertyCode,
                            ),
                            source = HotelOpsSourceChannel.MOBILE
                    )
            )
        ) {
            is Either.Success -> {
                handleSuccess(
                        createSharedKeyTokenResponse = createSharedKeyTokenResponse.value.response,
                        hasErrorInResponse = createSharedKeyTokenResponse.value.hasError
                )
            }
            is Either.Failure -> {
                Either.Failure(reason = createSharedKeyTokenResponse.reason.toApiError())
            }
        }
    }

    private fun handleSuccess(
            createSharedKeyTokenResponse: AndroidCreateDigitalKeyShareTokenMutation.Data?,
            hasErrorInResponse: Boolean,
    ): Either<SharedKeyTokenData, ApiError> = if (hasErrorInResponse) {
        val responseError = createSharedKeyTokenResponse
                ?.hotelOperations
                ?.guestServices
                ?.createDigitalKeyShareToken
                ?.onHotelOpsCreateDigitalKeyShareTokenErrors
                ?.errors
                ?.firstOrNull()
                ?.androidDttResponseStatus
        val error = responseError?.errors?.firstOrNull()

        Either.Failure(
                ApiError(
                        message = error?.message,
                        code = error?.code,
                        httpStatus = responseError?.httpStatus
                )
        )
    } else {
        val onHotelOpsCreateDigitalKeyShareToken = createSharedKeyTokenResponse
                ?.hotelOperations
                ?.guestServices
                ?.createDigitalKeyShareToken
                ?.onHotelOpsCreateDigitalKeyShareToken

        val token = onHotelOpsCreateDigitalKeyShareToken?.token.orEmpty()
        val expiryTime = onHotelOpsCreateDigitalKeyShareToken?.expiresAt?.toString().orEmpty()

        if (token.isEmpty() || expiryTime.isEmpty()) {
            Either.Failure(
                    ApiError(message = "token or expiryTime is null or empty")
            )
        } else {
            Either.Success(
                    SharedKeyTokenData(
                            token = token,
                            expiryTime = expiryTime
                    )
            )
        }
    }
}

data class CreateDigitalKeyShareTokenParams(
        val confirmationNumber: String,
        val deviceId: String,
        val orderId: String?,
        val arrivalDate: String,
        val propertyCode: String,
        val departureDate: String?,
)
