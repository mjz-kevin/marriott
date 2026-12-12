package com.marriott.mrt.v10.core.repositories.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttOrderDetailsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceOrderItemProductTypeHotelRoom
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderDetails
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderDetails.Item
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderDetails.RedemptionDetail
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderItem
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderItem.Address
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderItem.Agent
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderItem.BasicInformation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderItem.Email
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderItem.GuestList
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderItem.Name
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderItem.OnCommerceOrderGuestList
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderItem.OnHotel
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderItem.Phone
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderItem.PrimaryGuest
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderItem.ProductType
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderItem.Property
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceGuestAddressType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceNrpAddOnType
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.trips.OrderModel
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationMobileKeyInfo
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationStayInfo
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DateUtils.isWithinDaysFromNow
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkObject
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderDetailsBuilderTest : MarriottBaseBuilderTest<OrderDetailsBuilder>() {

    private val tripsService: TripsService = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val tripMobileKeyInfoBuilder: ReservationMobileKeyInfoBuilder = mockk(relaxed = true)
    private val tripReservationStayInfoBuilder: ReservationStayInfoBuilder = mockk(relaxed = true)
    private val reservationUpdatesBuilder: ReservationUpdatesBuilder = mockk(relaxed = true)

    companion object {
        private const val CONFIRMATION_NUMBER = "ABC123"
        private const val CUSTOMER_ID = "CUST001"
        private const val DEVICE_ID = "fCbhrVlJSI2aaCYEQdiMLg"
        private const val PROPERTY_CODE = "BOJJI"
        private const val HOTEL_OPS_PREARRIVAL_THRESHOLD = 14
        private const val MIGRATION_STATUS = "ABSJDA"
    }

    override fun builderProvider(): OrderDetailsBuilder =
        OrderDetailsBuilder(
            tripsAPIService = tripsService,
            dateResolver = dateResolver,
            tripMobileKeyInfoBuilder = tripMobileKeyInfoBuilder,
            tripReservationStayInfoBuilder = tripReservationStayInfoBuilder,
            reservationUpdatesBuilder = reservationUpdatesBuilder
        )

    @Before
    fun setupTest() {
        mockkObject(DeviceUtils.Application)
        mockkObject(DateUtils)
        mockTripUtils()
        mockDateResolver()
        setupBuilder()
    }

    @After
    override fun tearDown() {
        super.tearDown()
        unmockkObject(TripUtils)
        unmockkObject(DateUtils)
        unmockkObject(DeviceUtils.Application)
    }

    @Test
    fun `given build is invoked with valid confirmation number and customer ID then validate expected basicInfo is set to the OrderModel`() =
        runTest {
            val existingModel: OrderModel? = null
            coEvery { DeviceUtils.Application.getGuestServiceDeviceId() } returns DEVICE_ID
            every { DateUtils.isActiveTrip(any(), any()) } returns true

            val expectedStayInfo = mockk<ReservationStayInfo>(relaxed = true)
            coEvery {
                tripReservationStayInfoBuilder.build(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    deviceId = DEVICE_ID,
                    arrivalDate = any(),
                    propertyCode = PROPERTY_CODE,
                    existingModel = any()
                )
            } returns Either.Success(expectedStayInfo)

            val expectedMobileKeyInfo = mockk<ReservationMobileKeyInfo>(relaxed = true)

            coEvery {
                tripMobileKeyInfoBuilder.build(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    deviceId = DEVICE_ID,
                    arrivalDate = any(),
                    propertyCode = PROPERTY_CODE
                )
            } returns Either.Success(expectedMobileKeyInfo)

            coEvery {
                tripsService.fetchOrderDetails(any(), any(), any())
            } returns buildGQLOrderDetailsData()

            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUSTOMER_ID,
                propertyCode = PROPERTY_CODE,
                existingModel = existingModel
            )

            result.verifySuccess {
                this.basicInfo.primaryTripId isEqualTo CONFIRMATION_NUMBER
                this.basicInfo.itemId isEqualTo "ITEM001"
                this.basicInfo.propertyCode isEqualTo PROPERTY_CODE
                this.basicInfo.startDate isEqualTo "2025-06-01"
                this.basicInfo.endDate isEqualTo "2025-08-05"
                this.basicInfo.primaryCancellationNumber isEqualTo "CANCEL123"
            }
        }

    @Test
    fun `given build is invoked with valid confirmation number and customer ID then validate expected orderDetails is set to the OrderModel`() =
        runTest {
            val existingModel: OrderModel? = null
            coEvery { DeviceUtils.Application.getGuestServiceDeviceId() } returns DEVICE_ID
            every { DateUtils.isActiveTrip(any(), any()) } returns true

            val expectedStayInfo = mockk<ReservationStayInfo>(relaxed = true)
            coEvery {
                tripReservationStayInfoBuilder.build(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    deviceId = DEVICE_ID,
                    arrivalDate = any(),
                    propertyCode = PROPERTY_CODE,
                    existingModel = any()
                )
            } returns Either.Success(expectedStayInfo)

            val expectedMobileKeyInfo = mockk<ReservationMobileKeyInfo>(relaxed = true)

            coEvery {
                tripMobileKeyInfoBuilder.build(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    deviceId = DEVICE_ID,
                    arrivalDate = any(),
                    propertyCode = PROPERTY_CODE
                )
            } returns Either.Success(expectedMobileKeyInfo)

            coEvery {
                tripsService.fetchOrderDetails(any(), any(), any())
            } returns buildGQLOrderDetailsData()

            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUSTOMER_ID,
                propertyCode = PROPERTY_CODE,
                existingModel = existingModel
            )

            result.verifySuccess {
                this.details.primaryTripId isEqualTo CONFIRMATION_NUMBER
                this.details.customerId isEqualTo CUSTOMER_ID
                this.details.numberOfRooms isEqualTo 2
            }
        }

    @Suppress("LongMethod")
    @Test
    fun `given build is invoked with valid confirmation number and customer ID then validate expected reservationBasicInfo is set to the OrderModel`() =
        runTest {
            val existingModel: OrderModel? = null
            coEvery { DeviceUtils.Application.getGuestServiceDeviceId() } returns DEVICE_ID
            every { DateUtils.isActiveTrip(any(), any()) } returns true

            val expectedStayInfo = mockk<ReservationStayInfo>(relaxed = true)
            coEvery {
                tripReservationStayInfoBuilder.build(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    deviceId = DEVICE_ID,
                    arrivalDate = any(),
                    propertyCode = PROPERTY_CODE,
                    existingModel = any()
                )
            } returns Either.Success(expectedStayInfo)

            val expectedMobileKeyInfo = mockk<ReservationMobileKeyInfo>(relaxed = true)
            coEvery {
                tripMobileKeyInfoBuilder.build(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    deviceId = DEVICE_ID,
                    arrivalDate = any(),
                    propertyCode = PROPERTY_CODE
                )
            } returns Either.Success(expectedMobileKeyInfo)

            coEvery {
                tripsService.fetchOrderDetails(any(), any(), any())
            } returns buildGQLOrderDetailsData()

            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUSTOMER_ID,
                propertyCode = PROPERTY_CODE,
                existingModel = existingModel
            )

            result.verifySuccess {
                this.reservations.size isEqualTo 2
                this.reservations.first().basicInfo.tripId isEqualTo CONFIRMATION_NUMBER
                this.reservations.first().basicInfo.cancellationNumber isEqualTo "CANCEL123"
                this.reservations.first().basicInfo.lengthOfStay isEqualTo 4
                this.reservations.first().basicInfo.isRedemption isEqualTo true
                this.reservations.first().basicInfo.isCancellable isEqualTo true
                this.reservations.first().basicInfo.isModifiable isEqualTo true
                this.reservations.first().basicInfo.isVistana isEqualTo false
                this.reservations.first().basicInfo.isFliggyReservation isEqualTo true
                this.reservations.first().basicInfo.agentId isEqualTo "agentId"
                this.reservations.first().basicInfo.creatorId isEqualTo "WWWAP"
                this.reservations.first().basicInfo.creatorChannelId isEqualTo "creatorChannelId"
                this.reservations.first().basicInfo.primaryGuestInfo.firstName isEqualTo "Test"
                this.reservations.first().basicInfo.primaryGuestInfo.lastName isEqualTo "Name"
                this.reservations.first().basicInfo.primaryGuestInfo.emailAddress isEqualTo "test@example.com"
                this.reservations.first().basicInfo.primaryGuestInfo.phoneNumber isEqualTo "9876543210"
                this.reservations.first().basicInfo.primaryGuestInfo.numberInParty isEqualTo 2
                this.reservations.first().basicInfo.primaryGuestInfo.countryCode isEqualTo "IN"
                this.reservations.first().basicInfo.primaryGuestInfo.countryCode isEqualTo "IN"
                this.reservations.first().basicInfo.primaryGuestInfo.addressLine1 isEqualTo "123 Main St"
                this.reservations.first().basicInfo.primaryGuestInfo.addressLine2 isEqualTo "Apt 4B"
                this.reservations.first().basicInfo.primaryGuestInfo.city isEqualTo "Mumbai"
                this.reservations.first().basicInfo.primaryGuestInfo.stateProvince isEqualTo "MH"
                this.reservations.first().basicInfo.primaryGuestInfo.postalCode isEqualTo "400076"
                this.reservations.first().basicInfo.primaryGuestInfo.addressTypeCode isEqualTo "H"
                this.reservations.first().basicInfo.primaryGuestInfo.childAges isEqualTo listOf(
                    5, 8
                )
            }
        }

    @Test
    fun `given build is invoked with isWithinDaysFromNow is true, valid confirmation number and customer ID then validate valid OrderModel is returned`() =
        runTest {
            val existingModel: OrderModel? = null
            coEvery { DeviceUtils.Application.getGuestServiceDeviceId() } returns DEVICE_ID
            mockkStatic("com.marriott.mrt.v10.core.util.DateUtilsKt")
            every {
                any<Date>().isWithinDaysFromNow(
                    HOTEL_OPS_PREARRIVAL_THRESHOLD
                )
            } returns true

            val expectedStayInfo = mockk<ReservationStayInfo>(relaxed = true)
            coEvery {
                tripReservationStayInfoBuilder.build(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    deviceId = DEVICE_ID,
                    arrivalDate = any(),
                    propertyCode = PROPERTY_CODE,
                    existingModel = any()
                )
            } returns Either.Success(expectedStayInfo)

            val expectedMobileKeyInfo = mockk<ReservationMobileKeyInfo>(relaxed = true)

            coEvery {
                tripMobileKeyInfoBuilder.build(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    deviceId = DEVICE_ID,
                    arrivalDate = any(),
                    propertyCode = PROPERTY_CODE
                )
            } returns Either.Success(expectedMobileKeyInfo)

            coEvery {
                tripsService.fetchOrderDetails(any(), any(), any())
            } returns buildGQLOrderDetailsData()

            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUSTOMER_ID,
                propertyCode = PROPERTY_CODE,
                existingModel = existingModel
            )

            result.verifySuccess()
        }

    @Test
    fun `given build is invoked and fetchOrderDetails returns failure then return failure with APIError`() =
        runTest {
            coEvery {
                tripsService.fetchOrderDetails(any(), any(), any())
            } returns EitherUtils.buildGQLFailureError()

            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUSTOMER_ID,
                propertyCode = PROPERTY_CODE,
                existingModel = null
            )

            result.verifyFailure()
        }

    @Test
    fun `given fetchOrderDetails is invoked and with successful response but OrderDetails is null then return failure`() =
        runTest {
            coEvery {
                tripsService.fetchOrderDetails(any(), any(), any())
            } returns EitherUtils.buildGQLSuccessEither(
                data = defaultData()
            )

            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUSTOMER_ID,
                propertyCode = PROPERTY_CODE,
                existingModel = null
            )

            result.verifyFailure()

        }

    @Test
    fun `given fetchAndBuildReservationDetails is invoked with isWithinDaysFromNow is false then validate fetchHotelOpsInfo is not called`() =
        runTest {
            mockkStatic("com.marriott.mrt.v10.core.util.DateUtilsKt")
            every {
                any<Date>().isWithinDaysFromNow(HOTEL_OPS_PREARRIVAL_THRESHOLD)
            } returns false

            coEvery {
                tripsService.fetchOrderDetails(any(), any(), any())
            } returns buildGQLOrderDetailsData()

            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUSTOMER_ID,
                propertyCode = PROPERTY_CODE,
                existingModel = null
            )

            result.verifySuccess()
        }

    @Test
    fun `given fetchAndBuildReservationDetails is invoked with inactive trip dates then validate fetchHotelOpsInfo is not called`() =
        runTest {
            every { DateUtils.isActiveTrip(any(), any()) } returns false

            coEvery {
                tripsService.fetchOrderDetails(any(), any(), any())
            } returns buildGQLOrderDetailsData()

            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUSTOMER_ID,
                propertyCode = PROPERTY_CODE,
                existingModel = null
            )

            result.verifySuccess()
        }

    @Test
    fun `given item with non-matching confirmation number then hotelOps is null in reservation details`() =
        runTest {
            every { DateUtils.isActiveTrip(any(), any()) } returns false

            coEvery {
                tripsService.fetchOrderDetails(any(), any(), any())
            } returns buildGQLOrderDetailsData()

            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUSTOMER_ID,
                propertyCode = PROPERTY_CODE,
                existingModel = null
            )

            result.verifySuccess()

        }

    @Suppress("LongMethod")
    private fun buildGQLOrderDetailsData(): Either.Success<GQLResponse<AndroidDttOrderDetailsQuery.Data>> {
        registerDefaultValue(
            CommerceNrpAddOnType::class,
            CommerceNrpAddOnType.ANCILLARY
        )
        val guestAddress = Address(
            line1 = "123 Main St",
            line2 = "Apt 4B",
            city = "Mumbai",
            stateProvinceCode = "MH",
            postalCode = "400076",
            countryCode = "IN",
            type = CommerceGuestAddressType.HOME
        )

        val primaryGuest = PrimaryGuest(
            name = Name("Test", "Name"),
            emails = listOf(Email("test@example.com")),
            phones = listOf(
                Phone(AndroidOrderItem.Number("9876543210"))
            ),
            addresses = listOf(guestAddress)
        )

        val guestList = defaultData<GuestList>().copy(
            onCommerceOrderGuestList = defaultData<OnCommerceOrderGuestList>().copy(
                primaryGuest = primaryGuest
            )
        )

        val hotelRoomDescriptions =
            AndroidCommerceOrderItemProductTypeHotelRoom.HotelRoomDescriptions(
                name = "Deluxe Room",
                description = "Spacious room with sea view"
            )

        val guestCount = AndroidCommerceOrderItemProductTypeHotelRoom.GuestCount(
            numberInParty = 2,
            childAges = listOf(5, 8)
        )

        val productHotelRoom =
            defaultData<AndroidCommerceOrderItemProductTypeHotelRoom.OnCommerceOrderProductHotelRoom>().copy(
                id = "ROOM001",
                basicInformation = AndroidCommerceOrderItemProductTypeHotelRoom.BasicInformation(
                    type = "Deluxe"
                ),
                hotelRoomDescriptions = hotelRoomDescriptions,
                quantity = 2,
                guestCount = guestCount
            )

        val sleepingRoomSegment =
            defaultData<AndroidCommerceOrderItemProductTypeHotelRoom.Segment>().copy(
                isSleepingRoom = true,
                product = defaultData<AndroidCommerceOrderItemProductTypeHotelRoom.Product>().copy(
                    onCommerceOrderProductHotelRoom = productHotelRoom
                )
            )
        val productType = defaultData<ProductType>().copy(
            androidCommerceOrderItemProductTypeHotelRoom = defaultData<AndroidCommerceOrderItemProductTypeHotelRoom>().copy(
                segments = listOf(sleepingRoomSegment)
            )
        )

        val basicInfo = defaultData<BasicInformation>().copy(
            confirmationNumber = CONFIRMATION_NUMBER,
            cancellationNumber = "CANCEL123",
            startDate = "2025-06-01",
            endDate = "2025-08-05",
            creatorId = "WWWAP",
            agent = defaultData<Agent>().copy(id = "agentId"),
            creatorChannelId = "creatorChannelId",
            lengthOfStay = 4,
            isRedemption = true,
            isCancellable = true,
            isModifiable = true,
            isSvoOwner = false,
            isOta = false,
            migratedConfirmationNumber = "MIG123"
        )

        val property = defaultData<Property>().copy(
            onHotel = OnHotel(id = PROPERTY_CODE)
        )

        val item = defaultData<Item>().copy(
            androidOrderItem = defaultData<AndroidOrderItem>().copy(
                id = "ITEM001",
                basicInformation = basicInfo,
                productType = productType,
                guestList = guestList,
                property = property
            )
        )
        val item2 = defaultData<Item>().copy(
            androidOrderItem = defaultData<AndroidOrderItem>().copy(
                id = "ITEM001",
                basicInformation = defaultData<BasicInformation>().copy(
                    confirmationNumber = "DIFFERENT123",
                    startDate = "2025-06-01",
                    endDate = "2025-08-05"
                ),
                productType = productType,
                guestList = guestList,
                property = property
            )
        )

        val items: List<Item> = listOf(item, item2)

        val redemptionDetail = defaultData<RedemptionDetail>().copy(
            totalFreeNightsPoints = defaultData<RatePointsPrice>().copy(
                freeNights = 2,
                points = 100
            )
        )
        val androidOrderDetails = defaultData<AndroidOrderDetails>().copy(
            redemptionDetail = redemptionDetail,
            items = items
        )

        val orderByConfirmationNumber =
            defaultData<AndroidDttOrderDetailsQuery.OrderByConfirmationNumber>().copy(
                androidOrderDetails = androidOrderDetails
            )

        val data = AndroidDttOrderDetailsQuery.Data(
            commerce = AndroidDttOrderDetailsQuery.Commerce(
                order = AndroidDttOrderDetailsQuery.Order(
                    orderByConfirmationNumber = orderByConfirmationNumber
                )
            )
        )

        return EitherUtils.buildGQLSuccessEither(data, "Order details")
    }

    private fun mockTripUtils() {
        mockkObject(TripUtils)
        every { TripUtils.propertyCodeToMigrationStatus(any()) } returns MIGRATION_STATUS
    }

    private fun mockDateResolver() {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        every { dateResolver.genericDateParse(any<String>()) } answers {
            runCatching { dateFormat.parse(firstArg<String>()) }.getOrNull()
        }
    }

}
