package com.marriott.mrt.v10.core.repositories.rooms_rates

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSearchProductsByPropertyQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttMonetaryAmount
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoom
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoomAvailabilityAttributes
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoomBasicInformation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoomRate
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoomRateModesCash
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoomRateModesCashAndPoints
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoomRateModesPoints
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoomRateModesPointsPlusCashUpgrade
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidProductSearchByPropertyConnection
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidRateAmountCash
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidRateAmountCashAndPoints
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidRateAmountPoints
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.HotelRoomTotalPricing
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ProductByPropertySearchInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ProductRoomType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ProductSearchOptionsDisabilityRequestInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ProductSearchOptionsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.RateRequestType
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.EitherUtils
import com.marriott.mrt.core_test.MarriottBaseBuilderTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.networking.graphql_services.services.BookingGQLService
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.offer.OfferModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.formatToDecimalPlaces
import com.marriott.mrt.v10.core.persistence.models.room_product.CashRate
import com.marriott.mrt.v10.core.persistence.models.room_product.MixedRate
import com.marriott.mrt.v10.core.persistence.models.room_product.PointsRate
import com.marriott.mrt.v10.core.persistence.models.room_product.RateProduct
import com.marriott.mrt.v10.core.persistence.models.room_product.RateTypeEnum
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.persistence.models.room_product.TaxesFeesRate
import com.marriott.mrt.v10.core.persistence.models.search.AreaModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.persistence.models.search.TravelerDetailsModel
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_PACKAGES
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_PACKAGES_DTT
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_POINTS
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_PREPAY
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_PREPAY_DTT
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_REDEMPTION
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_REDEMPTION_DTT
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_SPECIAL
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_SPECIAL_DTT
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_STANDARD
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_STANDARD_DTT
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import java.util.Date
import java.util.Locale

class DTTRoomRateBuilderTest : MarriottBaseBuilderTest<DTTRoomRateBuilder>() {

    private val authManager: AuthManager = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val bookingGQLService: BookingGQLService = mockk()
    private val dttBookingUtils: DTTBookingUtils = mockk()

    companion object {
        private const val DEFAULT_ANY = "default"
        private const val TEST_STRING = "test string"
        private const val TEST_INT = 2
        private const val OFFSET = 0
    }

    override fun builderProvider(): DTTRoomRateBuilder = DTTRoomRateBuilder(
        authManager = authManager,
        dateResolver = dateResolver,
        contentResolver = contentResolver,
        bookingGQLService = bookingGQLService,
        dttBookingUtils = dttBookingUtils,
    )

    @Before
    fun setupTest() {
        registerDefaultValue(Any::class, DEFAULT_ANY)
        registerDefaultValue(RateTypeEnum.CASH_ONLY)
        registerDefaultValue(RateTypeEnum.POINTS_ONLY)
        registerDefaultValue(RateTypeEnum.MIXED_CASH_AND_POINTS)
        registerDefaultValue(RateTypeEnum.POINTS_WITH_CASH_UPGRADE)
        coEvery {
            dttBookingUtils.storeUXLMigrationStatusHeader(any())
        } returns Unit
        every {
            contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
        } returns TEST_STRING
        setupBuilder()
    }

    @Test
    fun `GIVEN search input is valid AND regular rate is selected WHEN buildAvailableRooms() is executed AND returns room rate details with cash rates THEN return availableRooms model`() {
        // Given
        val searchModel = createSearchInput(
            rateNameCodes = listOf(
                Pair("Standard", CODE_STANDARD),
                Pair(CODE_PACKAGES_DTT, CODE_PACKAGES)
            )
        )
        val rateCategoryCodeDTTList = listOf(
            Pair(CODE_STANDARD_DTT, CODE_STANDARD),
            Pair(CODE_PREPAY_DTT, CODE_PREPAY),
            Pair(CODE_PACKAGES_DTT, CODE_PACKAGES)
        )

        val responseMock = createSearchProductsByPropertyMock(
            searchModel.isSearchingWithPoints(),
            rateCategoryCodeDTTList.map { it.first }
        )

        val expected = rateCategoryCodeDTTList.map {
            createRoomProductModel(
                searchingWithPoints = searchModel.isSearchingWithPoints(),
                rateCategoryCode = it
            )
        }

        coEvery {
            bookingGQLService.searchProductsByProperty(searchInput = any(), offset = OFFSET, limit = any())
        } returns EitherUtils.buildGQLSuccessEither(responseMock)

        runTest {
            //When
            val result = builder.buildAvailableRooms(searchModel)

            //Then
            result.verifySuccess {
                this.searchKey isEqualTo searchModel.searchSessionKey()
                this.rooms isEqualTo expected
            }
        }
    }

    @Test
    fun `GIVEN search input is valid AND includes child ages AND regular rate is selected WHEN buildAvailableRooms() is executed AND returns room rate details with cash rates THEN return availableRooms model`() {
        // Given
        val searchModel = createSearchInput(
            rateNameCodes = listOf(
                Pair("Standard", CODE_STANDARD),
                Pair(CODE_PACKAGES_DTT, CODE_PACKAGES)
            ),
            numberOfRooms = 1,
            numberOfGuests = 3,
            childAges = listOf(0, 4)
        )

        val rateCategoryCodeDTTList = listOf(
            Pair(CODE_STANDARD_DTT, CODE_STANDARD),
            Pair(CODE_PREPAY_DTT, CODE_PREPAY),
            Pair(CODE_PACKAGES_DTT, CODE_PACKAGES)
        )

        val responseMock = createSearchProductsByPropertyMock(
            searchModel.isSearchingWithPoints(),
            rateCategoryCodeDTTList.map { it.first }
        )

        val expected = rateCategoryCodeDTTList.map {
            createRoomProductModel(
                searchingWithPoints = searchModel.isSearchingWithPoints(),
                rateCategoryCode = it
            )
        }

        val searchInput = ProductByPropertySearchInput(
            propertyId = searchModel.propertyCode?.uppercase(Locale.ROOT).orEmpty(),
            options = ProductSearchOptionsInput(
                startDate = dateResolver.dateToString(Date(searchModel.startDate!!))
                    .orEmpty(),
                endDate = dateResolver.dateToString(Date(searchModel.endDate!!))
                    .toOptional(),
                quantity = searchModel.numberOfRooms.toOptional(),
                numberInParty = 3.toOptional(),
                childAges = listOf(0, 4).toOptional(),
                numberOfDays = searchModel.getNumberOfStayNights().toOptional(),
                customerId = authManager.customerId.toOptional(),
                productRoomType = listOf(ProductRoomType.ALL).toOptional(),
                rateRequestTypes = searchModel.getRateRequestTypeOption().toOptional(),
                disabilityRequest = ProductSearchOptionsDisabilityRequestInput.ACCESSIBLE_AND_NON_ACCESSIBLE.toOptional()
            )
        )

        coEvery {
            bookingGQLService.searchProductsByProperty(searchInput = searchInput, offset = OFFSET, limit = any())
        } returns EitherUtils.buildGQLSuccessEither(responseMock)

        runTest {
            //When
            val result = builder.buildAvailableRooms(searchModel)

            //Then
            result.verifySuccess {
                this.searchKey isEqualTo searchModel.searchSessionKey()
                this.rooms isEqualTo expected
            }
        }
    }

    @Test
    fun `GIVEN search input is valid AND points rate is selected WHEN buildAvailableRooms() is executed AND returns room rate details with points rates THEN return availableRooms model`() {
        // Given
        val searchModel = createSearchInput(listOf(Pair("Points", CODE_POINTS)))

        val rateCategoryCodeDTTList = listOf(
            Pair(CODE_REDEMPTION_DTT, CODE_REDEMPTION)
        )

        val responseMock = createSearchProductsByPropertyMock(
            searchModel.isSearchingWithPoints(),
            rateCategoryCodeDTTList.map { it.first }
        )

        val expected = rateCategoryCodeDTTList.map {
            createRoomProductModel(
                searchingWithPoints = searchModel.isSearchingWithPoints(),
                rateCategoryCode = it
            )
        }

        coEvery {
            bookingGQLService.searchProductsByProperty(searchInput = any(), offset = OFFSET, limit = any())
        } returns EitherUtils.buildGQLSuccessEither(responseMock)

        runTest {
            //When
            val result = builder.buildAvailableRooms(searchModel)

            //Then
            result.verifySuccess {
                this.searchKey isEqualTo searchModel.searchSessionKey()
                this.rooms isEqualTo expected
            }
        }
    }

    @Test
    fun `GIVEN search input is valid AND points AND special rate is selected WHEN buildAvailableRooms() is executed AND returns room rate details with cash and points rates THEN return availableRooms model`() {
        // Given
        val searchModel = createSearchInput(
            rateNameCodes = listOf(
                Pair("Points", CODE_POINTS),
                Pair("AAA", "AAA"),
            ),
            clusterCode = "offer"
        )

        val rateCategoryCodeDTTList = listOf(
            Pair(CODE_REDEMPTION_DTT, CODE_REDEMPTION),
            Pair(CODE_SPECIAL_DTT, CODE_SPECIAL),
            Pair("offer", "offer")
        )

        val responseMock = createSearchProductsByPropertyMock(
            searchingWithPoints = searchModel.isSearchingWithPoints(),
            rateCategoryCodeList = rateCategoryCodeDTTList.map { it.first },
            isCashAndPoints = true
        )

        val expected = rateCategoryCodeDTTList.map {
            createRoomProductModel(
                searchingWithPoints = searchModel.isSearchingWithPoints(),
                rateCategoryCode = it,
                isCashAndPoints = true
            )
        }

        coEvery {
            bookingGQLService.searchProductsByProperty(searchInput = any(), offset = OFFSET, limit = any())
        } returns EitherUtils.buildGQLSuccessEither(responseMock)

        runTest {
            //When
            val result = builder.buildAvailableRooms(searchModel)

            //Then
            result.verifySuccess {
                this.searchKey isEqualTo searchModel.searchSessionKey()
                this.rooms isEqualTo expected
            }
        }
    }

    @Test
    fun `GIVEN search input is missing required criteria WHEN buildAvailableRooms() is executed THEN return invalid request error`() {
        val searchModel = defaultData<SearchModel>().copy(
            startDate = null,
            endDate = null,
        )

        runTest {
            val result = builder.buildAvailableRooms(searchModel)

            result.verifyError(
                message = "Invalid request criteria. Please provide start date, end date, and property code."
            )
        }
    }

    @Test
    fun `GIVEN search input is valid AND GQL request fails WHEN buildAvailableRooms() is executed THEN return API down error`() {
        val searchModel = createSearchInput(
            rateNameCodes = listOf(Pair("Standard", CODE_STANDARD))
        )

        coEvery {
            bookingGQLService.searchProductsByProperty(searchInput = any(), offset = OFFSET, limit = any())
        } returns EitherUtils.buildGQLFailureError()

        runTest {
            val result = builder.buildAvailableRooms(searchModel)

            result.verifyError(message = TEST_STRING)
        }
    }

    @Test
    fun `GIVEN search input is valid AND GQL returns empty room list WHEN buildAvailableRooms() is executed THEN return API down error`() {
        val searchModel = createSearchInput(
            rateNameCodes = listOf(Pair("Standard", CODE_STANDARD))
        )
        val emptyResponseMock = defaultData<AndroidSearchProductsByPropertyQuery.Data>().copy(
            commerce = defaultData<AndroidSearchProductsByPropertyQuery.Commerce>().copy(
                product = defaultData<AndroidSearchProductsByPropertyQuery.Product>().copy(
                    searchProductsByProperty = defaultData<AndroidSearchProductsByPropertyQuery.SearchProductsByProperty>().copy(
                        androidProductSearchByPropertyConnection = defaultData<AndroidProductSearchByPropertyConnection>().copy(
                            edges = emptyList()
                        )
                    )
                )
            )
        )

        coEvery {
            bookingGQLService.searchProductsByProperty(searchInput = any(), offset = OFFSET, limit = any())
        } returns EitherUtils.buildGQLSuccessEither(emptyResponseMock)

        runTest {
            val result = builder.buildAvailableRooms(searchModel)

            result.verifyError(message = TEST_STRING)
        }
    }

    @Test
    fun `GIVEN group event search WHEN getGroupRateTypeOptions() is called THEN return group rate type options`() {
        val searchModel = createSearchInput(
            rateNameCodes = listOf(Pair("Group", CODE_STANDARD))
        ).copy(isGroupEventSearch = true)

        val rateTypeOptions = searchModel.getGroupRateTypeOptions()

        rateTypeOptions.size isEqualTo 1
        rateTypeOptions.first().type.getOrNull() isEqualTo RateRequestType.GROUP
        rateTypeOptions.first().value.getOrNull() isEqualTo CODE_STANDARD
    }

    @Test
    fun `GIVEN standard search with cluster offer WHEN getRateRequestTypeOption() is called THEN include cluster package and exclusive rate types`() {
        val searchModel = createSearchInput(
            rateNameCodes = listOf(Pair("Standard", CODE_STANDARD)),
            clusterCode = "offer"
        )

        val rateTypeOptions = searchModel.getRateRequestTypeOption()

        rateTypeOptions.any {
            it.type.getOrNull() == RateRequestType.CLUSTER && it.value.getOrNull() == "OFFER"
        } isEqualTo true
        rateTypeOptions.any { it.type.getOrNull() == RateRequestType.PACKAGES } isEqualTo true
        rateTypeOptions.any { it.type.getOrNull() == RateRequestType.EXCLUSIVE } isEqualTo true
    }

    private fun createSearchInput(
        rateNameCodes: List<Pair<String, String>>,
        clusterCode: String? = null,
        childAges: List<Int> = emptyList(),
        numberOfRooms: Int = 1,
        numberOfGuests: Int = 1
    ) = defaultData<SearchModel>().copy(
        startDate = DateUtils.getTodayCalendar().timeInMillis,
        endDate = DateUtils.getTomorrowCalendar().timeInMillis,
        area = defaultData<AreaModel>().copy(
            property = defaultData<SelectedPropertyModel>().copy(
                propertyCode = "ABCDE"
            ),
            offer = clusterCode?.let {
                defaultData<OfferModel>().copy(
                    clusterCode = clusterCode
                )
            }
        ),
        rateNameCodes = rateNameCodes,
        travelerDetails = defaultData<TravelerDetailsModel>().copy(
            numberOfRooms = numberOfRooms,
            numberOfGuests = numberOfGuests,
            childAges = childAges
        )
    )

    private fun createSearchProductsByPropertyMock(
        searchingWithPoints: Boolean = false,
        rateCategoryCodeList: List<String> = emptyList(),
        isCashAndPoints: Boolean = false,
    ): AndroidSearchProductsByPropertyQuery.Data {
        val edges = rateCategoryCodeList.map { rateCategoryCode ->
            defaultData<AndroidProductSearchByPropertyConnection.Edge>().copy(
                node = defaultData<AndroidProductSearchByPropertyConnection.Node>().copy(
                    id = "$TEST_STRING $rateCategoryCode",
                    androidHotelRoom = createHotelRoomMock(
                        searchingWithPoints = searchingWithPoints,
                        rateCategoryCode = rateCategoryCode,
                        isCashAndPoints = isCashAndPoints
                    )
                )
            )
        }

        return defaultData<AndroidSearchProductsByPropertyQuery.Data>().copy(
            commerce = defaultData<AndroidSearchProductsByPropertyQuery.Commerce>().copy(
                product = defaultData<AndroidSearchProductsByPropertyQuery.Product>().copy(
                    searchProductsByProperty = defaultData<AndroidSearchProductsByPropertyQuery.SearchProductsByProperty>().copy(
                        androidProductSearchByPropertyConnection = defaultData<AndroidProductSearchByPropertyConnection>().copy(
                            edges = edges
                        )
                    )
                )
            )
        )
    }

    private fun createHotelRoomMock(
        searchingWithPoints: Boolean,
        rateCategoryCode: String,
        isCashAndPoints: Boolean = false
    ) = defaultData<AndroidHotelRoom>().copy(
        id = "$TEST_STRING $rateCategoryCode",
        basicInformation = defaultData<AndroidHotelRoom.BasicInformation>().copy(
            androidHotelRoomBasicInformation = defaultData<AndroidHotelRoomBasicInformation>().copy(
                type = TEST_STRING,
                lengthOfStay = 1
            )
        ),
        availabilityAttributes = defaultData<AndroidHotelRoom.AvailabilityAttributes>().copy(
            androidHotelRoomAvailabilityAttributes = defaultData<AndroidHotelRoomAvailabilityAttributes>().copy(
                productRateCategory = defaultData<AndroidHotelRoomAvailabilityAttributes.ProductRateCategory>().copy(
                    value = rateCategoryCode
                )
            )
        ),
        rates = if (isCashAndPoints) {
            createRatesCashAndPointsMock(
                isPointsUpgrade = rateCategoryCode == CODE_SPECIAL_DTT
            )
        } else {
            createRatesMock(searchingWithPoints)
        },
        totalPricing = if (isCashAndPoints) {
            createTotalPricingCashAndPointsMock()
        } else {
            createTotalPricingMock(searchingWithPoints)
        }
    )

    private fun createRatesMock(searchingWithPoints: Boolean) = if (searchingWithPoints) {
        defaultData<AndroidHotelRoom.Rates>().copy(
            androidHotelRoomRate = defaultData<AndroidHotelRoomRate>().copy(
                name = TEST_STRING,
                rateModes = defaultData<AndroidHotelRoomRate.RateModes>().copy(
                    __typename = "HotelRoomRateModesPoints",
                    androidHotelRoomRateModesPoints = defaultData<AndroidHotelRoomRateModesPoints>().copy(
                        pointsPerUnit = defaultData<AndroidHotelRoomRateModesPoints.PointsPerUnit>().copy(
                            androidRateAmountPoints = createRateAmountPointsMock()
                        )
                    )
                )
            )
        )
    } else {
        defaultData<AndroidHotelRoom.Rates>().copy(
            androidHotelRoomRate = defaultData<AndroidHotelRoomRate>().copy(
                name = TEST_STRING,
                rateModes = defaultData<AndroidHotelRoomRate.RateModes>().copy(
                    __typename = "HotelRoomRateModesCash",
                    androidHotelRoomRateModesCash = defaultData<AndroidHotelRoomRateModesCash>().copy(
                        averageNightlyRatePerUnit = defaultData<AndroidHotelRoomRateModesCash.AverageNightlyRatePerUnit>().copy(
                            androidRateAmountCash = createRateAmountCashMock()
                        )
                    )
                )
            )
        )
    }

    private fun createRatesCashAndPointsMock(isPointsUpgrade: Boolean) =
        if (isPointsUpgrade) {
            defaultData<AndroidHotelRoom.Rates>().copy(
                androidHotelRoomRate = defaultData<AndroidHotelRoomRate>().copy(
                    name = TEST_STRING,
                    rateModes = AndroidHotelRoomRate.RateModes(
                        __typename = "HotelRoomRateModesPointsPlusCashUpgrade",
                        androidHotelRoomRateModesPointsPlusCashUpgrade = defaultData<AndroidHotelRoomRateModesPointsPlusCashUpgrade>().copy(
                            pointsPlusCashUpgradePerUnit = defaultData<AndroidHotelRoomRateModesPointsPlusCashUpgrade.PointsPlusCashUpgradePerUnit>().copy(
                                androidRateAmountCashAndPoints = defaultData<AndroidRateAmountCashAndPoints>().copy(
                                    amount = defaultData<AndroidRateAmountCashAndPoints.Amount>().copy(
                                        androidDttMonetaryAmount = createMonetaryAmountMock()
                                    ),
                                    freeNightsPoints = 0,
                                    points = TEST_INT * 10000
                                )
                            )
                        ),
                        androidHotelRoomRateModesPoints = null,
                        androidHotelRoomRateModesCash = null,
                        androidHotelRoomRateModesCashAndPoints = null
                    )
                )
            )
        } else {
            defaultData<AndroidHotelRoom.Rates>().copy(
                androidHotelRoomRate = defaultData<AndroidHotelRoomRate>().copy(
                    name = TEST_STRING,
                    rateModes = defaultData<AndroidHotelRoomRate.RateModes>().copy(
                        __typename = "HotelRoomRateModesCashAndPoints",
                        androidHotelRoomRateModesCashAndPoints = defaultData<AndroidHotelRoomRateModesCashAndPoints>().copy(
                            cashAndPointsPerUnit = defaultData<AndroidHotelRoomRateModesCashAndPoints.CashAndPointsPerUnit>().copy(
                                androidRateAmountCashAndPoints = defaultData<AndroidRateAmountCashAndPoints>().copy(
                                    amount = defaultData<AndroidRateAmountCashAndPoints.Amount>().copy(
                                        androidDttMonetaryAmount = createMonetaryAmountMock()
                                    ),
                                    freeNightsPoints = 0,
                                    points = TEST_INT * 10000
                                )
                            )
                        ),
                        androidHotelRoomRateModesPoints = null,
                        androidHotelRoomRateModesCash = null,
                        androidHotelRoomRateModesPointsPlusCashUpgrade = null
                    )
                )
            )
        }

    private fun createTotalPricingMock(searchingWithPoints: Boolean) =
        defaultData<AndroidHotelRoom.TotalPricing>().copy(
            hotelRoomTotalPricing = defaultData<HotelRoomTotalPricing>().copy(
                rateModes = if (searchingWithPoints) {
                    defaultData<HotelRoomTotalPricing.RateModes>().copy(
                        subtotalPlusFeesPerQuantity = null,
                        grandTotal = null,
                        totalTaxesPerQuantity = null,
                        totalMandatoryFeesPerQuantity = null,
                        pointsPerQuantity = defaultData<HotelRoomTotalPricing.PointsPerQuantity>().copy(
                            androidRateAmountPoints = createRateAmountPointsMock()
                        )
                    )
                } else {
                    defaultData<HotelRoomTotalPricing.RateModes>().copy(
                        subtotalPlusFeesPerQuantity = defaultData<HotelRoomTotalPricing.SubtotalPlusFeesPerQuantity>().copy(
                            androidRateAmountCash = createRateAmountCashMock()
                        ),
                        grandTotal = defaultData<HotelRoomTotalPricing.GrandTotal>().copy(
                            androidRateAmountCash = createRateAmountCashMock()
                        ),
                        totalTaxesPerQuantity = defaultData<HotelRoomTotalPricing.TotalTaxesPerQuantity>().copy(
                            androidRateAmountCash = createRateAmountCashMock()
                        ),
                        totalMandatoryFeesPerQuantity = defaultData<HotelRoomTotalPricing.TotalMandatoryFeesPerQuantity>().copy(
                            androidRateAmountCash = createRateAmountCashMock()
                        ),
                        pointsPerQuantity = null
                    )
                }
            )
        )

    private fun createTotalPricingCashAndPointsMock() =
        defaultData<AndroidHotelRoom.TotalPricing>().copy(
            hotelRoomTotalPricing = defaultData<HotelRoomTotalPricing>().copy(
                rateModes = defaultData<HotelRoomTotalPricing.RateModes>().copy(
                    pointsPerQuantity = defaultData<HotelRoomTotalPricing.PointsPerQuantity>().copy(
                        androidRateAmountPoints = createRateAmountPointsMock()
                    ),
                    subtotalPlusFeesPerQuantity = defaultData<HotelRoomTotalPricing.SubtotalPlusFeesPerQuantity>().copy(
                        androidRateAmountCash = createRateAmountCashMock()
                    ),
                    grandTotal = defaultData<HotelRoomTotalPricing.GrandTotal>().copy(
                        androidRateAmountCash = createRateAmountCashMock()
                    ),
                    totalTaxesPerQuantity = defaultData<HotelRoomTotalPricing.TotalTaxesPerQuantity>().copy(
                        androidRateAmountCash = createRateAmountCashMock()
                    ),
                    totalMandatoryFeesPerQuantity = defaultData<HotelRoomTotalPricing.TotalMandatoryFeesPerQuantity>().copy(
                        androidRateAmountCash = createRateAmountCashMock()
                    )
                )

            )
        )

    private fun createRateAmountCashMock() = defaultData<AndroidRateAmountCash>().copy(
        amount = defaultData<AndroidRateAmountCash.Amount>().copy(
            androidDttMonetaryAmount = createMonetaryAmountMock()
        )
    )

    private fun createMonetaryAmountMock() = AndroidDttMonetaryAmount(
        amount = TEST_INT * 1000,
        currency = TEST_STRING,
        decimalPoint = TEST_INT
    )

    private fun createRateAmountPointsMock() = defaultData<AndroidRateAmountPoints>().copy(
        freeNightsPoints = 0,
        points = TEST_INT * 10000
    )

    private fun createRoomProductModel(
        searchingWithPoints: Boolean = false,
        rateCategoryCode: Pair<String, String>,
        isCashAndPoints: Boolean = false
    ): RoomProductModel = defaultData<RoomProductModel>().copy(
        roomTypeId = TEST_STRING,
        productRates = listOf(
            if (isCashAndPoints) {
                createRateProductCashAndPoints(rateCategoryCode)
            } else {
                createRateProduct(searchingWithPoints, rateCategoryCode)
            }
        ),
        attributes = emptyList(),
        primaryAttributeMetadata = null,
        sourceOfRate = null,
        startDate = DEFAULT_ANY,
        endDate = DEFAULT_ANY,
    )

    private fun createRateProduct(
        searchingWithPoints: Boolean,
        rateCategoryCode: Pair<String, String>
    ): RateProduct {
        return if (searchingWithPoints) {
            defaultData<RateProduct>().copy(
                id = "$TEST_STRING ${rateCategoryCode.first}",
                rateName = TEST_STRING,
                rateType = RateTypeEnum.POINTS_ONLY,
                rateCategoryCode = rateCategoryCode.second,
                cashRate = null,
                pointsRate = PointsRate(
                    nightlyPointsRate = createRatePointsPrice(),
                    grandTotalPointsRate = createRatePointsPrice(),
                ),
                mixedRate = null,
                taxesFeesRate = TaxesFeesRate(
                    totalTaxesFees = null,
                    dailyMandatoryFees = null
                ),
                rateSegments = emptyList(),
                freeCancellationUntil = DEFAULT_ANY,
                ratePlanCode = null,
                ratePlanType = null,
                qualifiedRateRestriction = null,
            )
        } else {
            defaultData<RateProduct>().copy(
                id = "$TEST_STRING ${rateCategoryCode.first}",
                rateName = TEST_STRING,
                rateType = RateTypeEnum.CASH_ONLY,
                rateCategoryCode = rateCategoryCode.second,
                cashRate = CashRate(
                    avgNightlyRate = createDttRatePrice(),
                    grandTotalRate = createDttRatePrice(),
                    grandTotalExclTaxRate = createEmptyRatePrice(),
                ),
                pointsRate = null,
                mixedRate = null,
                taxesFeesRate = TaxesFeesRate(
                    totalTaxesFees = createDttRatePrice(),
                    dailyMandatoryFees = createDttRatePrice()
                ),
                rateSegments = emptyList(),
                freeCancellationUntil = DEFAULT_ANY,
                ratePlanCode = null,
                ratePlanType = null,
                qualifiedRateRestriction = null,
            )
        }
    }

    private fun createRateProductCashAndPoints(
        rateCategoryCode: Pair<String, String>
    ): RateProduct = defaultData<RateProduct>().copy(
        id = "$TEST_STRING ${rateCategoryCode.first}",
        rateName = TEST_STRING,
        rateType = if (rateCategoryCode.first == CODE_SPECIAL_DTT) {
            RateTypeEnum.POINTS_WITH_CASH_UPGRADE
        } else {
            RateTypeEnum.MIXED_CASH_AND_POINTS
        },
        rateCategoryCode = rateCategoryCode.second,
        cashRate = null,
        pointsRate = null,
        mixedRate = MixedRate(
            avgNightlyRate = createDttRatePrice(),
            grandTotalRate = createDttRatePrice(),
            subTotalRate = createDttRatePrice(),
            nightlyPointsRate = createRatePointsPrice(),
            grandTotalPointsRate = createRatePointsPrice(),
        ),
        taxesFeesRate = TaxesFeesRate(
            totalTaxesFees = createDttRatePrice(),
            dailyMandatoryFees = createDttRatePrice()
        ),
        rateSegments = emptyList(),
        freeCancellationUntil = DEFAULT_ANY,
        ratePlanCode = null,
        ratePlanType = null,
        qualifiedRateRestriction = null,
    )

    private fun createEmptyRatePrice() = RatePrice(
        originCurrency = "",
        localCurrency = "",
        originValue = -1.0,
        localValue = -1.0,
        code = null,
        description = null
    )

    private fun createDttRatePrice() = RatePrice(
        originCurrency = TEST_STRING,
        localCurrency = TEST_STRING,
        originValue = formatToDecimalPlaces(
            TEST_INT * 1000,
            TEST_INT
        ),
        localValue = formatToDecimalPlaces(
            TEST_INT * 1000,
            TEST_INT
        ),
        code = null,
        description = null
    )

    private fun createRatePointsPrice() = RatePointsPrice(
        freeNights = 0,
        points = TEST_INT * 10000
    )
}
