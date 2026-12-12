package com.marriott.mrt.v10.core.repositories.trips

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateDigitalCheckInMutation.OnHotelOpsCreateDigitalCheckInResponseErrors
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttResponseStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsActiveStayCurrencyInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsActiveStayParkingInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsActiveStayReservationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCreateDigitalCheckInInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSourceChannel
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.networking.HttpResponseStatus.ERROR_PROXY_AUTHENTICATION_REQUIRED
import com.marriott.mrt.v10.core.networking.HttpResponseStatus.ERROR_UNPROCESSABLE_REQUEST
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.util.NetworkExtensions.toGenericError
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to perform check-in using new DTT service
 */
class CheckInBuilder @Inject constructor(
        private val tripsService: TripsService,
        private val contentResolver: MRTContentResolver
) {

    companion object {
        private const val INVALID_ARRIVAL_TIME = "HOTEL_OPS_INVALID_ESTIMATED_ARRIVAL_TIME"
        const val ARRIVAL_TIME_NOTICE = "ARRIVAL_TIME_NOTICE"
    }

    suspend fun submitCheckIn(
            params: DTTSubmitCheckInParams
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        when (
            val either = tripsService.createDigitalCheckIn(
                    params.toCreateDigitalCheckInInput(),
                    params.requestedBy
            )
        ) {
            is Either.Success -> {
                val responseError = either.value.response
                        ?.hotelOperations
                        ?.guestServices
                        ?.createDigitalCheckIn
                        ?.onHotelOpsCreateDigitalCheckInResponseErrors
                        ?.getResponseStatus()

                if (!either.value.hasError && responseError == null) {
                    Either.Success(Unit)
                } else {
                    Either.Failure(responseError.toApiError())
                }
            }

            is Either.Failure -> {
                Either.Failure(either.reason.toGenericError(contentResolver))
            }
        }
    }

    /**
     * Unwraps and returns the response status.
     */
    private fun OnHotelOpsCreateDigitalCheckInResponseErrors.getResponseStatus(): AndroidDttResponseStatus? {
        return errors.firstOrNull()?.androidDttResponseStatus
    }

    /**
     * Maps response status to API Error.
     */
    private fun AndroidDttResponseStatus?.toApiError(): ApiError =
            if (this?.isArrivalTimeError() == true) {
                ApiError(
                        message = contentResolver.getString(
                                R.string.STAY_SERVICES_ARRIVAL_TIME_FAILURE
                        ),
                        code = ARRIVAL_TIME_NOTICE,
                        httpStatus = httpStatus,
                )
            } else {
                ApiError(
                        message = this?.userMessage,
                        code = this?.code,
                        httpStatus = this?.httpStatus,
                )
            }

    /**
     * Maps response status to user message.
     */
    private val AndroidDttResponseStatus.userMessage: String
        get() = when {
            this.httpStatus == ERROR_PROXY_AUTHENTICATION_REQUIRED -> {
                contentResolver.getString(R.string.STAY_SERVICES_SUBMIT_FAILURE)
            }

            else -> {
                contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
            }
        }

    private fun AndroidDttResponseStatus.isArrivalTimeError(): Boolean =
            httpStatus == ERROR_UNPROCESSABLE_REQUEST && code == INVALID_ARRIVAL_TIME

    /**
     * Converts the parameters provided to the builder to the parameters required for the service.
     */
    private fun DTTSubmitCheckInParams.toCreateDigitalCheckInInput() =
            HotelOpsCreateDigitalCheckInInput(
                    guestDeviceId = deviceId.toOptional(),
                    reservations = listOf(
                            HotelOpsActiveStayReservationInput(
                                    confirmationNumber = confirmationNumber,
                                    propertyCode = propertyCode,
                                    arrivalDate = arrivalDate,
                            )
                    ),
                    source = HotelOpsSourceChannel.MOBILE,
                    estimatedArrivalTime = arrivalTime,
                    departureTime = departureTime.toOptional(),
                    currencyOption = currencyOption?.orNull()?.let {
                        HotelOpsActiveStayCurrencyInput(
                                code = it.toOptional(),
                        )
                    }.toOptional(),
                    parkingOption = parkingOption?.let {
                        HotelOpsActiveStayParkingInput(code = it.toOptional())
                    }.toOptional(),
                    isHouseKeepingServiceRequested = houseKeepingRequested.toOptional(),
                    isDigitalKeyRequested = mobileKeyRequested.toOptional(),
            )
}

/**
 * This data class contains all of the necessary data to perform a check-in request using the
 * new UXL mutation.
 *
 * @param deviceId the guest's device id.
 * @param requestedBy The encrypted token used to authorize user when we make calls to OSD.
 * @param confirmationNumber The trip confirmation number or unique id
 * @param propertyCode The property code for the trip
 * @param arrivalDate The startDate of the trip
 * @param arrivalTime The time that the user indicates they will arrive by
 * @param departureTime The time that the user indicates they will leave
 * @param currencyOption Local or alternate
 * @param parkingOption User selection
 * @param houseKeepingRequested Whether guest has opted for housekeeping services or null if not eligible.
 * @param mobileKeyRequested Whether or not the user has requested mobile key
 */
data class DTTSubmitCheckInParams(
        val deviceId: String,
        val requestedBy: String?,
        val confirmationNumber: String,
        val propertyCode: String,
        val arrivalDate: String,
        val arrivalTime: String,
        val departureTime: String?,
        val currencyOption: String?,
        val parkingOption: String?,
        val houseKeepingRequested: Boolean?,
        val mobileKeyRequested: Boolean?,
)
