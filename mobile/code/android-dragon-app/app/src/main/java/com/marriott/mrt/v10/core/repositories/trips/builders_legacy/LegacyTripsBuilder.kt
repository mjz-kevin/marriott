package com.marriott.mrt.v10.core.repositories.trips.builders_legacy

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidTripsQuery
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.areAnyEmpty
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.networking.graphql_services.services_legacy.TripsLegacyService
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder responsible for fetching user's trips from remote and building [TripsModel].
 */
@Deprecated("Use the TripsBuilder outside of the builders_legacy package")
class LegacyTripsBuilder @Inject constructor(
        private val tripsAPIService: TripsLegacyService
) {
    companion object {
        private const val INITIAL_FETCH_LIMIT = 10
        private const val ADDITIONAL_FETCH_INCREMENT = 10
        private const val MAX_FETCH_LIMIT = 110
        private const val STATUS_CODE_RESERVATION_WAITLISTED = "Waitlisted"
    }

    /**
     * Builds a [TripsModel] for the [status].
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
    ): Either<TripsModel, ApiError> = withContext(Dispatchers.IO) {
        if (customerId.isNullOrEmpty()) {
            Either.Failure(ApiError("Customer Id is NULL or blank"))
        } else {
            val pages = mutableListOf<GQLResponse<AndroidTripsQuery.Data>>()
            var apiError: ApiError? = null
            when (
                //Perform first call synchronously to get to number of trips the user has in the provided status.
                val responseGql = tripsAPIService.fetchTrips(
                        customerId = customerId,
                        status = status.apiValue,
                        limit = INITIAL_FETCH_LIMIT
                )
            ) {
                is Either.Success -> {
                    val customerData = responseGql.value.response?.customer
                    if (!responseGql.value.hasError && customerData != null) {
                        val total = customerData.orders?.total.getOrDefault()
                        pages += responseGql.value
                        //If the total number of trips is greater than the fetch limit, fetch additional trips.
                        if (total > INITIAL_FETCH_LIMIT) {
                            val additionalTripsData = fetchAdditionalTrips(
                                    total = total,
                                    customerId = customerId,
                                    status = status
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
                        mapResponseToTrips(
                                responses = pages,
                                status = status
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
            status: TripStatus
    ): List<GQLResponse<AndroidTripsQuery.Data>> = withContext(Dispatchers.IO) {
        var offsetPointer = INITIAL_FETCH_LIMIT
        val deferredTripsResult =
                mutableListOf<Deferred<GQLResponse<AndroidTripsQuery.Data>?>>()
        while (offsetPointer < total && offsetPointer < MAX_FETCH_LIMIT) {
            val currentOffset = offsetPointer
            deferredTripsResult += async {
                when (
                    val response = tripsAPIService.fetchTrips(
                            customerId = customerId,
                            status = status.apiValue,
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
     * Returns a [TripsModel] from the provided api results.
     *
     * @param responses
     * @param status
     */
    private fun mapResponseToTrips(
            responses: List<GQLResponse<AndroidTripsQuery.Data>>,
            status: TripStatus
    ): TripsModel {
        val tripItems = responses.flatMap { gqlResponse ->
            buildTrips(
                    data = gqlResponse.response
            )
        }

        return TripsModel(
                status = status,
                trips = tripItems,
                lastUpdateTime = System.currentTimeMillis(),
        )
    }

    /**
     * Maps a page of orders to a list of [Trip].
     */
    private fun buildTrips(
            data: AndroidTripsQuery.Data?
    ): List<Trip> = data?.customer?.orders?.edges?.mapNotNull { edge ->
        val itemData = edge?.node?.items?.firstOrNull() ?: return@mapNotNull null

        // We need remove the prepended confirmation number from the id, e.g. 72086865.NzIwODY4NjVfaXRlbQ==
        val itemId = itemData.id.substringAfterLast(".")

        val marshaCode = itemData.property?.id.orEmpty()

        val confirmationId = itemData.basicInformation?.confirmationNumber.orEmpty()

        val tripsBasicInfo = itemData.basicInformation?.tripsBasicInformationFields
        val startDate = tripsBasicInfo?.startDate?.toString().orEmpty()
        val endDate = tripsBasicInfo?.endDate?.toString().orEmpty()
        val statusCode = tripsBasicInfo?.status?.codeDescriptionFields?.code.orEmpty()
        val cancellationNumber = tripsBasicInfo?.cancellationNumber.orEmpty()

        if (!areAnyEmpty(marshaCode, confirmationId, startDate, endDate, statusCode) &&
                !STATUS_CODE_RESERVATION_WAITLISTED.equals(statusCode, ignoreCase = true)
        ) {
            Trip(
                    itemId = itemId,
                    confirmationNumber = confirmationId,
                    propertyCode = marshaCode.uppercase(),
                    startDate = startDate,
                    endDate = endDate,
                    cancellationNumber = cancellationNumber
            )
        } else {
            null
        }
    }.orEmpty()

}
