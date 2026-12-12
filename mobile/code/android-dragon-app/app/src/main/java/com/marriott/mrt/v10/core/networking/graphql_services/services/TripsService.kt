package com.marriott.mrt.v10.core.networking.graphql_services.services

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateDigitalCheckInMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateDigitalCheckOutMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateDigitalKeyMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateStayServiceRequestMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCrmTokenQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttAddOrderToProfileMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttCancelAwardOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttCreateAwardOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttFindMyReservationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttGetNUAStatusQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttOrderDetailsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttReservationDetailsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttReservationMobileKeyInfoQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttReservationStayInfoQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttTripDetailsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttTripsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttUpdateAwardOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertyRoomTypeDetailsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidRegisterCustomerDeviceMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceAddOrderToProfileInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCancelOrderLineItemAwardRequestInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCreateOrderLineItemAwardRequestInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderByConfirmationNumberInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderByFactorInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderSearchStatusInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceUpdateOrderLineItemAwardRequestInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DeviceAttributeInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCreateDigitalCheckInInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCreateDigitalCheckOutInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCreateDigitalKeyInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCreateStayServiceRequestInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCrmTokenInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCrmType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDigitalKeysInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSourceChannel
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsStayInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.RegisterCustomerDeviceInput
import com.marriott.mrt.bonvoy_api.gql.GQLEndpoint
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys.X_REQUESTED_BY
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import com.marriott.mrt.v10.core.util.DTTUtils
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import javax.inject.Inject
import javax.inject.Named

/**
 * A GQL interface for all Trips related calls
 */
class TripsService @Inject constructor(
    @Named(NetworkEndpointModule.MARRIOTT_ENDPOINT) private val marriottEndPoint: GQLEndpoint,
) {

    suspend fun fetchTrips(
        customerId: String,
        status: List<CommerceOrderSearchStatusInput>,
        limit: Int,
        offset: Int = 0
    ): Either<GQLResponse<AndroidDttTripsQuery.Data>, GQLError> =
        marriottEndPoint.query(
            headers = DTTUtils.getDTTHeaders(),
            queryToExecute = AndroidDttTripsQuery(
                customerId = customerId,
                statuses = status.toOptional(),
                limit = limit.toOptional(),
                offset = offset.toOptional()
            )
        )

    suspend fun fetchTripDetails(
        input: CommerceOrderByConfirmationNumberInput,
        uxlMigrationStatus: String? = null,
        deviceId: String,
        includeAvailableNRPs: Boolean
    ): Either<GQLResponse<AndroidDttTripDetailsQuery.Data>, GQLError> =
        marriottEndPoint.query(
            headers = DTTUtils.getDTTHeaders(uxlMigrationStatus),
            queryToExecute = AndroidDttTripDetailsQuery(
                input = input,
                guestDeviceId = deviceId.toOptional(),
                includeAvailableNRPs = includeAvailableNRPs.toOptional()
            )
        )

    suspend fun fetchOrderDetails(
            input: CommerceOrderByConfirmationNumberInput,
            uxlMigrationStatus: String? = null,
            includeAvailableNRPs: Boolean
    ): Either<GQLResponse<AndroidDttOrderDetailsQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    headers = DTTUtils.getDTTHeaders(uxlMigrationStatus),
                    queryToExecute = AndroidDttOrderDetailsQuery(
                            input = input,
                            includeAvailableNRPs = includeAvailableNRPs.toOptional()
                    )
            )

    suspend fun fetchReservationDetails(
            input: CommerceOrderByConfirmationNumberInput,
            uxlMigrationStatus: String? = null,
            includeAvailableNRPs: Boolean
    ): Either<GQLResponse<AndroidDttReservationDetailsQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    headers = DTTUtils.getDTTHeaders(uxlMigrationStatus),
                    queryToExecute = AndroidDttReservationDetailsQuery(
                            input = input,
                            includeAvailableNRPs = includeAvailableNRPs.toOptional()
                    )
            )

    suspend fun fetchReservationStayInfo(
            input: HotelOpsStayInput
    ): Either<GQLResponse<AndroidDttReservationStayInfoQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    queryToExecute = AndroidDttReservationStayInfoQuery(
                            stayInput = input
                    )
            )

    suspend fun fetchReservationMobileKeyInfo(
            input: HotelOpsDigitalKeysInput
    ): Either<GQLResponse<AndroidDttReservationMobileKeyInfoQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    queryToExecute = AndroidDttReservationMobileKeyInfoQuery(
                            digitalKeyInput = input
                    )
            )

    /**
     * This performs a check-in using the DTT GraphQL Endpoint
     * @param params The data object containing the data needed to make the graphql request.
     * @param requestedBy The encrypted token for this order used to authorize user.
     */
    suspend fun createDigitalCheckIn(
        params: HotelOpsCreateDigitalCheckInInput,
        requestedBy: String?
    ): Either<GQLResponse<AndroidCreateDigitalCheckInMutation.Data>, GQLError> =
        marriottEndPoint.mutate(
            headers = mutableMapOf<String, String>().apply {
                requestedBy?.orNull()?.let {
                    this[X_REQUESTED_BY] = it
                }
                this.putAll(DTTUtils.getDTTHeaders())
            },
            mutationToExecute = AndroidCreateDigitalCheckInMutation(params)
        )

    /**
     * This performs a check-out using the DTT system
     * @param params The data object containing the data needed to make the graphql request.
     * @param requestedBy The encrypted token for this order used to authorize user.
     */
    suspend fun createDigitalCheckOut(
        params: HotelOpsCreateDigitalCheckOutInput,
        requestedBy: String?
    ): Either<GQLResponse<AndroidCreateDigitalCheckOutMutation.Data>, GQLError> =
        marriottEndPoint.mutate(
            headers = mutableMapOf<String, String>().apply {
                requestedBy?.orNull()?.let {
                    this[X_REQUESTED_BY] = it
                }
                this.putAll(DTTUtils.getDTTHeaders())
            },
            mutationToExecute = AndroidCreateDigitalCheckOutMutation(params)
        )

    suspend fun createDigitalKey(
        params: HotelOpsCreateDigitalKeyInput
    ): Either<GQLResponse<AndroidCreateDigitalKeyMutation.Data>, GQLError> =
        marriottEndPoint.mutate(
            headers = DTTUtils.getDTTHeaders(),
            mutationToExecute = AndroidCreateDigitalKeyMutation(params)
        )

    /**
     * This performs the create service requests flow using the DTT system
     *
     * @param params - The data object containing the data needed to make the mutation
     */
    suspend fun createServiceRequests(
        params: HotelOpsCreateStayServiceRequestInput
    ): Either<GQLResponse<AndroidCreateStayServiceRequestMutation.Data>, GQLError> {
        return marriottEndPoint.mutate(
            headers = DTTUtils.getDTTHeaders(),
            mutationToExecute = AndroidCreateStayServiceRequestMutation(params)
        )
    }

    /**
     * Fetches Reservation details when provided with four factor input values such as
     * @param firstName - first name of the user
     * @param lastName - last name of the user
     * @param confirmationNumber - confirmation number received from marsha when reservation was successful
     * @param checkInDate - date when the reservation starts/ check in date
     * @param includeAvailableNRPs - if the request should include available NRPs
     */
    suspend fun findReservation(
        firstName: String,
        lastName: String,
        confirmationNumber: String,
        checkInDate: String,
        includeAvailableNRPs: Boolean
    ): Either<GQLResponse<AndroidDttFindMyReservationQuery.Data>, GQLError> {
        val input = CommerceOrderByFactorInput(
            firstName = firstName,
            lastName = lastName,
            confirmationNumber = confirmationNumber,
            startDate = checkInDate,
            includeSiblingReservations = true.toOptional()
        )
        return marriottEndPoint.query(
            headers = DTTUtils.getDTTHeaders(),
            queryToExecute = AndroidDttFindMyReservationQuery(
                orderByFactorInput2 = input,
                includeAvailableNRPs = includeAvailableNRPs.toOptional()
            )
        )
    }

    /**
     * Mutation used to create a NUA request for the given trip.
     *
     * @param nuaAwardRequestInput - CommerceCreateOrderLineItemAwardRequestInput
     */
    suspend fun createNUAOrder(
        nuaAwardRequestInput: CommerceCreateOrderLineItemAwardRequestInput,
        uxlMigrationStatus: String?
    ): Either<GQLResponse<AndroidDttCreateAwardOrderMutation.Data>, GQLError> {
        return marriottEndPoint.mutate(
            headers = DTTUtils.getDTTHeaders(uxlMigrationStatus),
            mutationToExecute = AndroidDttCreateAwardOrderMutation(
                input = nuaAwardRequestInput
            )
        )
    }

    /**
     * Mutation used to cancel NUA award for the given trip.
     * @param cancelAwardInput - CommerceCancelOrderLineItemAwardRequestInput
     */
    suspend fun cancelNUAOrder(
        cancelAwardInput: CommerceCancelOrderLineItemAwardRequestInput,
        uxlMigrationStatus: String?
    ): Either<GQLResponse<AndroidDttCancelAwardOrderMutation.Data>, GQLError> =
        marriottEndPoint.mutate(
            headers = DTTUtils.getDTTHeaders(uxlMigrationStatus),
            mutationToExecute = AndroidDttCancelAwardOrderMutation(cancelAwardInput)
        )

    /**
     * Mutation used to update nua order for the given trip.
     *
     * @param input - CommerceUpdateOrderLineItemAwardRequestInput
     */
    suspend fun updateNUAOrder(
        input: CommerceUpdateOrderLineItemAwardRequestInput,
        uxlMigrationStatus: String?
    ): Either<GQLResponse<AndroidDttUpdateAwardOrderMutation.Data>, GQLError> {
        return marriottEndPoint.mutate(
            headers = DTTUtils.getDTTHeaders(uxlMigrationStatus),
            mutationToExecute = AndroidDttUpdateAwardOrderMutation(input)
        )
    }

    /**
     * Get Room Details from Property Code and Room Type
     * This query is compatible with both ACRS & MARSHA properties.
     *
     * @param propertyCode property code for room details
     * @param roomTypeId room type id for the room you want details about.
     */
    suspend fun fetchPropertyRoomTypeDetails(
        propertyCode: String,
        roomTypeId: String
    ): Either<GQLResponse<AndroidPropertyRoomTypeDetailsQuery.Data>, GQLError> =
        marriottEndPoint.query(
            AndroidPropertyRoomTypeDetailsQuery(
                propertyId = propertyCode,
                roomId = roomTypeId
            )
        )

    /**
     * Get NUA Award Requests and Available Room Types for a given trip
     *
     * @param confirmationNumber confirmationNumber of the trip
     */
    suspend fun fetchNUAAwardStatusAndRoomTypes(
        confirmationNumber: String,
        uxlMigrationStatus: String?
    ): Either<GQLResponse<AndroidDttGetNUAStatusQuery.Data>, GQLError> =
        marriottEndPoint.query(
            headers = DTTUtils.getDTTHeaders(uxlMigrationStatus),
            queryToExecute = AndroidDttGetNUAStatusQuery(
                CommerceOrderByConfirmationNumberInput(
                    confirmationNumber = confirmationNumber
                )
            )
        )

    /**
     * Registers customer device and reservation with MPG
     *
     * @param customerId id of the customer tied  the reservation
     * @param deviceId guest service device ID provided by the push notification service
     * @param attributes extra device and reservation data required by MPG
     */
    suspend fun registerCustomerDevice(
        customerId: String,
        deviceId: String,
        attributes: List<DeviceAttributeInput>
    ): Either<GQLResponse<AndroidRegisterCustomerDeviceMutation.Data>, GQLError> =
        marriottEndPoint.mutate(
            headers = DTTUtils.getDTTHeaders(),
            mutationToExecute = AndroidRegisterCustomerDeviceMutation(
                RegisterCustomerDeviceInput(
                    attributes = attributes.toOptional<List<DeviceAttributeInput>>(),
                    customerId = customerId,
                    deviceId = deviceId
                )
            )
        )

    /**
     * Add order to customer profile after user either signs in
     * or creates an Account after booking an order
     */
    suspend fun addOrderToProfile(
        input: CommerceAddOrderToProfileInput,
        uxlMigrationStatus: String?,
    ): Either<GQLResponse<AndroidDttAddOrderToProfileMutation.Data>, GQLError> =
        marriottEndPoint.mutate(
            mutationToExecute = AndroidDttAddOrderToProfileMutation(input),
            headers = DTTUtils.getDTTHeaders(uxlMigrationStatus)
        )

    /**
     * Used to get the CRM Token (i.e. Salesforce token)
     *
     * @param customerId: the guest's customer id
     * @param type: of CRM System generating the token
     * @param propertyCode: Property code tied to the reservation
     */
    suspend fun fetchCRMToken(
        customerId: String,
        type: HotelOpsCrmType,
        propertyCode: String
    ): Either<GQLResponse<AndroidCrmTokenQuery.Data>, GQLError> {
        return marriottEndPoint.query(
            headers = DTTUtils.getDTTHeaders(),
            queryToExecute = AndroidCrmTokenQuery(
                HotelOpsCrmTokenInput(
                    altCustomerId = customerId,
                    discardAllTokens = false.toOptional(),
                    source = HotelOpsSourceChannel.MOBILE,
                    type = type.toOptional(),
                    propertyCode = propertyCode
                )
            )
        )
    }
}
