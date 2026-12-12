package com.marriott.mrt.v10.core.repositories.trips.builders_legacy

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCheckInCheckOutConfirmationMutation.CheckInOutOrderLineItem
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ResponseStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CheckInOutOrderLineItemInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CheckInOutStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HouseKeepingOptions
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LookupInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderLineItemGuestArrivalDepartureTimeInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderLineItemTermsAndConditionsInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.networking.HttpResponseStatus.ERROR_PROXY_AUTHENTICATION_REQUIRED
import com.marriott.mrt.v10.core.networking.HttpResponseStatus.isHttpStatusCodeSuccess
import com.marriott.mrt.v10.core.networking.graphql_services.services_legacy.TripsLegacyService
import com.marriott.mrt.v10.core.util.NetworkExtensions.toGenericError
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to perform check-in using legacy UXL operation using old MPG service
 */
@Deprecated("Use the CheckInBuilder outside of the builders_legacy package")
class LegacyCheckInBuilder @Inject constructor(
        private val tripsLegacyService: TripsLegacyService,
        private val contentResolver: MRTContentResolver
) {
    companion object {
        private const val ARRIVAL_TIME_NOTICE = "ARRIVAL_TIME_NOTICE"
    }

    suspend fun submitCheckIn(
            params: MPGSubmitCheckInParams
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        when (
            val either = tripsLegacyService.performCheckIn(params.toCheckInOutOrderLineItemInput())
        ) {
            is Either.Success -> {
                val responseStatus = either.value.response?.checkInOutOrderLineItem?.getResponseStatus()
                val httpStatus = responseStatus?.httpStatus

                if (!either.value.hasError && httpStatus.isHttpStatusCodeSuccess()) {
                    Either.Success(Unit)
                } else {
                    Either.Failure(
                            ApiError(
                                    message = responseStatus?.userMessage,
                                    code = responseStatus?.code,
                                    httpStatus = responseStatus?.httpStatus
                            )
                    )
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
    private fun CheckInOutOrderLineItem.getResponseStatus(): ResponseStatus? {
        return status?.firstOrNull()?.responseStatus
    }

    /**
     * Maps response status to user message.
     */
    private val ResponseStatus.userMessage: String
        get() = when {
            this.httpStatus == ERROR_PROXY_AUTHENTICATION_REQUIRED -> {
                contentResolver.getString(R.string.STAY_SERVICES_SUBMIT_FAILURE)
            }

            code == ARRIVAL_TIME_NOTICE -> {
                contentResolver.getString(R.string.STAY_SERVICES_ARRIVAL_TIME_FAILURE)
            }

            else -> {
                contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
            }
        }
}

/**
 * Converts the parameters provided to the builder to the parameters required for the service.
 */
private fun MPGSubmitCheckInParams.toCheckInOutOrderLineItemInput(): CheckInOutOrderLineItemInput {
    val termsAndConditions = OrderLineItemTermsAndConditionsInput(
            acceptedDigitalKey = mobileKeyRequested.toOptional(),
    )
    val arrivalDepartureTimeInput = OrderLineItemGuestArrivalDepartureTimeInput(
            estimatedTimeOfArrival = this.arrivalTime.toOptional(),
            estimatedTimeOfDeparture = this.departureTime.toOptional()
    )
    return CheckInOutOrderLineItemInput(
            orderId = this.tripId, // "ex 72194976", Required
            lineItemId = this.tripLineItemId, // "ex NzIxOTQ5NzZfaXRlbQ==", Required
            status = CheckInOutStatus.CHECKIN_ELIGIBLE.toOptional(),
            guests = listOf(arrivalDepartureTimeInput).toOptional(), // Required
            parkingOptions = this.parkingOption.toOptional(),
            currencyOption = LookupInput(this.currency).toOptional(),
            acceptedTermsAndConditions = termsAndConditions.toOptional(),
            housekeepingOption = getHouseKeepingOption(
                    isHouseKeepingRequested = this.houseKeepingRequested
            ).toOptional()
    )
}

private fun getHouseKeepingOption(isHouseKeepingRequested: Boolean?): HouseKeepingOptions? =
        when (isHouseKeepingRequested) {
            true -> HouseKeepingOptions.OPT_IN
            false -> HouseKeepingOptions.OPT_OUT
            null -> null
        }

/**
 * This data class contains all of the necessary data to perform a check-in request
 *
 * @param tripId: Unique identifier - Confirmation number
 * @param tripLineItemId: Unique Identifier - encoded identifier
 * @param arrivalTime: user selected time
 * @param departureTime: user selected time
 * @param parkingOption: User selection
 * @param currency: Local or alternate
 * @param mobileKeyRequested: User added MobileKey or Not
 * @param houseKeepingRequested: User requested house keeping or Not
 */
data class MPGSubmitCheckInParams(
        val tripId: String,
        val tripLineItemId: String,
        val arrivalTime: String,
        val departureTime: String?,
        val parkingOption: String?,
        val currency: String,
        val mobileKeyRequested: Boolean,
        val houseKeepingRequested: Boolean?,
)
