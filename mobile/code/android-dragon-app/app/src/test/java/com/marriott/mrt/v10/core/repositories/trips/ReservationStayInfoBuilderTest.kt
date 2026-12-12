package com.marriott.mrt.v10.core.repositories.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttReservationStayInfoQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttReservationStayInfoQuery.GuestServices
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttReservationStayInfoQuery.GuestStay
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttReservationStayInfoQuery.HotelOperations
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelOpsStay
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelOpsStay.CheckIn
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelOpsStay.DigitalKeyInfo
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelOpsStay.DigitalRoom
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelOpsStay.HouseKeeping
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelOpsStay.PmsInfo
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelOpsStay.ServiceRequests
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelOpsStay.StayPropertyFeature
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidServiceRequests
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidServiceRequests.Category
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidServiceRequests.Edge
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidServiceRequests.Node
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidServiceRequests.Service
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidServiceRequests.Status
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ReservationStayStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDigitalKeyVendorType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsHouseKeepingOption
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsHouseKeepingService
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsStayReservationStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsStayStatusType
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.models.trips.GuestStayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.HousekeepingSelection
import com.marriott.mrt.v10.core.persistence.models.trips.ProductRateSource
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationStatus
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationStayInfo
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestCategoryType
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestModel
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestStatus
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateType
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class ReservationStayInfoBuilderTest : MarriottBaseBuilderTest<ReservationStayInfoBuilder>() {

    private val tripsService: TripsService = mockk(relaxed = true)
    private val existingModel: ReservationStayInfo? = null

    companion object {
        private const val CONFIRMATION_NUMBER = "conf456"
        private const val DEVICE_ID = "device789"
        private const val ARRIVAL_DATE = "2025-08-20"
        private const val PROPERTY_CODE = "PROP001"
    }

    override fun builderProvider(): ReservationStayInfoBuilder =
        ReservationStayInfoBuilder(tripsAPIService = tripsService)

    @Before
    fun setupTest() {
        setupBuilder()
        registerDefaultValues()
    }

    @Test
    fun `given build is invoked with valid confirmation number then validate response is set to ReservationMobileKeyInfo model`() =
        runTest {
            coEvery {
                tripsService.fetchReservationStayInfo(input = any())
            } returns buildReservationStayInfoData()

            val result = builder.build(
                CONFIRMATION_NUMBER,
                DEVICE_ID,
                ARRIVAL_DATE,
                PROPERTY_CODE,
                existingModel
            )

            result.verifySuccess {
                this.tripId isEqualTo CONFIRMATION_NUMBER
                this.stayStatus isEqualTo StayStatus.PHYSICAL_CHECKED_IN
                this.reservationStatus isEqualTo ReservationStatus.CHECKED_IN_HOUSE
                this.isMobileDiningEnabled isEqualTo true
                this.isMobileKeySupported isEqualTo true
                this.isNewServiceRequestAvailable isEqualTo false
                this.isPropertyMigrated isEqualTo true
                this.estimatedTimeOfArrival isEqualTo "12:00:00"
                this.estimatedTimeOfDeparture isEqualTo "01:00:00"
                this.isLateCheckoutConfirmed isEqualTo true
                this.hasUserSetCheckOutTime isEqualTo true

                this.housekeeping.isHousekeepingOffered isEqualTo true
                this.housekeeping.serviceLevelCode isEqualTo "FULL"
                this.housekeeping.serviceSource isEqualTo "source"
                this.housekeeping.optionSelected isEqualTo HousekeepingSelection.ACCEPTED
                this.housekeeping.frequencyCode isEqualTo "Daily"
                this.housekeeping.isModifiable isEqualTo true

                this.roomDetails.roomDirections isEqualTo "Go left"
                this.roomDetails.roomNumber isEqualTo "123"
                this.serviceRequests.size isEqualTo 1
                this.serviceRequests.first().issueDate isEqualTo "01-01-2025"
                this.serviceRequests.first().dueDate isEqualTo "01-01-2025"
                this.serviceRequests.first().categoryDescription isEqualTo "description"
            }
        }

    @Test
    fun `given build is invoked and fetchReservationStayInfo returns failure then return failure with APIError`() =
        runTest {
            coEvery {
                tripsService.fetchReservationStayInfo(any())
            } returns EitherUtils.buildGQLFailureError()

            val result = builder.build(
                CONFIRMATION_NUMBER,
                DEVICE_ID,
                ARRIVAL_DATE,
                PROPERTY_CODE,
                existingModel
            )

            result.verifyFailure()
        }

    @Test
    fun `given fetchReservationStayInfo is invoked and with successful response but ReservationStayInfo model is null then return failure`() =
        runTest {
            coEvery {
                tripsService.fetchReservationStayInfo(any())
            } returns EitherUtils.buildGQLSuccessEither(
                data = defaultData()
            )

            val result = builder.build(
                CONFIRMATION_NUMBER,
                DEVICE_ID,
                ARRIVAL_DATE,
                PROPERTY_CODE,
                existingModel
            )

            result.verifyFailure()
        }

    @Test
    fun `given fetchReservationStayInfo is invoked with isLateCheckOutConfirmed is false, valid confirmation number then validate estimatedTimeOfDeparture is takes checkOut departureTime`() =
        runTest {
            val checkInOverride = defaultData<CheckIn>().copy(
                isLateCheckOutConfirmed = false
            )

            coEvery {
                tripsService.fetchReservationStayInfo(input = any())
            } returns buildReservationStayInfoData(checkInOverride)

            val result = builder.build(
                CONFIRMATION_NUMBER,
                DEVICE_ID,
                ARRIVAL_DATE,
                PROPERTY_CODE,
                null
            )
            result.verifySuccess {
                this.estimatedTimeOfDeparture isEqualTo "14:00"
            }
        }

    @Test
    fun `given fetchReservationStayInfo is invoked with valid confirmation number then validate isNewServiceRequestAvailable method returns true for mismatched serviceRequests`() =
        runTest {
            val serviceRequests = defaultData<AndroidServiceRequests>().copy(
                edges = List(5) { defaultData<Edge>() }
            )

            val existingModel = defaultData<ReservationStayInfo>().copy(
                serviceRequests = List(3) { defaultData<ServiceRequestModel>() },
                isNewServiceRequestAvailable = false
            )

            val response =
                buildReservationStayInfoData(serviceRequestsOverride = serviceRequests)

            coEvery { tripsService.fetchReservationStayInfo(any()) } returns response

            val result = builder.build(
                CONFIRMATION_NUMBER,
                DEVICE_ID,
                ARRIVAL_DATE,
                PROPERTY_CODE,
                existingModel
            )

            result.verifySuccess {
                this.isNewServiceRequestAvailable isEqualTo true
            }
        }

    @Test
    fun `given fetchReservationStayInfo is invoked then validate getStayStatus returns MOBILE_CHECKED_IN for PRE_ARRIVAL and CHECK_IN_MODIFIABLE`() =
        runTest {
            val stayStatus = defaultData<ReservationStayStatus>().copy(
                reservationStatus = HotelOpsStayReservationStatus.PRE_ARRIVAL,
                status = HotelOpsStayStatusType.CHECK_IN_MODIFIABLE
            )

            val response = buildReservationStayInfoData(stayStatusOverride = stayStatus)

            coEvery { tripsService.fetchReservationStayInfo(any()) } returns response

            val result = builder.build(
                CONFIRMATION_NUMBER,
                DEVICE_ID,
                ARRIVAL_DATE,
                PROPERTY_CODE,
                null
            )
            result.verifySuccess {
                this.stayStatus isEqualTo StayStatus.MOBILE_CHECKED_IN
            }
        }

    @Test
    fun `given fetchReservationStayInfo is invoked then validate getStayStatus returns PHYSICAL_CHECKED_IN for CHECKED_IN_HOUSE and not CHECK_OUT_ELIGIBLE`() =
        runTest {
            val stayStatus = defaultData<ReservationStayStatus>().copy(
                reservationStatus = HotelOpsStayReservationStatus.CHECKED_IN_HOUSE,
                status = HotelOpsStayStatusType.CHECK_IN_MODIFIABLE
            )

            val response = buildReservationStayInfoData(stayStatusOverride = stayStatus)

            coEvery { tripsService.fetchReservationStayInfo(any()) } returns response

            val result = builder.build(
                CONFIRMATION_NUMBER,
                DEVICE_ID,
                ARRIVAL_DATE,
                PROPERTY_CODE,
                null
            )

            result.verifySuccess {
                this.stayStatus isEqualTo StayStatus.PHYSICAL_CHECKED_IN
            }
        }

    @Test
    fun `given fetchReservationStayInfo is invoked then validate getStayStatus returns MOBILE_CHECKED_OUT for CHECKED_IN_HOUSE and CHECK_OUT_ELIGIBLE`() =
        runTest {
            val stayStatus = defaultData<ReservationStayStatus>().copy(
                reservationStatus = HotelOpsStayReservationStatus.CHECKED_IN_HOUSE,
                status = HotelOpsStayStatusType.CHECK_OUT_ELIGIBLE
            )

            val response = buildReservationStayInfoData(stayStatusOverride = stayStatus)

            coEvery { tripsService.fetchReservationStayInfo(any()) } returns response

            val result = builder.build(
                CONFIRMATION_NUMBER,
                DEVICE_ID,
                ARRIVAL_DATE,
                PROPERTY_CODE,
                null
            )
            result.verifySuccess {
                this.stayStatus isEqualTo StayStatus.MOBILE_CHECKED_OUT
            }
        }

    @Test
    fun `given fetchReservationStayInfo is invoked then validate getStayStatus returns PHYSICAL_CHECKED_OUT for CHECKED_OUT and NONE`() =
        runTest {
            val stayStatus = defaultData<ReservationStayStatus>().copy(
                reservationStatus = HotelOpsStayReservationStatus.CHECKED_OUT,
                status = HotelOpsStayStatusType.NONE
            )

            val response = buildReservationStayInfoData(stayStatusOverride = stayStatus)

            coEvery { tripsService.fetchReservationStayInfo(any()) } returns response

            val result = builder.build(
                CONFIRMATION_NUMBER,
                DEVICE_ID,
                ARRIVAL_DATE,
                PROPERTY_CODE,
                null
            )
            result.verifySuccess {
                this.stayStatus isEqualTo StayStatus.PHYSICAL_CHECKED_OUT
            }
        }

    @Test
    fun `given fetchReservationStayInfo is invoked then validate getStayStatus returns NONE for unmatched combination`() =
        runTest {
            val stayStatus = defaultData<ReservationStayStatus>().copy(
                reservationStatus = HotelOpsStayReservationStatus.CHECKED_OUT,
                status = HotelOpsStayStatusType.CHECK_IN_MODIFIABLE
            )

            val response = buildReservationStayInfoData(stayStatusOverride = stayStatus)

            coEvery { tripsService.fetchReservationStayInfo(any()) } returns response

            val result = builder.build(
                CONFIRMATION_NUMBER,
                DEVICE_ID,
                ARRIVAL_DATE,
                PROPERTY_CODE,
                null
            )
            result.verifySuccess {
                this.stayStatus isEqualTo StayStatus.NONE
            }
        }

    @Suppress("LongMethod")
    private fun buildReservationStayInfoData(
        checkInOverride: CheckIn? = null,
        eligibilityOverride: AndroidHotelOpsStay.EligibilityInfo? = null,
        serviceRequestsOverride: AndroidServiceRequests? = null,
        stayStatusOverride: ReservationStayStatus? = null
    ): Either.Success<GQLResponse<AndroidDttReservationStayInfoQuery.Data>> {
        val defaultCheckIn = defaultData<CheckIn>().copy(
            estimatedArrivalDate = "01-01-2025",
            estimatedArrivalTime = "12:00:00",
            lateCheckOutTime = "01:00:00",
            isLateCheckOutConfirmed = true,
            isLateCheckOutRequested = true
        )

        val hotelOpsStay = defaultData<AndroidHotelOpsStay>().copy(
            houseKeeping = defaultData<HouseKeeping>().copy(
                serviceLevel = HotelOpsHouseKeepingService.FULL,
                source = "source",
                optionSelected = HotelOpsHouseKeepingOption.HA,
                frequency = "Daily",
                isModifiable = true
            ),
            checkIn = checkInOverride ?: defaultCheckIn,
            stayPropertyFeatures = listOf(
                defaultData<StayPropertyFeature>().copy(
                    pmsInfo = defaultData<PmsInfo>().copy(
                        isPropertyMigrated = true
                    )
                )
            ),
            checkOut = defaultData<AndroidHotelOpsStay.CheckOut>().copy(
                departureTime = "14:00"
            ),
            digitalRooms = listOf(
                defaultData<DigitalRoom>().copy(
                    directionsToElevatorsFromFrontEntrance = "Go left",
                    roomNumber = "123"
                )
            ),
            digitalKeyInfo = defaultData<DigitalKeyInfo>().copy(
                vendor = HotelOpsDigitalKeyVendorType.KABA
            ),
            stayStatus = defaultData<AndroidHotelOpsStay.StayStatus>().copy(
                reservationStayStatus = stayStatusOverride
                    ?: defaultData<ReservationStayStatus>().copy(
                        status = HotelOpsStayStatusType.CHECK_IN_ELIGIBLE,
                        reservationStatus = HotelOpsStayReservationStatus.CHECKED_IN_HOUSE
                    )
            ),
            eligibilityInfo = eligibilityOverride
                ?: defaultData<AndroidHotelOpsStay.EligibilityInfo>().copy(
                    isMobileDiningEnabled = true,
                    canRequestDigitalKey = true,
                    isHouseKeepingServiceOffered = true
                ),
            serviceRequests = defaultData<ServiceRequests>().copy(
                androidServiceRequests = serviceRequestsOverride
                    ?: defaultData<AndroidServiceRequests>().copy(
                        edges = listOf(
                            defaultData<Edge>().copy(
                                node = defaultData<Node>().copy(
                                    status = defaultData<Status>().copy(
                                        description = "description",
                                        code = "code"
                                    ),
                                    issueDate = "01-01-2025",
                                    dueDate = "01-01-2025",
                                    service = defaultData<Service>().copy(
                                        category = defaultData<Category>().copy(
                                            description = "description"
                                        )
                                    )
                                )
                            )
                        )
                    )
            )
        )

        val guestServices = defaultData<GuestServices>().copy(
            guestStays = listOf(
                defaultData<GuestStay>().copy(
                    androidHotelOpsStay = hotelOpsStay
                )
            )
        )

        val hotelOperations =
            defaultData<HotelOperations>().copy(
                guestServices = guestServices
            )

        val data = AndroidDttReservationStayInfoQuery.Data(
            hotelOperations = hotelOperations
        )

        return EitherUtils.buildGQLSuccessEither(data, "Reservation stay info")
    }

    private fun registerDefaultValues() {
        registerDefaultValue(
            HotelOpsDigitalKeyVendorType::class,
            HotelOpsDigitalKeyVendorType.KABA
        )
        registerDefaultValue(
            StayStatus::class,
            StayStatus.NONE
        )
        registerDefaultValue(
            GuestStayStatus::class,
            GuestStayStatus.NONE
        )
        registerDefaultValue(
            ReservationStatus::class,
            ReservationStatus.UNKNOWN
        )
        registerDefaultValue(
            HousekeepingSelection::class,
            HousekeepingSelection.NONE
        )
        registerDefaultValue(
            TripUpdateType::class,
            TripUpdateType.INFO
        )
        registerDefaultValue(
            ServiceRequestStatus::class,
            ServiceRequestStatus.UNKNOWN
        )
        registerDefaultValue(
            ServiceRequestCategoryType::class,
            ServiceRequestCategoryType.TOWELS_CATEGORY
        )
        registerDefaultValue(
            ProductRateSource::class,
            ProductRateSource.UNKNOWN
        )
        registerDefaultValue(
            ProductRateSource::class,
            ProductRateSource.UNKNOWN
        )
        registerDefaultValue(
            HotelOpsStayStatusType::class,
            HotelOpsStayStatusType.NONE
        )
        registerDefaultValue(
            HotelOpsStayReservationStatus::class,
            HotelOpsStayReservationStatus.CHECKED_OUT
        )
    }

}
