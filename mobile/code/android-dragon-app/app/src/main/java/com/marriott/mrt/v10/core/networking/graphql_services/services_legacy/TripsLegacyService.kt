package com.marriott.mrt.v10.core.networking.graphql_services.services_legacy

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAddOrderToProfileMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCancelAwardOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCancelOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCheckInCheckOutConfirmationMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidConfirmCancelOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateAwardOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateOrderServiceRequestsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidFindMyReservationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGetOrderRequestedByQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGuestServicesAndServiceRequestsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidNUAAwardRequestsAndRoomTypesQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidRoomTypeDetailsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidTripDetailsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidTripsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.AddOrderToProfileInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.AwardCategoryType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CancelOrderLineItemAwardRequestsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CancelOrderLineItemInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CheckInOutOrderLineItemInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ConfirmCancelOrderLineItemInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderByOrderIdInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderLineItemAwardRequestsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderLineItemAwardRequestsRoomTypeInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderLineItemTermsAndConditionsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderNotificationDeliveryMethodInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderNotificationDeliveryMethodType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderNotificationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderNotificationType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderServiceRequestDetailInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderServiceRequestsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderStatus
import com.marriott.mrt.bonvoy_api.gql.GQLEndpoint
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import javax.inject.Inject
import javax.inject.Named

/**
 * Class containing the legacy GQL calls for trips
 * The non-legacy counterparts to each call will be in [TripsService]
 */
class TripsLegacyService @Inject constructor(
        @Named(NetworkEndpointModule.MARRIOTT_ENDPOINT) private val marriottEndPoint: GQLEndpoint,
) {

    @Deprecated("Use fetchTrips inside TripsService to fetch trips with DTT")
    suspend fun fetchTrips(
            customerId: String,
            status: OrderStatus,
            limit: Int,
            offset: Int = 0
    ): Either<GQLResponse<AndroidTripsQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidTripsQuery(
                            customerId = customerId,
                            status = status.toOptional(),
                            limit = limit.toOptional(),
                            offset = offset.toOptional()
                    )
            )

    @Deprecated("Use fetchTripDetails inside TripsService to fetch tripDetails with DTT")
    suspend fun fetchTripDetails(
            confirmationNumber: String,
            deviceId: String
    ): Either<GQLResponse<AndroidTripDetailsQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidTripDetailsQuery(
                            orderId = confirmationNumber,
                            deviceId = deviceId.toOptional()
                    )
            )

    @Deprecated("Use createDigitalCheckIn inside TripsService to perform check in with DTT")
    suspend fun performCheckIn(params: CheckInOutOrderLineItemInput):
            Either<GQLResponse<AndroidCheckInCheckOutConfirmationMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    AndroidCheckInCheckOutConfirmationMutation(params)
            )

    @Deprecated("Use createDigitalCheckOut inside TripsService to perform checkout with DTT")
    suspend fun performCheckout(params: CheckInOutOrderLineItemInput):
            Either<GQLResponse<AndroidCheckInCheckOutConfirmationMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    AndroidCheckInCheckOutConfirmationMutation(params)
            )

    @Deprecated(
            "Use createServiceRequests inside TripsService to create a batch of service requests with DTT"
    )
    suspend fun createOrderServiceRequests(
            orderId: String,
            orderServiceRequestDetailInputList: List<OrderServiceRequestDetailInput>,
    ): Either<GQLResponse<AndroidCreateOrderServiceRequestsMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    AndroidCreateOrderServiceRequestsMutation(
                            payload = OrderServiceRequestsInput(
                                    orderId = orderId,
                                    serviceRequests = orderServiceRequestDetailInputList.toOptional()
                            )
                    )
            )

    @Deprecated(
            "Use createDigitalKey inside TripsService to perform an in-stay mobile key request with DTT"
    )
    suspend fun performAcceptMobileKeyTC(
            tripOrderId: String,
            tripItemId: String,
            deviceId: String,
            termsAndConditions: OrderLineItemTermsAndConditionsInput
    ): Either<
            GQLResponse<AndroidCheckInCheckOutConfirmationMutation.Data>,
            GQLError
            > = marriottEndPoint.mutate(
            AndroidCheckInCheckOutConfirmationMutation(
                    CheckInOutOrderLineItemInput(
                            orderId = tripOrderId, // "ex 72194976", Required
                            lineItemId = tripItemId, // "ex NzIxOTQ5NzZfaXRlbQ==", Required
                            deviceId = deviceId.toOptional(),
                            acceptedTermsAndConditions = termsAndConditions.toOptional() // InStayMobileKey
                    )
            )
    )

    suspend fun fetchGuestServicesAndServiceRequests(
            confirmationNumber: String
    ): Either<GQLResponse<AndroidGuestServicesAndServiceRequestsQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidGuestServicesAndServiceRequestsQuery(
                            orderId = confirmationNumber
                    )
            )

    /**
     * Fetches Reservation details when provided with four factor input values such as
     * @param firstName - first name of the user
     * @param lastName - last name of the user
     * @param confirmationNumber - confirmation number received from marsha when reservation was successful
     * @param checkInDate - date when the reservation starts/ check in date
     */
    suspend fun findReservation(
            firstName: String,
            lastName: String,
            confirmationNumber: String,
            checkInDate: String
    ): Either<GQLResponse<AndroidFindMyReservationQuery.Data>, GQLError> {
        val input = OrderByOrderIdInput(
                firstName = firstName,
                lastName = lastName,
                orderId = confirmationNumber,
                startDate = checkInDate
        )
        return marriottEndPoint.query(
                AndroidFindMyReservationQuery(input)
        )
    }

    /**
     * Get order requested by id gets an order's
     * requestBy id. The requestBy id is used in [AddOrderToProfileInput]
     * to add the order to the user's profile.
     */
    suspend fun getOrderRequestedById(
            input: OrderByOrderIdInput
    ): Either<GQLResponse<AndroidGetOrderRequestedByQuery.Data>, GQLError> =
            marriottEndPoint.query(AndroidGetOrderRequestedByQuery(input))

    /**
     * Add order to customer profile after user either signs in
     * or creates an Account after booking an order
     */
    suspend fun addOrderToProfile(
            input: AddOrderToProfileInput
    ): Either<GQLResponse<AndroidAddOrderToProfileMutation.Data>, GQLError> =
            marriottEndPoint.mutate(AndroidAddOrderToProfileMutation(input))

    /**
     * Get NUA Award Requests and Available Room Types for a given trip
     *
     * @param confirmationNumber confirmationNumber of the trip
     * @param itemId trip item id.
     */
    suspend fun fetchNUAAwardStatusAndRoomTypes(
            confirmationNumber: String,
            itemId: String
    ): Either<GQLResponse<AndroidNUAAwardRequestsAndRoomTypesQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidNUAAwardRequestsAndRoomTypesQuery(
                            orderId = confirmationNumber,
                            itemId = itemId
                    )
            )

    /**
     * Mutation used to create a NUA request for the given trip.
     *
     * @param confirmationNumber - confirmation number received from marsha when reservation was successful.
     * @param itemId - Encoded confirmation number.
     * @param selectedUpgrades - NUA Upgrade options
     * @param requestedBy - Id
     */
    @Deprecated("Use createNUAOrder inside TripsService to create NUA with DTT")
    suspend fun createNUAOrder(
            confirmationNumber: String,
            itemId: String,
            selectedUpgrades: List<String>,
            requestedBy: String?
    ): Either<GQLResponse<AndroidCreateAwardOrderMutation.Data>, GQLError> {
        val awardRoomTypes = selectedUpgrades.map {
            OrderLineItemAwardRequestsRoomTypeInput(it)
        }
        val nuaAwardRequest = OrderLineItemAwardRequestsInput(
                lineItemId = itemId,
                orderId = confirmationNumber,
                requestedBy = requestedBy.toOptional(),
                roomTypes = awardRoomTypes.toOptional(),
                type = AwardCategoryType.SUITE_NIGHT_AWARD.toOptional()
        )
        return marriottEndPoint.mutate(
                AndroidCreateAwardOrderMutation(
                        input = nuaAwardRequest
                )
        )
    }

    /**
     * Mutation used to cancel NUA award for the given trip.
     *
     * @param confirmationNumber - confirmation number received from marsha when reservation was successful.
     * @param itemId - Encoded confirmation number.
     */
    @Deprecated("Use cancelNUAOrder inside TripsService to cancel NUA with DTT")
    suspend fun cancelNUAOrder(
            confirmationNumber: String,
            itemId: String
    ): Either<GQLResponse<AndroidCancelAwardOrderMutation.Data>, GQLError> =
            marriottEndPoint.mutate(
                    AndroidCancelAwardOrderMutation(
                            input = CancelOrderLineItemAwardRequestsInput(
                                    orderId = confirmationNumber,
                                    lineItemId = itemId,
                                    type = AwardCategoryType.SUITE_NIGHT_AWARD
                            )
                    )
            )

    /**
     * Mutation used to fetch cancellation fee while cancellation of Trip.
     * @param confirmationNumber - confirmation number received from marsha when reservation was successful.
     * @param itemId - Encoded confirmation number.
     * @param emailAddress - User email address where cancellation confirmation email will be sent.
     * @param requestedBy - Id which we received from AndroidGetOrderRequestedByQuery API
     */
    @Deprecated("Use cancelOrder inside TripsService to cancel a trip with DTT")
    suspend fun cancelOrder(
            confirmationNumber: String,
            itemId: String,
            emailAddress: String,
            requestedBy: String?,
            shouldSendEmailNotification: Boolean
    ): Either<GQLResponse<AndroidCancelOrderMutation.Data>, GQLError> {
        val orderNotificationInput = OrderNotificationInput(
                deliveryMethods = listOf(
                        OrderNotificationDeliveryMethodInput(
                                contacts = listOf(emailAddress).toOptional(),
                                deliveryMethod = OrderNotificationDeliveryMethodType.EMAIL.toOptional()
                        )
                ).toOptional(),
                sendEmailNotifications = shouldSendEmailNotification.toOptional(),
                sendSMSNotifications = false.toOptional(),
                type = OrderNotificationType.ECONFO.toOptional()
        )
        return marriottEndPoint.mutate(
                AndroidCancelOrderMutation(
                        input = CancelOrderLineItemInput(
                                orderId = confirmationNumber,
                                lineItemId = itemId,
                                notifications = orderNotificationInput.toOptional(),
                                requestedBy = requestedBy.toOptional()
                        )
                )
        )
    }

    /**
     * Mutation used to perform cancellation of Trip.
     * @param confirmationNumber - confirmation number received from marsha when reservation was successful.
     * @param itemId - Encoded confirmation number.
     * @param emailAddress - User email address where cancellation confirmation email will be sent.
     * @param requestedBy - Id which we received from AndroidGetOrderRequestedByQuery API
     */
    @Deprecated("Use confirmCancelOrder inside TripsService to cancel a trip with DTT")
    suspend fun confirmCancelOrder(
            confirmationNumber: String,
            itemId: String,
            emailAddress: String,
            requestedBy: String?,
            shouldSendEmailNotification: Boolean
    ): Either<GQLResponse<AndroidConfirmCancelOrderMutation.Data>, GQLError> {
        val orderNotificationInput = OrderNotificationInput(
                deliveryMethods = listOf(
                        OrderNotificationDeliveryMethodInput(
                                contacts = listOf(emailAddress).toOptional(),
                                deliveryMethod = OrderNotificationDeliveryMethodType.EMAIL.toOptional()
                        )
                ).toOptional(),
                sendEmailNotifications = shouldSendEmailNotification.toOptional(),
                sendSMSNotifications = false.toOptional(),
                type = OrderNotificationType.ECONFO.toOptional()
        )
        return marriottEndPoint.mutate(
                AndroidConfirmCancelOrderMutation(
                        input = ConfirmCancelOrderLineItemInput(
                                orderId = confirmationNumber,
                                lineItemId = itemId,
                                notifications = orderNotificationInput.toOptional(),
                                requestedBy = requestedBy.toOptional()
                        )
                )
        )
    }

    /**
     * Get Room Details from Property Code and Room Type
     *
     * @param propertyCode property code for room details
     * @param roomTypeId room type id for the room you want details about.
     */
    @Deprecated("Use fetchPropertyRoomTypeDetails instead for ACRS/MARSHA room details")
    suspend fun fetchRoomTypeDetails(
            propertyCode: String,
            roomTypeId: String
    ): Either<GQLResponse<AndroidRoomTypeDetailsQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidRoomTypeDetailsQuery(
                            propertyId = propertyCode,
                            roomId = roomTypeId
                    )
            )
}
