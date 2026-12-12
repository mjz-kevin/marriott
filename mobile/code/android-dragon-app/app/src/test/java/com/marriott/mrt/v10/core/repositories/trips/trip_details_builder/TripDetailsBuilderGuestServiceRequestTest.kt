package com.marriott.mrt.v10.core.repositories.trips.trip_details_builder

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttTripDetailsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidGuestServices
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelOpsStay
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderInfo
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidServiceRequests
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderByConfirmationNumberInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsHouseKeepingOption
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsHouseKeepingService
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsStayServiceCategoryType
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.models.persistence.property.PropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyPoliciesDao
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.daos.config.ConfigDao
import com.marriott.mrt.v10.core.persistence.daos.suite_night.NUAStatusDao
import com.marriott.mrt.v10.core.persistence.daos.trips.TripsDao
import com.marriott.mrt.v10.core.persistence.daos.user.RewardsDao
import com.marriott.mrt.v10.core.persistence.models.trips.GuestServiceModel
import com.marriott.mrt.v10.core.persistence.models.trips.HousekeepingSelection
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestCategoryType
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestModel
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsHousekeepingDetails
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.repositories.trips.TripDetailsBuilder
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for TripDetailsBuilder that are related to service requests and guest services
 */
class TripDetailsBuilderGuestServiceRequestTest : MarriottBaseBuilderTest<TripDetailsBuilder>() {
    private val tripsAPIService: TripsService = mockk(relaxed = true)
    private val mobileKeyRepo: MobileKeyRepository = mockk(relaxed = true)
    private val propertyInfoDao: PropertyInfoDao = mockk(relaxed = true)
    private val nuaStatusDao: NUAStatusDao = mockk(relaxed = true)
    private val configDao: ConfigDao = mockk(relaxed = true)
    private val rewardsDao: RewardsDao = mockk(relaxed = true)
    private val tripDao: TripsDao = mockk(relaxed = true)
    private val propertyPoliciesDao: PropertyPoliciesDao = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)

    companion object {
        private const val CONFIRMATION_NUMBER = "111"
        private const val CUSTOMER_ID = "222"
        private const val DEVICE_ID = "czlBiMGnTGqR-XmZwjN66f"
        private const val DEFAULT_INT = 10
        private const val DEFAULT_DOUBLE = 1.0
        private const val DEFAULT_STRING = "default"
        private const val DEFAULT_ANY = "default"
        private const val DEFAULT_ERROR_TEXT = "Failed"
    }

    override fun builderProvider(): TripDetailsBuilder =
            TripDetailsBuilder(
                    tripsAPIService = tripsAPIService, mobileKeyRepo = mobileKeyRepo,
                    propertyInfoDao = propertyInfoDao, nuaStatusDao = nuaStatusDao,
                    configDao = configDao, rewardsDao = rewardsDao,
                    propertyPoliciesDao = propertyPoliciesDao, dateResolver = dateResolver,
                    contentResolver = contentResolver, tripDao = tripDao
            )

    @Before
    fun setupTest() {
        registerDefaultValue(DEFAULT_INT)
        registerDefaultValue(DEFAULT_STRING)
        registerDefaultValue(DEFAULT_DOUBLE)
        registerDefaultValue(Any::class, DEFAULT_ANY)
        setupBuilder()
    }

    /**
     * Mocks the fetchTripDetails call and sets up the necessary default data for the output of that call
     *
     * @param isSuccessful: true if we want the fetchTripDetails call to be successful
     * @param orderByConfirmationNumber: optional order response override; defaults to registered data
     */
    private fun mockFetchTripDetails(
            isSuccessful: Boolean,
            orderByConfirmationNumber: AndroidDttTripDetailsQuery.OrderByConfirmationNumber? = null
    ) {
        mockServiceRequestDefaults()

        registerGuestServicesDefaults()

        registerDefaultValue(
                AndroidHotelOpsStay::class,
                defaultData<AndroidHotelOpsStay>().copy(
                        serviceRequests = defaultData<AndroidHotelOpsStay.ServiceRequests>(),
                        stayPropertyFeatures = listOf(
                                defaultData<AndroidHotelOpsStay.StayPropertyFeature>()
                        )
                )
        )

        registerDefaultValue(
                AndroidOrderInfo::class,
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = "1",
                                        basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                                                confirmationNumber = CONFIRMATION_NUMBER
                                        )
                                )
                        )
                )
        )

        registerDefaultValue(
                ServiceRequestStatus::class,
                ServiceRequestStatus.OPEN
        )
        val expectedOutput: Either<GQLResponse<AndroidDttTripDetailsQuery.Data>, GQLError> =
                if (isSuccessful) {
                    EitherUtils.buildGQLSuccessEither(
                            AndroidDttTripDetailsQuery.Data(
                                    commerce = AndroidDttTripDetailsQuery.Commerce(
                                            order = AndroidDttTripDetailsQuery.Order(
                                                    orderByConfirmationNumber = orderByConfirmationNumber
                                                            ?: defaultData<AndroidDttTripDetailsQuery.OrderByConfirmationNumber>()
                                            )
                                    )
                            )
                    )
                } else {
                    EitherUtils.buildGQLFailureError(DEFAULT_ERROR_TEXT)
                }

        coEvery {
            tripsAPIService.fetchTripDetails(
                    CommerceOrderByConfirmationNumberInput(
                            confirmationNumber = CONFIRMATION_NUMBER,
                            includeSiblingReservations = true.toOptional()
                    ),
                    any(),
                    any(),
                    any()
            )
        } returns expectedOutput
    }

    private fun mockServiceRequestDefaults() {
        // Default ServiceRequestModel statuses to OPEN
        registerDefaultValue(
                ServiceRequestStatus::class,
                ServiceRequestStatus.OPEN
        )

        // Default SR statuses to OPEN in API result
        registerDefaultValue(
                AndroidServiceRequests.Status::class,
                defaultData<AndroidServiceRequests.Status>().copy(code = "open")
        )

        // Default SR for Bath Towel and Hand Towel in API result
        registerDefaultValue(
                AndroidServiceRequests::class,
                AndroidServiceRequests(
                        edges = listOf(
                                AndroidServiceRequests.Edge(
                                        defaultData<AndroidServiceRequests.Node>().copy(
                                                id = "1234",
                                                service = AndroidServiceRequests.Service(
                                                        code = HotelOpsStayServiceCategoryType.BATH_TOWEL,
                                                        description = "Bath Towel",
                                                        category = AndroidServiceRequests.Category(
                                                                code = HotelOpsStayServiceCategoryType.TOWELS,
                                                                description = "towels"
                                                        )
                                                )
                                        )
                                ),
                                AndroidServiceRequests.Edge(
                                        defaultData<AndroidServiceRequests.Node>().copy(
                                                id = "5678",
                                                service = AndroidServiceRequests.Service(
                                                        code = HotelOpsStayServiceCategoryType.HAND_TOWEL,
                                                        description = "Hand Towel",
                                                        category = AndroidServiceRequests.Category(
                                                                code = HotelOpsStayServiceCategoryType.TOWELS,
                                                                description = "towels",
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )
    }

    private fun registerGuestServicesDefaults() {
        registerDefaultValue(
                AndroidGuestServices::class,
                AndroidGuestServices(
                        edges = listOf(
                                AndroidGuestServices.Edge(
                                        defaultData<AndroidGuestServices.Node>().copy(
                                                code = "BATH_TOWEL",
                                                category = AndroidGuestServices.Category(
                                                        code = "TOWELS",
                                                        description = "towels"
                                                ),
                                                description = "Bath Towel"
                                        )
                                ),
                                AndroidGuestServices.Edge(
                                        defaultData<AndroidGuestServices.Node>().copy(
                                                code = "HAND_TOWEL",
                                                category = AndroidGuestServices.Category(
                                                        code = "TOWELS",
                                                        description = "towels"
                                                ),
                                                description = "Hand Towel"
                                        )
                                )
                        )
                )
        )
    }

    @Test
    fun `given build is called, when fetchTripDetails succeeds, then serviceRequests is correctly set on the TripDetailsModel`() {
        // Setup
        mockFetchTripDetails(isSuccessful = true)

        val expectedServiceRequestModel = listOf(
                defaultData<ServiceRequestModel>().copy(
                        id = "1234",
                        serviceId = ServiceRequestCategoryType.BATH_TOWEL_SUB_CATEGORY.code,
                        serviceDescription = "Bath Towel",
                        categoryCode = ServiceRequestCategoryType.TOWELS_CATEGORY.code,
                        categoryDescription = "towels"
                ),
                defaultData<ServiceRequestModel>().copy(
                        id = "5678",
                        serviceId = ServiceRequestCategoryType.HAND_TOWEL_SUB_CATEGORY.code,
                        serviceDescription = "Hand Towel",
                        categoryCode = ServiceRequestCategoryType.TOWELS_CATEGORY.code,
                        categoryDescription = "towels"
                )
        )

        runTest {
            // Action
            val result = builder.build(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    customerId = CUSTOMER_ID,
                    shouldRegisterMobileKey = false,
                    deviceId = DEVICE_ID,
                    existingModel = null
            )

            // Verify
            result.verifySuccess {
                this.serviceRequests isEqualTo expectedServiceRequestModel
            }
        }
    }

    @Test
    fun `given build is called, when fetchTripDetails fails, then we return a failure`() {
        // Setup
        mockFetchTripDetails(isSuccessful = false)

        runTest {
            // Action
            val result = builder.build(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    customerId = CUSTOMER_ID,
                    shouldRegisterMobileKey = false,
                    deviceId = DEVICE_ID,
                    existingModel = null
            )

            // Verify
            result.verifyFailure {
                this.message isEqualTo DEFAULT_ERROR_TEXT
            }
        }
    }

    @Test
    fun `given build is called, when fetchTripDetails succeeds, then guestServices is correctly set on the TripDetailsModel`() {
        // Setup
        mockFetchTripDetails(isSuccessful = true)

        val expectedGuestServiceModel = listOf(
                defaultData<GuestServiceModel>().copy(
                        id = ServiceRequestCategoryType.BATH_TOWEL_SUB_CATEGORY.code,
                        description = "Bath Towel",
                        categoryCode = ServiceRequestCategoryType.TOWELS_CATEGORY.code,
                        categoryDescription = "towels"
                ),
                defaultData<GuestServiceModel>().copy(
                        id = ServiceRequestCategoryType.HAND_TOWEL_SUB_CATEGORY.code,
                        description = "Hand Towel",
                        categoryCode = ServiceRequestCategoryType.TOWELS_CATEGORY.code,
                        categoryDescription = "towels"
                )
        )

        runTest {
            // Action
            val result = builder.build(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    customerId = CUSTOMER_ID,
                    shouldRegisterMobileKey = false,
                    deviceId = DEVICE_ID,
                    existingModel = null
            )

            // Verify
            result.verifySuccess {
                this.guestServices isEqualTo expectedGuestServiceModel
            }
        }
    }

    @Test
    fun `given build is called, when fetchTripDetails succeeds but has a null orderInfo, then we return a failure`() {
        // Setup
        mockFetchTripDetails(
                isSuccessful = true,
                orderByConfirmationNumber = AndroidDttTripDetailsQuery.OrderByConfirmationNumber("", null, null)
        )

        runTest {
            // Action
            val result = builder.build(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    customerId = CUSTOMER_ID,
                    shouldRegisterMobileKey = false,
                    deviceId = DEVICE_ID,
                    existingModel = null
            )

            // Verify
            result.verifyFailure()
        }
    }

    @Test
    fun `given buildList is called, when fetchTripDetails succeeds, then serviceRequests is correctly set on the TripDetailsModel`() {
        // Setup
        mockFetchTripDetails(isSuccessful = true)

        val listOfConfirmationNumbers = listOf(CONFIRMATION_NUMBER)
        val expectedServiceRequestModel = listOf(
                defaultData<ServiceRequestModel>().copy(
                        id = "1234",
                        serviceId = ServiceRequestCategoryType.BATH_TOWEL_SUB_CATEGORY.code,
                        serviceDescription = "Bath Towel",
                        categoryCode = ServiceRequestCategoryType.TOWELS_CATEGORY.code,
                        categoryDescription = "towels"
                ),
                defaultData<ServiceRequestModel>().copy(
                        id = "5678",
                        serviceId = ServiceRequestCategoryType.HAND_TOWEL_SUB_CATEGORY.code,
                        serviceDescription = "Hand Towel",
                        categoryCode = ServiceRequestCategoryType.TOWELS_CATEGORY.code,
                        categoryDescription = "towels"
                )
        )

        runTest {
            // Action
            val result = builder.buildList(
                    confirmationNumbers = listOfConfirmationNumbers,
                    customerId = CUSTOMER_ID,
                    shouldRegisterMobileKey = false,
                    deviceId = DEVICE_ID,
                    existingModels = null
            )

            // Verify
            result.verifySuccess {
                this.first().serviceRequests isEqualTo expectedServiceRequestModel
            }
        }
    }

    @Test
    fun `given buildList is called, when fetchTripDetails succeeds, then guestServices is correctly set on the TripDetailsModel`() {
        // Setup
        mockFetchTripDetails(isSuccessful = true)

        val listOfConfirmationNumbers = listOf(CONFIRMATION_NUMBER)
        val expectedGuestServicesModel = listOf(
                defaultData<GuestServiceModel>().copy(
                        id = ServiceRequestCategoryType.BATH_TOWEL_SUB_CATEGORY.code,
                        description = "Bath Towel",
                        categoryCode = ServiceRequestCategoryType.TOWELS_CATEGORY.code,
                        categoryDescription = "towels"
                ),
                defaultData<GuestServiceModel>().copy(
                        id = ServiceRequestCategoryType.HAND_TOWEL_SUB_CATEGORY.code,
                        description = "Hand Towel",
                        categoryCode = ServiceRequestCategoryType.TOWELS_CATEGORY.code,
                        categoryDescription = "towels"
                )
        )

        runTest {
            // Action
            val result = builder.buildList(
                    confirmationNumbers = listOfConfirmationNumbers,
                    customerId = CUSTOMER_ID,
                    shouldRegisterMobileKey = false,
                    deviceId = DEVICE_ID,
                    existingModels = null
            )

            // Verify
            result.verifySuccess {
                this.first().guestServices isEqualTo expectedGuestServicesModel
            }
        }
    }

    @Test
    fun `given buildList is called, when fetchTripDetails has a failure, then we return a failure`() {
        // Setup
        val listOfConfirmationNumbers = listOf(CONFIRMATION_NUMBER)
        mockFetchTripDetails(isSuccessful = false)

        runTest {
            // Action
            val result = builder.buildList(
                    confirmationNumbers = listOfConfirmationNumbers,
                    customerId = CUSTOMER_ID,
                    shouldRegisterMobileKey = false,
                    deviceId = DEVICE_ID,
                    existingModels = null
            )

            // Verify
            result.verifyFailure()
        }
    }

    @Test
    fun `given buildList is called, when fetchTripDetails succeeds but has a null orderInfo, then we return an empty list`() {
        // Setup
        val listOfConfirmationNumbers = listOf(CONFIRMATION_NUMBER)
        mockFetchTripDetails(
                isSuccessful = true,
                orderByConfirmationNumber = AndroidDttTripDetailsQuery.OrderByConfirmationNumber("", null, null)
        )

        runTest {
            // Action
            val result = builder.buildList(
                    confirmationNumbers = listOfConfirmationNumbers,
                    customerId = CUSTOMER_ID,
                    shouldRegisterMobileKey = false,
                    deviceId = DEVICE_ID,
                    existingModels = null
            )

            // Verify
            result.verifySuccess {
                this.isEmpty()
            }
        }
    }

    @Test
    fun `given build is called, when fetchTripDetails succeeds with valid housekeeping data, then housekeeping is correctly set on the TripDetailsModel`() {
        // Setup
        registerDefaultValue(
                HotelOpsHouseKeepingOption::class,
                HotelOpsHouseKeepingOption.HA
        )
        registerDefaultValue(
                HotelOpsHouseKeepingService::class,
                HotelOpsHouseKeepingService.FULL
        )
        registerDefaultValue(
                HousekeepingSelection::class,
                HousekeepingSelection.ACCEPTED
        )
        mockFetchTripDetails(isSuccessful = true)
        val expectedHousekeeping = defaultData<TripsHousekeepingDetails>()
                .copy(
                        serviceLevelCode = HotelOpsHouseKeepingService.FULL.rawValue,
                        optionSelected = HousekeepingSelection.ACCEPTED
                )

        runTest {
            // Action
            val result = builder.build(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    customerId = CUSTOMER_ID,
                    shouldRegisterMobileKey = false,
                    deviceId = DEVICE_ID,
                    existingModel = null
            )

            // Verify
            result.verifySuccess {
                this.housekeeping isEqualTo expectedHousekeeping
            }
        }
    }

    @Test
    fun `given build is called, when existingModel has isNewServiceRequestAvailable set to TRUE already, then isNewServiceRequestAvailable is TRUE`() {
        // Setup
        mockFetchTripDetails(isSuccessful = true)
        val existingModel = FakeModels.tripDetailsMock().copy(
                isNewServiceRequestAvailable = true
        )
        runTest {
            // Action
            val result = builder.build(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    customerId = CUSTOMER_ID,
                    shouldRegisterMobileKey = false,
                    deviceId = DEVICE_ID,
                    existingModel = existingModel
            )

            // Verify
            result.verifySuccess {
                this.isNewServiceRequestAvailable isEqualTo true
            }
        }
    }

    @Test
    fun `given build is called, when new and cached service requests do not match in size, then isNewServiceRequestAvailable is TRUE`() {
        // Setup
        mockFetchTripDetails(isSuccessful = true)

        val existingModel = FakeModels.tripDetailsMock().copy(
                isNewServiceRequestAvailable = false,
                serviceRequests = listOf()
        )

        runTest {
            // Action
            val result = builder.build(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    customerId = CUSTOMER_ID,
                    shouldRegisterMobileKey = false,
                    deviceId = DEVICE_ID,
                    existingModel = existingModel
            )

            // Verify
            result.verifySuccess {
                this.isNewServiceRequestAvailable isEqualTo true
            }
        }
    }

    @Test
    fun `given build is called, when new and cached service requests match in size, then isNewServiceRequestAvailable is false`() {
        // Setup
        mockFetchTripDetails(isSuccessful = true)

        val expectedServiceRequestModel = listOf(
                defaultData<ServiceRequestModel>().copy(
                        id = "1234",
                        serviceId = ServiceRequestCategoryType.BATH_TOWEL_SUB_CATEGORY.code,
                        serviceDescription = "Bath Towel",
                        categoryCode = ServiceRequestCategoryType.TOWELS_CATEGORY.code,
                        categoryDescription = "towels"
                ),
                defaultData<ServiceRequestModel>().copy(
                        id = "5678",
                        serviceId = ServiceRequestCategoryType.HAND_TOWEL_SUB_CATEGORY.code,
                        serviceDescription = "Hand Towel",
                        categoryCode = ServiceRequestCategoryType.TOWELS_CATEGORY.code,
                        categoryDescription = "towels"
                )
        )

        val existingModel = FakeModels.tripDetailsMock().copy(
                isNewServiceRequestAvailable = false,
                serviceRequests = expectedServiceRequestModel
        )

        runTest {
            // Action
            val result = builder.build(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    customerId = CUSTOMER_ID,
                    shouldRegisterMobileKey = false,
                    deviceId = DEVICE_ID,
                    existingModel = existingModel
            )

            // Verify
            result.verifySuccess {
                this.isNewServiceRequestAvailable isEqualTo false
            }
        }
    }
}
