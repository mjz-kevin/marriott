package com.marriott.mrt.v10.core.repositories.trips.builders_legacy

import com.apollographql.apollo3.api.Optional
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CheckInOutOrderLineItemInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CheckInOutStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LookupInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderLineItemGuestArrivalDepartureTimeInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderNotificationDeliveryMethodInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderNotificationDeliveryMethodType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderNotificationInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.HttpResponseStatus.isHttpStatusCodeSuccess
import com.marriott.mrt.v10.core.networking.graphql_services.services_legacy.TripsLegacyService
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to perform checkout using legacy UXL operation using old MPG service
 */
@Deprecated("Use the CheckoutBuilder outside of the builders_legacy package")
class LegacyCheckoutBuilder @Inject constructor(
        private val tripsLegacyService: TripsLegacyService
) {
    /**
     * Handles checking out through the older MPG system
     *
     * @param params: required data needed to submit a check out request
     */
    suspend fun submitCheckout(params: MPGSubmitCheckoutParams): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        when (
            val data = tripsLegacyService.performCheckout(params.toCheckInOutOrderLineItemInput())
        ) {
            is Either.Success -> {
                val httpStatus = data.value.response?.checkInOutOrderLineItem?.status?.firstOrNull()
                        ?.responseStatus?.httpStatus

                if (!data.value.hasError && httpStatus.isHttpStatusCodeSuccess()) {
                    Either.Success(Unit)
                } else {
                    val checkInOutOrderStatus = data.value.response?.checkInOutOrderLineItem?.status?.firstOrNull()
                    Either.Failure(
                            ApiError(
                                    message = checkInOutOrderStatus?.responseStatus?.messages?.firstOrNull()
                                            ?.user?.responseMessage?.message,
                                    code = checkInOutOrderStatus?.responseStatus?.code,
                                    httpStatus = checkInOutOrderStatus?.responseStatus?.httpStatus
                            )
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }
}

private fun MPGSubmitCheckoutParams.toCheckInOutOrderLineItemInput(): CheckInOutOrderLineItemInput {
    val arrivalDepartureTimeInput = OrderLineItemGuestArrivalDepartureTimeInput(
            estimatedTimeOfDeparture = this.estimatedTimeOfDeparture.toOptional()
    )
    val orderNotificationInput = Optional.presentIfNotNull(
            OrderNotificationInput(
                    deliveryMethods = Optional.presentIfNotNull(
                            listOf(
                                    OrderNotificationDeliveryMethodInput(
                                            contacts = listOf(this.emailAddress).toOptional(),
                                            deliveryMethod = Optional.presentIfNotNull(
                                                    OrderNotificationDeliveryMethodType.EMAIL
                                            )
                                    )
                            )
                    )
            )
    )
    return CheckInOutOrderLineItemInput(
            orderId = this.confirmationNumber, // Required
            lineItemId = this.tripLineItemId, // Required
            status = CheckInOutStatus.CHECKOUT_ELIGIBLE.toOptional(), // Required
            guests = listOf(arrivalDepartureTimeInput).toOptional(),
            currencyOption = LookupInput(currencyOption).toOptional(),
            notifications = orderNotificationInput
    )
}

/**
 * This data class contains all of the necessary data to perform a check-out request with MPG
 *
 * @param confirmationNumber - The trip confirmation number or unique id
 * @param tripLineItemId - The line item ID for this trip.
 * @param currencyOption - Local or alternate
 * @param estimatedTimeOfDeparture - The guest's estimated time of departure.
 * @param emailAddress - Email address selected by user to use
 */
data class MPGSubmitCheckoutParams(
        val confirmationNumber: String,
        val tripLineItemId: String,
        val currencyOption: String,
        val estimatedTimeOfDeparture: String,
        val emailAddress: String
)
