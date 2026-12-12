package com.marriott.mrt.v10.core.repositories.order

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateOrderLineItemMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCreateOrderInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCreateOrderLineItemGroupInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCreateOrderLineItemInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderAgentInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderAgentType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderNotificationDeliveryMethodInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderNotificationDeliveryMethodLocaleInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderNotificationDeliveryMethodType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderNotificationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderPaymentMethodInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceUpdateOrderLineItemInput
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.networking.graphql_services.extensions.toApiError
import com.marriott.mrt.v10.core.networking.graphql_services.services.BookingGQLService
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationConfirmationModel
import com.marriott.mrt.v10.core.persistence.models.booking.RoomReservationMetadata
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.features.booking.common.ReservationUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject

/**
 * Builder to book the trip on the final step of the booking flow and to handle any force deduct
 * points operations
 */
class DTTBookTripsBuilder @Inject constructor(
        private val bookingGQLService: BookingGQLService,
        private val reservationUtils: ReservationUtils,
        private val userRepository: UserRepository,
        private val authManager: AuthManager,
        private val featureFlagRepository: FeatureFlagRepository
) {

    /**
     * Method to post booking a trip for the first time
     * @param booking - the booking model
     * @param cartId - id of the current cart
     * @param paymentMethod - payment method including the id and asPayment boolean
     * @param iataNumber - agent number (optional)
     * Note: hardcoded value for reservationRevisionNumber due to an initial booking always having a value of 1
     */
    suspend fun build(
            booking: BookingModel,
            paymentMethod: List<CommerceOrderPaymentMethodInput>,
            iataNumber: String?,
            cart: CartModel
    ): Either<ReservationConfirmationModel, ApiError> = when (
        val bookTripResponse = postBookTripGQL(
                paymentMethod,
                iataNumber,
                booking,
                cart
        )
    ) {
        is Either.Failure -> Either.Failure(bookTripResponse.reason.toApiError())
        is Either.Success -> {
            // TODO: APP-29176 Error Handling Verify No Other Actions Needed
            val gqlResponse = bookTripResponse.value.response?.commerce?.order?.createOrder
            val error = gqlResponse?.androidDttResponseStatus?.toApiError()
            if (error != null) {
                Either.Failure(
                        reason = error
                )
            } else if (gqlResponse?.androidCreateCommerceOrder?.androidCommerceOrder?.id == null) {
                Either.Failure(
                        reason = ApiError(message = "Missing Order Id")
                )
            } else {
                gqlResponse.androidCreateCommerceOrder.androidCommerceOrder?.let { response ->
                    val metaDataList = response.items?.mapNotNull { item ->
                        RoomReservationMetadata(
                            confirmationNumber = item?.basicInformation?.confirmationNumber.getOrDefault(),
                            migratedConfirmationNumber = null, //Only used for reservations migrated from MARSHA to ACRS and never returned on new reservations
                            itemId = item?.id.getOrDefault(),
                            reservationRevisionNumber = item?.reservationRevisionNumber.getOrDefault(1),
                            requestedBy = item?.requestedBy
                        )
                    }

                    Either.Success(
                            ReservationConfirmationModel(
                                    orderId = response.id,
                                    orderRevisionNumber = response.orderRevisionNumber,
                                    _roomReservationMetadata = metaDataList.orEmpty()
                            )
                    )
                } ?: Either.Failure(ApiError("Null order in response body for CreateOrder"))
            }
        }
    }

    /**
     * Method to make the api calls to force deduct points per room in the reservation
     * @param propertyId id of the property
     * @param confirmationModel the reservationConfirmationModel passed down from the VM
     */
    suspend fun forceDeductPointsForEachRoom(
        propertyId: String,
        confirmationModel: ReservationConfirmationModel
    ): Either<ReservationConfirmationModel, ApiError> = withContext(Dispatchers.IO) {
        val responses = confirmationModel.roomReservationMetadata.map { metaData ->
            async {
                updateOrderWithRetry(
                    propertyId = propertyId,
                    metaData = metaData,
                    confirmationModel = confirmationModel,
                    isRetry = false
                )
            }
        }.awaitAll()

        val successes = mutableListOf<RevisionNumbers>()
        val errors = mutableListOf<ApiError>()
        responses.forEach { response ->
            when (response) {
                is Either.Failure -> errors.add(response.reason.toApiError())
                is Either.Success -> {
                    val responseError = response.getErrorResponse()
                    if (responseError != null) {
                        errors.add(reservationUtils.toApiError(responseError))
                    } else {
                        val order = response.getCommerceOrder()
                        successes.add(
                            RevisionNumbers(
                                orderRevisionNumber = order?.orderRevisionNumber,
                                reservationRevisionNumber = order?.items?.firstOrNull()?.reservationRevisionNumber,
                                itemId = order?.items?.firstOrNull()?.cartLineItemId,
                                confirmationId = order?.items?.firstOrNull()?.basicInformation?.confirmationNumber,
                                orderId = order?.id
                            )
                        )
                    }
                }
            }
        }

        // if there is at least one success we want to update the confirmationModel
        if (successes.isNotEmpty()) {
            Either.Success(processForceDeductPointsSuccessResponses(successes, confirmationModel))
        } else {
            // if success is empty then errors cannot be empty or null (null check here to be safe)
            Either.Failure(
                errors.firstOrNull() ?: ApiError(
                    "DTTBookTripsBuilder: No successes nor failures were returned from the Api"
                )
            )
        }
    }

    /**
     * Method to make the api call to force deduct points for the given room. Will retry once if call
     * fails, then returns the failure if it happens again.
     *
     * @param propertyId id of the property
     * @param metaData meta data related to the room
     * @param confirmationModel the reservationConfirmationModel passed down from the VM
     * @param isRetry if this is the retry attempt for this room
     */
    private suspend fun updateOrderWithRetry(
        propertyId: String,
        metaData: RoomReservationMetadata,
        confirmationModel: ReservationConfirmationModel,
        isRetry: Boolean = false
    ): Either<GQLResponse<AndroidUpdateOrderLineItemMutation.Data>, GQLError> {
        val updateOrderLineItemInput = CommerceUpdateOrderLineItemInput(
            confirmationNumber = metaData.confirmationNumber,
            orderRevisionNumber = confirmationModel.orderRevisionNumber.getOrDefault(),
            reservationRevisionNumber = metaData.reservationRevisionNumber,
            orderId = confirmationModel.orderId.toOptional(),
            isDeductPoints = true.toOptional(),
            propertyId = propertyId
        )

        val response = bookingGQLService.updateOrderLineItem(
            input = updateOrderLineItemInput
        )

        return if ((response is Either.Failure || response.getErrorResponse() != null) && !isRetry) {
            // Retry just once, if it fails again return the failure
            val retryResponse = updateOrderWithRetry(
                propertyId = propertyId,
                metaData = metaData,
                confirmationModel = confirmationModel,
                isRetry = true
            )
            if (retryResponse is Either.Failure || retryResponse.getErrorResponse() != null) {
                CrashReporter.logWarning(
                    title = "UpdateOrderLineItem ForceDeductPoints Failure",
                    message = "Failed to force deduct points from reservation ${metaData.confirmationNumber}, itemId ${metaData.itemId}",
                    properties = mapOf(
                        "ConfirmationNumber" to metaData.confirmationNumber,
                        "ItemId" to metaData.itemId,
                        "PropertyId" to propertyId,
                        "OrderRevisionNumber" to confirmationModel.orderRevisionNumber.getOrDefault(),
                        "ReservationRevisionNumber" to metaData.reservationRevisionNumber
                    )
                )
            }
            retryResponse
        } else {
            response
        }
    }

    /**
     * Booking Trip Response function using GraphQL
     * includes coverage for Multi-Room Booking by mapping over the cartLineItemIds
     */
    private suspend fun postBookTripGQL(
            paymentMethod: List<CommerceOrderPaymentMethodInput>,
            iataNumber: String?,
            booking: BookingModel,
            cart: CartModel
    ): Either<GQLResponse<AndroidCreateOrderMutation.Data>, GQLError> {
        val isDeductPoints = booking.isBookingWithPoints()
        val guestId: String? =
                booking.reservation.guestsId // TODO: APP-37037 check if needs to be not null
        val cartLineItemIds = cart.lineItemIds
        val cartLineItemGroupId = cart.lineItemGroupId
        val appliedCertificates = booking.reservation.appliedCertificates.map { it.certificateNumber.toString() }

        val agent = iataNumber
            ?.takeIf { it.isNotBlank() }
            ?.let { CommerceOrderAgentInput(id = it, type = CommerceOrderAgentType.IATA) }

        val cartLineItems: List<CommerceCreateOrderLineItemInput> =
                cartLineItemIds.map { cartLineItemId ->
                    CommerceCreateOrderLineItemInput(
                            paymentMethods = paymentMethod,
                            guestsIds = guestId?.let { listOf(guestId) }.toOptional(),
                            isAcceptedTermsAndConditions = true.toOptional(),
                            cartLineItemId = cartLineItemId,
                            certificateIds = appliedCertificates.toOptional(), //TODO: APP-41395 Remove when eAPI is retired
                    )
                }

        val cartLineItemGroup = CommerceCreateOrderLineItemGroupInput(
                isDeductPoints = isDeductPoints.toOptional(),
                cartLineItems = cartLineItems,
                cartLineItemGroupId = cartLineItemGroupId.toOptional()
        )

        val userEmailAddress = reservationUtils.getEmailAddress(
                booking = booking,
                authManager = authManager,
                userRepository = userRepository
        )
        val shouldSendEmailNotification = reservationUtils.getEmailNotificationPreference(
                isRedemption = booking.isBookingWithPoints(),
                featureFlagRepository = featureFlagRepository
        )

        val deliveryMethodInput = CommerceOrderNotificationDeliveryMethodInput(
                deliveryMethod = CommerceOrderNotificationDeliveryMethodType.EMAIL.toOptional(),
                locale = CommerceOrderNotificationDeliveryMethodLocaleInput(
                        countryCode = booking.reservation.temporaryGuestInfo?.countryCode.toOptional(),
                        languageCode = Locale.getDefault().language
                ).toOptional(),
                recipients = listOf(userEmailAddress).toOptional()
        )

        // update notifications
        val notificationInput = CommerceOrderNotificationInput(
                sendEmailNotifications = shouldSendEmailNotification.toOptional(),
                deliveryMethods = listOf(deliveryMethodInput).toOptional()
        )

        val createOrderInput = CommerceCreateOrderInput(
                cartId = cart.id,
                paymentTrackingId = booking.reservation.accertifyTransactionId.orEmpty(),
                deviceTrackingToken = booking.reservation.inAuthTransactionId.toOptional(),
                agent = agent.toOptional(),
                cartLineItemGroups = listOf(cartLineItemGroup),
                notifications = notificationInput.toOptional()
        )

        return bookingGQLService.createOrder(
                input = createOrderInput
        )
    }

    /**
     * Method to take all of the success responses and update the confirmationModel with their appropriate
     * reservationRevisionNumbers and orderRevisionNumber
     * @param updates success responses mapped as RevisionNumbers
     * @param confirmationModel the current reservationConfirmationModel passed down from the VM
     */
    private fun processForceDeductPointsSuccessResponses(
            updates: List<RevisionNumbers>,
            confirmationModel: ReservationConfirmationModel
    ): ReservationConfirmationModel {
        val currentMetaData = confirmationModel.roomReservationMetadata
        val updatedMetaData = currentMetaData.map { metaData ->
            // find the matching room based on itemId and update its revision number
            updates.find { it.itemId == metaData.itemId }?.let { matchingMetaData ->
                metaData.copy(
                        confirmationNumber = matchingMetaData.confirmationId.orEmpty(),
                        reservationRevisionNumber = matchingMetaData.reservationRevisionNumber.getOrDefault(
                                1
                        )
                )
            }
                    ?: metaData // if we didn't find a matching item id it means at least one of the update calls failed, keep using the current meta data
        }

        // grab all the order revision numbers to compare, we only need the highest one
        val orderRevisionNumbers = updates.mapNotNull { it.orderRevisionNumber }

        // update the confirmation model with the highest orderRevisionNumber and the updatedMetaData orderId will be same for all lines
        return confirmationModel.copy(
                orderId = updates.firstOrNull()?.orderId,
                orderRevisionNumber = orderRevisionNumbers.max(),
                _roomReservationMetadata = updatedMetaData
        )
    }

    /**
     * Helper functions to hide some of the gql structure
     */
    private fun Either<GQLResponse<AndroidUpdateOrderLineItemMutation.Data>, GQLError>.getCommerceOrder() =
            (this as? Either.Success)?.value?.response?.commerce?.order?.updateOrderLineItem?.androidCommerceOrder

    private fun Either<GQLResponse<AndroidUpdateOrderLineItemMutation.Data>, GQLError>.getErrorResponse() =
            (this as? Either.Success)?.value?.response?.commerce?.order?.updateOrderLineItem?.androidDttResponseStatus
}

/**
 * Data class used as the return object for updateOrderLineItem calls
 */
data class RevisionNumbers(
        val orderId: String?,
        val orderRevisionNumber: Int?,
        val confirmationId: String?,
        val reservationRevisionNumber: Int?,
        val itemId: String?
)
