package com.marriott.mrt.v10.core.repositories.booking

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderNotificationDeliveryMethodInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderNotificationDeliveryMethodType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderNotificationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderNotificationType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.UpdateOrderLineItemInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.UpdateOrderPaymentMethodInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.network.services.trips.request.PaymentMethodBodyParams
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.networking.graphql_services.services.BookingGQLService
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationConfirmationModel
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.order.BookTripsBuilder.Companion.ITEM_ID_DELIMITER
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.features.booking.common.ReservationUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to modify an existing trip during the final step of the booking flow
 */
class ModifyTripsBuilder @Inject constructor(
        private val bookingGQLService: BookingGQLService,
        private val reservationUtils: ReservationUtils,
        private val authManager: AuthManager,
        private val userRepository: UserRepository,
        private val featureFlagRepository: FeatureFlagRepository
) {

    companion object {
        const val GQL_ERROR_CODE_422_INVALID_CART_ID = "INVALID_CART_ID"
    }

    /**
     * Method to post modifying an existing booking
     * Note: hardcoded value for reservationRevisionNumber due to fields not used in EAPI
     */
    suspend fun build(
            cartId: String,
            booking: BookingModel,
            paymentMethod: List<PaymentMethodBodyParams>,
            gmtOffset: String? = null
    ): Either<ReservationConfirmationModel, ApiError> = withContext(Dispatchers.IO) {
        return@withContext when (
            val updateResponse = bookingGQLService.modifyBooking(
                    UpdateOrderLineItemInput(
                            orderId = booking.reservation.confirmation?.roomReservationMetadata?.firstOrNull()?.confirmationNumber.orEmpty(),
                            cartId = cartId.toOptional(),
                            lineItemId = booking.reservation.confirmation?.roomReservationMetadata?.firstOrNull()?.itemId.orEmpty(),
                            paymentTrackingId = booking.reservation.accertifyTransactionId.toOptional(),
                            paymentMethods = paymentMethod.map {
                                UpdateOrderPaymentMethodInput(
                                        asPayment = it.asPayment.toOptional(),
                                        id = it.id
                                )
                            }.toOptional(),
                            deductPoints = booking.isBookingWithPoints().toOptional(),
                            gmtOffset = gmtOffset.toOptional(),
                            acceptedTermsAndConditions = true.toOptional(),
                            confirm = true.toOptional(),
                            notifications = createOrderNotificationInput(booking).toOptional()
                    )
            )
        ) {
            is Either.Success -> {
                updateResponse.value.response?.updateOrderLineItem?.order?.let {
                    val itemIds = listOf(
                            it.getItemId().getOrDefault("1")
                    )
                    Either.Success(
                            ReservationConfirmationModel(
                                    roomUpgradeAnalyticsModel = booking.reservation.confirmation?.roomUpgradeAnalyticsModel,
                                    orderId = null, //This is only used on DTT so null in eAPI
                                    orderRevisionNumber = null, //This is only used on DTT so null in eAPI
                                    _roomReservationMetadata = reservationUtils.makeRoomReservationMetadata(
                                            confirmationNumber = it.id,
                                            //This is used only for migrated reservations from MARSHA to ACRS eAPI will never have this data
                                            migratedTripIdByTripId = emptyMap(),
                                            itemIds = itemIds,
                                            reservationRevisionNumber = 1 //hardcoded value for reservationRevisionNumber due to fields not used in EAPI
                                    )
                            )
                    )
                } ?: run {
                    val status = updateResponse.value.response?.updateOrderLineItem?.status
                    Either.Failure(
                            ApiError(
                                    message = status?.firstOrNull()?.responseStatus?.messages?.firstOrNull {
                                        it.user != null
                                    }?.user?.responseMessage?.message?.orNull(),
                                    code = status?.firstOrNull()?.responseStatus?.code
                            )
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(updateResponse.reason.toApiError())
            }
        }
    }

    /**
     * Used to create the notification input for modify
     */
    private suspend fun createOrderNotificationInput(booking: BookingModel) =
        OrderNotificationInput(
                deliveryMethods = listOf(
                        OrderNotificationDeliveryMethodInput(
                                contacts = listOf(
                                        reservationUtils.getEmailAddress(
                                                booking = booking,
                                                authManager = authManager,
                                                userRepository = userRepository
                                        )
                                ).toOptional(),
                                deliveryMethod = OrderNotificationDeliveryMethodType.EMAIL.toOptional()
                        )
                ).toOptional(),
                sendEmailNotifications = reservationUtils.getEmailNotificationPreference(
                        isRedemption = booking.isBookingWithPoints(),
                        featureFlagRepository = featureFlagRepository
                ).toOptional(),
                sendSMSNotifications = false.toOptional(),
                type = OrderNotificationType.ECONFO.toOptional()
        )

    /**
     * Used to parse the item ID from the UpdateOrderLineItem mutation UXL response.
     */
    private fun AndroidUpdateOrderMutation.Order.getItemId(): String? = items?.firstOrNull()
            ?.id?.substringAfter(ITEM_ID_DELIMITER)
}
