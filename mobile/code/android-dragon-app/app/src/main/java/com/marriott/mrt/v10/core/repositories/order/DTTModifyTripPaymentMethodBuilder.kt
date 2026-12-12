package com.marriott.mrt.v10.core.repositories.order

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceOrder
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderPaymentMethodInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceUpdateOrderLineItemInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.networking.graphql_services.extensions.toApiError
import com.marriott.mrt.v10.core.networking.graphql_services.services.BookingGQLService
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationConfirmationModel
import com.marriott.mrt.v10.core.persistence.models.booking.RoomReservationMetadata
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to modify an existing trip's payment method without entering a cart flow (Non-Critical Modify)
 */
class DTTModifyTripPaymentMethodBuilder @Inject constructor(
    private val bookingGQLService: BookingGQLService
) {

    /**
     * Method to post modifying an existing booking's payment method
     * Note: Currently we do not allow modify payment method for multi-room bookings, so this will only
     *       be called during a single room booking scenario
     *
     * @param confirmationModel contains information about the confirmed reservation
     * @param propertyId property id
     * @param paymentTrackingId accertify id
     * @param deviceTrackingToken in auth transaction id
     * @param paymentMethods updated payment methods to use for the reservation
     */
    suspend fun build(
        confirmationModel: ReservationConfirmationModel,
        propertyId: String,
        paymentTrackingId: String,
        deviceTrackingToken: String?,
        paymentMethods: List<CommerceOrderPaymentMethodInput>,
    ): Either<ReservationConfirmationModel, ApiError> = withContext(Dispatchers.IO) {
        val confirmationNumber = confirmationModel.getPrimaryConfirmationNumberForModify()
        return@withContext when (
            val updateResponse = bookingGQLService.updateOrderLineItem(
                CommerceUpdateOrderLineItemInput(
                    orderRevisionNumber = confirmationModel.orderRevisionNumber.getOrDefault(),
                    orderId = confirmationNumber.toOptional(),
                    confirmationNumber = confirmationNumber.getOrDefault(),
                    reservationRevisionNumber = confirmationModel.roomReservationMetadata.firstOrNull()?.reservationRevisionNumber.getOrDefault(
                        1
                    ),
                    paymentTrackingId = paymentTrackingId.toOptional(),
                    deviceTrackingToken = deviceTrackingToken.toOptional(),
                    paymentMethods = paymentMethods.toOptional(),
                    propertyId = propertyId
                )
            )
        ) {
            is Either.Failure -> Either.Failure(updateResponse.reason.toApiError())
            is Either.Success -> {
                val gqlResponse =
                    updateResponse.value.response?.commerce?.order?.updateOrderLineItem
                val error = gqlResponse?.androidDttResponseStatus?.toApiError()
                if (error != null) {
                    Either.Failure(
                        reason = error
                    )
                } else {
                    gqlResponse?.androidCommerceOrder?.let { response ->
                        processMetaData(
                            response = response,
                            originalConfirmationNumber = confirmationModel.getPrimaryConfirmationNumber().getOrDefault(),
                            migratedConfirmationNumber = confirmationModel.getPrimaryMigratedConfirmationNumber()
                        )?.let {
                            Either.Success(
                                confirmationModel.copy(
                                    orderId = response.id,
                                    orderRevisionNumber = response.orderRevisionNumber,
                                    _roomReservationMetadata = it
                                )
                            )
                        } ?: Either.Failure(
                            ApiError("Missing reservation information in response body")
                        )
                    } ?: Either.Failure(
                        ApiError("Missing Order Information")
                    )
                }
            }
        }
    }

    /**
     * Helper function to process the order response for reservation meta data
     */
    private fun processMetaData(
        response: AndroidCommerceOrder,
        originalConfirmationNumber: String,
        migratedConfirmationNumber: String?
    ): List<RoomReservationMetadata>? =
        response.items?.mapNotNull { item ->
            val confirmationNumber = item?.basicInformation?.confirmationNumber
            val itemId = item?.id
            val reservationRevisionNumber = item?.reservationRevisionNumber

            if (confirmationNumber != null && itemId != null && reservationRevisionNumber != null) {
                /**
                 * [confirmationNumber] - will use the [originalConfirmationNumber] which was retrieved
                 * before the modify for all reservations made in ACRS it will be the same as confirmation
                 * id in response but for reservations made in MARSHA and migrated to ACRS it will be the
                 * old MARSHA confirmation number as the one coming back from the response will be new ACRS.
                 * Using both [confirmationNumber] & [migratedConfirmationNumber] are used from trips
                 * to ensure that the user still sees the confirmation number they are expecting.
                 */
                RoomReservationMetadata(
                    confirmationNumber = originalConfirmationNumber,
                    migratedConfirmationNumber = migratedConfirmationNumber,
                    itemId = itemId,
                    reservationRevisionNumber = reservationRevisionNumber
                )
            } else {
                return null
            }
        }
}
