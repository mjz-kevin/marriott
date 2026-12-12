package com.marriott.mrt.v10.core.repositories.order

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceOrder
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderNotificationDeliveryMethodInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderNotificationDeliveryMethodType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderNotificationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderPaymentMethodInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceUpdateOrderLineItemInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.networking.graphql_services.extensions.toApiError
import com.marriott.mrt.v10.core.networking.graphql_services.services.BookingGQLService
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationConfirmationModel
import com.marriott.mrt.v10.core.persistence.models.booking.RoomReservationMetadata
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.features.booking.common.ReservationUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to modify an existing trip using Carts and Order (Critical Modify)
 */
class DTTModifyTripsBuilder @Inject constructor(
    private val bookingGQLService: BookingGQLService,
    private val reservationUtils: ReservationUtils,
    private val authManager: AuthManager,
    private val userRepository: UserRepository,
    private val featureFlagRepository: FeatureFlagRepository
) {

    /**
     * Method to modify an existing booking using CommerceOrderPaymentMethodInput
     * Note: Currently we do not allow modification for multi-room bookings, so this will only
     *       be called during a single room booking scenario
     *
     * @param cartId new cart id
     * @param booking booking model with updated reservation
     * @param paymentMethods updated payment methods to use for the reservation this is null if 1 time payment and no change
     * @param gmtOffset time offset
     * @param confirmationModel contains information about the confirmed reservation
     * @param propertyId property id
     */
    suspend fun build(
        cartId: String,
        booking: BookingModel,
        paymentMethods: List<CommerceOrderPaymentMethodInput>?,
        gmtOffset: String?,
        confirmationModel: ReservationConfirmationModel,
        propertyId: String
    ): Either<ReservationConfirmationModel, ApiError> = withContext(Dispatchers.IO) {
        return@withContext when (
            val updateResponse = bookingGQLService.updateOrderLineItem(
                CommerceUpdateOrderLineItemInput(
                    orderId = confirmationModel.getPrimaryConfirmationNumberForModify().toOptional(),
                    orderRevisionNumber = confirmationModel.orderRevisionNumber.getOrDefault(),
                    confirmationNumber = confirmationModel.getPrimaryConfirmationNumberForModify()
                        .getOrDefault(),
                    reservationRevisionNumber = confirmationModel.roomReservationMetadata.firstOrNull()?.reservationRevisionNumber.getOrDefault(
                        1
                    ),
                    paymentTrackingId = booking.reservation.accertifyTransactionId.orEmpty()
                        .toOptional(),
                    deviceTrackingToken = booking.reservation.inAuthTransactionId.toOptional(),
                    paymentMethods = paymentMethods.toOptional(),
                    propertyId = propertyId,
                    cartId = cartId.toOptional(),
                    gmtOffset = gmtOffset.toOptional(),
                    isAcceptedTermsAndConditions = true.toOptional(),
                    isDeductPoints = booking.isBookingWithPoints().toOptional(),
                    notifications = createCommerceNotificationInput(booking).toOptional()
                )
            )
        ) {
            is Either.Failure -> Either.Failure(updateResponse.reason.toApiError())
            is Either.Success -> {
                val gqlResponse =
                    updateResponse.value.response?.commerce?.order?.updateOrderLineItem
                val error = gqlResponse?.androidDttResponseStatus?.toApiError()
                if (error != null) {
                    Either.Failure(reason = ApiError(message = "There is an error updating your order."))
                } else {
                    processOrderResponse(gqlResponse?.androidCommerceOrder, confirmationModel)
                }
            }
        }
    }

    /**
     * Creates the notification input for modify
     */
    private suspend fun createCommerceNotificationInput(
        booking: BookingModel
    ): CommerceOrderNotificationInput = CommerceOrderNotificationInput(
        deliveryMethods = listOf(
            CommerceOrderNotificationDeliveryMethodInput(
                recipients = listOf(
                    reservationUtils.getEmailAddress(
                        booking = booking,
                        authManager = authManager,
                        userRepository = userRepository
                    )
                ).toOptional(),
                deliveryMethod = CommerceOrderNotificationDeliveryMethodType.EMAIL.toOptional()
            )
        ).toOptional(),
        sendEmailNotifications = reservationUtils.getEmailNotificationPreference(
            isRedemption = booking.isBookingWithPoints(),
            featureFlagRepository = featureFlagRepository
        ).toOptional(),
        sendSMSNotifications = false.toOptional()
    )

    /**
     * Helper function to process the response of the androidCommerceOrder.
     * Includes error handling for the confirmation model room reservation metadata.
     */
    private fun processOrderResponse(
        response: AndroidCommerceOrder?,
        confirmationModel: ReservationConfirmationModel
    ): Either<ReservationConfirmationModel, ApiError> {
        return if (response == null) {
            Either.Failure(
                reason = ApiError(message = "Null order in response body for UpdateOrderLineItem")
            )
        } else {
            val metaDataList = response.items.orEmpty().mapNotNull { item ->
                val confirmationNumber = item?.basicInformation?.confirmationNumber
                val itemId = item?.id.orEmpty()
                val reservationRevisionNumber = item?.reservationRevisionNumber

                // Should never happen, failsafe only
                if (confirmationNumber.isNullOrBlank() || reservationRevisionNumber == null) {
                    return Either.Failure(
                        reason = ApiError(
                            message = "ConfirmationNumber or ReservationRevisionNumber missing"
                        )
                    )
                }

                /**
                 * [confirmationNumber] - will use the [originalConfirmationNumber] which was retrieved
                 * before the modify for all reservations made in ACRS it will be the same as confirmation
                 * id in response but for reservations made in MARSHA and migrated to ACRS it will be the
                 * old MARSHA confirmation number as the one coming back from the response will be new ACRS.
                 * Using both [confirmationNumber] & [migratedConfirmationNumber] are used from trips
                 * to ensure that the user still sees the confirmation number they are expecting.
                 */
                RoomReservationMetadata(
                    confirmationNumber = confirmationModel.getPrimaryConfirmationNumber().getOrDefault(),
                    migratedConfirmationNumber = confirmationModel.getPrimaryMigratedConfirmationNumber(),
                    itemId = itemId,
                    reservationRevisionNumber = reservationRevisionNumber.getOrDefault()
                )
            }

            // checks if the above mapping had skipped items
            if (metaDataList.size != response.items.orEmpty().size) {
                Either.Failure(
                    reason = ApiError(message = "Invalid reservation item(s) in response")
                )
            } else {
                Either.Success(
                    confirmationModel.copy(
                        orderId = response.id,
                        orderRevisionNumber = response.orderRevisionNumber,
                        _roomReservationMetadata = metaDataList
                    )
                )
            }
        }
    }
}
