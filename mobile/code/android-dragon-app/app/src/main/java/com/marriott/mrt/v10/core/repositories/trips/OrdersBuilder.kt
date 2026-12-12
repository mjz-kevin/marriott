package com.marriott.mrt.v10.core.repositories.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttTripsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderSearchStatusInput
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.areAnyEmpty
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.models.trips.OrderBasicInfo
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import java.util.Date
import javax.inject.Inject

/**
 * Builder responsible for fetching user's trips from remote and building [TripsModel].
 */
class OrdersBuilder @Inject constructor(
    private val tripsService: TripsService,
    private val dateResolver: MRTDateResolver
) {

    companion object {
        private const val INITIAL_FETCH_LIMIT = 10
        private const val ADDITIONAL_FETCH_INCREMENT = 10
        private const val MAX_FETCH_LIMIT = 110
        private const val STATUS_CODE_RESERVATION_WAITLISTED = "Waitlisted"
    }

    /**
     * Builds a list of [OrderBasicInfo] for the [status].
     *
     * This will fetch all trips that have the provided trip [status].
     * The api is paginated so this may place more than one network call.
     *
     * @param status the trip status
     * @param customerId the logged in user's id
     */
    suspend fun build(
        status: TripStatus,
        customerId: String?
    ): Either<List<OrderBasicInfo>, ApiError> = withContext(Dispatchers.IO) {
        if (customerId.isNullOrEmpty()) {
            Either.Failure(ApiError("Customer Id is NULL or blank"))
        } else {
            val pages = mutableListOf<GQLResponse<AndroidDttTripsQuery.Data>>()
            val orderStatus = status.orderStatus()
            var apiError: ApiError? = null
            when (
                //Perform first call synchronously to get to number of trips the user has in the provided status.
                val responseGql = tripsService.fetchTrips(
                    customerId = customerId,
                    status = listOf(orderStatus),
                    limit = INITIAL_FETCH_LIMIT
                )
            ) {
                is Either.Success -> {
                    val commerceOrder =
                        responseGql.value.response?.customer?.ordersByStatus?.onCommerceOrderConnection
                    if (!responseGql.value.hasError && commerceOrder != null) {
                        val total = commerceOrder.total.getOrDefault()
                        pages += responseGql.value
                        //If the total number of trips is greater than the fetch limit, fetch additional trips.
                        if (total > INITIAL_FETCH_LIMIT) {
                            val additionalTripsData = fetchAdditionalTrips(
                                total = total,
                                customerId = customerId,
                                orderStatus = orderStatus
                            )
                            pages.addAll(additionalTripsData)
                        }
                    } else {
                        apiError = ApiError(responseGql.value.error?.firstOrNull()?.message)
                    }
                }

                is Either.Failure -> apiError = responseGql.reason.toApiError()
            }

            return@withContext when {
                // Request failed.
                apiError != null -> Either.Failure(apiError)
                // All pages successful.
                else -> Either.Success(
                    mapResponseToOrderBasicInfoList(
                        responses = pages
                    )
                )
            }
        }
    }

    /**
     * Retrieve additional trips from the API asynchronously.
     */
    private suspend fun fetchAdditionalTrips(
        total: Int,
        customerId: String,
        orderStatus: CommerceOrderSearchStatusInput
    ): List<GQLResponse<AndroidDttTripsQuery.Data>> = withContext(Dispatchers.IO) {
        var offsetPointer = INITIAL_FETCH_LIMIT
        val deferredTripsResult =
            mutableListOf<Deferred<GQLResponse<AndroidDttTripsQuery.Data>?>>()
        while (offsetPointer < total && offsetPointer < MAX_FETCH_LIMIT) {
            val currentOffset = offsetPointer
            deferredTripsResult += async {
                when (
                    val response = tripsService.fetchTrips(
                        customerId = customerId,
                        status = listOf(orderStatus),
                        limit = ADDITIONAL_FETCH_INCREMENT,
                        offset = currentOffset
                    )
                ) {
                    is Either.Success -> response.value
                    is Either.Failure -> null
                }
            }
            offsetPointer += ADDITIONAL_FETCH_INCREMENT
        }
        return@withContext deferredTripsResult.awaitAll().filterNotNull()
    }

    /**
     *
     * @param responses
     */
    private fun mapResponseToOrderBasicInfoList(
        responses: List<GQLResponse<AndroidDttTripsQuery.Data>>
    ) = responses.flatMap { gqlResponse ->
        buildOrderBasicInfo(
            data = gqlResponse.response
        )
    }

    /**
     */
    private fun buildOrderBasicInfo(
        data: AndroidDttTripsQuery.Data?
    ): List<OrderBasicInfo> =
        data?.customer?.ordersByStatus?.onCommerceOrderConnection?.edges?.mapNotNull { edge ->
            /**
             * Returns the pseudo-primary item based on two criteria.
             * Sort Priority
             * 1. Is not canceled
             * 2. Lowest confirmation number (Lexicographical sorting)
             */
            val items = edge?.node?.items
            val primaryItem = items?.sortedWith(
                compareBy(
                    { !it?.basicInformation?.cancellationNumber.isNullOrEmpty() },
                    { it?.basicInformation?.confirmationNumber }
                )
            )?.firstOrNull() ?: return@mapNotNull null

            val marshaCode = primaryItem.property?.onHotel?.id.orEmpty()

            val tripsBasicInfo = primaryItem.basicInformation

            val orderId = edge.node?.id.orEmpty()
            val confirmationId = tripsBasicInfo?.confirmationNumber.orEmpty()
            val statusCode = tripsBasicInfo?.status?.code.orEmpty()
            val cancellationNumber = tripsBasicInfo?.cancellationNumber.orEmpty()
            val (startDate, endDate) = items.getOrderDateRange(dateResolver)

            if (!areAnyEmpty(
                    orderId, marshaCode, confirmationId, startDate, endDate, statusCode
                ) && !STATUS_CODE_RESERVATION_WAITLISTED.equals(statusCode, ignoreCase = true)
            ) {
                OrderBasicInfo(
                    orderId = orderId,
                    primaryTripId = confirmationId,
                    itemId = primaryItem.id,
                    propertyCode = marshaCode.uppercase(),
                    startDate = startDate,
                    endDate = endDate,
                    primaryCancellationNumber = cancellationNumber
                )
            } else {
                null
            }
        }.orEmpty()

    private fun TripStatus.orderStatus() = when (this) {
        TripStatus.ACTIVE -> CommerceOrderSearchStatusInput.ACTIVE
        TripStatus.CANCELLED -> CommerceOrderSearchStatusInput.CANCELLED
    }

    private fun List<AndroidDttTripsQuery.Item?>.getOrderDateRange(
        dateResolver: MRTDateResolver
    ): Pair<String, String> {
        data class ItemDateRange(
            val start: Date,
            val end: Date,
            val startStr: String,
            val endStr: String
        )

        val dateRanges = mapNotNull { item ->
            if (!item?.basicInformation?.cancellationNumber.isNullOrEmpty()) return@mapNotNull null
            val startStr = item?.basicInformation?.startDate?.toString().orEmpty()
            val endStr = item?.basicInformation?.endDate?.toString().orEmpty()
            val start = dateResolver.genericDateParse(startStr) ?: return@mapNotNull null
            val end = dateResolver.genericDateParse(endStr) ?: return@mapNotNull null
            ItemDateRange(start, end, startStr, endStr)
        }

        if (dateRanges.isEmpty()) return "" to ""

        return dateRanges.minBy { it.start.time }.startStr to dateRanges.maxBy { it.end.time }.endStr
    }
}
