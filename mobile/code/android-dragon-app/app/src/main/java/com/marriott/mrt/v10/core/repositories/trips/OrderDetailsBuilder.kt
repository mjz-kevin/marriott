package com.marriott.mrt.v10.core.repositories.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderDetails
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderItem
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderByConfirmationNumberInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.reservation.toRatePrice
import com.marriott.mrt.v10.core.persistence.models.trips.OrderBasicInfo
import com.marriott.mrt.v10.core.persistence.models.trips.OrderDetails
import com.marriott.mrt.v10.core.persistence.models.trips.OrderModel
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationDetails
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationMobileKeyInfo
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationStayInfo
import com.marriott.mrt.v10.core.util.DTTUtils
import com.marriott.mrt.v10.core.util.DTTUtils.UXL_MIGRATION_STATUS_HEADER_KEY
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.NetworkExtensions.toApiError
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.getOrderItemsDateRange
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.getTotalPricingList
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.numberOfRooms
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.pointsGrandTotal
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toFeesRatePrices
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toReservationDetails
import com.marriott.mrt.v10.features.trips.common.extensions.isEligibleForNRPs
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Holds contextual information about an order used throughout the building process.
 *
 * @property orderId the unique identifier for the order.
 * @property primaryTripId the confirmation number of the primary reservation within the order.
 * @property customerId the customer identifier associated with the order.
 * @property propertyCode the hotel property code associated with the order.
 * @property startDateString the earliest start date across all order items, as a string.
 * @property endDateString the latest end date across all order items, as a string.
 */
private data class OrderContext(
    val orderId: String,
    val primaryTripId: String,
    val customerId: String,
    val propertyCode: String,
    val startDateString: String,
    val endDateString: String,
)

/**
 * Builder responsible for fetching entire order from remote and building [OrderModel].
 */
class OrderDetailsBuilder @Inject constructor(
    private val tripsAPIService: TripsService,
    private val tripMobileKeyInfoBuilder: ReservationMobileKeyInfoBuilder,
    private val tripReservationStayInfoBuilder: ReservationStayInfoBuilder,
    private val reservationUpdatesBuilder: ReservationUpdatesBuilder,
    private val dateResolver: MRTDateResolver
) {
    private val tag: String? by lazy { this.javaClass.name }

    /**
     * Fetches and builds an [OrderModel] for the given confirmation number.
     *
     * Determines the UXL migration status from the property code (or existing model),
     * fetches order details from the remote API, and assembles the full [OrderModel]
     * including reservation details, stay info, and mobile key info.
     *
     * @param confirmationNumber the confirmation number of the trip.
     * @param customerId the customer identifier.
     * @param propertyCode the property code associated with the order; falls back to the existing model's property code if null.
     * @param existingModel the previously cached [OrderModel] for this trip, used for incremental updates.
     * @return [Either.Success] containing the built [OrderModel], or [Either.Failure] with an [ApiError] on failure.
     */
    suspend fun build(
        confirmationNumber: String,
        customerId: String,
        propertyCode: String? = null,
        existingModel: OrderModel?
    ): Either<OrderModel, ApiError> = withContext(Dispatchers.IO) {
        TLogger.d(tag, "Fetching order details for confirmation number: $confirmationNumber...")

        val propertyCodeToEncode = propertyCode ?: existingModel?.basicInfo?.propertyCode
        val propertyMigrationStatus = propertyCodeToEncode?.let {
            TripUtils.propertyCodeToMigrationStatus(
                propertyCode = it
            )
        }

        when (
            val response = fetchOrderDetails(
                confirmationNumber = confirmationNumber,
                uxlMigrationStatus = propertyMigrationStatus,
                includeAvailableNRPs = existingModel?.isEligibleForNRPs()
            )
        ) {
            is Either.Success -> {
                val responseMigrationStatus =
                    response.value.headers[UXL_MIGRATION_STATUS_HEADER_KEY]
                val model = response.value.response?.commerce?.order
                    ?.orderByConfirmationNumber?.androidOrderDetails?.let { order ->
                        buildOrderDetails(
                            tripId = confirmationNumber,
                            order = order,
                            customerId = customerId,
                            migrationStatus = responseMigrationStatus,
                            existingModel = existingModel
                        )
                    }

                if (model != null) {
                    Either.Success(model)
                } else {
                    val apiError = response.value.toApiError()
                    TLogger.d(tag, "Failed to build order details: ${apiError.message}")
                    Either.Failure(apiError)
                }
            }

            is Either.Failure -> {
                val apiError = response.reason.toApiError()
                TLogger.d(tag, "Failed to retrieve order details: ${apiError.message}")
                Either.Failure(apiError)
            }
        }
    }

    /**
     * Builds an [OrderModel] from the raw [AndroidOrderDetails] response.
     *
     * Extracts the primary order item matching the given [tripId], constructs
     * [OrderBasicInfo] and [OrderDetails], and fetches reservation-level details
     * (stay info, mobile key info, and updates) for each order line item.
     *
     * @param tripId the confirmation number used to identify the primary order item.
     * @param order the raw order details fragment returned from the API.
     * @param customerId the customer identifier associated with the order.
     * @param migrationStatus the UXL migration status header value from the response, if present.
     * @param existingModel the previously cached [OrderModel], used to carry forward existing reservation data.
     * @return the fully assembled [OrderModel], or `null` if the primary order item cannot be found.
     */
    private suspend fun buildOrderDetails(
        tripId: String,
        order: AndroidOrderDetails,
        customerId: String,
        migrationStatus: String?,
        existingModel: OrderModel?
    ): OrderModel? {
        val orderItems = order.items?.mapNotNull { it?.androidOrderItem }.orEmpty()
        val primaryItem = orderItems.firstOrNull {
            it.basicInformation?.confirmationNumber == tripId
        } ?: return null

        val primaryTripId = primaryItem.basicInformation?.confirmationNumber.orEmpty()
        val propertyCode = primaryItem.property?.onHotel?.id.orEmpty()
        val (startDate, endDate) = orderItems.getOrderItemsDateRange(dateResolver)

        val orderBasicInfo = OrderBasicInfo(
            orderId = order.id,
            primaryTripId = primaryTripId,
            itemId = primaryItem.id,
            propertyCode = propertyCode,
            startDate = startDate,
            endDate = endDate,
            primaryCancellationNumber = primaryItem.basicInformation?.cancellationNumber,
        ).addDefaultModelData()

        val orderDetails = OrderDetails(
            orderId = order.id,
            primaryTripId = primaryTripId,
            customerId = customerId,
            numberOfRooms = order.numberOfRooms(),
            fees = order.getTotalPricingList().toFeesRatePrices(),
            pointsGrandTotal = order.redemptionDetail?.pointsGrandTotal(),
            grandTotal = order.totalPricing?.grandTotal?.androidDttMonetaryAmount?.toRatePrice(),
            totalTaxes = order.totalPricing?.taxes?.androidDttMonetaryAmount?.toRatePrice(),
            uxlMigrationStatus = migrationStatus
        ).addDefaultModelData()

        val reservationDetails = fetchAndBuildReservationDetails(
            orderContext = OrderContext(
                orderId = order.id,
                primaryTripId = primaryTripId,
                customerId = customerId,
                propertyCode = propertyCode,
                startDateString = startDate,
                endDateString = endDate,
            ),
            orderLineItems = orderItems,
            existingReservationDetails = existingModel?.reservations
        )

        return OrderModel(
            details = orderDetails,
            basicInfo = orderBasicInfo,
            reservations = reservationDetails,
        )
    }

    /**
     * Fetches hotel-ops information and builds a list of [ReservationDetails] for each order line item.
     *
     * Evaluates stay-info and mobile-key eligibility based on the order's date range, then
     * fetches hotel-ops data for the primary reservation. Each line item is mapped to a
     * [ReservationDetails] instance, enriched with any applicable hotel-ops info and
     * reservation updates (e.g., check-in status changes).
     *
     * @param orderContext contextual information about the order (IDs, dates, property code).
     * @param orderLineItems the list of [AndroidOrderItem] line items within the order.
     * @param existingReservationDetails previously cached reservation details, used for incremental update comparison.
     * @return a list of [ReservationDetails] for every non-null line item in the order.
     */
    private suspend fun fetchAndBuildReservationDetails(
        orderContext: OrderContext,
        orderLineItems: List<AndroidOrderItem?>,
        existingReservationDetails: List<ReservationDetails>?
    ): List<ReservationDetails> {
        val isStayInfoEligible =
            TripUtils.isEligibleForStayInformation(
                orderContext.startDateString,
                orderContext.endDateString,
                dateResolver
            )

        //Currently we only fetch stay info for the primary trip id.
        val primaryHotelOpsInfo = if (isStayInfoEligible) {
            val isMobileKeyEligible =
                TripUtils.isEligibleForMobileKeyInformation(
                    startDateString = orderContext.startDateString,
                    endDateString = orderContext.endDateString,
                    dateResolver = dateResolver
                )
            fetchHotelOpsInfo(
                confirmationNumber = orderContext.primaryTripId,
                arrivalDate = orderContext.startDateString,
                propertyCode = orderContext.propertyCode,
                isMobileKeyEligible = isMobileKeyEligible,
                existingStayModel = existingReservationDetails?.firstOrNull {
                    it.stayInfo?.tripId == orderContext.primaryTripId
                }?.stayInfo
            )
        } else {
            null
        }

        return orderLineItems.mapIndexedNotNull { index, item ->
            val confirmationNumber = item?.basicInformation?.confirmationNumber.orEmpty()
            val hotelOps = if (orderContext.primaryTripId == confirmationNumber) {
                primaryHotelOpsInfo
            } else {
                null
            }
            val existingModel = existingReservationDetails?.firstOrNull {
                it.basicInfo.tripId == confirmationNumber
            }
            var reservationDetails = item?.toReservationDetails(
                index = index,
                orderId = orderContext.orderId,
                hotelOpsInfo = hotelOps,
                existingResDetails = null
            ) ?: return@mapIndexedNotNull null

            // Build trip updates for the reservation
            val updates = reservationUpdatesBuilder.buildReservationUpdates(
                reservationDetails = reservationDetails,
                existingModel = existingModel,
                customerId = orderContext.customerId,
                startDate = orderContext.startDateString,
                endDate = orderContext.endDateString,
                propertyCode = orderContext.propertyCode,
                hasGuestSkippedTheDesk = reservationDetails.stayInfo?.hasGuestSkippedTheDesk.getOrFalse()
            )
            if (updates.isNotEmpty()) {
                val basicInfo = reservationDetails.basicInfo.copy(updates = updates)
                    .addDefaultModelData()
                reservationDetails = reservationDetails.copy(basicInfo = basicInfo)
            }

            reservationDetails
        }
    }

    /**
     * Fetches stay information and mobile key information for a reservation concurrently.
     *
     * Launches parallel requests for stay info and (if eligible) mobile key info,
     * then returns both results as a [Pair].
     *
     * @param confirmationNumber the confirmation number of the reservation.
     * @param arrivalDate the arrival date string used for the hotel-ops queries.
     * @param propertyCode the hotel property code.
     * @param isMobileKeyEligible whether the reservation is eligible for mobile key lookup.
     * @param existingStayModel the previously cached [ReservationStayInfo], passed through for incremental updates.
     * @return a [Pair] of the fetched [ReservationStayInfo] (or `null`) and [ReservationMobileKeyInfo] (or `null`).
     */
    private suspend fun fetchHotelOpsInfo(
        confirmationNumber: String,
        arrivalDate: String,
        propertyCode: String,
        isMobileKeyEligible: Boolean,
        existingStayModel: ReservationStayInfo?
    ): Pair<ReservationStayInfo?, ReservationMobileKeyInfo?> = coroutineScope {
        val deviceId = DeviceUtils.Application.getGuestServiceDeviceId()
        val mobileKeyDeferred = async {
            if (isMobileKeyEligible) {
                tripMobileKeyInfoBuilder.build(
                    confirmationNumber = confirmationNumber,
                    deviceId = deviceId,
                    arrivalDate = arrivalDate,
                    propertyCode = propertyCode
                )
            } else {
                return@async null
            }
        }

        val stayInfoDeferred = async {
            tripReservationStayInfoBuilder.build(
                confirmationNumber = confirmationNumber,
                deviceId = deviceId,
                arrivalDate = arrivalDate,
                propertyCode = propertyCode,
                existingModel = existingStayModel
            )
        }

        return@coroutineScope Pair(
            stayInfoDeferred.await().value(),
            mobileKeyDeferred.await()?.value()
        )
    }

    /**
     * Fetches order details from the remote trips API.
     *
     * Constructs the input for the API call including sibling reservations and
     * determines whether to include available NRPs based on migration status
     * or confirmation number format.
     *
     * @param confirmationNumber the confirmation number to look up.
     * @param uxlMigrationStatus the UXL migration status header to send with the request, if available.
     * @param includeAvailableNRPs whether to include available NRPs in the response; when `null`,
     *   defaults to `true` if the property is ACRS or the confirmation number is not in MARSHA format.
     * @return the raw API response wrapped in an [Either].
     */
    private suspend fun fetchOrderDetails(
        confirmationNumber: String,
        uxlMigrationStatus: String?,
        includeAvailableNRPs: Boolean?
    ) = tripsAPIService.fetchOrderDetails(
        input = CommerceOrderByConfirmationNumberInput(
            confirmationNumber = confirmationNumber,
            includeSiblingReservations = true.toOptional()
        ),
        uxlMigrationStatus = uxlMigrationStatus,
        includeAvailableNRPs = includeAvailableNRPs ?: (
            DTTUtils.isPropertyACRS(uxlMigrationStatus.orEmpty()) ||
                !TripUtils.isMarshaTripIdFormat(confirmationNumber)
            )
    )
}
