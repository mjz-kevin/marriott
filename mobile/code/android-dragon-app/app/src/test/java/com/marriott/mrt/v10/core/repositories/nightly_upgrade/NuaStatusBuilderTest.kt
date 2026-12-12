package com.marriott.mrt.v10.core.repositories.nightly_upgrade

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttGetNUAStatusQuery
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.daos.trips.TripDetailsDao
import com.marriott.mrt.v10.core.persistence.daos.trips.TripsDao
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatusModel
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for NuaStatusBuilder covering all possible test cases.
 */
class NuaStatusBuilderTest : MarriottBaseBuilderTest<NUAStatusBuilder>() {
    private val tripsAPIService: TripsService = mockk(relaxed = true)
    private val tripRepository: TripsRepository = mockk(relaxed = true)
    private val tripDetailsDao: TripDetailsDao = mockk(relaxed = true)
    private val tripsDao: TripsDao = mockk(relaxed = true)
    private val tripDetailsModelState: MRTCustomerModelState<TripDetailsModel> =
            mockk(relaxed = true)
    private val tripsModelState: MRTCustomerModelState<TripsModel> = mockk(relaxed = true)

    companion object {
        private const val CONFIRMATION_NUMBER = "90000000"
        private const val DEFAULT_ANY = "default"
        private const val DEFAULT_ERROR_TEXT = "Failed to Retrieve NUA Status"
    }

    override fun builderProvider(): NUAStatusBuilder =
            NUAStatusBuilder(
                    tripsAPIService = tripsAPIService,
                    tripRepository = tripRepository,
                    tripDetailsDao = tripDetailsDao,
                    tripsDao = tripsDao
            )

    @Before
    fun setupTest() {
        registerDefaultValue(Any::class, DEFAULT_ANY)
        setupBuilder()
    }

    @Test
    fun `given fetchNUAAwardStatusAndRoomTypes is called, when response is success then validate happy path`() =
            runTest {
                mockData()
                val result = fetchResultForBuildMethod()
                result.verifySuccess()
            }

    @Test
    fun `given fetchNUAAwardStatusAndRoomTypes is called, when error in the response, then validate API error`() =
            runTest {
                mockFetchTripDetails()
                mockActiveTrip()
                mockFetchGetNUAStatus(false)
                val result = fetchResultForBuildMethod()
                result.verifyFailure {
                    this.message isEqualTo DEFAULT_ERROR_TEXT
                }
            }

    @Test
    fun `given fetchNUAAwardStatusAndRoomTypes request is called, when response is success then validate nuaEligibleStatus ELIGIBLE`() {
        registerDefaultValue(
                defaultData<AndroidDttGetNUAStatusQuery.OrderByConfirmationNumber>().copy(
                        onCommerceOrder = getNuaData(
                                nuaStatus = "ELIGIBLE",
                                eligibleForNuaUpgrade = true,
                                nuaTokensRequired = 2,
                                edges = getEdges()
                        )
                )
        )
        mockData()
        runTest {
            val result = fetchResultForBuildMethod()
            result.verifySuccess {
                this.status.name isEqualTo "ELIGIBLE"
            }
        }
    }

    @Test
    fun `given fetchNUAAwardStatusAndRoomTypes request is called, when response is success then validate nuaEligibleStatus APPROVED`() {
        registerDefaultValue(
                defaultData<AndroidDttGetNUAStatusQuery.OrderByConfirmationNumber>().copy(
                        onCommerceOrder = getNuaData(
                                nuaStatus = "guaranteed",
                                eligibleForNuaUpgrade = true,
                                nuaTokensRequired = 2,
                                edges = getEdges()
                        )
                )
        )
        mockData()
        runTest {
            val result = fetchResultForBuildMethod()
            result.verifySuccess {
                this.status.name isEqualTo "APPROVED"
            }
        }
    }

    @Test
    fun `given fetchNUAAwardStatusAndRoomTypes request is called, when response is success then validate nuaEligibleStatus PENDING`() {
        registerDefaultValue(
                defaultData<AndroidDttGetNUAStatusQuery.OrderByConfirmationNumber>().copy(
                        onCommerceOrder = getNuaData(
                                nuaStatus = "pending",
                                eligibleForNuaUpgrade = true,
                                nuaTokensRequired = 2,
                                edges = getEdges()
                        )
                )
        )
        mockData()
        runTest {
            val result = fetchResultForBuildMethod()
            result.verifySuccess {
                this.status.name isEqualTo "PENDING"
            }
        }
    }

    @Test
    fun `given fetchNUAAwardStatusAndRoomTypes request is called, when response is success then validate nuaEligibleStatus DENIED`() {
        registerDefaultValue(
                defaultData<AndroidDttGetNUAStatusQuery.OrderByConfirmationNumber>().copy(
                        onCommerceOrder = getNuaData(
                                nuaStatus = "denied",
                                eligibleForNuaUpgrade = false,
                                nuaTokensRequired = 2,
                                edges = getEdges()
                        )
                )
        )
        mockData()
        runTest {
            val result = fetchResultForBuildMethod()
            result.verifySuccess {
                this.status.name isEqualTo "DENIED"
            }
        }
    }

    @Test
    fun `given fetchNUAAwardStatusAndRoomTypes request is called, when response is success then validate nuaEligibleStatus NOT_ELIGIBLE`() {
        mockData()
        runTest {
            val result = fetchResultForBuildMethod()
            result.verifySuccess {
                this.status.name isEqualTo "NOT_ELIGIBLE"
            }
        }
    }

    @Test
    fun `when response is success and eligibleForNuaUpgrade is false then validate nuaEligibleStatus NOT_ELIGIBLE`() {
        registerDefaultValue(
                defaultData<AndroidDttGetNUAStatusQuery.OrderByConfirmationNumber>().copy(
                        onCommerceOrder = getNuaData(
                                nuaStatus = "",
                                eligibleForNuaUpgrade = false,
                                nuaTokensRequired = 0,
                                edges = emptyList()
                        )
                )
        )
        mockData()
        runTest {
            val result = fetchResultForBuildMethod()
            result.verifySuccess {
                this.status.name isEqualTo "NOT_ELIGIBLE"
            }
        }
    }

    @Test
    fun `given fetchNUAAwardStatusAndRoomTypes request is called, when response is success then validate nuaEligibleStatus NO_NUA when UpgradeOption list is empty`() {
        registerDefaultValue(
                defaultData<AndroidDttGetNUAStatusQuery.OrderByConfirmationNumber>().copy(
                        onCommerceOrder = getNuaData(
                                nuaStatus = "",
                                eligibleForNuaUpgrade = true,
                                nuaTokensRequired = 0,
                                edges = emptyList()
                        )
                )
        )
        mockData()
        runTest {
            val result = fetchResultForBuildMethod()
            result.verifySuccess {
                this.status.name isEqualTo "NO_NUA"
            }
        }
    }

    @Test
    fun `given fetchNUAAwardStatusAndRoomTypes request is called, when response is success then validate nuaEligibleStatus ELIGIBLE when UpgradeOption list is not empty`() {
        registerDefaultValue(
                defaultData<AndroidDttGetNUAStatusQuery.OrderByConfirmationNumber>().copy(
                        onCommerceOrder = getNuaData(
                                nuaStatus = "",
                                eligibleForNuaUpgrade = true,
                                nuaTokensRequired = 3,
                                edges = getEdges()
                        )
                )
        )
        mockData()
        runTest {
            val result = fetchResultForBuildMethod()
            result.verifySuccess {
                this.status.name isEqualTo "ELIGIBLE"
            }
        }
    }

    @Test
    fun `given trip is a Fliggy reservation when buildTripNUAStatus is called then return NO_NUA and do not call NUA API`() =
            runTest {
                mockFetchTripDetails(
                        FakeModels.tripDetailsMock(
                                confirmationNumber = CONFIRMATION_NUMBER,
                                isFliggyReservation = true,
                                numberOfRooms = 1
                        )
                )
                mockActiveTrip()
                val result = fetchResultForBuildMethod()
                result.verifySuccess {
                    this.status isEqualTo NUATripStatus.NO_NUA
                }
                coVerify(exactly = 0) {
                    tripsAPIService.fetchNUAAwardStatusAndRoomTypes(any(), any())
                }
            }

    @Test
    fun `given trip is a WMP reservation when buildTripNUAStatus is called then return NO_NUA and do not call NUA API`() =
            runTest {
                mockFetchTripDetails(
                        FakeModels.tripDetailsMock(
                                confirmationNumber = CONFIRMATION_NUMBER,
                                creatorId = "WWWDS",
                                numberOfRooms = 1
                        )
                )
                mockActiveTrip()
                val result = fetchResultForBuildMethod()
                result.verifySuccess {
                    this.status isEqualTo NUATripStatus.NO_NUA
                }
                coVerify(exactly = 0) {
                    tripsAPIService.fetchNUAAwardStatusAndRoomTypes(any(), any())
                }
            }

    private fun getEdges(): List<AndroidDttGetNUAStatusQuery.Edge> =
            listOf(
                    defaultData<AndroidDttGetNUAStatusQuery.Edge>().copy(
                            node = defaultData<AndroidDttGetNUAStatusQuery.Node>().copy(
                                    id = "city"
                            )
                    )
            )

    private fun mockData() {
        mockFetchTripDetails()
        mockActiveTrip()
        mockFetchGetNUAStatus(true)
    }

    private fun mockActiveTrip() {
        // trips model mock
        val trip = Trip(
                confirmationNumber = CONFIRMATION_NUMBER,
                propertyCode = "PCODE",
                itemId = "itemId",
                startDate = "2024-01-02",
                endDate = "2024-01-09",
                cancellationNumber = ""
        )
        every { tripsModelState.observeTrips() } returns flowOf(
                LoadingState.Success(
                        FakeModels.tripsModel(
                                status = TripStatus.ACTIVE,
                                trips = listOf(trip)
                        )
                )
        )
        coEvery { tripRepository.getTrips(TripStatus.ACTIVE) } returns tripsModelState
    }

    /**
     * Mocks the fetchTripDetails call and sets up the necessary default data for the output of that call
     */
    private fun mockFetchTripDetails(
            tripDetailMock: TripDetailsModel = FakeModels.tripDetailsMock(CONFIRMATION_NUMBER)
    ) {
        every { tripRepository.getTripDetails(CONFIRMATION_NUMBER) } returns tripDetailsModelState
        coEvery {
            tripDetailsModelState.observeTrips()
        } returns flowOf(
                LoadingState.Success(
                        tripDetailMock
                )
        )
        every {
            tripDetailsModelState.observeTripDetails()
        } returns flowOf(
                LoadingState.Success(
                        tripDetailMock
                )
        )
    }

    /**
     * Mocks the getNUAStatus call and sets up the necessary default data for the output of that call
     */
    private fun mockFetchGetNUAStatus(isSuccessful: Boolean) {
        val expectedOutput: Either<GQLResponse<AndroidDttGetNUAStatusQuery.Data>, GQLError> =
                if (isSuccessful) {
                    EitherUtils.buildGQLSuccessEither(
                            defaultData<AndroidDttGetNUAStatusQuery.Data>()
                    )
                } else {
                    EitherUtils.buildGQLFailureError(DEFAULT_ERROR_TEXT)
                }
        coEvery {
            tripsAPIService.fetchNUAAwardStatusAndRoomTypes(
                    CONFIRMATION_NUMBER,
                    any()
            )
        } returns expectedOutput
    }

    /**
     * Calls Builder.buildTripNUAStatus method and returns the result
     * @return Either<NUATripStatusModel, ApiError>
     */
    private suspend fun fetchResultForBuildMethod(): Either<NUATripStatusModel, ApiError> {
        return builder.buildTripNUAStatus(
                CONFIRMATION_NUMBER,
                null
        )
    }

    /**
     * Sets up the necessary default data for the getNUAStatus call
     */
    private fun getNuaData(
            nuaStatus: String,
            eligibleForNuaUpgrade: Boolean,
            nuaTokensRequired: Int,
            edges: List<AndroidDttGetNUAStatusQuery.Edge>
    ) =
            defaultData<AndroidDttGetNUAStatusQuery.OnCommerceOrder>().copy(
                    items = listOf(
                            defaultData<AndroidDttGetNUAStatusQuery.Item>().copy(
                                    nuaInformation =
                                            defaultData<AndroidDttGetNUAStatusQuery.NuaInformation>().copy(
                                            nuaEligibilityStatus =
                                                    defaultData<AndroidDttGetNUAStatusQuery.NuaEligibilityStatus>().copy(
                                                    eligibleForNuaUpgrade = eligibleForNuaUpgrade,
                                                    nuaTokensRequired = nuaTokensRequired,
                                                    edges = edges
                                            ),
                                            nuaRequestStatus = defaultData<AndroidDttGetNUAStatusQuery.NuaRequestStatus>().copy(
                                                    status = nuaStatus
                                            )
                                    )

                            )
                    )
            )
}
