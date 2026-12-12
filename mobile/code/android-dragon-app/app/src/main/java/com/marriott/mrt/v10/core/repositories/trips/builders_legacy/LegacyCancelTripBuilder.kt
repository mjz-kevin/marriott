package com.marriott.mrt.v10.core.repositories.trips.builders_legacy

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCancelOrderMutation
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import com.marriott.mrt.core.extensions.isGreaterThan
import com.marriott.mrt.core.util.Convert
import com.marriott.mrt.v10.core.networking.HttpResponseStatus.isHttpStatusCodeSuccess
import com.marriott.mrt.v10.core.networking.graphql_services.services_legacy.TripsLegacyService
import com.marriott.mrt.v10.core.persistence.models.booking.cancel.CancelOrderCost
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.features.booking.common.ReservationUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

@Deprecated("Use the CancelTripBuilder outside of the builders_legacy package")
class LegacyCancelTripBuilder @Inject constructor(
        private val tripsLegacyService: TripsLegacyService,
        private val legacyAddOrderToProfileBuilder: LegacyAddOrderToProfileBuilder,
        private val featureFlagRepository: FeatureFlagRepository,
        private val reservationUtils: ReservationUtils
) {
    /**
     * This function is used to fetch cancellation fee while cancellation of Trip.
     *
     * @param confirmationNumber -confirmation number received from marsha when reservation was successful.
     * @param itemId - Encoded confirmation number.
     * @param emailAddress -User email address where cancellation confirmation email will be sent.
     * @param requestedBy - Id which we received from AndroidGetOrderRequestedByQuery API
     * @param isRedemption - Used to determine if this was for a redemption booking
     */
    suspend fun submitCancelTripRequest(
            confirmationNumber: String,
            itemId: String,
            emailAddress: String,
            requestedBy: String? = null,
            isRedemption: Boolean
    ): Either<CancelOrderCost?, ApiError> = withContext(Dispatchers.IO) {
        when (
            val data = tripsLegacyService.cancelOrder(
                    confirmationNumber = confirmationNumber,
                    itemId = itemId,
                    emailAddress = emailAddress,
                    requestedBy = requestedBy,
                    shouldSendEmailNotification = reservationUtils.getEmailNotificationPreference(
                            isRedemption = isRedemption,
                            featureFlagRepository = featureFlagRepository
                    )
            )
        ) {
            is Either.Success -> {
                val responseStatus = data.value.response?.cancelOrderLineItem?.onCancelOrderLineItemConfirmationRequiredResponse?.status?.firstOrNull()?.responseStatus
                if (responseStatus != null && !responseStatus.httpStatus.isHttpStatusCodeSuccess()) {
                    Either.Failure(
                            ApiError(
                                    message = responseStatus.messages?.firstOrNull()?.dev?.responseMessage?.message,
                                    code = responseStatus.code,
                                    httpStatus = responseStatus.httpStatus
                            )
                    )
                } else {
                    val cost = data.value.response?.cancelOrderLineItem?.onCancelOrderLineItemConfirmationRequiredResponse?.cost
                    Either.Success(
                            CancelOrderCost(
                                    amount = cost?.fee,
                                    currency = cost?.currency,
                                    decimal = cost?.amountFields?.origin?.currencyFields?.valueDecimalPoint
                            )

                    )
                }
            }

            is Either.Failure -> Either.Failure(data.reason.toApiError())
        }
    }

    /**
     * This function is used to perform cancellation of Trip for Signed Out State.We have to get the
     * RequestedBy Id using AndroidGetOrderRequestedByQuery API and pass it to the body of
     * AndroidCancelOrderMutation API.
     *
     * @param firstName - first name of the user
     * @param lastName - last name of the user
     * @param checkInDate - date when the reservation starts/ check in date
     * @param confirmationNumber - confirmation number received from marsha when reservation was successful.
     * @param itemId - Encoded confirmation number.
     * @param emailAddress - User email address where cancellation confirmation email will be sent.
     * @param isRedemption - Used to determine if this is for a redemption booking
     */
    suspend fun submitCancelTripRequestForSignedOutState(
            firstName: String,
            lastName: String,
            checkInDate: String,
            confirmationNumber: String,
            itemId: String,
            emailAddress: String,
            isRedemption: Boolean
    ) = withContext(Dispatchers.IO) {
        val getOrderRequestedByIdResponse = legacyAddOrderToProfileBuilder.buildRequestBy(
                firstName,
                lastName,
                confirmationNumber,
                checkInDate
        ).mapToLoadingState()
        if (getOrderRequestedByIdResponse.isSuccess) {
            return@withContext submitCancelTripRequest(
                    confirmationNumber = confirmationNumber,
                    itemId = itemId,
                    emailAddress = emailAddress,
                    requestedBy = getOrderRequestedByIdResponse.value().orEmpty(),
                    isRedemption = isRedemption
            )
        } else {
            return@withContext Either.Failure(
                    ApiError("Null response body for GetOrderRequestedById")
            )
        }
    }

    /**
     * This function is used to perform cancellation of Trip.
     *
     * @param confirmationNumber - confirmation number received from marsha when reservation was successful.
     * @param itemId - Encoded confirmation number.
     * @param emailAddress - User email address where cancellation confirmation email will be sent.
     * @param requestedBy - Id which we received from AndroidGetOrderRequestedByQuery API
     * @param isRedemption - determines if this is for a redemption booking
     */
    suspend fun submitCancelConfirmationTripRequest(
            confirmationNumber: String,
            itemId: String,
            emailAddress: String,
            requestedBy: String? = null,
            isRedemption: Boolean
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        when (
            val data = tripsLegacyService.confirmCancelOrder(
                    confirmationNumber = confirmationNumber,
                    itemId = itemId,
                    emailAddress = emailAddress,
                    requestedBy = requestedBy,
                    shouldSendEmailNotification = reservationUtils.getEmailNotificationPreference(
                            isRedemption = isRedemption,
                            featureFlagRepository = featureFlagRepository
                    )
            )
        ) {
            is Either.Success -> {
                val responseStatus = data.value.response?.confirmCancelOrderLineItem?.status?.firstOrNull()?.responseStatus
                if (responseStatus?.httpStatus.isHttpStatusCodeSuccess()) {
                    Either.Success(Unit)
                } else {
                    Either.Failure(
                            ApiError(
                                    responseStatus?.messages?.firstOrNull()?.user?.responseMessage?.message.orEmpty()
                            )
                    )
                }
            }

            is Either.Failure -> Either.Failure(data.reason.toApiError())
        }
    }

    /**
     * This function is used to perform cancellation of Trip for Signed Out State.We have to get the
     * RequestedBy Id using AndroidGetOrderRequestedByQuery API and pass it to the body of
     * AndroidConfirmCancelOrderMutation API.
     *
     * @param firstName - first name of the user
     * @param lastName - last name of the user
     * @param checkInDate - date when the reservation starts/ check in date
     * @param confirmationNumber - confirmation number received from marsha when reservation was successful.
     * @param itemId - Encoded confirmation number.
     * @param emailAddress - User email address where cancellation confirmation email will be sent.
     * @param isRedemption - Boolean to determine if this is a redemption booking
     */
    suspend fun submitCancelConfirmationTripRequestForSignedOutState(
            firstName: String,
            lastName: String,
            checkInDate: String,
            confirmationNumber: String,
            itemId: String,
            emailAddress: String,
            isRedemption: Boolean
    ) = withContext(Dispatchers.IO) {
        val getOrderRequestedByIdResponse = legacyAddOrderToProfileBuilder.buildRequestBy(
                firstName,
                lastName,
                confirmationNumber,
                checkInDate
        ).mapToLoadingState()
        if (getOrderRequestedByIdResponse.isSuccess) {
            return@withContext submitCancelConfirmationTripRequest(
                    confirmationNumber = confirmationNumber,
                    itemId = itemId,
                    emailAddress = emailAddress,
                    requestedBy = getOrderRequestedByIdResponse.value().orEmpty(),
                    isRedemption = isRedemption
            )
        } else {
            return@withContext Either.Failure(
                    ApiError("Null response body for GetOrderRequestedById")
            )
        }
    }
}

/**
 * Determines if this cancel order cost has a fee.
 */
val AndroidCancelOrderMutation.Cost.hasFee: Boolean
    get() {
        return amountFields.origin?.currencyFields?.value?.isGreaterThan(0) == true
    }

/**
 * Returns the fee of this cancel order result.
 */
val AndroidCancelOrderMutation.Cost.fee: Double
    get() {
        val originCost = amountFields.origin
        return if (hasFee && originCost != null) {
            Convert.formatToDecimalPlaces(
                    originCost.currencyFields.value.toDouble(),
                    originCost.currencyFields.valueDecimalPoint
            )
        } else {
            0.0
        }
    }

/**
 * Returns the currency of this cancel order result.
 */
val AndroidCancelOrderMutation.Cost.currency: String
    get() {
        return amountFields.origin?.currencyFields?.currency.orEmpty()
    }
