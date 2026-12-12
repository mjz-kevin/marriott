package com.marriott.mrt.v10.core.repositories.trips

import com.marriott.mrt.MainApplication
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttReservationDetailsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttReservationDetailsQuery.Commerce
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttReservationDetailsQuery.Item
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttReservationDetailsQuery.OnCommerceOrder
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttReservationDetailsQuery.Order
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttReservationDetailsQuery.OrderByConfirmationNumber
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceOrderItemProductTypeHotelRoom
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderItem
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderItem.BasicInformation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderItem.OnHotel
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderItem.ProductType
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderItem.Property
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceNrpAddOnType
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
import com.marriott.mrt.v10.core.persistence.daos.user.RewardsDao
import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus
import com.marriott.mrt.v10.core.persistence.models.trips.GuestStayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.HousekeepingSelection
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationDetails
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationMobileKeyInfo
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationStatus
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationStayInfo
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationType
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdate
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateType
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkObject
import io.mockk.unmockkStatic
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test

class ReservationDetailsBuilderTest : MarriottBaseBuilderTest<ReservationDetailsBuilder>() {

    private val tripsService: TripsService = mockk(relaxed = true)
    private val configDao: ConfigDao = mockk(relaxed = true)
    private val rewardsDao: RewardsDao = mockk(relaxed = true)
    private val nuaStatusDao: NUAStatusDao = mockk(relaxed = true)
    private val propertyInfoDao: PropertyInfoDao = mockk(relaxed = true)
    private val propertyPoliciesDao: PropertyPoliciesDao = mockk(relaxed = true)
    private val mobileKeyRepository: MobileKeyRepository = mockk(relaxed = true)
    private val tripMobileKeyInfoBuilder: ReservationMobileKeyInfoBuilder = mockk(relaxed = true)
    private val tripReservationStayInfoBuilder: ReservationStayInfoBuilder = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val mainApplication: MainApplication = mockk(relaxed = true)
    private val existingModel: ReservationDetails? = null

    companion object {
        private const val CONFIRMATION_NUMBER = "conf456"
        private const val DEVICE_ID = "device789"
        private const val PROPERTY_CODE = "PROP001"
        private const val CUST_ID = "CUSTOMERID1234"
        private const val MIGRATION_STATUS = "ABSJDA"
    }

    override fun builderProvider(): ReservationDetailsBuilder =
        ReservationDetailsBuilder(
            tripsAPIService = tripsService,
            configDao = configDao,
            rewardsDao = rewardsDao,
            nuaStatusDao = nuaStatusDao,
            propertyInfoDao = propertyInfoDao,
            propertyPoliciesDao = propertyPoliciesDao,
            mobileKeyRepository = mobileKeyRepository,
            tripMobileKeyInfoBuilder = tripMobileKeyInfoBuilder,
            tripReservationStayInfoBuilder = tripReservationStayInfoBuilder,
            contentResolver = contentResolver,
            dateResolver = dateResolver
        )

    @Before
    fun setupTest() {
        mockkStatic(MainApplication::class)
        MainApplication.instance = mainApplication
        mockkObject(DeviceUtils::class)
        mockkObject(DeviceUtils.Application)
        mockkObject(DateUtils)
        mockTripUtils()
        setupBuilder()
        registerDefaultValues()
    }

    @After
    override fun tearDown() {
        super.tearDown()
        unmockkObject(TripUtils)
        unmockkObject(DateUtils)
        unmockkObject(DeviceUtils.Application)
        unmockkStatic(MainApplication::class)
    }

    @Test
    fun `given build is invoked with valid confirmation number then validate response is set to ReservationDetails model`() =
        runTest {
            mockDeviceAndDateUtils()

            val expectedStayInfo = defaultData<ReservationStayInfo>().copy(
                stayStatus = StayStatus.MOBILE_CHECKED_IN,
                guestStayStatus = GuestStayStatus.CHECK_IN_MODIFIABLE,
                isMobileKeySupported = true,
                hasGuestSkippedTheDesk = false
            )
            mockExpectedStayInfo(expectedStayInfo)

            val expectedMobileKeyInfo = defaultData<ReservationMobileKeyInfo>().copy(
                mobileKeyStatus = MobileKeyStatus.KEY_REQUESTED
            )
            mockExpectedMobileKeyInfo(expectedMobileKeyInfo)

            coEvery {
                tripsService.fetchReservationDetails(any(), any(), any())
            } returns buildReservationDetailsData()

            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUST_ID,
                existingModel = existingModel
            )

            result.verifySuccess {
                this.basicInfo.tripId isEqualTo CONFIRMATION_NUMBER
                this.basicInfo.cancellationNumber isEqualTo "cancel123"
                this.basicInfo.lengthOfStay isEqualTo 2
                this.basicInfo.isRedemption isEqualTo true
                this.basicInfo.creatorId isEqualTo "creatorId"
                this.basicInfo.isCancellable isEqualTo true
                this.basicInfo.creatorChannelId isEqualTo "creatorChannelId"
                this.basicInfo.isModifiable isEqualTo true
                this.basicInfo.isOTA isEqualTo true

                this.stayInfo?.isMobileKeySupported isEqualTo true
                this.stayInfo?.guestStayStatus isEqualTo GuestStayStatus.CHECK_IN_MODIFIABLE
            }
        }

    @Test
    fun `given build is invoked and fetchReservationDetails returns failure then return failure with APIError`() =
        runTest {
            coEvery {
                tripsService.fetchReservationDetails(any(), any(), any())
            } returns EitherUtils.buildGQLFailureError()

            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUST_ID,
                existingModel = existingModel
            )

            result.verifyFailure()
        }

    @Test
    fun `given fetchReservationDetails is invoked and with successful response but ReservationDetails model is null then return failure`() =
        runTest {
            coEvery {
                tripsService.fetchReservationDetails(any(), any(), any())
            } returns EitherUtils.buildGQLSuccessEither(
                data = defaultData()
            )

            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUST_ID,
                existingModel = existingModel
            )

            result.verifyFailure()
        }

    @Test
    fun `given build is invoked with isStayInfoEligible is true, valid confirmation number then validate valid ReservationsDetails is returned`() =
        runTest {
            mockDeviceAndDateUtils()

            val expectedStayInfo = mockk<ReservationStayInfo>(relaxed = true)
            mockExpectedStayInfo(expectedStayInfo)

            val expectedMobileKeyInfo = mockk<ReservationMobileKeyInfo>(relaxed = true)
            mockExpectedMobileKeyInfo(expectedMobileKeyInfo)

            coEvery {
                tripsService.fetchReservationDetails(any(), any(), any())
            } returns buildReservationDetailsData()

            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUST_ID,
                propertyCode = PROPERTY_CODE,
                existingModel = existingModel
            )

            result.verifySuccess()
        }

    @Test
    fun `given build is invoked with isStayInfoEligible is false, valid confirmation number then validate valid ReservationsDetails is returned`() =
        runTest {
            every { DateUtils.isActiveTrip(any(), any()) } returns false

            coEvery {
                tripsService.fetchReservationDetails(any(), any(), any())
            } returns buildReservationDetailsData()

            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUST_ID,
                propertyCode = PROPERTY_CODE,
                existingModel = existingModel
            )

            result.verifySuccess()
        }

    @Test
    fun `given stayStatus is PHYSICAL_CHECKED_OUT and isOTA is true then validate trip updates return THANKS_FOR_STAYING_OTA`() =
        runTest {
            mockDeviceAndDateUtils()

            val expectedStayInfo = defaultData<ReservationStayInfo>().copy(
                stayStatus = StayStatus.PHYSICAL_CHECKED_OUT
            )
            mockExpectedStayInfo(expectedStayInfo)

            val expectedMobileKeyInfo = mockk<ReservationMobileKeyInfo>(relaxed = true)
            mockExpectedMobileKeyInfo(expectedMobileKeyInfo)

            coEvery {
                tripsService.fetchReservationDetails(any(), any(), any())
            } returns buildReservationDetailsData()

            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUST_ID,
                propertyCode = PROPERTY_CODE,
                existingModel = existingModel
            )

            result.verifySuccess {
                this.stayInfo?.stayStatus isEqualTo StayStatus.PHYSICAL_CHECKED_OUT
                this.basicInfo.updates.values.first().tripUpdate.name isEqualTo TripUpdate.THANKS_FOR_STAYING_OTA.name
            }
        }

    @Test
    fun `given stayStatus is PHYSICAL_CHECKED_OUT and IS_OTA false then validate trip updates return THANKS_FOR_STAYING`() =
        runTest {
            mockDeviceAndDateUtils()

            val expectedStayInfo = defaultData<ReservationStayInfo>().copy(
                stayStatus = StayStatus.PHYSICAL_CHECKED_OUT
            )
            mockExpectedStayInfo(expectedStayInfo)

            val expectedMobileKeyInfo = mockk<ReservationMobileKeyInfo>(relaxed = true)
            mockExpectedMobileKeyInfo(expectedMobileKeyInfo)

            coEvery {
                tripsService.fetchReservationDetails(any(), any(), any())
            } returns buildReservationDetailsData()

            val basicInformation = defaultData<BasicInformation>().copy(
                confirmationNumber = CONFIRMATION_NUMBER,
                isOta = false
            )

            coEvery {
                tripsService.fetchReservationDetails(any(), any(), any())
            } returns buildReservationDetailsData(basicInformationOverride = basicInformation)

            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUST_ID,
                propertyCode = PROPERTY_CODE,
                existingModel = existingModel
            )

            result.verifySuccess {
                this.stayInfo?.stayStatus isEqualTo StayStatus.PHYSICAL_CHECKED_OUT
                this.basicInfo.updates.values.first().tripUpdate.name isEqualTo TripUpdate.THANKS_FOR_STAYING.name
            }
        }

    @Test
    fun `given mobileKeyStatus is KEY_REQUESTED and stayStatus is MOBILE_CHECKED_IN then validate trip updates return REQUESTED_MOBILE_KEY`() =
        runTest {
            mockDeviceAndDateUtils()
            every { DeviceUtils.hasBluetooth() } returns true

            val expectedStayInfo = defaultData<ReservationStayInfo>().copy(
                stayStatus = StayStatus.MOBILE_CHECKED_IN,
                guestStayStatus = GuestStayStatus.CHECK_IN_MODIFIABLE,
                isMobileKeySupported = true
            )
            mockExpectedStayInfo(expectedStayInfo)

            val expectedMobileKeyInfo = defaultData<ReservationMobileKeyInfo>().copy(
                mobileKeyStatus = MobileKeyStatus.KEY_REQUESTED
            )
            mockExpectedMobileKeyInfo(expectedMobileKeyInfo)

            val basicInformation = defaultData<BasicInformation>().copy(
                confirmationNumber = CONFIRMATION_NUMBER,
                isOta = false
            )

            coEvery {
                tripsService.fetchReservationDetails(any(), any(), any())
            } returns buildReservationDetailsData(basicInformationOverride = basicInformation)

            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUST_ID,
                propertyCode = PROPERTY_CODE,
                existingModel = existingModel
            )

            result.verifySuccess {
                this.basicInfo.updates.values.first().tripUpdate.name isEqualTo TripUpdate.REQUESTED_MOBILE_KEY.name
            }
        }

    @Test
    fun `given hasGuestSkippedTheDesk is false and mobileKeyStatus is KEY_REQUESTED then validate trip updates return FRONT_DESK`() =
        runTest {
            mockDeviceAndDateUtils()
            every { DeviceUtils.hasBluetooth() } returns true

            val expectedStayInfo = defaultData<ReservationStayInfo>().copy(
                stayStatus = StayStatus.NONE,
                guestStayStatus = GuestStayStatus.CHECK_IN_MODIFIABLE,
                isMobileKeySupported = true,
                hasGuestSkippedTheDesk = false
            )
            mockExpectedStayInfo(expectedStayInfo)

            val expectedMobileKeyInfo = defaultData<ReservationMobileKeyInfo>().copy(
                mobileKeyStatus = MobileKeyStatus.KEY_REQUESTED
            )
            mockExpectedMobileKeyInfo(expectedMobileKeyInfo)

            val basicInformation = defaultData<BasicInformation>().copy(
                confirmationNumber = CONFIRMATION_NUMBER,
                isOta = false
            )

            coEvery {
                tripsService.fetchReservationDetails(any(), any(), any())
            } returns buildReservationDetailsData(basicInformationOverride = basicInformation)

            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUST_ID,
                propertyCode = PROPERTY_CODE,
                existingModel = existingModel
            )

            result.verifySuccess {
                this.basicInfo.updates.values.first().tripUpdate.name isEqualTo TripUpdate.FRONT_DESK.name
            }
        }

    @Test
    fun `given mobileKey is not null and mobileKeyStatus is KEY_READY then validate trip updates return ALL_SET`() =
        runTest {
            mockDeviceAndDateUtils()
            every { DeviceUtils.hasBluetooth() } returns true

            val expectedStayInfo = defaultData<ReservationStayInfo>().copy(
                stayStatus = StayStatus.NONE,
                guestStayStatus = GuestStayStatus.CHECK_IN_MODIFIABLE,
                isMobileKeySupported = true,
                hasGuestSkippedTheDesk = true
            )
            mockExpectedStayInfo(expectedStayInfo)

            val expectedMobileKeyInfo = defaultData<ReservationMobileKeyInfo>().copy(
                mobileKeyStatus = MobileKeyStatus.KEY_READY
            )
            mockExpectedMobileKeyInfo(expectedMobileKeyInfo)

            val basicInformation = defaultData<BasicInformation>().copy(
                confirmationNumber = CONFIRMATION_NUMBER,
                isOta = false
            )

            coEvery {
                tripsService.fetchReservationDetails(any(), any(), any())
            } returns buildReservationDetailsData(basicInformationOverride = basicInformation)

            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUST_ID,
                propertyCode = PROPERTY_CODE,
                existingModel = existingModel
            )

            result.verifySuccess {
                this.basicInfo.updates.values.first().tripUpdate.name isEqualTo TripUpdate.ALL_SET.name
            }
        }

    private fun mockExpectedStayInfo(expectedStayInfo: ReservationStayInfo) {
        coEvery {
            tripReservationStayInfoBuilder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                deviceId = DEVICE_ID,
                arrivalDate = any(),
                propertyCode = PROPERTY_CODE,
                existingModel = any()
            )
        } returns Either.Success(expectedStayInfo)
    }

    private fun mockExpectedMobileKeyInfo(expectedMobileKeyInfo: ReservationMobileKeyInfo) {
        coEvery {
            tripMobileKeyInfoBuilder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                deviceId = DEVICE_ID,
                arrivalDate = any(),
                propertyCode = PROPERTY_CODE
            )
        } returns Either.Success(expectedMobileKeyInfo)
    }

    private fun mockDeviceAndDateUtils() {
        coEvery { DeviceUtils.Application.getGuestServiceDeviceId() } returns DEVICE_ID
        every { DateUtils.isActiveTrip(any(), any()) } returns true
    }

    private fun registerDefaultValues() {
        registerDefaultValue(
            StayStatus::class,
            StayStatus.NONE
        )
        registerDefaultValue(
            ReservationStatus::class,
            ReservationStatus.CHECKED_OUT
        )
        registerDefaultValue(
            HousekeepingSelection::class,
            HousekeepingSelection.NONE
        )
        registerDefaultValue(
            TripUpdate::class,
            TripUpdate.ALL_SET
        )
        registerDefaultValue(
            TripUpdateType::class,
            TripUpdateType.INFO
        )
        registerDefaultValue(
            ReservationType::class,
            ReservationType.GROUP
        )
        registerDefaultValue(
            GuestStayStatus::class,
            GuestStayStatus.NONE
        )
        registerDefaultValue(
            CommerceNrpAddOnType::class,
            CommerceNrpAddOnType.UNKNOWN__
        )
    }

    private fun mockTripUtils() {
        mockkObject(TripUtils)
        every { TripUtils.propertyCodeToMigrationStatus(any()) } returns MIGRATION_STATUS
    }

    @Suppress("LongMethod")
    private fun buildReservationDetailsData(
        basicInformationOverride: BasicInformation? = null
    ): Either.Success<GQLResponse<AndroidDttReservationDetailsQuery.Data>> {
        val defaultBasicInformation = defaultData<BasicInformation>().copy(
            confirmationNumber = CONFIRMATION_NUMBER,
            cancellationNumber = "cancel123",
            lengthOfStay = 2,
            isRedemption = true,
            isCancellable = true,
            isModifiable = true,
            isOta = true,
            creatorId = "creatorId",
            creatorChannelId = "creatorChannelId",
            startDate = "2025-09-10",
            endDate = "2025-09-11"
        )

        val androidOrderItem = defaultData<AndroidOrderItem>().copy(
            id = CONFIRMATION_NUMBER,
            property = defaultData<Property>().copy(
                onHotel = defaultData<OnHotel>().copy(
                    id = PROPERTY_CODE
                )
            ),
            basicInformation = basicInformationOverride ?: defaultBasicInformation,
            productType = defaultData<ProductType>().copy(
                androidCommerceOrderItemProductTypeHotelRoom = defaultData<AndroidCommerceOrderItemProductTypeHotelRoom>().copy(
                    segments = listOf(
                        defaultData<AndroidCommerceOrderItemProductTypeHotelRoom.Segment>().copy(
                            isSleepingRoom = true,
                            product = defaultData<AndroidCommerceOrderItemProductTypeHotelRoom.Product>().copy(
                                onCommerceOrderProductHotelRoom = defaultData<AndroidCommerceOrderItemProductTypeHotelRoom.OnCommerceOrderProductHotelRoom>().copy(
                                    id = "productId",
                                    basicInformation = defaultData<AndroidCommerceOrderItemProductTypeHotelRoom.BasicInformation>().copy(
                                        type = "roomType"
                                    ),
                                    hotelRoomDescriptions = defaultData<AndroidCommerceOrderItemProductTypeHotelRoom.HotelRoomDescriptions>().copy(
                                        name = "roomName",
                                        description = "roomDescription"
                                    )
                                )
                            )
                        )
                    ),
                )
            )
        )

        val orderByConfirmationNumber = defaultData<OrderByConfirmationNumber>().copy(
            onCommerceOrder = defaultData<OnCommerceOrder>().copy(
                items = listOf(
                    defaultData<Item>().copy(
                        androidOrderItem = androidOrderItem
                    )
                )
            )
        )

        val commerce =
            defaultData<Commerce>().copy(
                order = defaultData<Order>().copy(
                    orderByConfirmationNumber = orderByConfirmationNumber
                )
            )

        val data = AndroidDttReservationDetailsQuery.Data(
            commerce = commerce
        )

        return EitherUtils.buildGQLSuccessEither(data, "Reservation details info")
    }

}
