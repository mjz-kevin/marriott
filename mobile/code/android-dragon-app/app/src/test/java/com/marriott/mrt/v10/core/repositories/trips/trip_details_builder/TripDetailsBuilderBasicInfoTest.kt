package com.marriott.mrt.v10.core.repositories.trips.trip_details_builder

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttTripDetailsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelOpsStay
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderInfo
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceGuestAddressType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderByConfirmationNumberInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceProductRateSource
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.gql.newApolloError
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
import com.marriott.mrt.v10.core.persistence.models.trips.ProductRateSource
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.repositories.trips.TripDetailsBuilder
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for TripDetailsBuilder covering BasicInfo Fields
 */
class TripDetailsBuilderBasicInfoTest : MarriottBaseBuilderTest<TripDetailsBuilder>() {
    private val tripsAPIService: TripsService = mockk(relaxed = true)
    private val mobileKeyRepo: MobileKeyRepository = mockk(relaxed = true)
    private val propertyInfoDao: PropertyInfoDao = mockk(relaxed = true)
    private val nuaStatusDao: NUAStatusDao = mockk(relaxed = true)
    private val configDao: ConfigDao = mockk(relaxed = true)
    private val tripDao: TripsDao = mockk(relaxed = true)
    private val rewardsDao: RewardsDao = mockk(relaxed = true)
    private val propertyPoliciesDao: PropertyPoliciesDao = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)

    companion object {
        private const val ORDER_ID = "1"
        private const val CONFIRMATION_NUMBER = "90000000"
        private const val CUSTOMER_ID = "5234444"
        private const val DEVICE_ID = "czlBiMGnTGqR-XmZwjN66f"
        private const val DEFAULT_ANY = "default"
        private const val DEFAULT_ERROR_TEXT = "Failed"
        private const val HOME_ADDRESS_TYPE_CODE = "H"
        private const val PRIMARY_ALPHANUMERIC_TRIP_ID = "ABCDE"
        private const val SECONDARY_ALPHANUMERIC_TRIP_ID = "BCDEF"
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
        registerDefaultValue(Any::class, DEFAULT_ANY)
        registerDefaultValue(
            TripStatus::class,
            TripStatus.ACTIVE
        )
        registerDefaultValue(
            TripsModel::class,
            defaultData<TripsModel>()
        )
        coEvery { tripDao.getTrips(any()) } returns defaultData<TripsModel>()
        setupBuilder()
    }

    private val productInfo = AndroidOrderInfo.Product(
        __typename = "CommerceOrderProductHotelRoom",
        onCommerceOrderProductHotelRoom = AndroidOrderInfo.OnCommerceOrderProductHotelRoom(
            id = "productId",
            basicInformation = null,
            hotelRoomDescriptions = null,
            rate = null,
            rateDetails = null,
            termsAndConditions = null,
            quantity = 1,
            totalPricing = null,
            guestCount = AndroidOrderInfo.GuestCount(
                numberInParty = 3,
                childAges = listOf(5, 6, 7)
            )
        ),
        onHotelRoomNrpAddOns = null
    )

    private val orderInfoPrimaryGuest = AndroidOrderInfo.PrimaryGuest(
        name = AndroidOrderInfo.Name(
            givenName = "guestGivenName",
            surname = "guestSurName"
        ),
        addresses = listOf(
            defaultData<AndroidOrderInfo.Address>().copy(
                line1 = "Bethesda",
                line2 = "Wisconsin",
                countryCode = "US",
                city = "Bethesda",
                stateProvinceCode = "MD",
                postalCode = "23777",
                type = CommerceGuestAddressType.HOME
            )
        ),
        emails = listOf(
            defaultData<AndroidOrderInfo.Email>().copy(
                address = "xyz@marriott.com"
            )
        ),
        phones = listOf(
            defaultData<AndroidOrderInfo.Phone>().copy(
                number = AndroidOrderInfo.Number(
                    number = "122333"
                )
            )
        )
    )

    @Test
    fun `when fetchTripDetails succeeds, assert the expected TripsBasicInfo for the trip is correctly set to TripDetailsModel`() {
        registerDefaultBasicInfo()
        registerDefaultProductInfo()
        mockFetchTripDetails()
        runTest {
            // Action
            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUSTOMER_ID,
                shouldRegisterMobileKey = false,
                deviceId = DEVICE_ID,
                existingModel = null

            )
            result.verifySuccess {
                this.confirmationNumber isEqualTo CONFIRMATION_NUMBER
                this.customerId isEqualTo CUSTOMER_ID
                this.isCancellable isEqualTo true
                this.isModifiable isEqualTo true
                this.isOTA isEqualTo false
                this.lengthOfStay isEqualTo 2
                this.isRedemption isEqualTo false
                this.isVistana isEqualTo false
                this.creatorId isEqualTo "WWWAP"
                this.creatorChannelId isEqualTo ""
                this.cancellationNumber isEqualTo ""
                this.numberOfRooms isEqualTo 1
                this.isFliggyReservation isEqualTo true //creatorId is "WWWAP"
                this.productId isEqualTo "productId"
                this.accertifyTransactionId isEqualTo "testAccertifyId"
                this.sourceOfRate isEqualTo ProductRateSource.MARSHA
                this.orderRevisionNumber isEqualTo 3
                this.reservationRevisionNumber isEqualTo 2
            }
        }
    }

    @Test
    fun `when buildList is called and fetchTripDetails succeeds, assert the expected BasicInfo for the trip is correctly set to TripDetailsModel`() {
        registerDefaultBasicInfo()
        mockFetchTripDetails()
        val listOfConfirmationNumbers = listOf(CONFIRMATION_NUMBER)
        runTest {
            // Action
            val result = builder.buildList(
                confirmationNumbers = listOfConfirmationNumbers,
                customerId = CUSTOMER_ID,
                shouldRegisterMobileKey = false,
                deviceId = DEVICE_ID,
                existingModels = null
            )

            result.verifySuccess {
                this.first().confirmationNumber isEqualTo CONFIRMATION_NUMBER
                this.first().isCancellable isEqualTo true
                this.first().isModifiable isEqualTo true
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds, assert the primary Guest Info fields for the trip is correctly set to TripDetailsModel`() {
        registerDefaultProductInfo()
        registerDefaultValue(
            AndroidOrderInfo.GuestList::class,
            AndroidOrderInfo.GuestList(
                __typename = "CommerceOrderGuestList",
                onCommerceOrderGuestList = AndroidOrderInfo.OnCommerceOrderGuestList(
                    primaryGuest = orderInfoPrimaryGuest
                )
            )
        )
        mockFetchTripDetails()
        runTest {
            // Action
            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUSTOMER_ID,
                shouldRegisterMobileKey = false,
                deviceId = DEVICE_ID,
                existingModel = null

            )
            result.verifySuccess {
                with(this.primaryGuestInfo) {
                    addressLine1 isEqualTo "Bethesda"
                    addressLine2 isEqualTo "Wisconsin"
                    countryCode isEqualTo "US"
                    city isEqualTo "Bethesda"
                    stateProvince isEqualTo "MD"
                    postalCode isEqualTo "23777"
                    addressTypeCode isEqualTo HOME_ADDRESS_TYPE_CODE
                    emailAddress isEqualTo "xyz@marriott.com"
                    phoneNumber isEqualTo "122333"
                    numberInParty isEqualTo 3
                    childAges isEqualTo listOf(5, 6, 7)
                }
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds, assert the expected Stay Fields for the trip are correctly set to TripDetailsModel`() {
        registerDefaultCheckIn()
        registerDefaultValue(
            AndroidHotelOpsStay.CheckOut::class,
            defaultData<AndroidHotelOpsStay.CheckOut>().copy(
                departureTime = "18:00:00",
            )
        )
        registerDefaultEligibilityInfo()
        mockFetchTripDetails()
        runTest {
            // Action
            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUSTOMER_ID,
                shouldRegisterMobileKey = false,
                deviceId = DEVICE_ID,
                existingModel = null
            )
            result.verifySuccess {
                this.isMobileDiningEnabled isEqualTo true
                this.hasUserSetCheckOutTime isEqualTo true
                this.isLateCheckoutConfirmed isEqualTo true
                this.estimatedTimeOfArrival isEqualTo "16:00:00"
                this.estimatedTimeOfDeparture isEqualTo "18:00:00"
            }
        }
    }

    @Test
    fun `assert primary item is retrieved for multiple items in an order`() {
        registerDefaultBasicInfo()
        registerDefaultProductInfo()
        mockFetchTripDetails(isMRB = true)
        runTest {
            // Action
            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUSTOMER_ID,
                shouldRegisterMobileKey = false,
                deviceId = DEVICE_ID,
                existingModel = null
            )
            result.verifySuccess {
                //Have set cancellable and modifiable to false for the trip with lowest confirmation number
                //Rest are set to true by default
                this.confirmationNumber isEqualTo CONFIRMATION_NUMBER
                this.numberOfRooms isEqualTo 3
            }
        }
    }

    @Test
    fun `assert canceled items are ignored when calculating number of rooms`() {
        registerDefaultBasicInfo()
        registerDefaultProductInfo()
        mockFetchTripDetails(isMRB = true, itemList = buildAlphaNumericWithCanceledItemList())
        runTest {
            // Action
            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUSTOMER_ID,
                shouldRegisterMobileKey = false,
                deviceId = DEVICE_ID,
                existingModel = null
            )

            result.verifySuccess {
                this.numberOfRooms isEqualTo 2
            }
        }
    }

    @Test
    fun `assert error on success with null commerce order`() {
        val errorMsg = "null order"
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
        } returns buildSuccessfulNullCommerceOrder(errorMsg)

        runTest {
            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUSTOMER_ID,
                shouldRegisterMobileKey = false,
                deviceId = DEVICE_ID,
                existingModel = null
            )
            result.verifyError(message = errorMsg)
        }
    }

    @Test
    fun `assert error on success with empty Items List in Order`() {
        val errorMsg = "Empty Item List"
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
        } returns buildSuccessfulOrderWithEmptyItemList(errorMsg)

        runTest {
            val result = builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUSTOMER_ID,
                shouldRegisterMobileKey = false,
                deviceId = DEVICE_ID,
                existingModel = null
            )
            result.verifyError(message = errorMsg)
        }
    }

    /**
     * Mocks the fetchTripDetails call and sets up the necessary default data for the output of that call
     *
     * @param isSuccessful: true if we want the fetchTripDetails call to be successful
     * @param isMRB: true if we need more items in an order for MultiRoom scenario
     * @param itemList: the item list to be returned. defaults to [buildItemList] if not provided
     */
    private fun mockFetchTripDetails(
        isSuccessful: Boolean = true,
        isMRB: Boolean = false,
        itemList: List<AndroidOrderInfo.Item> = buildItemList(isMRB)
    ) {
        registerDefaultValue(
            AndroidOrderInfo::class,
            defaultData<AndroidOrderInfo>().copy(
                items = itemList,
                id = ORDER_ID,
                numberOfRooms = itemList.size,
                orderRevisionNumber = 3
            )
        )

        val expectedOutput: Either<GQLResponse<AndroidDttTripDetailsQuery.Data>, GQLError> =
            if (isSuccessful) {
                EitherUtils.buildGQLSuccessEither(
                    defaultData<AndroidDttTripDetailsQuery.Data>()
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

    /**
    Builds item list for orderInfo based on SingleRoom or MultiRoom reservation
    @param isMRB: true if we need more items in an order for MultiRoom scenario
     */
    private fun buildItemList(isMRB: Boolean = false): List<AndroidOrderInfo.Item> {
        val itemList = mutableListOf(
            defaultData<AndroidOrderInfo.Item>().copy(
                id = "$CONFIRMATION_NUMBER.=abcdefghijk",
                paymentTrackingId = "testAccertifyId",
                reservationRevisionNumber = 2,
                basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                    confirmationNumber = CONFIRMATION_NUMBER,
                    isCancellable = true,
                    isModifiable = true
                )
            )
        )
        if (isMRB) {
            //Add few more items if it is MRB
            itemList.add(
                defaultData<AndroidOrderInfo.Item>().copy(
                    //Making it the lowest confirmation number
                    id = (CONFIRMATION_NUMBER.toInt() - 1).toString() + ".=abcdefghijky",
                    basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                        //default it to false for trip with lowest confirmation number for testing
                        confirmationNumber = (CONFIRMATION_NUMBER.toInt() - 1).toString(),
                        isCancellable = false,
                        isModifiable = false
                    ),
                    reservationRevisionNumber = 2

                )
            )
            itemList.add(
                defaultData<AndroidOrderInfo.Item>().copy(
                    id = CONFIRMATION_NUMBER + 1 + ".=abcdefghijklmnz",
                    basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                        confirmationNumber = CONFIRMATION_NUMBER + 1,
                        isCancellable = true,
                        isModifiable = true
                    )
                )
            )
        }
        return itemList
    }

    private fun buildAlphaNumericWithCanceledItemList(): List<AndroidOrderInfo.Item> = listOf(
        defaultData<AndroidOrderInfo.Item>().copy(
            id = "$CONFIRMATION_NUMBER.=abcdefghijk",
            basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                cancellationNumber = "12345",
            )
        ),
        defaultData<AndroidOrderInfo.Item>().copy(
            id = "$SECONDARY_ALPHANUMERIC_TRIP_ID.=abcdefghijklmnz",
            basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                confirmationNumber = SECONDARY_ALPHANUMERIC_TRIP_ID
            )
        ),
        defaultData<AndroidOrderInfo.Item>().copy(
            id = "$PRIMARY_ALPHANUMERIC_TRIP_ID.=abcdefghijky",
            basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                confirmationNumber = PRIMARY_ALPHANUMERIC_TRIP_ID,
            )
        )
    )

    /**
     * Returns null commerce order on success
     */
    private fun buildSuccessfulNullCommerceOrder(
        errorMsg: String
    ): Either.Success<GQLResponse<AndroidDttTripDetailsQuery.Data>> {
        val orderByConfirmationNumber = AndroidDttTripDetailsQuery.OrderByConfirmationNumber(
            __typename = "AndroidOrderInfo",
            androidOrderInfo = null,
            androidDttResponseStatus = null,
        )
        val order = AndroidDttTripDetailsQuery.Order(
            orderByConfirmationNumber = orderByConfirmationNumber
        )

        val responseData = AndroidDttTripDetailsQuery.Data(
            AndroidDttTripDetailsQuery.Commerce(
                order = order
            )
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

    /**
     * Returns commerce order with empty items on success
     */
    private fun buildSuccessfulOrderWithEmptyItemList(
        errorMsg: String
    ): Either.Success<GQLResponse<AndroidDttTripDetailsQuery.Data>> {
        val orderByConfirmationNumber = AndroidDttTripDetailsQuery.OrderByConfirmationNumber(
            __typename = "AndroidOrderInfo",
            androidOrderInfo = defaultData<AndroidOrderInfo>().copy(
                id = "123",
                items = emptyList()
            ),
            androidDttResponseStatus = null
        )
        val order = AndroidDttTripDetailsQuery.Order(
            orderByConfirmationNumber = orderByConfirmationNumber
        )

        val responseData = AndroidDttTripDetailsQuery.Data(
            AndroidDttTripDetailsQuery.Commerce(
                order = order
            )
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

    /**
     * Register some default values for Product, Segments[] and ProductType
     */
    private fun registerDefaultProductInfo() {
        registerDefaultValue(
            AndroidOrderInfo.Segment::class,
            AndroidOrderInfo.Segment(
                isSleepingRoom = true,
                product = productInfo,
                addOns = listOf(defaultData<AndroidOrderInfo.AddOn>()),
                availableAddOns = null
            )
        )
        registerDefaultValue(
            AndroidOrderInfo.ProductType::class,
            AndroidOrderInfo.ProductType(
                __typename = "CommerceOrderItemProductTypeHotelRoom",
                onCommerceOrderItemProductTypeHotelRoom = AndroidOrderInfo.OnCommerceOrderItemProductTypeHotelRoom(
                    segments = listOf(
                        defaultData<AndroidOrderInfo.Segment>()
                    ),
                    hotelOperations = null,
                    reservationType = null
                )
            )
        )
    }

    /**
     * Register some default values for BasicInfo for an order
     */
    private fun registerDefaultBasicInfo() {
        registerDefaultValue(
            AndroidOrderInfo.BasicInformation::class,
            AndroidOrderInfo.BasicInformation(
                agent = null,
                isCancellable = true,
                isModifiable = true,
                isOta = false,
                lengthOfStay = 2,
                isRedemption = false,
                isSvoOwner = false,
                creatorId = "WWWAP",
                creatorChannelId = null,
                cancellationNumber = "",
                startDate = "05/01/2024",
                endDate = "05/02/2024",
                confirmationNumber = CONFIRMATION_NUMBER,
                migratedConfirmationNumber = "",
                sourceOfRate = CommerceProductRateSource.MARSHA
            )
        )
    }

    /**
     * Register some default values for CheckIn for an order
     */
    private fun registerDefaultCheckIn() {
        registerDefaultValue(
            AndroidHotelOpsStay.CheckIn::class,
            defaultData<AndroidHotelOpsStay.CheckIn>().copy(
                isLateCheckOutRequested = true,
                isLateCheckOutConfirmed = true,
                estimatedArrivalTime = "16:00:00",
                lateCheckOutTime = "18:00:00",
                estimatedArrivalDate = "05/01/2024"
            )
        )
    }

    /**
     * Register some default values for EligibilityInfo for an order
     */
    private fun registerDefaultEligibilityInfo() {
        registerDefaultValue(
            AndroidHotelOpsStay.EligibilityInfo::class,
            AndroidHotelOpsStay.EligibilityInfo(
                isMobileDiningEnabled = true,
                isDeviceRegistered = false,
                isCheckOutEligible = false,
                isParkingOfferedAtProperty = false,
                isServiceRequestEnabled = true,
                isHouseKeepingServiceOffered = null,
                canRequestDigitalKey = null,
                isCurrencyChangeAllowed = null
            )
        )
    }
}
