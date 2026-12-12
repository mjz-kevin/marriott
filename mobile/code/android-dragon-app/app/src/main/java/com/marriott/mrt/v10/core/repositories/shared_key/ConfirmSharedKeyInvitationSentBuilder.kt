package com.marriott.mrt.v10.core.repositories.shared_key

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidConfirmDigitalKeyInvitationSentMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsActiveStayReservationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsConfirmDigitalKeyInvitationSentInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSourceChannel
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.HttpResponseStatus.isHttpStatusCodeSuccess
import com.marriott.mrt.v10.core.networking.graphql_services.services.SharedKeyService
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ConfirmSharedKeyInvitationSentBuilder @Inject constructor(
        private val sharedKeyService: SharedKeyService,
) {
    /**
     * Confirms with DTT that the shared key invitation has been sent.
     *
     * @param trip: the trip information
     * @param deviceId: the device id
     * @param token: the shared key token generated from createSharedKeyToken call
     * @param expiryTime: the expiry time of the token
     * @param recipientNickname: the nick name fo the user that the sender is intending to share key with
     * @param termsAndConditionsAccepted: flag to show whether the terms and conditions have been accepted
     */
    suspend fun confirmSharedKeyInvitationSent(
            trip: Trip,
            deviceId: String,
            token: String,
            expiryTime: String,
            recipientNickname: String,
            termsAndConditionsAccepted: Boolean,
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        when (
            val response = sharedKeyService.confirmDigitalKeyInvitationSent(
                HotelOpsConfirmDigitalKeyInvitationSentInput(
                        token = token.toOptional(),
                        expiresAt = expiryTime.toOptional(),
                        recipientNickname = recipientNickname.toOptional(),
                        isTermsAndConditionsAccepted = termsAndConditionsAccepted,
                        deviceId = deviceId,
                        reservation = HotelOpsActiveStayReservationInput(
                                confirmationNumber = trip.confirmationNumber,
                                propertyCode = trip.propertyCode,
                                arrivalDate = trip.startDate,
                                departureDate = trip.endDate.toOptional()
                        ),
                        source = HotelOpsSourceChannel.MOBILE
                )
            )
        ) {
            is Either.Success -> {
                handleSuccess(
                        confirmDigitalKeyInvitationResponse = response.value.response,
                        hasErrorInResponse = response.value.hasError
                )
            }
            is Either.Failure -> {
                Either.Failure(reason = response.reason.toApiError())
            }
        }
    }

    /**
     * Verifies the status is a success or otherwise returns a Either.Failure
     */
    private fun handleSuccess(
            confirmDigitalKeyInvitationResponse: AndroidConfirmDigitalKeyInvitationSentMutation.Data?,
            hasErrorInResponse: Boolean,
    ): Either<Unit, ApiError> {
        // Unwrap the query result
        val hotelOpsResult = confirmDigitalKeyInvitationResponse
                ?.hotelOperations?.guestServices?.confirmDigitalKeyInvitationSent?.androidDttResponseStatus

        return if (!hasErrorInResponse && hotelOpsResult?.httpStatus?.isHttpStatusCodeSuccess() == true) {
            Either.Success(Unit)
        } else {
            Either.Failure(ApiError("Error confirming the shared key invitation has been sent!"))
        }
    }
}
