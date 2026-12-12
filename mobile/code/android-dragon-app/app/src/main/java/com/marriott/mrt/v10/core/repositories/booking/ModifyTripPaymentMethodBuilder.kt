package com.marriott.mrt.v10.core.repositories.booking

import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderPaymentMethodInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.UpdateOrderLineItemPaymentMethodsInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.network.services.trips.request.PaymentMethodBodyParams
import com.marriott.mrt.v10.core.networking.graphql_services.services.BookingGQLService
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationConfirmationModel
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.features.booking.common.ReservationUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to modify an existing trip's payment method
 */
class ModifyTripPaymentMethodBuilder @Inject constructor(
        private val bookingGQLService: BookingGQLService,
        private val reservationUtils: ReservationUtils
) {

    /**
     * Method to post modifying an existing booking's payment method
     * Note: hardcoded value for reservationRevisionNumber due to fields not used in EAPI
     */
    suspend fun build(
            confirmationNumber: String,
            itemId: String,
            paymentMethod: List<PaymentMethodBodyParams>,
            accertifyTransactionId: String,
    ): Either<ReservationConfirmationModel, ApiError> = withContext(Dispatchers.IO) {
        return@withContext when (
            val updateResponse = bookingGQLService.modifyPaymentMethod(
                    UpdateOrderLineItemPaymentMethodsInput(
                            orderId = confirmationNumber,
                            lineItemId = itemId,
                            paymentTrackingId = accertifyTransactionId.toOptional(),
                            paymentMethods = paymentMethod.map {
                                OrderPaymentMethodInput(
                                        asPayment = it.asPayment.toOptional(),
                                        id = it.id
                                )
                            },
                            confirm = true.toOptional()
                    )
            )
        ) {
            is Either.Success -> {
                updateResponse.value.response?.updateOrderLineItemPaymentMethods?.order?.let {
                    val itemIds =
                        listOf(it.items?.firstOrNull()?.id?.substringBefore(".").getOrDefault("1"))
                    Either.Success(
                            ReservationConfirmationModel(
                                    orderId = null, //This is only used on DTT so null in eAPI
                                    orderRevisionNumber = null, //This is only used on DTT so null in eAPI
                                    _roomReservationMetadata = reservationUtils.makeRoomReservationMetadata(
                                            confirmationNumber = it.id,
                                            //This is used only for migrated reservations from MARSHA to ACRS eAPI will never have this data
                                            migratedTripIdByTripId = emptyMap(),
                                            itemIds = itemIds,
                                            reservationRevisionNumber = 1 //hardcoded value for initial booking
                                    )
                            )
                    )
                }
                        ?: Either.Failure(ApiError("Null order in response body for UpdateOrderPaymentMethod"))
            }

            is Either.Failure -> {
                Either.Failure(updateResponse.reason.toApiError())
            }
        }
    }
}
