package com.marriott.mrt.v10.core.repositories.booking.cancel

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCancelOrderLineItemMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCancelOrderCancellationRequestedByInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCancelOrderItemInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderNotificationDeliveryMethodInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderNotificationDeliveryMethodType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderNotificationInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.isGreaterThan
import com.marriott.mrt.core.util.Convert
import com.marriott.mrt.v10.core.networking.graphql_services.services.BookingGQLService
import com.marriott.mrt.v10.core.persistence.models.booking.cancel.CancelOrderCost
import com.marriott.mrt.v10.core.persistence.models.booking.cancel.DTTCancelTripParams
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.features.booking.common.ReservationUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder for all functions used in a cancel reservation flow, using DTT endpoint
 */
class CancelTripBuilder @Inject constructor(
        private val bookingGQLService: BookingGQLService,
        private val reservationUtils: ReservationUtils,
        private val featureFlagRepository: FeatureFlagRepository
) {
    /**
     * This function is used to fetch the cancellation fee while cancelling a line item (room) in
     * a single or multi room trip, or if there isn't one, automatically cancels the line item
     *
     * @param confirmationNumber -confirmation number received from marsha when reservation was successful.
     * @param params - parameters for DTT Cancel like orderId, email, first name, etc.
     */
    suspend fun submitCancelOrderLineItemRequest(
            confirmationNumber: String,
            params: DTTCancelTripParams
    ): Either<CancelOrderCost?, ApiError> = withContext(Dispatchers.IO) {
        when (
            val data = bookingGQLService.cancelOrderLineItem(
                    CommerceCancelOrderItemInput(
                            //TODO: APP-41395 Passing orderId in to support cutover, should be removed when eAPI is retired
                            orderId = params.confirmationNumber.toOptional(),
                            confirmationNumber = confirmationNumber,
                            notifications = createCommerceOrderNotificationInput(
                                    emailAddress = params.emailAddress,
                                    isEmailFlagOn = reservationUtils.getEmailNotificationPreference(
                                            isRedemption = params.isRedemption,
                                            featureFlagRepository = featureFlagRepository
                                    )
                            ).toOptional(),
                            requester = createCommerceCancellationRequestedBy(
                                    params.firstName,
                                    params.lastName
                            ),
                            requestedBy = params.requestedBy.toOptional()
                    ),
                    params.uxlMigrationStatusHeader
            )
        ) {
            is Either.Success -> {
                val responseError =
                        data.value.response?.commerce?.order?.cancelOrderLineItem?.androidDttResponseStatus
                val responseConfirmationRequired =
                        data.value.response?.commerce?.order?.cancelOrderLineItem?.onCommerceCancelOrderItemConfirmationRequiredResponse

                if (responseError != null) {
                    Either.Failure(reservationUtils.toApiError(responseError))
                } else if (responseConfirmationRequired != null) {
                    Either.Success(
                            CancelOrderCost(
                                    amount = responseConfirmationRequired.item?.cost?.fee,
                                    currency = responseConfirmationRequired.item?.cost?.androidDttMonetaryAmount?.currency,
                                    decimal = responseConfirmationRequired.item?.cost?.androidDttMonetaryAmount?.decimalPoint
                            )
                    )
                } else {
                    // if there was no error or fee, then the reservation will have been successfully canceled,
                    // so return a success with no value
                    Either.Success(null)
                }
            }

            is Either.Failure -> Either.Failure(data.reason.toApiError())
        }
    }

    /**
     * This function is used to perform cancellation of a line item (room) in a single or multi room Trip when
     * the [submitCancelOrderLineItemRequest] returned a cancellation fee and the user has confirmed their cancellation
     *
     * @param confirmationNumber - confirmation number received from marsha when reservation was successful.
     * @param params - parameters for DTT Cancel like orderId, email, first name, etc.
     */
    suspend fun submitConfirmCancelOrderLineItemRequest(
            confirmationNumber: String,
            params: DTTCancelTripParams
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        when (
            val data = bookingGQLService.confirmCancelOrderLineItem(
                    CommerceCancelOrderItemInput(
                            //TODO: APP-41395 Passing orderId in to support cutover, should be removed when eAPI is retired
                            orderId = params.confirmationNumber.toOptional(),
                            confirmationNumber = confirmationNumber,
                            notifications = createCommerceOrderNotificationInput(
                                    emailAddress = params.emailAddress,
                                    isEmailFlagOn = reservationUtils.getEmailNotificationPreference(
                                            isRedemption = params.isRedemption,
                                            featureFlagRepository = featureFlagRepository
                                    )
                            ).toOptional(),
                            requester = createCommerceCancellationRequestedBy(
                                    params.firstName,
                                    params.lastName
                            ),
                            requestedBy = params.requestedBy.toOptional()
                    ),
                    params.uxlMigrationStatusHeader
            )
        ) {
            is Either.Success -> {
                val responseError =
                        data.value.response?.commerce?.order?.confirmCancelOrderLineItem?.androidDttResponseStatus
                if (responseError != null) {
                    Either.Failure(reservationUtils.toApiError(responseError))
                } else {
                    Either.Success(Unit)
                }
            }

            is Either.Failure -> Either.Failure(data.reason.toApiError())
        }
    }

    /**
     * Creates a [CommerceOrderNotificationInput] to be used for the various Cancel UXL calls
     */
    private fun createCommerceOrderNotificationInput(emailAddress: String, isEmailFlagOn: Boolean) =
            CommerceOrderNotificationInput(
                    deliveryMethods = listOf(
                            CommerceOrderNotificationDeliveryMethodInput(
                                    recipients = listOf(emailAddress).toOptional(),
                                    deliveryMethod = CommerceOrderNotificationDeliveryMethodType.EMAIL.toOptional()
                            )
                    ).toOptional(),
                    sendEmailNotifications = isEmailFlagOn.toOptional(),
                    sendSMSNotifications = false.toOptional()
            )

    /**
     * Creates a [CommerceCancelOrderCancellationRequestedByInput] to be used for the various Cancel UXL calls
     */
    private fun createCommerceCancellationRequestedBy(givenName: String, surname: String?) =
            CommerceCancelOrderCancellationRequestedByInput(
                    givenName = givenName,
                    surname = surname.toOptional()
            )
}

/**
 * Determines if this cancel order line item cost has a fee.
 */
private val AndroidCancelOrderLineItemMutation.Cost.hasFee: Boolean
    get() {
        // string conversion here is necessary because the return type is BigInt
        return androidDttMonetaryAmount.amount.toString().toDouble().isGreaterThan(0.0) == true
    }

/**
 * Returns the fee of this cancel order line item result.
 */
private val AndroidCancelOrderLineItemMutation.Cost.fee: Double
    get() {
        return if (hasFee) {
            Convert.formatToDecimalPlaces(
                    androidDttMonetaryAmount.amount.toString().toDouble(),
                    androidDttMonetaryAmount.decimalPoint
            )
        } else {
            0.0
        }
    }

/**
 * Used to store the fee information for cancelling a reservation
 *
 * @param amount Value of the fee
 * @param currency Currency for the value
 * @param decimal Number of decimal points to apply to the amount
 */
data class CancelOrderCost(
        val amount: Double?,
        val currency: String?,
        val decimal: Int?
) {
    fun hasFee() = amount.isGreaterThan(0.0) == true
}

/**
 * This data class contains all of the necessary data to perform a cancel request using the
 * new DTT UXL mutations
 *
 * @param confirmationNumber - confirmation number received from marsha when reservation was successful.
 * @param checkInDate - date of check in
 * @param itemId - Encoded confirmation number.
 * @param firstName - first name of user
 * @param lastName - last name of user
 * @param emailAddress - User email address where cancellation confirmation email will be sent.
 * @param isMultiRoomBooking - whether the reservation is a multi-room redemption booking
 * @param tripIds - the list of tripIds in a multi-room booking
 * @param propertyId - id of the property of the reservation
 * @param orderId - id for the entire reservation/order
 * @param uxlMigrationStatusHeader - status header used for DTT
 * @param requestedBy who requested cancel trip
 */
data class DTTCancelTripParams(
    val confirmationNumber: String,
    val migratedTripIdByTripId: Map<String, String>,
    val checkInDate: String,
    val itemId: String,
    val firstName: String,
    val lastName: String,
    val emailAddress: String,
    val isMultiRoomBooking: Boolean,
    val isRedemption: Boolean,
    val tripIds: Set<String>,
    val propertyId: String,
    val orderId: String,
    val uxlMigrationStatusHeader: String?,
    val requestedBy: String?
)
