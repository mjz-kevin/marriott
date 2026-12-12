package com.marriott.mrt.v10.core.repositories.rooms_rates

import com.marriott.mrt.MainApplication
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.daos.rooms_rates.AvailableRoomsDao
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RateSegment
import com.marriott.mrt.v10.core.persistence.models.reservation.formatToDecimalPlaces
import com.marriott.mrt.v10.core.persistence.models.room_product.CashRate
import com.marriott.mrt.v10.core.persistence.models.room_product.RateProduct
import com.marriott.mrt.v10.core.persistence.models.room_product.RateTypeEnum
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.persistence.models.room_product.TaxesFeesRate
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.AvailableRoomsModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_PACKAGES
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_PACKAGES_DTT
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_PREPAY
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_PREPAY_DTT
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_STANDARD
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_STANDARD_DTT
import io.mockk.CapturingSlot
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.slot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class RoomRateRepositoryTest : MarriottBaseTest() {

    private val ratesBuilder: RoomRateBuilder = mockk()
    private val dttRatesBuilder: DTTRoomRateBuilder = mockk()
    private val availableRoomsDao: AvailableRoomsDao = mockk()
    private val mrtModelStateManager: MRTModelStateManager = mockk(relaxed = true)
    private val dttBookingUtils: DTTBookingUtils = mockk()
    private val mainApplication: MainApplication = mockk(relaxed = true)

    companion object {
        private const val DEFAULT_ANY = "default"
        private const val TEST_STRING = "test string"
        private const val TEST_INT = 2
    }

    private fun setupRepository() = RoomRateRepository(
            ratesBuilder = ratesBuilder,
            dttRoomRateBuilder = dttRatesBuilder,
            availableRoomsDao = availableRoomsDao,
            mrtModelStateManager = mrtModelStateManager,
            dttBookingUtils = dttBookingUtils
    )

    @Before
    fun setupTest() {
        registerDefaultValue(RateTypeEnum.CASH_ONLY)
        registerDefaultValue(RateTypeEnum.POINTS_ONLY)
        mockkObject(MainApplication)
        every { MainApplication.instance } returns mainApplication
        coEvery { dttBookingUtils.isDTTEnabled(any()) } returns true
        coEvery { dttBookingUtils.isDTTEnabledForFlexDatesWithRampUp(any(), any()) } returns true
        coEvery { dttBookingUtils.storeCorrelationId(any()) } returns Unit
    }

    @Test
    fun `GIVEN search input is valid AND availableRooms is NOT cached WHEN getAvailableRooms() is executed THEN return a successful availableRooms model from builder`() {
        // Given
        val booking = defaultData<BookingModel>()
        val rateCategoryCodeList = listOf(
                Pair(CODE_STANDARD_DTT, CODE_STANDARD),
                Pair(CODE_PREPAY_DTT, CODE_PREPAY),
                Pair(CODE_PACKAGES_DTT, CODE_PACKAGES)
        )
        val modelLambdaCapture = slot<() -> Flow<AvailableRoomsModel>>()
        val modelBuilderLambdaCapture =
                slot<suspend (AvailableRoomsModel?) -> Either<AvailableRoomsModel, ApiError>>()
        val persistLambdaCapture = slot<suspend (AvailableRoomsModel) -> Unit>()
        val expected = setupRoomRateDetails(
                search = booking.search,
                rateCategoryCodeList = rateCategoryCodeList,
                modelLambdaCapture = modelLambdaCapture,
                modelBuilderLambdaCapture = modelBuilderLambdaCapture,
                persistLambdaCapture = persistLambdaCapture
        )

        val repository = setupRepository()

        runTest {
            // When
            val result: MRTModelState<AvailableRoomsModel> =
                    repository.getAvailableRooms(booking, true)
            coVerify {
                mrtModelStateManager.mrtModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            // Then
            modelLambdaCapture.captured.invoke().firstOrNull() isEqualTo null
            modelBuilderLambdaCapture.captured.invoke(null) isEqualTo Either.Success(expected)
            persistLambdaCapture.captured.invoke(expected) isEqualTo Unit

            coVerify {
                availableRoomsDao.getRoomsFlow(booking.search.searchSessionKey())
                dttRatesBuilder.buildAvailableRooms(
                        search = booking.search,
                )
                availableRoomsDao.insert(expected)
            }

            result.currentValue.successValue()?.let { actual ->
                actual.searchKey isEqualTo expected.searchKey
                actual.rooms isEqualTo expected.rooms
                actual isEqualTo expected
            } ?: run {
                // ensure test fails when result is null
                assert(result.currentValue.successValue() != null)
            }
        }
    }

    @Test
    fun `GIVEN search input is valid AND availableRooms is cached WHEN getAvailableRooms() is executed THEN return a successful availableRooms model from dao`() {
        // Given
        val booking = defaultData<BookingModel>()
        val rateCategoryCodeList = listOf(
                Pair(CODE_STANDARD_DTT, CODE_STANDARD),
                Pair(CODE_PREPAY_DTT, CODE_PREPAY),
                Pair(CODE_PACKAGES_DTT, CODE_PACKAGES)
        )
        val modelLambdaCapture = slot<() -> Flow<AvailableRoomsModel>>()
        val modelBuilderLambdaCapture =
                slot<suspend (AvailableRoomsModel?) -> Either<AvailableRoomsModel, ApiError>>()
        val persistLambdaCapture = slot<suspend (AvailableRoomsModel) -> Unit>()
        val expected = setupRoomRateDetails(
                search = booking.search,
                rateCategoryCodeList = rateCategoryCodeList,
                isCached = true,

                modelLambdaCapture = modelLambdaCapture,
                modelBuilderLambdaCapture = modelBuilderLambdaCapture,
                persistLambdaCapture = persistLambdaCapture
        )

        val repository = setupRepository()

        runTest {
            // When
            val result: MRTModelState<AvailableRoomsModel> =
                    repository.getAvailableRooms(booking, false)
            coVerify {
                mrtModelStateManager.mrtModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            }

            // Then
            modelLambdaCapture.captured.invoke().firstOrNull() isEqualTo expected

            coVerify(exactly = 0) {
                dttRatesBuilder.buildAvailableRooms(
                        search = booking.search,
                )
                ratesBuilder.buildAvailableRooms(
                        search = booking.search,
                )
                availableRoomsDao.insert(expected)
            }
            coVerify {
                availableRoomsDao.getRoomsFlow(booking.search.searchSessionKey())
            }

            result.currentValue.successValue()?.let { actual ->
                actual.searchKey isEqualTo expected.searchKey
                actual.rooms isEqualTo expected.rooms
                actual isEqualTo expected
            } ?: run {
                // ensure test fails when result is null
                assert(result.currentValue.successValue() != null)
            }
        }
    }

    private fun setupRoomRateDetails(
            search: SearchModel,
            rateCategoryCodeList: List<Pair<String, String>> = emptyList(),
            apiError: ApiError? = null,
            isCached: Boolean = false,
            modelLambdaCapture: CapturingSlot<() -> Flow<AvailableRoomsModel>>? = null,
            modelBuilderLambdaCapture: CapturingSlot<
                    suspend (AvailableRoomsModel?)
                    -> Either<AvailableRoomsModel, ApiError>
                    >? = null,
            persistLambdaCapture: CapturingSlot<suspend (AvailableRoomsModel) -> Unit>? = null
    ): AvailableRoomsModel {
        val roomProductModel: List<RoomProductModel> =
                rateCategoryCodeList.map { createRoomProductModel(it) }
        val availableRoomsModel = defaultData<AvailableRoomsModel>().copy(
                searchKey = search.searchSessionKey(),
                rooms = roomProductModel
        )

        // Model State
        val availableRoomsModelState: MRTModelState<AvailableRoomsModel> = mockk()
        every { availableRoomsModelState.observe(any(), any()) } returns flowOf(
                if (apiError == null) {
                    LoadingState.Success(availableRoomsModel)
                } else {
                    LoadingState.Error(value = null, error = apiError)
                }
        )
        every { availableRoomsModelState.currentValue } returns
                if (apiError == null) {
                    LoadingState.Success(availableRoomsModel)
                } else {
                    LoadingState.Error(value = null, error = apiError)
                }

        if (modelLambdaCapture != null && modelBuilderLambdaCapture != null && persistLambdaCapture != null) {
            every {
                mrtModelStateManager.mrtModelState(
                        model = capture(modelLambdaCapture),
                        modelBuilder = capture(modelBuilderLambdaCapture),
                        persist = capture(persistLambdaCapture),
                        cacheKey = any<String>()
                )
            } returns availableRoomsModelState
        }

        // DAO
        coEvery {
            availableRoomsDao.getRoomsFlow(search.searchSessionKey())
        } returns if (isCached) {
            flowOf(availableRoomsModel)
        } else {
            flowOf(null)
        }

        if (!isCached) {
            coEvery {
                availableRoomsDao.insert(availableRoomsModel)
            } returns Unit

            // Builder
            coEvery {
                dttRatesBuilder.buildAvailableRooms(search)
            } returns if (apiError == null) {
                Either.Success(availableRoomsModel)
            } else {
                Either.Failure(apiError)
            }
        }

        return availableRoomsModel
    }

    private fun createRoomProductModel(
            rateCategoryCode: Pair<String, String>
    ): RoomProductModel = defaultData<RoomProductModel>().copy(
            roomTypeId = TEST_STRING,
            productRates = listOf(
                    defaultData<RateProduct>().copy(
                            id = "$TEST_STRING ${rateCategoryCode.first}",
                            rateName = TEST_STRING,
                            rateType = RateTypeEnum.CASH_ONLY,
                            cashRate = CashRate(
                                    avgNightlyRate = createRatePrice(),
                                    grandTotalRate = createRatePrice(),
                            ),
                            pointsRate = null,
                            mixedRate = null,
                            taxesFeesRate = TaxesFeesRate(
                                    totalTaxesFees = createRatePrice(),
                                    dailyMandatoryFees = createRatePrice()
                            ),
                            rateSegments = listOf(
                                    defaultData<RateSegment>().copy(
                                            id = TEST_STRING,
                                            startDate = DEFAULT_ANY,
                                            rateProductAmount = createRatePrice(),
                                            ratePoint = createRatePointsPrice(),
                                            isGuestViewable = null,
                                            isFreeNight = false,
                                            fnaTopOffPoints = 0
                                    )
                            ),
                            freeCancellationUntil = DEFAULT_ANY
                    )
            )
    )

    private fun createRatePrice() = RatePrice(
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
            code = TEST_STRING,
            description = TEST_STRING
    )

    private fun createRatePointsPrice() = RatePointsPrice(
            freeNights = 0,
            points = TEST_INT * 10000
    )
}
