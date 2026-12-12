package com.marriott.mrt.v10.core.repositories.trips.trip_details_builder

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttTripDetailsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttMonetaryAmount
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelOpsStay
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoomNrpAddOns
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidLookup
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderInfo
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderInfo.OnCommerceOrderItemProductTypeHotelRoom
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderInfo.OnHotelOpsDigitalKeyDetail
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderInfo.Stay
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidParkingOption
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ReservationStayStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceNrpAddOnType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderByConfirmationNumberInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDigitalKeyInfoStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDigitalKeyStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDigitalKeyVendorType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsHouseKeepingOption
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsHouseKeepingService
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsStayReservationStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsStayStatusType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ProductAddOnRequestStatus
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNotEqualTo
import com.marriott.mrt.core_test.isNotNull
import com.marriott.mrt.v10.core.models.persistence.property.PropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyPoliciesDao
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.daos.config.ConfigDao
import com.marriott.mrt.v10.core.persistence.daos.suite_night.NUAStatusDao
import com.marriott.mrt.v10.core.persistence.daos.trips.TripsDao
import com.marriott.mrt.v10.core.persistence.daos.user.RewardsDao
import com.marriott.mrt.v10.core.persistence.models.mobile_key.DeviceRegistrationStatus
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProductRate
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProductTypeEnum
import com.marriott.mrt.v10.core.persistence.models.reservation.toRatePrice
import com.marriott.mrt.v10.core.persistence.models.trips.HousekeepingSelection
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsHousekeepingDetails
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.repositories.trips.TripDetailsBuilder
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.model.property.HousekeepingType
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/**
 * Unit tests for TripDetailsBuilder covering ProductDetails, RoomDetails and Parking options.
 */
class TripDetailsBuilderProductDetailsTest : MarriottBaseBuilderTest<TripDetailsBuilder>() {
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
        private const val CONFIRMATION_NUMBER = "90000000"
        private const val CHILD_CONFIRMATION_NUMBER = "90000001"
        private const val CUSTOMER_ID = "5234444"
        private const val DEVICE_ID = "czlBiMGnTGqR-XmZwjN66f"
        private const val DEFAULT_ANY = "default"
        private const val HOUSEKEEPING_PLAN_A = "PLAN_A"
        private const val HOUSEKEEPING_PLAN_B = "PLAN_B"
        private const val HOUSEKEEPING_DAILY = "Daily"
        private const val HOUSEKEEPING_EVERY_OTHER_DAY = "Every Other Day"
        private const val KEY_ISSUE_TIME_PATTERN = "yyyy-MM-dd\'T\'HH:mm:ss\'Z\'"
        private const val KEY_ISSUE_TIME_MS = "1747073832000"
    }

    private val monetaryAmount = AndroidDttMonetaryAmount(
            amount = 10,
            currency = "currency",
            decimalPoint = 1
    )
    private val id = "id"
    private val descriptions = "descriptions"
    private val endDate = "endDate"
    private val startDate = "startDate"
    private val inventoryTypeCode = "ROLLAWAY"
    private val name = "name"
    private val ratePlanCode = "ratePlanCode"
    private val freeCancellationUntil = "freeCancellationUntil"

    private val nonRoomProduct = NonRoomProduct(
            id = id,
            descriptions = listOf(descriptions),
            endDate = endDate,
            startDate = startDate,
            inventoryTypeCode = inventoryTypeCode,
            minimumQuantityAvailable = 1,
            name = name,
            nonRoomProductRate = NonRoomProductRate(
                    freeCancellationUntil = freeCancellationUntil,
                    cancelFee = monetaryAmount.toRatePrice(),
                    fee = monetaryAmount.toRatePrice(),
                    grandTotal = monetaryAmount.toRatePrice(),
                    subTotalRate = monetaryAmount.toRatePrice(),
                    taxes = monetaryAmount.toRatePrice()
            ),
            nonRoomProductType = CommerceNrpAddOnType.ANCILLARY.name,
            ordinal = 1,
            ratePlanCode = ratePlanCode
    )

    private val keyIssueTimeFormatter = SimpleDateFormat(
            KEY_ISSUE_TIME_PATTERN,
            Locale.getDefault()
    ).apply {
        this.timeZone = TimeZone.getTimeZone("UTC")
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
        setupBuilder()

        every {
            dateResolver.getDateFormatterWithTimeZone(
                stringResId = R.string.DATE_TIME_WITH_TIME_ZONE,
                timeZone = "UTC"
            )
        } returns keyIssueTimeFormatter
    }

    private val productInfo = AndroidOrderInfo.Product(
            __typename = "CommerceOrderProductHotelRoom",
            onCommerceOrderProductHotelRoom =
            AndroidOrderInfo.OnCommerceOrderProductHotelRoom(
                    id = "productId",
                    basicInformation = AndroidOrderInfo.BasicInformation1(
                            type = "genr"
                    ),
                    hotelRoomDescriptions = AndroidOrderInfo.HotelRoomDescriptions(
                            name = "City View King Room",
                            description = "Guest room, 1 king, City view"
                    ),
                    rate = defaultData<AndroidOrderInfo.Rate>().copy(
                            isGuestViewable = true,
                            ratePlanType = AndroidOrderInfo.RatePlanType(
                                    __typename = "Lookup",
                                    AndroidLookup(
                                            code = "11.RPT",
                                            description = "Packages",
                                            enumCode = null,
                                            label = null
                                    )
                            )
                    ),
                    rateDetails = getRateDetailsList(),
                    termsAndConditions = AndroidOrderInfo.TermsAndConditions(
                            mustAcceptTermsAndConditions = false,
                            verificationRequired = false,
                            rules = listOf(
                                    AndroidOrderInfo.Rule(
                                            type = AndroidOrderInfo.Type(
                                                    __typename = "Lookup",
                                                    AndroidLookup(
                                                            code = "AR",
                                                            description = "Accommodation rule",
                                                            enumCode = null,
                                                            label = null
                                                    )
                                            ),
                                            descriptions = listOf(
                                                    "An overnight stay on Monday"
                                            ),
                                            nonRefundable = false
                                    )
                            )
                    ),
                    quantity = 2,
                    totalPricing = null,
                    guestCount = defaultData<AndroidOrderInfo.GuestCount>().copy(
                            numberInParty = 3,
                            childAges = listOf(5, 6, 7)
                    )
            ),
            onHotelRoomNrpAddOns = null
    )

    @Test
    fun `when fetchTripDetails succeeds, get productDetails list is correctly set to TripDetailsModel`() {
        registerDefaultValueSegment()
        registerDefaultValueProductType(null)
        registerDefaultValue(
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
        mockFetchTripDetailWithDefaultData()

        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                productDetails.isNotEmpty() isEqualTo true
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds and productDetails list is empty, assert an empty list is correctly set to TripDetailsModel`() {
        registerDefaultValue(
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER
                                )
                        )
                )
        )
        mockFetchTripDetailWithDefaultData()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                productDetails.isEmpty() isEqualTo true
                productDetails.size isEqualTo 0
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds, get roomDetails for the trip is correctly set to TripDetailsModel`() {
        registerDefaultValueSegment()
        registerDefaultValueProductType(registerDefaultValueHotelOperations())
        registerDefaultValue(
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER
                                )
                        )
                )
        )
        mockFetchTripDetailWithDefaultData()

        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                roomDetails.roomName isEqualTo "City View King Room"
                roomDetails.roomDescription isEqualTo "Guest room, 1 king, City view"
                roomDetails.roomType isEqualTo "genr"
                roomDetails.roomNumber isEqualTo "1234"
                roomDetails.roomDirections isEqualTo "Direction of room"
                roomDetails.lockVendor?.name isEqualTo HotelOpsDigitalKeyVendorType.ONITY.rawValue
                roomDetails.keyTimeIssued isEqualTo KEY_ISSUE_TIME_MS
                roomDetails.roomAddOns.isNotEmpty() isEqualTo true
                roomDetails.isRoomNumberHidden isEqualTo true
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds, get ensure the room number visibility is maintained from existing model`() {
        registerDefaultValueSegment()
        registerDefaultValueProductType(registerDefaultValueHotelOperations())
        registerDefaultValue(
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER
                                )
                        )
                )
        )
        mockFetchTripDetailWithDefaultData()
        val tripDetailsMock = FakeModels.tripDetailsMock()
        val existingModel = tripDetailsMock.copy(
                roomDetails = tripDetailsMock.roomDetails.copy(isRoomNumberHidden = false)
        )
        runTest {
            // Action
            val result = fetchResultForBuildMethod(existingModel)
            result.verifySuccess {
                roomDetails.roomName isEqualTo "City View King Room"
                roomDetails.roomDescription isEqualTo "Guest room, 1 king, City view"
                roomDetails.roomType isEqualTo "genr"
                roomDetails.roomNumber isEqualTo "1234"
                roomDetails.roomDirections isEqualTo "Direction of room"
                roomDetails.lockVendor?.name isEqualTo HotelOpsDigitalKeyVendorType.ONITY.rawValue
                roomDetails.keyTimeIssued isEqualTo KEY_ISSUE_TIME_MS
                roomDetails.roomAddOns.isNotEmpty() isEqualTo true
                roomDetails.isRoomNumberHidden isEqualTo false
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds, get parkingOptions for the trip is correctly set to TripDetailsModel`() {
        registerDefaultValueProductType(registerDefaultValueHotelOperations())
        registerDefaultValue(
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER
                                )
                        )
                )
        )
        mockFetchTripDetailWithDefaultData()

        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                with(parkingOptions.first()) {
                    code isEqualTo "parkingCodeOne"
                    description isEqualTo "Parking description one"
                    location isEqualTo "parking location one"
                    price isEqualTo "1001"
                    selected isEqualTo false
                }
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds, get parkingOptions list is empty, assert an empty list is correctly set to TripDetailsModel`() {
        registerDefaultValue(
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER
                                )
                        )
                )
        )
        mockFetchTripDetailWithDefaultData()
        runTest {
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                parkingOptions.isEmpty() isEqualTo true
                parkingOptions.size isEqualTo 0
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds for a SRB reservation with more than one nights, assert rateDetails is correctly set to TripDetailsModel`() {
        registerDefaultValueSegment()
        registerDefaultValueProductType(null)
        registerDefaultValue(
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER
                                )
                        )
                )
        )
        mockFetchTripDetailWithDefaultData()
        runTest {
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                productDetails isNotEqualTo null
                productDetails.size isEqualTo 2
                val firstRateDetails = productDetails[0]
                val amount = firstRateDetails.rateSegment.rateProductAmount.let { it?.originValue }
                amount isEqualTo 1.0
                firstRateDetails.rateSegment.startDate isEqualTo "2024-09-22"
                firstRateDetails.rateSegment.fnaTopOffPoints isEqualTo 1
                firstRateDetails.rateSegment.marketCode isEqualTo "12RMOC"

                val secondRateDetails = productDetails[1]
                val amount2 =
                        secondRateDetails.rateSegment.rateProductAmount.let { it?.originValue }
                amount2 isEqualTo 2.0
                secondRateDetails.rateSegment.startDate isEqualTo "2024-09-23"
                secondRateDetails.rateSegment.fnaTopOffPoints isEqualTo 2
                secondRateDetails.rateSegment.marketCode isEqualTo "2RMOC"
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds and rateDetails list is empty, assert an empty list is correctly set to TripDetailsModel`() {
        registerDefaultValue(
                CommerceNrpAddOnType::class,
                CommerceNrpAddOnType.ANCILLARY
        )
        registerDefaultValue(
                AndroidOrderInfo.Segment::class,
                AndroidOrderInfo.Segment(
                        isSleepingRoom = true,
                        product = defaultData<AndroidOrderInfo.Product>().copy(
                                __typename = "CommerceOrderProductHotelRoom",
                                onCommerceOrderProductHotelRoom =
                                defaultData<AndroidOrderInfo.OnCommerceOrderProductHotelRoom>().copy(
                                        id = "productId",
                                        rateDetails = listOf()
                                )
                        ),
                        addOns = listOf(defaultData<AndroidOrderInfo.AddOn>()),
                        availableAddOns = null
                )
        )
        registerDefaultValueProductType(null)
        registerDefaultValue(
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER
                                )
                        )
                )
        )
        mockFetchTripDetailWithDefaultData()
        runTest {
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                productDetails.isEmpty() isEqualTo true
                productDetails.size isEqualTo 0
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds productDetails, assert productDetails fields is correctly set to TripDetailsModel`() {
        registerDefaultValueSegment()
        registerDefaultValueProductType(null)
        registerDefaultValue(
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER,
                                        basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                                                confirmationNumber = CONFIRMATION_NUMBER
                                                )
                                        )
                                )
                        )
                )

        mockTripDetails()

        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                productDetails.isNotEmpty() isEqualTo true
                with(productDetails.first()) {
                    rateName isEqualTo "Member rate"
                    rateDescription isEqualTo "rate details description"
                    productTerms.isNotNull()
                    productTerms?.let {
                        it.mustAccept isEqualTo false
                        it.verificationRequired isEqualTo false
                        it.productRules.first().mustAccept isEqualTo false
                        it.productRules.first().ruleId isEqualTo "AR"
                        it.productRules.first().ruleTitle isEqualTo "Accommodation Rule"
                        it.productRules.first().ruleDescriptions.first() isEqualTo "An overnight stay on Monday"
                        it.productRules.first().nonRefundable isEqualTo false
                    }

                    rateSegment.id isEqualTo "RMOC"
                    rateSegment.startDate isEqualTo "2024-09-22"
                    rateSegment.planTypeCode isEqualTo "room-rate"
                    rateSegment.planTypeDescription isEqualTo "Room rate including per person pricing"
                    rateSegment.rateProductAmount?.originValue isEqualTo 1.0
                    rateSegment.ratePoint?.points isEqualTo 2000
                    rateSegment.isGuestViewable isEqualTo true
                    rateSegment.isFreeNight isEqualTo false
                    rateSegment.fnaTopOffPoints isEqualTo 1
                    rateSegment.marketCode isEqualTo "12RMOC"
                }
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds, get hotelOperations fields for the trip is correctly set to TripDetailsModel`() {
        registerDefaultValueProductType(registerDefaultValueHotelOperations())
        registerDefaultValue(
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER
                                )
                        )
                )
        )
        mockFetchTripDetailWithDefaultData()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            val housekeepingData = TripsHousekeepingDetails(
                    serviceLevelCode = HotelOpsHouseKeepingService.NO_SERVICE.rawValue,
                    serviceSource = "source",
                    optionSelected = HousekeepingSelection.DECLINED,
                    frequencyCode = HOUSEKEEPING_DAILY,
                    isModifiable = false,
                    propertyPlan = HousekeepingType.PLAN_A_DAILY,
                    isHousekeepingOffered = false
            )
            result.verifySuccess {
                isMobileDiningEnabled isEqualTo false
                estimatedTimeOfArrival isEqualTo "12:01:30"
                estimatedTimeOfDeparture isEqualTo "02:01:30"
                hasUserSetCheckOutTime isEqualTo false
                isLateCheckoutConfirmed isEqualTo false
                currency.currencyCode isEqualTo "USD"
                housekeeping isEqualTo housekeepingData
                mobileKeySupported isEqualTo false
                mobileKeyRegistrationStatus isEqualTo DeviceRegistrationStatus.NOT_REGISTERED
                isInStayMobileKeyEligible isEqualTo false
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds, get more than one parkingOption for the trip is correctly set to TripDetailsModel`() {
        registerDefaultValueProductType(registerDefaultValueHotelOperations())
        registerDefaultValue(
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER
                                )
                        )
                )
        )
        mockFetchTripDetailWithDefaultData()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                parkingOptions.isNotEmpty() isEqualTo true

                val firstParkingOption = parkingOptions[0]
                firstParkingOption.code isEqualTo "parkingCodeOne"
                firstParkingOption.description isEqualTo "Parking description one"
                firstParkingOption.location isEqualTo "parking location one"
                firstParkingOption.price isEqualTo "1001"
                firstParkingOption.selected isEqualTo false

                val secondParkingOption = parkingOptions[1]
                secondParkingOption.code isEqualTo "parkingCodeTwo"
                secondParkingOption.description isEqualTo "Parking description two"
                secondParkingOption.location isEqualTo "parking location two"
                secondParkingOption.price isEqualTo "1002"
                secondParkingOption.selected isEqualTo false
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds, get roomDetails addOns empty list for the trip is correctly set to TripDetailsModel`() {
        registerDefaultValue(
                AndroidOrderInfo.Segment::class,
                AndroidOrderInfo.Segment(
                        isSleepingRoom = true,
                        product = productInfo,
                        addOns = getAddOnList(0),
                        availableAddOns = null
                )
        )
        registerDefaultValueProductType(registerDefaultValueHotelOperations())
        registerDefaultValue(
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER
                                )
                        )
                )
        )
        mockFetchTripDetailWithDefaultData()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                roomDetails.roomAddOns isNotEqualTo null
                roomDetails.roomAddOns.isEmpty() isEqualTo true
                roomDetails.roomAddOns.size isEqualTo 0
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds, get roomDetails addOns single item list for the trip is correctly set to TripDetailsModel`() {
        registerDefaultValue(
                AndroidOrderInfo.Segment::class,
                AndroidOrderInfo.Segment(
                        isSleepingRoom = true,
                        product = productInfo,
                        addOns = getAddOnList(1),
                        availableAddOns = null
                )
        )
        registerDefaultValueProductType(registerDefaultValueHotelOperations())
        registerDefaultValue(
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER
                                )
                        )
                )
        )
        mockFetchTripDetailWithDefaultData()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                roomDetails.roomAddOns.isNotEmpty() isEqualTo true
                with(roomDetails.roomAddOns.first()) {
                    id isEqualTo "requestCode"
                    description isEqualTo "addOnDescription"
                    categoryCode isEqualTo "catCode"
                    categoryDescription isEqualTo "catDescription"
                    statusCode isEqualTo ProductAddOnRequestStatus.GUARANTEED.rawValue
                    startDate isEqualTo "2024-01-01"
                    endDate isEqualTo "2024-01-02"
                }
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds, get roomDetails addOns multiple item's for the trip is correctly set to TripDetailsModel`() {
        registerDefaultValue(
                AndroidOrderInfo.Segment::class,
                AndroidOrderInfo.Segment(
                        isSleepingRoom = true,
                        product = productInfo,
                        addOns = getAddOnList(2),
                        availableAddOns = null
                )
        )
        registerDefaultValueProductType(registerDefaultValueHotelOperations())
        registerDefaultValue(
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER
                                )
                        )
                )
        )
        mockFetchTripDetailWithDefaultData()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                roomDetails.roomAddOns.isNotEmpty() isEqualTo true
                val addOnFirst = roomDetails.roomAddOns[0]
                addOnFirst.id isEqualTo "requestCode"
                addOnFirst.description isEqualTo "addOnDescription"
                addOnFirst.categoryCode isEqualTo "catCode"
                addOnFirst.categoryDescription isEqualTo "catDescription"
                addOnFirst.statusCode isEqualTo ProductAddOnRequestStatus.GUARANTEED.rawValue
                addOnFirst.startDate isEqualTo "2024-01-01"
                addOnFirst.endDate isEqualTo "2024-01-02"
                addOnFirst.ordinal isEqualTo "1"

                val addOnSecond = roomDetails.roomAddOns[1]
                addOnSecond.id isEqualTo "requestCodeTwo"
                addOnSecond.description isEqualTo "addOnDescriptionTwo"
                addOnSecond.categoryCode isEqualTo "catCodeTwo"
                addOnSecond.categoryDescription isEqualTo "catDescriptionTwo"
                addOnSecond.statusCode isEqualTo ProductAddOnRequestStatus.GUARANTEED.rawValue
                addOnSecond.startDate isEqualTo "2024-01-01"
                addOnSecond.endDate isEqualTo "2024-01-02"
                addOnSecond.ordinal isEqualTo "1"

                roomDetails.roomAddOns.size isEqualTo 2
            }
        }
    }

    @Test
    fun `when roomDetails addOns are the same for multiple items ensure only a single set of addon is returned`() {
        registerDefaultValue(
                AndroidOrderInfo.Segment::class,
                AndroidOrderInfo.Segment(
                        isSleepingRoom = true,
                        product = productInfo,
                        addOns = getAddOnList(2),
                        availableAddOns = null
                )
        )
        registerDefaultValueProductType(registerDefaultValueHotelOperations())
        registerDefaultValue(
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER
                                ),
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CHILD_CONFIRMATION_NUMBER
                                )
                        )
                )
        )
        mockFetchTripDetailWithDefaultData()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                roomDetails.roomAddOns.isNotEmpty() isEqualTo true
                val addOnFirst = roomDetails.roomAddOns[0]
                addOnFirst.id isEqualTo "requestCode"
                addOnFirst.description isEqualTo "addOnDescription"
                addOnFirst.categoryCode isEqualTo "catCode"
                addOnFirst.categoryDescription isEqualTo "catDescription"
                addOnFirst.statusCode isEqualTo ProductAddOnRequestStatus.GUARANTEED.rawValue
                addOnFirst.startDate isEqualTo "2024-01-01"
                addOnFirst.endDate isEqualTo "2024-01-02"
                addOnFirst.ordinal isEqualTo "1"

                val addOnSecond = roomDetails.roomAddOns[1]
                addOnSecond.id isEqualTo "requestCodeTwo"
                addOnSecond.description isEqualTo "addOnDescriptionTwo"
                addOnSecond.categoryCode isEqualTo "catCodeTwo"
                addOnSecond.categoryDescription isEqualTo "catDescriptionTwo"
                addOnSecond.statusCode isEqualTo ProductAddOnRequestStatus.GUARANTEED.rawValue
                addOnSecond.startDate isEqualTo "2024-01-01"
                addOnSecond.endDate isEqualTo "2024-01-02"
                addOnSecond.ordinal isEqualTo "1"

                roomDetails.roomAddOns.size isEqualTo 2
            }
        }
    }

    @Suppress("LongMethod")
    @Test
    fun `when the same addOns are not in order for multiple items ensure a single set of addons is returned`() {
        registerDefaultValue(
                AndroidOrderInfo.Segment::class,
                AndroidOrderInfo.Segment(
                        isSleepingRoom = true,
                        product = productInfo,
                        addOns = getAddOnList(2),
                        availableAddOns = null
                )
        )
        registerDefaultValueProductType(registerDefaultValueHotelOperations())
        registerDefaultValue(
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER
                                ),
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CHILD_CONFIRMATION_NUMBER,
                                        productType = defaultData<AndroidOrderInfo.ProductType>().copy(
                                                onCommerceOrderItemProductTypeHotelRoom = defaultData<OnCommerceOrderItemProductTypeHotelRoom>().copy(
                                                        segments = listOf(
                                                                AndroidOrderInfo.Segment(
                                                                        isSleepingRoom = true,
                                                                        product = productInfo,
                                                                        addOns = getAddOnList(
                                                                                2
                                                                        ).reversed(),
                                                                        availableAddOns = null
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )

        mockFetchTripDetailWithDefaultData()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                roomDetails.roomAddOns.isNotEmpty() isEqualTo true
                val addOnFirst = roomDetails.roomAddOns[0]
                addOnFirst.id isEqualTo "requestCode"
                addOnFirst.description isEqualTo "addOnDescription"
                addOnFirst.categoryCode isEqualTo "catCode"
                addOnFirst.categoryDescription isEqualTo "catDescription"
                addOnFirst.statusCode isEqualTo ProductAddOnRequestStatus.GUARANTEED.rawValue
                addOnFirst.ordinal isEqualTo "1"

                val addOnSecond = roomDetails.roomAddOns[1]
                addOnSecond.id isEqualTo "requestCodeTwo"
                addOnSecond.description isEqualTo "addOnDescriptionTwo"
                addOnSecond.categoryCode isEqualTo "catCodeTwo"
                addOnSecond.categoryDescription isEqualTo "catDescriptionTwo"
                addOnSecond.statusCode isEqualTo ProductAddOnRequestStatus.GUARANTEED.rawValue
                addOnSecond.ordinal isEqualTo "1"

                roomDetails.roomAddOns.size isEqualTo 2
            }
        }
    }

    @Test
    fun `when roomDetails addOns are not the same for multiple items ensure all addons are returned`() {
        registerAddonsForTwoRoomBooking()

        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                roomDetails.roomAddOns.isNotEmpty() isEqualTo true

                val addOnFirst = roomDetails.roomAddOns[0]
                addOnFirst.id isEqualTo "requestCode"
                addOnFirst.description isEqualTo "addOnDescription"
                addOnFirst.categoryCode isEqualTo "catCode"
                addOnFirst.categoryDescription isEqualTo "catDescription"
                addOnFirst.ordinal isEqualTo "1"

                val addOnSecond = roomDetails.roomAddOns[1]
                addOnSecond.id isEqualTo "requestCodeTwo"
                addOnSecond.description isEqualTo "addOnDescriptionTwo"
                addOnSecond.categoryCode isEqualTo "catCodeTwo"
                addOnSecond.categoryDescription isEqualTo "catDescriptionTwo"
                addOnSecond.ordinal isEqualTo "1"

                val addOnThird = roomDetails.roomAddOns[2]
                addOnThird.id isEqualTo "requestCodeB"
                addOnThird.description isEqualTo "addOnDescription"
                addOnThird.categoryCode isEqualTo "catCodeB"
                addOnThird.categoryDescription isEqualTo "catDescriptionB"
                addOnThird.ordinal isEqualTo "2"

                roomDetails.roomAddOns.size isEqualTo 3
            }
        }
    }

    @Test
    fun `given isModifiable is true, isHouseKeepingServiceOffered is false, plan is PLAN_A, and frequency is every other day, when we build trip details, then housekeeping is set correctly`() {
        registerDefaultValue(
                AndroidHotelOpsStay.HouseKeeping(
                        frequency = HOUSEKEEPING_EVERY_OTHER_DAY,
                        optionSelected = HotelOpsHouseKeepingOption.HD,
                        serviceLevel = HotelOpsHouseKeepingService.NO_SERVICE,
                        source = "source",
                        isModifiable = true,
                        plan = HOUSEKEEPING_PLAN_A

                )
        )
        registerDefaultValue(
                defaultData<AndroidHotelOpsStay.EligibilityInfo>().copy(
                        isHouseKeepingServiceOffered = false
                )
        )
        registerDefaultValue(
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER
                                )
                        )
                )
        )
        mockFetchTripDetailWithDefaultData()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            val housekeepingData = TripsHousekeepingDetails(
                    serviceLevelCode = HotelOpsHouseKeepingService.NO_SERVICE.rawValue,
                    serviceSource = "source",
                    optionSelected = HousekeepingSelection.DECLINED,
                    frequencyCode = HOUSEKEEPING_EVERY_OTHER_DAY,
                    isModifiable = true,
                    propertyPlan = HousekeepingType.PLAN_A_EVERY_OTHER_DAY,
                    isHousekeepingOffered = false
            )
            result.verifySuccess {
                housekeeping isEqualTo housekeepingData
            }
        }
    }

    @Test
    fun `given isModifiable is false,isHouseKeepingServiceOffered is true, plan is PLAN_B, and frequency is every other day, when we build trip details, then housekeeping is set correctly`() {
        registerDefaultValue(
                AndroidHotelOpsStay.HouseKeeping(
                        frequency = HOUSEKEEPING_EVERY_OTHER_DAY,
                        optionSelected = HotelOpsHouseKeepingOption.HD,
                        serviceLevel = HotelOpsHouseKeepingService.NO_SERVICE,
                        source = "source",
                        isModifiable = false,
                        plan = HOUSEKEEPING_PLAN_B

                )
        )
        registerDefaultValue(
                defaultData<AndroidHotelOpsStay.EligibilityInfo>().copy(
                        isHouseKeepingServiceOffered = true
                )
        )
        registerDefaultValue(
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER
                                )
                        )
                )
        )
        mockFetchTripDetailWithDefaultData()
        runTest {
            // Action
            val result = fetchResultForBuildMethod(null)
            val housekeepingData = TripsHousekeepingDetails(
                    serviceLevelCode = HotelOpsHouseKeepingService.NO_SERVICE.rawValue,
                    serviceSource = "source",
                    optionSelected = HousekeepingSelection.DECLINED,
                    frequencyCode = HOUSEKEEPING_EVERY_OTHER_DAY,
                    isModifiable = false,
                    propertyPlan = HousekeepingType.PLAN_B,
                    isHousekeepingOffered = true
            )
            result.verifySuccess {
                housekeeping isEqualTo housekeepingData
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds and availableAddOns list is empty, assert an empty list is correctly set to TripDetailsModel`() {
        registerDefaultValue(
                CommerceNrpAddOnType::class,
                CommerceNrpAddOnType.ANCILLARY
        )
        registerDefaultValue(
                AndroidOrderInfo.Segment::class,
                AndroidOrderInfo.Segment(
                        isSleepingRoom = true,
                        product = defaultData<AndroidOrderInfo.Product>().copy(
                                __typename = "CommerceOrderProductHotelRoom",
                                onCommerceOrderProductHotelRoom =
                                defaultData<AndroidOrderInfo.OnCommerceOrderProductHotelRoom>().copy(
                                        id = "productId",
                                        rateDetails = listOf()
                                )
                        ),
                        addOns = listOf(defaultData<AndroidOrderInfo.AddOn>()),
                        availableAddOns = null
                )
        )
        registerDefaultValueProductType(null)
        registerDefaultValue(
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER
                                )
                        )
                )
        )
        mockFetchTripDetailWithDefaultData()
        runTest {
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                nonRoomProductsAvailable.isEmpty() isEqualTo true
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds and availableAddOns list is not empty, assert a list is correctly set to TripDetailsModel`() {
        registerAvailableAddOns()
        registerDefaultValue(
                CommerceNrpAddOnType::class,
                CommerceNrpAddOnType.ANCILLARY
        )
        registerDefaultValue(
                AndroidOrderInfo.Segment::class,
                AndroidOrderInfo.Segment(
                        isSleepingRoom = true,
                        product = defaultData<AndroidOrderInfo.Product>().copy(
                                __typename = "CommerceOrderProductHotelRoom",
                                onCommerceOrderProductHotelRoom =
                                defaultData<AndroidOrderInfo.OnCommerceOrderProductHotelRoom>().copy(
                                        id = "productId",
                                        rateDetails = listOf()
                                )
                        ),
                        addOns = listOf(defaultData<AndroidOrderInfo.AddOn>()),
                        availableAddOns = defaultData<AndroidOrderInfo.AvailableAddOns>()
                )
        )
        registerDefaultValueProductType(null)
        registerDefaultValue(
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER
                                )
                        )
                )
        )
        mockFetchTripDetailWithDefaultData()
        runTest {
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                nonRoomProductsAvailable.first() isEqualTo nonRoomProduct
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds and a trip has no NRPs, assert an empty list is correctly set to TripDetailsModel`() {
        registerDefaultValue(
                CommerceNrpAddOnType::class,
                CommerceNrpAddOnType.ANCILLARY
        )
        registerDefaultValue(
                AndroidOrderInfo.Segment::class,
                AndroidOrderInfo.Segment(
                        isSleepingRoom = true,
                        product = defaultData<AndroidOrderInfo.Product>().copy(
                                __typename = "CommerceOrderProductHotelRoom",
                                onCommerceOrderProductHotelRoom =
                                defaultData<AndroidOrderInfo.OnCommerceOrderProductHotelRoom>().copy(
                                        id = "productId",
                                        rateDetails = listOf()
                                )
                        ),
                        addOns = listOf(defaultData<AndroidOrderInfo.AddOn>()),
                        availableAddOns = null
                )
        )
        registerDefaultValueProductType(null)
        registerDefaultValue(
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER
                                )
                        )
                )
        )
        mockFetchTripDetailWithDefaultData()
        runTest {
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                nonRoomProductsSelected.isEmpty() isEqualTo true
            }
        }
    }

    @Test
    fun `when fetchTripDetails succeeds and a trip has NRPs, assert a list is correctly set to TripDetailsModel`() {
        registerSelectedNRPs()
        registerDefaultValue(
                CommerceNrpAddOnType::class,
                CommerceNrpAddOnType.ANCILLARY
        )
        registerDefaultValue(
                AndroidOrderInfo.Segment::class,
                AndroidOrderInfo.Segment(
                        isSleepingRoom = false,
                        product = defaultData<AndroidOrderInfo.Product>().copy(
                                __typename = "HotelRoomNrpAddOns",
                                onHotelRoomNrpAddOns = defaultData<AndroidOrderInfo.OnHotelRoomNrpAddOns>()
                        ),
                        addOns = listOf(defaultData<AndroidOrderInfo.AddOn>()),
                        availableAddOns = defaultData<AndroidOrderInfo.AvailableAddOns>()
                )
        )
        registerDefaultValueProductType(null)
        registerDefaultValue(
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER
                                )
                        )
                )
        )
        mockFetchTripDetailWithDefaultData()
        runTest {
            val result = fetchResultForBuildMethod(null)
            result.verifySuccess {
                nonRoomProductsSelected.first() isEqualTo nonRoomProduct
            }
        }
    }

    @Suppress("LongMethod")
    private fun registerAvailableAddOns() {
        val __typename = "__typename"
        registerDefaultValue(
                NonRoomProductTypeEnum::class,
                NonRoomProductTypeEnum.BED
        )
        registerDefaultValue(
                AndroidOrderInfo.AvailableAddOns::class,
                AndroidOrderInfo.AvailableAddOns(
                        __typename = __typename,
                        onHotelRoomAvailableAddOns = AndroidOrderInfo.OnHotelRoomAvailableAddOns(
                                nonRoomProductAddOns = listOf(
                                        AndroidOrderInfo.NonRoomProductAddOn(
                                                __typename = __typename,
                                                androidHotelRoomNrpAddOns = AndroidHotelRoomNrpAddOns(
                                                        id = id,
                                                        descriptions = listOf(descriptions),
                                                        endDate = endDate,
                                                        startDate = startDate,
                                                        inventoryTypeCode = inventoryTypeCode,
                                                        minimumQuantityAvailable = 1,
                                                        name = name,
                                                        nonRoomProductType = CommerceNrpAddOnType.ANCILLARY,
                                                        ratePlanCode = ratePlanCode,
                                                        termsAndConditions = AndroidHotelRoomNrpAddOns.TermsAndConditions(
                                                                cancelFee = AndroidHotelRoomNrpAddOns.CancelFee(
                                                                        amount = AndroidHotelRoomNrpAddOns.Amount(
                                                                                __typename = __typename,
                                                                                androidDttMonetaryAmount = monetaryAmount
                                                                        )
                                                                ),
                                                                freeCancellationUntil = freeCancellationUntil
                                                        ),
                                                        totalPricing = AndroidHotelRoomNrpAddOns.TotalPricing(
                                                                fees = AndroidHotelRoomNrpAddOns.Fees(
                                                                        __typename = __typename,
                                                                        androidDttMonetaryAmount = monetaryAmount
                                                                ),
                                                                subtotal = AndroidHotelRoomNrpAddOns.Subtotal(
                                                                        __typename = __typename,
                                                                        androidDttMonetaryAmount = monetaryAmount
                                                                ),
                                                                taxes = AndroidHotelRoomNrpAddOns.Taxes(
                                                                        __typename = __typename,
                                                                        androidDttMonetaryAmount = monetaryAmount
                                                                ),
                                                                total = AndroidHotelRoomNrpAddOns.Total(
                                                                        __typename = __typename,
                                                                        androidDttMonetaryAmount = monetaryAmount
                                                                ),
                                                                feeDetails = null,
                                                                taxDetails = null
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )
    }

    private fun registerSelectedNRPs() {
        val __typename = "__typename"
        registerDefaultValue(
                AndroidOrderInfo.OnHotelRoomNrpAddOns::class,
                AndroidOrderInfo.OnHotelRoomNrpAddOns(
                        __typename = __typename,
                        androidHotelRoomNrpAddOns = AndroidHotelRoomNrpAddOns(
                                id = id,
                                descriptions = listOf(descriptions),
                                endDate = endDate,
                                startDate = startDate,
                                inventoryTypeCode = inventoryTypeCode,
                                minimumQuantityAvailable = 1,
                                name = name,
                                nonRoomProductType = CommerceNrpAddOnType.ANCILLARY,
                                ratePlanCode = ratePlanCode,
                                termsAndConditions = AndroidHotelRoomNrpAddOns.TermsAndConditions(
                                        cancelFee = AndroidHotelRoomNrpAddOns.CancelFee(
                                                amount = AndroidHotelRoomNrpAddOns.Amount(
                                                        __typename = __typename,
                                                        androidDttMonetaryAmount = monetaryAmount
                                                )
                                        ),
                                        freeCancellationUntil = freeCancellationUntil
                                ),
                                totalPricing = AndroidHotelRoomNrpAddOns.TotalPricing(
                                        fees = AndroidHotelRoomNrpAddOns.Fees(
                                                __typename = __typename,
                                                androidDttMonetaryAmount = monetaryAmount
                                        ),
                                        subtotal = AndroidHotelRoomNrpAddOns.Subtotal(
                                                __typename = __typename,
                                                androidDttMonetaryAmount = monetaryAmount
                                        ),
                                        taxes = AndroidHotelRoomNrpAddOns.Taxes(
                                                __typename = __typename,
                                                androidDttMonetaryAmount = monetaryAmount
                                        ),
                                        total = AndroidHotelRoomNrpAddOns.Total(
                                                __typename = __typename,
                                                androidDttMonetaryAmount = monetaryAmount
                                        ),
                                        feeDetails = null,
                                        taxDetails = null
                                )
                        )
                )
        )
    }

    private fun registerDefaultSegments() {
        registerDefaultValue(
                AndroidOrderInfo.Segment::class,
                AndroidOrderInfo.Segment(
                        isSleepingRoom = true,
                        product = productInfo,
                        addOns = getAddOnList(2),
                        availableAddOns = null
                )
        )
    }

    private fun registerAddonsForTwoRoomBooking() {
        registerDefaultSegments()
        registerDefaultValueProductType(registerDefaultValueHotelOperations())
        registerDefaultValue(
                defaultData<AndroidOrderInfo>().copy(
                        items = listOf(
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CONFIRMATION_NUMBER,
                                        basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                                                confirmationNumber = CONFIRMATION_NUMBER
                                        )
                                ),
                                defaultData<AndroidOrderInfo.Item>().copy(
                                        id = CHILD_CONFIRMATION_NUMBER,
                                        basicInformation = defaultData<AndroidOrderInfo.BasicInformation>().copy(
                                                confirmationNumber = CHILD_CONFIRMATION_NUMBER
                                        ),
                                        productType = defaultData<AndroidOrderInfo.ProductType>().copy(
                                                onCommerceOrderItemProductTypeHotelRoom = defaultData<OnCommerceOrderItemProductTypeHotelRoom>().copy(
                                                        segments = listOf(
                                                                AndroidOrderInfo.Segment(
                                                                        isSleepingRoom = true,
                                                                        product = productInfo,
                                                                        addOns = listOf(
                                                                                defaultData<AndroidOrderInfo.AddOn>().copy(
                                                                                        id = "requestCodeB",
                                                                                        description = "addOnDescription",
                                                                                        category = AndroidOrderInfo.Category(
                                                                                                __typename = "Lookup",
                                                                                                AndroidLookup(
                                                                                                        code = "catCodeB",
                                                                                                        description = "catDescriptionB",
                                                                                                        enumCode = null,
                                                                                                        label = null
                                                                                                )
                                                                                        ),
                                                                                        requestCode = "requestCodeB",
                                                                                        status = ProductAddOnRequestStatus.GUARANTEED,
                                                                                        startDate = "2024-01-01",
                                                                                        endDate = "2024-01-02"
                                                                                ),
                                                                        ),
                                                                        availableAddOns = null
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )
        mockTripDetails()
    }

    /**
     * Sets up default data for Segment
     */
    private fun registerDefaultValueSegment() {
        registerDefaultValue(
                AndroidOrderInfo.Segment::class,
                AndroidOrderInfo.Segment(
                        isSleepingRoom = true,
                        product = productInfo,
                        addOns = listOf(defaultData<AndroidOrderInfo.AddOn>()),
                        availableAddOns = null
                )
        )
    }

    /**
     * Sets up default data for AndroidOrderInfo.AddOn
     * @return List<AndroidOrderInfo.AddOn>
     */
    private fun getAddOnList(addOnArraySize: Int): List<AndroidOrderInfo.AddOn> {
        val addOnList: MutableList<AndroidOrderInfo.AddOn> = mutableListOf()
        if (addOnArraySize > 0) {
            addOnList.add(
                    defaultData<AndroidOrderInfo.AddOn>().copy(
                            id = "addOnId",
                            description = "addOnDescription",
                            category = AndroidOrderInfo.Category(
                                    __typename = "Lookup",
                                    AndroidLookup(
                                            code = "catCode",
                                            description = "catDescription",
                                            enumCode = null,
                                            label = null
                                    )
                            ),
                            requestCode = "requestCode",
                            status = ProductAddOnRequestStatus.GUARANTEED,
                            startDate = "2024-01-01",
                            endDate = "2024-01-02"
                    )
            )
        }
        if (addOnArraySize > 1) {
            addOnList.add(
                    defaultData<AndroidOrderInfo.AddOn>().copy(
                            id = "addOnIdTwo",
                            description = "addOnDescriptionTwo",
                            category = AndroidOrderInfo.Category(
                                    __typename = "Lookup",
                                    AndroidLookup(
                                            code = "catCodeTwo",
                                            description = "catDescriptionTwo",
                                            enumCode = null,
                                            label = null
                                    )
                            ),
                            requestCode = "requestCodeTwo",
                            status = ProductAddOnRequestStatus.GUARANTEED,
                            startDate = "2024-01-01",
                            endDate = "2024-01-02"
                    )
            )
        }
        return addOnList
    }

    /**
     * Sets up default data for ProductType
     * @param hotelOperations- this should pass as null or with values.
     */
    private fun registerDefaultValueProductType(
            hotelOperations: AndroidOrderInfo.HotelOperations?
    ) {
        registerDefaultValue(
                CommerceNrpAddOnType::class,
                CommerceNrpAddOnType.ANCILLARY
        )
        registerDefaultValue(
                AndroidOrderInfo.ProductType::class,
                AndroidOrderInfo.ProductType(
                        __typename = "CommerceOrderItemProductTypeHotelRoom",
                        onCommerceOrderItemProductTypeHotelRoom = OnCommerceOrderItemProductTypeHotelRoom(
                                segments = listOf(
                                        defaultData<AndroidOrderInfo.Segment>()
                                ),
                                hotelOperations = hotelOperations,
                                reservationType = null
                        )
                )
        )
    }

    /**
     * Sets up default data for HotelOperations
     * @return AndroidOrderInfo.HotelOperations
     */
    private fun registerDefaultValueHotelOperations(): AndroidOrderInfo.HotelOperations {
        return AndroidOrderInfo.HotelOperations(
                stay = Stay(
                        __typename = "AndroidHotelOpsStay",
                        androidHotelOpsStay = defaultData<AndroidHotelOpsStay>().copy(
                                digitalRooms = listOf(
                                        AndroidHotelOpsStay.DigitalRoom(
                                                roomNumber = "1234",
                                                friendlyRoom = null,
                                                directionsToElevatorsFromFrontEntrance = "Direction of room"
                                        )
                                ),
                                digitalKeyInfo = AndroidHotelOpsStay.DigitalKeyInfo(
                                        vendor = HotelOpsDigitalKeyVendorType.ONITY,
                                        keyStatus = HotelOpsDigitalKeyInfoStatus.READY
                                ),
                                stayPropertyFeatures = listOf(
                                        defaultData<AndroidHotelOpsStay.StayPropertyFeature>().copy(
                                                parkingOptions = getParkingOptions()
                                        )
                                ),
                                checkIn = getGuestCheckInDetails(),
                                checkOut = getGuestCheckOutDetails(),
                                stayStatus = getGuestStayStatus(),
                                eligibilityInfo = getGuestEligibilityInfo(),
                                houseKeeping = getHouseKeeping(),
                                currencyOption = AndroidHotelOpsStay.CurrencyOption(
                                        code = "USD",
                                        description = "dollar"
                                )
                        )
                ),
                digitalKey = defaultData<AndroidOrderInfo.DigitalKey>().copy(
                        onHotelOpsDigitalKeyDetail = OnHotelOpsDigitalKeyDetail(
                                key = defaultData<AndroidOrderInfo.Key>().copy(
                                        lockVendor = HotelOpsDigitalKeyVendorType.ONITY,
                                        issuedAt = "2025-05-12T18:17:12Z",
                                        status = HotelOpsDigitalKeyStatus.READY
                                ),
                                sharedKeys = emptyList()
                        )
                )
        )
    }

    /**
     * Sets up default data for HouseKeeping
     * @return AndroidHotelOpsStay.HouseKeeping
     */
    private fun getHouseKeeping(): AndroidHotelOpsStay.HouseKeeping {
        return AndroidHotelOpsStay.HouseKeeping(
                frequency = HOUSEKEEPING_DAILY,
                optionSelected = HotelOpsHouseKeepingOption.HD,
                serviceLevel = HotelOpsHouseKeepingService.NO_SERVICE,
                source = "source",
                isModifiable = false,
                plan = HOUSEKEEPING_PLAN_A
        )
    }

    /**
     * Sets up default data for EligibilityInfo
     * @return AndroidHotelOpsStay.EligibilityInfo
     */
    private fun getGuestEligibilityInfo(): AndroidHotelOpsStay.EligibilityInfo {
        return AndroidHotelOpsStay.EligibilityInfo(
                canRequestDigitalKey = false,
                isCheckOutEligible = false,
                isDeviceRegistered = false,
                isHouseKeepingServiceOffered = false,
                isMobileDiningEnabled = false,
                isParkingOfferedAtProperty = false,
                isServiceRequestEnabled = false,
                isCurrencyChangeAllowed = null
        )
    }

    /**
     * Sets up default data for StayStatus
     * @return AndroidHotelOpsStay.StayStatus
     */
    private fun getGuestStayStatus(): AndroidHotelOpsStay.StayStatus {
        return defaultData<AndroidHotelOpsStay.StayStatus>().copy(
                reservationStayStatus = defaultData<ReservationStayStatus>().copy(
                status = HotelOpsStayStatusType.CHECK_IN_MODIFIABLE,
                reservationStatus = HotelOpsStayReservationStatus.CHECKED_IN_HOUSE
        )
        )
    }

    /**
     * Sets up default data for CheckOut
     * @return AndroidHotelOpsStay.CheckOut
     */
    private fun getGuestCheckOutDetails(): AndroidHotelOpsStay.CheckOut {
        return AndroidHotelOpsStay.CheckOut(
                departureTime = "02:01:30"
        )
    }

    /**
     * Sets up default data for CheckIn
     * @return AndroidHotelOpsStay.CheckIn
     */
    private fun getGuestCheckInDetails(): AndroidHotelOpsStay.CheckIn {
        return AndroidHotelOpsStay.CheckIn(
                estimatedArrivalDate = "2024-01-01",
                estimatedArrivalTime = "12:01:30",
                isLateCheckOutConfirmed = false,
                isLateCheckOutRequested = false,
                lateCheckOutTime = null
        )
    }

    /**
     * Sets up default data for ParkingOption
     * @return List<AndroidHotelOpsStay.ParkingOption?>
     */
    private fun getParkingOptions(): List<AndroidHotelOpsStay.ParkingOption?> {
        val parkingOptions: MutableList<AndroidHotelOpsStay.ParkingOption> = mutableListOf()
        parkingOptions.add(
                defaultData<AndroidHotelOpsStay.ParkingOption>().copy(
                        androidParkingOption = defaultData<AndroidParkingOption>().copy(
                        description = "Parking description one",
                        price = "1001",
                        code = "parkingCodeOne",
                        location = "parking location one",
                        isSelected = false
                )
        )
        )
        parkingOptions.add(
                defaultData<AndroidHotelOpsStay.ParkingOption>().copy(
                        androidParkingOption = defaultData<AndroidParkingOption>().copy(
                        description = "Parking description two",
                        price = "1002",
                        code = "parkingCodeTwo",
                        location = "parking location two",
                        isSelected = false
                )
        )
        )
        return parkingOptions
    }

    /**
     * Sets up default data for RateDetail
     * @return List<AndroidOrderInfo.RateDetail?>
     */
    private fun getRateDetailsList(): List<AndroidOrderInfo.RateDetail?> {
        val rateDetails: MutableList<AndroidOrderInfo.RateDetail> = mutableListOf()
        rateDetails.add(
                AndroidOrderInfo.RateDetail(
                        name = "Member rate",
                        description = "rate details description",
                        startDate = "2024-09-22",
                        rate = getRates(100),
                        ratePlanType = "room-rate",
                        fnaTopOffPoints = 1,
                        ratePlanTypeDescription = "Room rate including per person pricing",
                        isFreeNight = false,
                        isFna = false,
                        marketCode = "12RMOC",
                        id = "RMOC"
                )
        )
        rateDetails.add(
                AndroidOrderInfo.RateDetail(
                        name = "Member rate Flexible",
                        description = "rate details description two",
                        startDate = "2024-09-23",
                        rate = getRates(200),
                        ratePlanType = "room-rate-two",
                        fnaTopOffPoints = 2,
                        ratePlanTypeDescription = "Room rate including per person pricing two",
                        isFreeNight = false,
                        isFna = false,
                        marketCode = "2RMOC",
                        id = "2RMOC"
                )
        )
        return rateDetails
    }

    /**
     * Sets up default data for Rate
     * @param amount- Amount added to AndroidOrderInfo.Amount
     * @return AndroidOrderInfo.Rate1
     */
    private fun getRates(amount: Int): AndroidOrderInfo.Rate1 {
        return AndroidOrderInfo.Rate1(
                __typename = "RateAmountCashAndPoints",
                onRateAmountCash = AndroidOrderInfo.OnRateAmountCash(
                        amount = AndroidOrderInfo.Amount(
                                __typename = "MonetaryAmount",
                                androidDttMonetaryAmount = AndroidDttMonetaryAmount(
                                        amount = amount,
                                        decimalPoint = 2,
                                        currency = "USD"
                                )
                        )
                ),
                onRateAmountCashAndPoints = AndroidOrderInfo.OnRateAmountCashAndPoints(
                        amount = AndroidOrderInfo.Amount1(
                                __typename = "MonetaryAmount",
                                androidDttMonetaryAmount = AndroidDttMonetaryAmount(
                                        amount = amount,
                                        decimalPoint = 2,
                                        currency = "USD"
                                )
                        ),
                        points = 2000,
                        freeNightsPoints = 0
                ),
                onRateAmountPoints = AndroidOrderInfo.OnRateAmountPoints(
                        points = 2000,
                        freeNightsPoints = 0
                )
        )
    }

    /**
     * Mocks the fetchTripDetails call and sets up the necessary default data for the output of that call
     */
    private fun mockFetchTripDetailWithDefaultData() {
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

        mockTripDetails()
    }

    private fun mockTripDetails() {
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
        } returns EitherUtils.buildGQLSuccessEither(defaultData<AndroidDttTripDetailsQuery.Data>())
    }

    /**
     * Calls Builder.build method and returns the result
     * @param existingModel - Existing TripDetailsModel
     * @return Either<TripDetailsModel, ApiError>
     */
    private suspend fun fetchResultForBuildMethod(
            existingModel: TripDetailsModel?
    ): Either<TripDetailsModel, ApiError> {
        // Action
        return builder.build(
                confirmationNumber = CONFIRMATION_NUMBER,
                customerId = CUSTOMER_ID,
                shouldRegisterMobileKey = false,
                deviceId = DEVICE_ID,
                existingModel = existingModel
        )
    }
}
