package com.marriott.mrt.v10.core.repositories.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttTripsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderSearchStatusInput
import com.marriott.mrt.bonvoy_api.gql.ApolloError
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Locale

class OrdersBuilderTest : MarriottBaseBuilderTest<OrdersBuilder>() {

    private val tripsService: TripsService = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val customerId = "customerId"
    private val orderId = "1"
    private val initialFetchLimit = 10
    private val tripLineItemId = "12345.someID"
    private val tripLineItemIdTwo = "67890.someID"
    private val confirmationNumber = "12345"
    private val confirmationNumberTwo = "confirmationNumberTwo"
    private val cancellationNumber = ""
    private val startDate = "2024-05-01"
    private val endDate = "2024-05-02"
    private val propertyCode = "ABC"
    private val fetchTripsError = "fetchTripsError"

    override fun builderProvider(): OrdersBuilder =
        OrdersBuilder(
            tripsService = tripsService,
            dateResolver = dateResolver
        )

    @Before
    fun setupTest() {
        mockDateResolver()
        setupBuilder()
    }

    private fun mockDateResolver() {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        every { dateResolver.genericDateParse(any<String>()) } answers {
            runCatching { dateFormat.parse(firstArg<String>()) }.getOrNull()
        }
    }

    @Test
    fun `given valid trip and customer ID when build is called then verify OrderBasicInfo is created`() =
        runTest {
            mockTripsService(listOf(createTrip(tripLineItemId)))
            val result = builder.build(status = TripStatus.ACTIVE, customerId = customerId)
            result.verifySuccess {
                this.first().orderId isEqualTo orderId
                this.first().primaryTripId isEqualTo confirmationNumber
                this.first().itemId isEqualTo tripLineItemId
                this.first().propertyCode isEqualTo propertyCode
                this.first().startDate isEqualTo startDate
                this.first().endDate isEqualTo endDate
                this.first().primaryCancellationNumber isEqualTo cancellationNumber
            }
        }

    @Test
    fun `given valid cancelled trip and customer ID when build is called then verify OrderBasicInfo is created`() =
        runTest {
            val cancelledTrip = createTrip(
                id = tripLineItemId,
                cancellationNumber = "cancellationNumber",
                statusCode = "Cancelled",
            )
            val nonCancelledSibling = createTrip(
                id = tripLineItemIdTwo,
                confirmationNumber = confirmationNumberTwo,
                cancellationNumber = "",
                statusCode = "Active",
            )
            val node = AndroidDttTripsQuery.Node(
                orderId,
                listOf(cancelledTrip, nonCancelledSibling)
            )
            val edge = AndroidDttTripsQuery.Edge(node)
            val orderByStatusData = AndroidDttTripsQuery.OrdersByStatus(
                __typename = "CommerceOrderConnection",
                onCommerceOrderConnection = AndroidDttTripsQuery.OnCommerceOrderConnection(
                    total = 1,
                    edges = listOf(edge)
                ),
                androidDttResponseStatus = null
            )
            val responseData =
                AndroidDttTripsQuery.Data(AndroidDttTripsQuery.Customer(orderByStatusData))
            coEvery {
                tripsService.fetchTrips(
                    customerId, listOf(CommerceOrderSearchStatusInput.CANCELLED),
                    initialFetchLimit
                )
            } returns EitherUtils.buildGQLSuccessEither(responseData, "Orders Service")
            val result = builder.build(status = TripStatus.CANCELLED, customerId = customerId)
            result.verifySuccess {
                this.first().orderId isEqualTo orderId
                this.first().primaryTripId isEqualTo confirmationNumberTwo
                this.first().itemId isEqualTo tripLineItemIdTwo
                this.first().propertyCode isEqualTo propertyCode
                this.first().startDate isEqualTo startDate
                this.first().endDate isEqualTo endDate
                this.first().primaryCancellationNumber isEqualTo ""
            }
        }

    @Test
    fun `given two valid trips and customer ID when build is called then verify both OrderBasicInfo are created`() =
        runTest {
            val tripA = createTrip(tripLineItemId)
            val tripB = createTrip(tripLineItemIdTwo, confirmationNumberTwo)
            mockTripsService(listOf(tripA, tripB))
            val result = builder.build(status = TripStatus.ACTIVE, customerId = customerId)
            result.verifySuccess {
                this.first().primaryTripId isEqualTo confirmationNumber
                this[1].primaryTripId isEqualTo confirmationNumberTwo
            }
        }

    @Test
    fun `given valid trip and total greater than fetch limit when build is called then verify additional trips are fetched`() =
        runTest {
            val tripA = createTrip(tripLineItemId)
            val tripB = createTrip(tripLineItemIdTwo, confirmationNumberTwo)
            mockTripsService(listOf(tripA), totalOverride = 11)
            coEvery {
                tripsService.fetchTrips(
                    customerId, listOf(CommerceOrderSearchStatusInput.ACTIVE),
                    initialFetchLimit,
                    initialFetchLimit
                )
            } returns buildGQLTripsData(listOf(tripB))
            val result = builder.build(status = TripStatus.ACTIVE, customerId = customerId)
            result.verifySuccess {
                this.first().primaryTripId isEqualTo confirmationNumber
                this[1].primaryTripId isEqualTo confirmationNumberTwo
            }
        }

    @Test
    fun `given valid trip and total greater than fetch limit but second fetch trips call fails when build is called then verify failure`() =
        runTest {
            val tripA = createTrip(tripLineItemId)
            mockTripsService(listOf(tripA), totalOverride = 11)
            coEvery {
                tripsService.fetchTrips(
                    customerId, listOf(CommerceOrderSearchStatusInput.ACTIVE),
                    initialFetchLimit,
                    initialFetchLimit
                )
            } returns EitherUtils.buildGQLFailureError(
                errorMessage = "Failed to fetch additional trips",
                operationName = "fetchTrips"
            )
            val result = builder.build(status = TripStatus.ACTIVE, customerId = customerId)
            result.verifySuccess {
                this.first().primaryTripId isEqualTo confirmationNumber
                this.size isEqualTo 1 // Only one trip should be returned
            }
        }

    @Test
    fun `given empty customer ID when build is called then verify failure api message`() = runTest {
        val result = builder.build(status = TripStatus.ACTIVE, customerId = "")
        result.verifyFailure {
            this.message isEqualTo "Customer Id is NULL or blank"
        }
    }

    @Test
    fun `given API error when build is called then verify failure of fetchTrips`() = runTest {
        coEvery {
            tripsService.fetchTrips(
                customerId, listOf(CommerceOrderSearchStatusInput.ACTIVE), initialFetchLimit
            )
        } returns Either.Failure(
            reason = GQLError(
                errors = listOf(
                    ApolloError(
                        extensions = null,
                        locations = null,
                        message = fetchTripsError,
                        nonStandardFields = null,
                        path = null
                    )
                ),
                operationName = "fetchTrips"
            )
        )
        val result = builder.build(status = TripStatus.ACTIVE, customerId = customerId)
        result.verifyFailure {
            this.message isEqualTo fetchTripsError
        }
    }

    @Test
    fun `given trip with status Waitlisted when build is called then verify trip is filtered out`() =
        runTest {
            val waitlistedTrip = createTrip(tripLineItemId, statusCode = "Waitlisted")
            mockTripsService(listOf(waitlistedTrip))
            val result = builder.build(status = TripStatus.ACTIVE, customerId = customerId)
            result.verifySuccess {
                this.isEmpty()
            }
        }

    @Test
    fun `given trip with missing required fields when build is called then verify trip is filtered out`() =
        runTest {
            val incompleteTrip = createTrip(
                id = orderId,
                confirmationNumber = null,
                cancellationNumber = null,
                propertyId = null
            )
            mockTripsService(listOf(incompleteTrip))
            val result = builder.build(status = TripStatus.ACTIVE, customerId = customerId)
            result.verifySuccess {
                this.isEmpty()
            }
        }

    @Test
    fun `given trip with cancellation number and one without when build is called then verify non-cancelled is primary`() =
        runTest {
            val cancelledTrip = createTrip(tripLineItemId, cancellationNumber = "CANCEL123")
            val nonCancelledTrip = createTrip(
                tripLineItemIdTwo,
                confirmationNumberTwo,
                cancellationNumber = ""
            )
            val node =
                AndroidDttTripsQuery.Node(orderId, listOf(cancelledTrip, nonCancelledTrip))
            val edge = AndroidDttTripsQuery.Edge(node)
            val orderByStatusData = AndroidDttTripsQuery.OrdersByStatus(
                __typename = "CommerceOrderConnection",
                onCommerceOrderConnection = AndroidDttTripsQuery.OnCommerceOrderConnection(
                    total = 1,
                    edges = listOf(edge)
                ),
                androidDttResponseStatus = null
            )
            val responseData =
                AndroidDttTripsQuery.Data(AndroidDttTripsQuery.Customer(orderByStatusData))
            coEvery {
                tripsService.fetchTrips(
                    customerId, listOf(CommerceOrderSearchStatusInput.ACTIVE),
                    initialFetchLimit
                )
            } returns EitherUtils.buildGQLSuccessEither(responseData, "Orders Service")
            val result = builder.build(status = TripStatus.ACTIVE, customerId = customerId)
            result.verifySuccess {
                this.first().primaryTripId isEqualTo confirmationNumberTwo
                this.first().primaryCancellationNumber isEqualTo ""
            }
        }

    @Test
    fun `given fetchTrip is success but returned value has no commerceOrder when build is called then verify failure`() =
        runTest {
            val orderByStatusData = AndroidDttTripsQuery.OrdersByStatus(
                __typename = "CommerceOrderConnection",
                onCommerceOrderConnection = null,
                androidDttResponseStatus = null
            )
            val responseData =
                AndroidDttTripsQuery.Data(AndroidDttTripsQuery.Customer(orderByStatusData))
            coEvery {
                tripsService.fetchTrips(
                    customerId, listOf(CommerceOrderSearchStatusInput.ACTIVE),
                    initialFetchLimit
                )
            } returns EitherUtils.buildGQLSuccessEither(responseData, "Orders Service")
            val result = builder.build(status = TripStatus.ACTIVE, customerId = customerId)
            result.verifyFailure()
        }

    @Test
    fun `given multiple non-cancelled items with different dates when build is called then verify date range spans min start to max end`() =
        runTest {
            val earlierTrip = createTrip(
                id = tripLineItemId,
                startDate = "2024-01-01",
                endDate = "2024-01-05"
            )
            val laterTrip = createTrip(
                id = tripLineItemIdTwo,
                confirmationNumber = confirmationNumberTwo,
                startDate = "2024-01-05",
                endDate = "2024-01-10"
            )
            mockTripsServiceWithNode(listOf(earlierTrip, laterTrip))
            val result = builder.build(status = TripStatus.ACTIVE, customerId = customerId)
            result.verifySuccess {
                this.first().startDate isEqualTo "2024-01-01"
                this.first().endDate isEqualTo "2024-01-10"
            }
        }

    @Test
    fun `given cancelled items are excluded from date range then verify dates come from non-cancelled items only`() =
        runTest {
            val cancelledWithWiderDates = createTrip(
                id = tripLineItemId,
                cancellationNumber = "CANCEL001",
                startDate = "2024-05-24",
                endDate = "2024-06-06"
            )
            val nonCancelled = createTrip(
                id = tripLineItemIdTwo,
                confirmationNumber = confirmationNumberTwo,
                startDate = "2024-06-01",
                endDate = "2024-06-05"
            )
            mockTripsServiceWithNode(listOf(cancelledWithWiderDates, nonCancelled))
            val result = builder.build(status = TripStatus.ACTIVE, customerId = customerId)
            result.verifySuccess {
                this.first().startDate isEqualTo "2024-06-01"
                this.first().endDate isEqualTo "2024-06-05"
            }
        }

    @Test
    fun `given single non-cancelled item when build is called then verify date range matches that item`() =
        runTest {
            val trip = createTrip(
                id = tripLineItemId,
                startDate = "2024-07-15",
                endDate = "2024-07-20"
            )
            mockTripsService(listOf(trip))
            val result = builder.build(status = TripStatus.ACTIVE, customerId = customerId)
            result.verifySuccess {
                this.first().startDate isEqualTo "2024-07-15"
                this.first().endDate isEqualTo "2024-07-20"
            }
        }

    private fun createTrip(
        id: String = tripLineItemId,
        confirmationNumber: String? = this.confirmationNumber,
        cancellationNumber: String? = this.cancellationNumber,
        statusCode: String = "Active",
        propertyId: String? = propertyCode,
        startDate: String? = this.startDate,
        endDate: String? = this.endDate
    ) = AndroidDttTripsQuery.Item(
        id = id,
        basicInformation = AndroidDttTripsQuery.BasicInformation(
            confirmationNumber = confirmationNumber,
            cancellationNumber = cancellationNumber,
            startDate = startDate,
            endDate = endDate,
            status = AndroidDttTripsQuery.Status(code = statusCode, description = "")
        ),
        property = propertyId?.let {
            AndroidDttTripsQuery.Property(
                __typename = "Hotel",
                onHotel = AndroidDttTripsQuery.OnHotel(id = it)
            )
        }
    )

    private fun mockTripsService(
        trips: List<AndroidDttTripsQuery.Item>,
        totalOverride: Int? = null
    ) {
        coEvery {
            tripsService.fetchTrips(
                customerId, listOf(CommerceOrderSearchStatusInput.ACTIVE), initialFetchLimit
            )
        } returns buildGQLTripsData(trips, totalOverride)
    }

    private fun mockTripsServiceWithNode(items: List<AndroidDttTripsQuery.Item>) {
        val node = AndroidDttTripsQuery.Node(orderId, items)
        val edge = AndroidDttTripsQuery.Edge(node)
        val orderByStatusData = AndroidDttTripsQuery.OrdersByStatus(
            __typename = "CommerceOrderConnection",
            onCommerceOrderConnection = AndroidDttTripsQuery.OnCommerceOrderConnection(
                total = 1,
                edges = listOf(edge)
            ),
            androidDttResponseStatus = null
        )
        val responseData =
            AndroidDttTripsQuery.Data(AndroidDttTripsQuery.Customer(orderByStatusData))
        coEvery {
            tripsService.fetchTrips(
                customerId, listOf(CommerceOrderSearchStatusInput.ACTIVE), initialFetchLimit
            )
        } returns EitherUtils.buildGQLSuccessEither(responseData, "Orders Service")
    }

    private fun buildGQLTripsData(
        tripList: List<AndroidDttTripsQuery.Item>,
        totalOverride: Int? = null
    ): Either.Success<GQLResponse<AndroidDttTripsQuery.Data>> {
        val orderByStatusData = AndroidDttTripsQuery.OrdersByStatus(
            __typename = "CommerceOrderConnection",
            onCommerceOrderConnection = AndroidDttTripsQuery.OnCommerceOrderConnection(
                total = totalOverride.getOrDefault(tripList.size),
                edges = tripList.map { item ->
                    AndroidDttTripsQuery.Edge(
                        AndroidDttTripsQuery.Node(
                            orderId,
                            listOf(item)
                        )
                    )
                },
            ),
            androidDttResponseStatus = null
        )

        val responseData = AndroidDttTripsQuery.Data(
            AndroidDttTripsQuery.Customer(orderByStatusData)
        )
        return EitherUtils.buildGQLSuccessEither(responseData, "Orders Service")
    }
}
