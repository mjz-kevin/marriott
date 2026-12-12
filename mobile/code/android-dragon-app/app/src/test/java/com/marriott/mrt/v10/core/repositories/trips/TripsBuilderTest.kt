package com.marriott.mrt.v10.core.repositories.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttTripsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderSearchStatusInput
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.gql.newApolloError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class TripsBuilderTest : MarriottBaseBuilderTest<TripsBuilder>() {

    private val tripsService = mockk<TripsService>()

    override fun builderProvider() = TripsBuilder(tripsService)

    private val customerId = "TestCustomerId"
    private val tripLineItemId = "12345.someID"
    private val orderId = "1"
    private val basicInfo = AndroidDttTripsQuery.BasicInformation(
        confirmationNumber = "12345",
        cancellationNumber = "",
        startDate = "05/01/2024",
        endDate = "05/02/2024",
        status = AndroidDttTripsQuery.Status(
            code = "Active",
            description = ""
        )
    )

    private val propertyInfo = AndroidDttTripsQuery.Property(
        __typename = "Hotel",
        onHotel = AndroidDttTripsQuery.OnHotel(
            id = "ABC"
        )
    )

    private val validTrip = AndroidDttTripsQuery.Item(
        id = tripLineItemId,
        basicInformation = basicInfo,
        property = propertyInfo
    )

    @Before
    fun setupTest() {
        setupBuilder()
    }

    @Test
    fun `assert error on empty customer id`() {
        runTest {
            val result = builder.build(TripStatus.ACTIVE, "")
            result.verifyError(message = "Customer Id is NULL or blank")
        }
    }

    @Test
    fun `assert error mapping correctly`() {
        coEvery {
            tripsService.fetchTrips(customerId, listOf(CommerceOrderSearchStatusInput.ACTIVE), 10)
        } returns EitherUtils.buildGQLFailureError()

        runTest {
            val result = builder.build(TripStatus.ACTIVE, customerId)
            result.verifyError(message = "stubbed error")
        }
    }

    @Test
    fun `assert error on success mapping correctly`() {
        val errorMsg = "null order"
        coEvery {
            tripsService.fetchTrips(customerId, listOf(CommerceOrderSearchStatusInput.ACTIVE), 10)
        } returns buildSuccessfulNullCommerceOrder(errorMsg)

        runTest {
            val result = builder.build(TripStatus.ACTIVE, customerId)
            result.verifyError(message = errorMsg)
        }
    }

    @Test
    fun `assert a single active trip is returned`() {
        coEvery {
            tripsService.fetchTrips(customerId, listOf(CommerceOrderSearchStatusInput.ACTIVE), 10)
        } returns buildGQLTripsData(listOf(validTrip))

        runTest {
            val result = builder.build(TripStatus.ACTIVE, customerId)
            result.verifySuccess {
                status isEqualTo TripStatus.ACTIVE
                trips.size isEqualTo 1

                //Validate correct parsing and mapping
                val trip = trips.first()
                trip.confirmationNumber isEqualTo "12345"
                trip.cancellationNumber isEqualTo ""
                trip.startDate isEqualTo "05/01/2024"
                trip.endDate isEqualTo "05/02/2024"
                trip.propertyCode isEqualTo "ABC"

                trip.itemId isEqualTo tripLineItemId
            }
        }
    }

    @Test
    fun `assert a single cancelled trip is returned`() {
        coEvery {
            tripsService.fetchTrips(customerId, listOf(CommerceOrderSearchStatusInput.CANCELLED), 10)
        } returns buildGQLTripsData(
            listOf(
                validTrip.copy(
                    basicInformation = basicInfo.copy(cancellationNumber = "404")
                )
            )
        )

        runTest {
            val result = builder.build(TripStatus.CANCELLED, customerId)
            result.verifySuccess {
                status isEqualTo TripStatus.CANCELLED
                trips.size isEqualTo 1

                //Validate correct parsing and mapping
                val trip = trips.first()
                trip.confirmationNumber isEqualTo "12345"
                trip.cancellationNumber isEqualTo "404"
                trip.startDate isEqualTo "05/01/2024"
                trip.endDate isEqualTo "05/02/2024"
                trip.propertyCode isEqualTo "ABC"

                trip.itemId isEqualTo tripLineItemId
            }
        }
    }

    @Test
    fun `assert bad trip data are filtered out of the list`() {
        val invalidTripStartDate = validTrip.copy(
            basicInformation = basicInfo.copy(startDate = "")
        )
        val invalidTripEndDate = validTrip.copy(
            basicInformation = basicInfo.copy(endDate = "")
        )
        val invalidEmptyTripId = validTrip.copy(
            basicInformation = basicInfo.copy(confirmationNumber = "")
        )
        val invalidTripNoStatus = validTrip.copy(
            basicInformation = basicInfo.copy(status = null)
        )

        coEvery {
            tripsService.fetchTrips(customerId, listOf(CommerceOrderSearchStatusInput.ACTIVE), 10)
        } returns buildGQLTripsData(
            listOf(
                invalidTripStartDate,
                invalidEmptyTripId,
                validTrip,
                invalidTripEndDate,
                invalidTripNoStatus
            )
        )

        runTest {
            val result = builder.build(TripStatus.ACTIVE, customerId)
            result.verifySuccess {
                status isEqualTo TripStatus.ACTIVE
                trips.size isEqualTo 1
                trips[0].confirmationNumber isEqualTo "12345"
            }
        }
    }

    @Test
    fun `assert multiple active trip are returning`() {
        val tripB = validTrip.copy(
            basicInformation = basicInfo.copy(confirmationNumber = "2345")
        )
        val tripC = validTrip.copy(
            basicInformation = basicInfo.copy(confirmationNumber = "3456")
        )

        coEvery {
            tripsService.fetchTrips(customerId, listOf(CommerceOrderSearchStatusInput.ACTIVE), 10)
        } returns buildGQLTripsData(
            listOf(
                validTrip,
                tripB,
                tripC
            )
        )

        runTest {
            val result = builder.build(TripStatus.ACTIVE, customerId)
            result.verifySuccess {
                status isEqualTo TripStatus.ACTIVE
                trips.size isEqualTo 3

                trips[0].confirmationNumber isEqualTo "12345"
                trips[1].confirmationNumber isEqualTo "2345"
                trips[2].confirmationNumber isEqualTo "3456"
            }
        }
    }

    @Test
    fun `assert waitlisted active trip are removed`() {
        val waitlistedTripA = validTrip.copy(
            basicInformation = basicInfo.copy(
                confirmationNumber = "1234",
                status = AndroidDttTripsQuery.Status(
                    code = "waitlisted",
                    description = "description"
                )
            )
        )
        val tripA = validTrip.copy(
            basicInformation = basicInfo.copy(confirmationNumber = "2345")
        )
        val waitlistedTripB = validTrip.copy(
            basicInformation = basicInfo.copy(
                confirmationNumber = "3456",
                status = AndroidDttTripsQuery.Status(
                    code = "WAITLISTED",
                    description = "description"
                )
            )
        )
        val tripB = validTrip.copy(
            basicInformation = basicInfo.copy(confirmationNumber = "4567")
        )
        val waitlistedTripC = validTrip.copy(
            basicInformation = basicInfo.copy(
                confirmationNumber = "5678",
                status = AndroidDttTripsQuery.Status(
                    code = "wAiTlIsTed",
                    description = "description"
                )
            )
        )

        coEvery {
            tripsService.fetchTrips(customerId, listOf(CommerceOrderSearchStatusInput.ACTIVE), 10)
        } returns buildGQLTripsData(
            listOf(
                waitlistedTripA,
                tripA,
                waitlistedTripB,
                tripB,
                waitlistedTripC
            )
        )

        runTest {
            val result = builder.build(TripStatus.ACTIVE, customerId)
            result.verifySuccess {
                status isEqualTo TripStatus.ACTIVE
                trips.size isEqualTo 2

                trips[0].confirmationNumber isEqualTo "2345"
                trips[1].confirmationNumber isEqualTo "4567"
            }
        }
    }

    @Test
    fun `assert multiple active items in an order is returning the correct order`() {
        val lowestTripId = "111"
        val tripB = validTrip.copy(
            basicInformation = basicInfo.copy(confirmationNumber = "999999999")
        )
        val tripC = validTrip.copy(
            basicInformation = basicInfo.copy(confirmationNumber = lowestTripId)
        )

        coEvery {
            tripsService.fetchTrips(customerId, listOf(CommerceOrderSearchStatusInput.ACTIVE), 10)
        } returns buildMultiRoomGQLTripsData(
            listOf(
                tripB,
                validTrip,
                tripC
            )
        )

        runTest {
            val result = builder.build(TripStatus.ACTIVE, customerId)
            result.verifySuccess {
                status isEqualTo TripStatus.ACTIVE
                trips.size isEqualTo 1
                trips[0].confirmationNumber isEqualTo lowestTripId
            }
        }
    }

    @Test
    fun `assert fetching of additional trips when count is above 10`() {
        setupMultiTripFetch()

        runTest {
            val result = builder.build(TripStatus.ACTIVE, customerId)
            result.verifySuccess {
                status isEqualTo TripStatus.ACTIVE
                trips.size isEqualTo 3
            }
        }
        //Verify correct calls made to fetchTrips
        coVerify {
            tripsService.fetchTrips(
                customerId,
                listOf(CommerceOrderSearchStatusInput.ACTIVE),
                limit = 10,
                offset = 10
            )
        }
        coVerify {
            tripsService.fetchTrips(
                customerId,
                listOf(CommerceOrderSearchStatusInput.ACTIVE),
                limit = 10,
                offset = 20
            )
        }
        coVerify(inverse = true) {
            tripsService.fetchTrips(
                customerId,
                listOf(CommerceOrderSearchStatusInput.ACTIVE),
                limit = 10,
                offset = 30
            )
        }
    }

    private fun setupMultiTripFetch() {
        coEvery {
            tripsService.fetchTrips(customerId, listOf(CommerceOrderSearchStatusInput.ACTIVE), 10)
        } returns buildGQLTripsData(
            listOf(
                validTrip
            ),
            totalOverride = 30
        )

        coEvery {
            tripsService.fetchTrips(
                customerId, listOf(CommerceOrderSearchStatusInput.ACTIVE), limit = 10, offset = 10
            )
        } returns buildGQLTripsData(
            listOf(
                validTrip.copy(
                    basicInformation = basicInfo.copy(confirmationNumber = "234")
                )
            ),
            totalOverride = 30
        )

        coEvery {
            tripsService.fetchTrips(
                customerId, listOf(CommerceOrderSearchStatusInput.ACTIVE), limit = 10, offset = 20
            )
        } returns buildGQLTripsData(
            listOf(
                validTrip.copy(
                    basicInformation = basicInfo.copy(confirmationNumber = "345")
                )
            ),
            totalOverride = 30
        )
    }

    /**
     * Returns one item per active trips (Single Room Booking)
     */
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
        return EitherUtils.buildGQLSuccessEither(responseData, "Trips Service")
    }

    /**
     * Returns a single active trip with multiple items (Multi-Room Booking)
     */
    private fun buildMultiRoomGQLTripsData(
        tripList: List<AndroidDttTripsQuery.Item>
    ): Either.Success<GQLResponse<AndroidDttTripsQuery.Data>> {
        val orderByStatusData = AndroidDttTripsQuery.OrdersByStatus(
            __typename = "CommerceOrderConnection",
            onCommerceOrderConnection = AndroidDttTripsQuery.OnCommerceOrderConnection(
                total = tripList.size,
                edges = listOf(
                    AndroidDttTripsQuery.Edge(
                        AndroidDttTripsQuery.Node(
                            orderId,
                            tripList
                        )
                    )
                )
            ),
            androidDttResponseStatus = null
        )

        val responseData = AndroidDttTripsQuery.Data(
            AndroidDttTripsQuery.Customer(orderByStatusData)
        )
        return EitherUtils.buildGQLSuccessEither(responseData, "Trips Service")
    }

    /**
     * Returns null commerce order on success
     */
    private fun buildSuccessfulNullCommerceOrder(
        errorMsg: String
    ): Either.Success<GQLResponse<AndroidDttTripsQuery.Data>> {
        val orderByStatusData = AndroidDttTripsQuery.OrdersByStatus(
            __typename = "CommerceOrderConnection",
            onCommerceOrderConnection = null,
            androidDttResponseStatus = null
        )

        val responseData = AndroidDttTripsQuery.Data(
            AndroidDttTripsQuery.Customer(orderByStatusData)
        )
        return Either.Success(
            GQLResponse(
                response = responseData,
                hasError = true,
                error = listOf(newApolloError(message = errorMsg)),
                operationName = "Trips Service"
            )
        )
    }

}
