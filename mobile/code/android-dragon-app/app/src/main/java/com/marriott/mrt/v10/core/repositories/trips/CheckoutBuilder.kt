package com.marriott.mrt.v10.core.repositories.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateDigitalCheckOutMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsActiveStayCurrencyInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsActiveStayReservationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCheckOutCommunicationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCheckOutEmailInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCreateDigitalCheckOutInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSourceChannel
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsStayNotificationPreferenceType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsStayNotificationType
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to perform checkout using new DTT service
 */
class CheckoutBuilder @Inject constructor(
        private val tripsService: TripsService,
) {
    /**
     * Handles checking out through the new DTT system
     *
     * @param params: required data needed to submit a check out request
     */
    suspend fun submitCheckout(
            params: DTTSubmitCheckoutParams
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        when (
            val checkoutResponse = tripsService.createDigitalCheckOut(
                    params.toCreateDigitalCheckOutInput(),
                    params.requestedBy
            )
        ) {
            is Either.Success -> {
                handleSuccess(checkoutResponse.value.response, checkoutResponse.value.hasError)
            }

            is Either.Failure -> {
                Either.Failure(checkoutResponse.reason.toApiError())
            }
        }
    }

    /**
     *  Handles any extra error handling that is required for the Success case in checking out
     *
     *  @param submitCheckoutResponse response from server after we get a success during check out
     *  @param hasErrorInCheckoutResponse true if there was an error from the server during check out
     */
    private fun handleSuccess(
            submitCheckoutResponse: AndroidCreateDigitalCheckOutMutation.Data?,
            hasErrorInCheckoutResponse: Boolean
    ): Either<Unit, ApiError> {
        val responseError = submitCheckoutResponse?.hotelOperations?.guestServices
                ?.createDigitalCheckOut?.onHotelOpsCreateDigitalCheckOutResponseErrors?.errors?.firstOrNull()?.androidDttResponseStatus
        val error = responseError?.errors?.firstOrNull()

        return if (!hasErrorInCheckoutResponse && responseError == null) {
            Either.Success(Unit)
        } else {
            Either.Failure(
                    ApiError(
                            message = error?.message,
                            code = error?.code,
                            httpStatus = responseError?.httpStatus
                    )
            )
        }
    }

    /**
     * Converts the parameters provided to the builder to the parameters required for the service.
     */
    private fun DTTSubmitCheckoutParams.toCreateDigitalCheckOutInput() =
            HotelOpsCreateDigitalCheckOutInput(
                    reservations = listOf(
                            HotelOpsActiveStayReservationInput(
                                    confirmationNumber = confirmationNumber,
                                    propertyCode = propertyCode,
                                    arrivalDate = arrivalDate,
                            )
                    ),
                    currencyOption = HotelOpsActiveStayCurrencyInput(
                            code = currencyOption.toOptional()
                    ).toOptional(),
                    departureTime = departureTime.toOptional(),
                    source = HotelOpsSourceChannel.MOBILE,
                    notificationType = HotelOpsStayNotificationType.FOLIO.toOptional(),
                    notificationPreferenceType = HotelOpsStayNotificationPreferenceType.EMAIL.toOptional(),
                    communication = HotelOpsCheckOutCommunicationInput(
                            emails = listOf(
                                    HotelOpsCheckOutEmailInput(
                                            address = emailAddress.toOptional(),
                                    )
                            ).toOptional()
                    ).toOptional()
            )
}

/**
 * This data class contains all of the necessary data to perform a check-out request using the
 * DTT system
 *
 * @param requestedBy The encrypted token used to authorize user when we make calls to OSD
 * @param confirmationNumber The trip confirmation number or unique id
 * @param propertyCode The property code for the trip
 * @param arrivalDate The startDate of the trip
 * @param departureTime The time that the user indicates they will leave
 * @param currencyOption Local or alternate
 * when Trips DTT FF is ON, currencyOption will be null in checkout when...
 * 1) TripDetailsModel.isCurrencyChangeAllowed is false where alt currency is not available
 * 2) User did not select alt currency and left currency as local
 * @param emailAddress Email address selected by user to use
 */
data class DTTSubmitCheckoutParams(
        val requestedBy: String?,
        val confirmationNumber: String,
        val propertyCode: String,
        val arrivalDate: String,
        val departureTime: String,
        val currencyOption: String?,
        val emailAddress: String
)
