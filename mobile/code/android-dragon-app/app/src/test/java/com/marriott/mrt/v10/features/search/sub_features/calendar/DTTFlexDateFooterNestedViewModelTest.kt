package com.marriott.mrt.v10.features.search.sub_features.calendar

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.MarriottBaseNestedViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.room_product.CashRate
import com.marriott.mrt.v10.core.persistence.models.room_product.PointsRate
import com.marriott.mrt.v10.core.persistence.models.room_product.RateProduct
import com.marriott.mrt.v10.core.persistence.models.room_product.RateTypeEnum
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.AvailableRoomsModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.rooms_rates.RoomRateRepository
import com.marriott.mrt.v10.core.util.NumberAbbreviationUtils.abbreviateNumber
import com.marriott.mrt.v10.core.util.StringConstants
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_POINTS
import com.marriott.mrt.v10.features.search.sub_features.flex.view_model.DTTFlexDateActions
import com.marriott.mrt.v10.features.search.sub_features.flex.view_model.DTTFlexDateFooterNestedViewModel
import com.marriott.mrt.v10.features.search.sub_features.flex.view_model.FlexBookingCalendarEvent
import com.marriott.mrt.v10.features.search.sub_features.flex.view_model.FlexBookingCalendarState
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test
import java.text.DecimalFormat
import java.util.Calendar

class DTTFlexDateFooterNestedViewModelTest :
    MarriottBaseNestedViewModelTest<FlexBookingCalendarState, DTTFlexDateFooterNestedViewModel>() {

    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val roomRateRepository: RoomRateRepository = mockk()
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val exchangeRateRepository: ExchangeRateRepository = mockk()
    private val actions: DTTFlexDateActions = mockk()

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    override fun viewModelProvider(): DTTFlexDateFooterNestedViewModel {
        every {
            actions.nestedScope
        } returns testScope

        return DTTFlexDateFooterNestedViewModel(
                bookingRepository = bookingRepository,
                roomRateRepository = roomRateRepository,
                contentResolver = contentResolver,
                exchangeRateRepository = exchangeRateRepository,
                actions = actions
        )

    }

    @Before
    fun setupTest() {
        registerDefaultValue(RateTypeEnum.CASH_ONLY)
        registerDefaultValue(RateTypeEnum.POINTS_ONLY)
    }

    @Test
    fun `initial state check`() {
        every { bookingRepository.booking() } returns flowOf(BookingModel("emptyBookingModel"))

        setupViewModel()

        val initialState = viewModel.buildInitialState()

        initialState.hotelName isEqualTo ""
        initialState.formattedStartEndDate isEqualTo ""
        initialState.rate isEqualTo StringConstants.DASH_STRING
        initialState.formattedCurrency isEqualTo ""
        initialState.selectButtonContentDescription isEqualTo ""
        initialState.includeTaxesAndFees isEqualTo false
    }

    @Test
    fun `given user selects new dates and cash rate, when the API successfully returns results, then state is updated`() {
        val dates = getStartEndDate()

        val startDate = dates.first
        val endDate = dates.second
        val searchModel =
                SearchModel(
                        startDate = startDate.timeInMillis,
                        endDate = endDate.timeInMillis,
                        includeTaxesAndFees = false
                )

        val model = BookingModel(search = searchModel)

        val lowRate = getRatePrices(200.0)
        val highRate = getRatePrices(500.0)
        val lowProductRates = DataDefaults.defaultData<RateProduct>().copy(
                rateType = RateTypeEnum.CASH_ONLY,
                cashRate = DataDefaults.defaultData<CashRate>().copy(
                        avgNightlyRate = lowRate
                )
        )
        val highProductRates =
                DataDefaults.defaultData<RateProduct>().copy(
                        rateType = RateTypeEnum.CASH_ONLY,
                        cashRate = DataDefaults.defaultData<CashRate>().copy(
                                grandTotalRate = highRate
                        )
                )
        val formattedRate = contentResolver.abbreviateNumber(
                decimalFormatter.format(
                        lowProductRates.cashRate?.avgNightlyRate?.originValue?.toInt()
                )
        )
        val roomProductModel = DataDefaults.defaultData<RoomProductModel>().copy(
                productRates = listOf(highProductRates, lowProductRates)
        )

        every { actions.getNumberOfStayNights() } returns 1

        coEvery { bookingRepository.booking() } returns flowOf(model)

        coEvery {
            roomRateRepository.getAvailableRooms(any(), any()).observe(any(), any())
        } returns flowOf(
                LoadingState.Success(
                        AvailableRoomsModel(
                                searchKey = "key",
                                rooms = listOf(
                                        roomProductModel
                                ),
                        )
                )
        )

        setupViewModel()

        viewModel.getRateForDates(startDate, endDate)

        currentState.rate isEqualTo formattedRate
        currentState.includeTaxesAndFees isEqualTo false

    }

    @Test
    fun `given user selects new dates and points rate, when the API successfully returns results, then state is updated`() {
        val dates = getStartEndDate()

        val startDate = dates.first
        val endDate = dates.second
        val searchModel =
                SearchModel(
                        startDate = startDate.timeInMillis,
                        endDate = endDate.timeInMillis,
                        includeTaxesAndFees = false,
                        rateNameCodes = listOf(
                                Pair("Points", CODE_POINTS)
                        )
                )

        val model = BookingModel(search = searchModel)

        val lowRate = RatePointsPrice(null, 50000)
        val highRate = RatePointsPrice(null, 10000)

        val lowProductRates =
                DataDefaults.defaultData<RateProduct>().copy(
                        rateType = RateTypeEnum.POINTS_ONLY,
                        pointsRate = DataDefaults.defaultData<PointsRate>().copy(
                                grandTotalPointsRate = lowRate
                        )
                )
        val highProductRates =
                DataDefaults.defaultData<RateProduct>().copy(
                        rateType = RateTypeEnum.POINTS_ONLY,
                        pointsRate = DataDefaults.defaultData<PointsRate>().copy(
                                grandTotalPointsRate = highRate
                        )
                )

        val roomProductModel = DataDefaults.defaultData<RoomProductModel>().copy(
                productRates = listOf(highProductRates, lowProductRates)
        )
        val formattedRate = contentResolver.abbreviateNumber(
                decimalFormatter.format(lowProductRates.pointsRate?.grandTotalPointsRate?.points)
        )

        every { actions.getNumberOfStayNights() } returns 1

        every { bookingRepository.booking() } returns flowOf(model)

        coEvery {
            roomRateRepository.getAvailableRooms(any(), any()).observe(any(), any())
        } returns flowOf(
                LoadingState.Success(
                        AvailableRoomsModel(
                                searchKey = "key",
                                rooms = listOf(
                                        roomProductModel
                                ),
                        )
                )
        )
        setupViewModel()

        viewModel.getRateForDates(startDate, endDate)

        currentState.rate isEqualTo formattedRate
        currentState.formattedCurrency isEqualTo contentResolver.getString(R.string.POINTS_STAY)
        currentState.includeTaxesAndFees isEqualTo false

    }

    @Test
    fun `given user selects new dates, when the API fails, then error message shown`() {
        val dates = getStartEndDate()

        val startDate = dates.first
        val endDate = dates.second
        val searchModel =
                SearchModel(
                        startDate = startDate.timeInMillis,
                        endDate = endDate.timeInMillis,
                        includeTaxesAndFees = false
                )

        val model = BookingModel(search = searchModel)

        coEvery { bookingRepository.booking() } returns flowOf(model)

        coEvery {
            roomRateRepository.getAvailableRooms(any(), any()).observe(any(), any())
        } returns flowOf(
                LoadingState.Error(
                        error = ApiError("error")
                )
        )

        every { contentResolver.getString(any()) } returns "error"

        setupViewModel()
        viewModel.getRateForDates(startDate, endDate)

        coVerify {
            actions.sendEvent(
                    FlexBookingCalendarEvent.DisplayAlert(
                            "error"
                    )
            )
        }

    }

    private fun getStartEndDate(): Pair<Calendar, Calendar> {
        val startDate = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            clear(Calendar.MINUTE)
            clear(Calendar.SECOND)
            clear(Calendar.MILLISECOND)
            add(Calendar.DAY_OF_YEAR, 20)
        }
        val endDate = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            clear(Calendar.MINUTE)
            clear(Calendar.SECOND)
            clear(Calendar.MILLISECOND)
            add(Calendar.DAY_OF_YEAR, 21)
        }
        return Pair(startDate, endDate)
    }

    private fun getRatePrices(priceValue: Double): RatePrice {
        return RatePrice(
                originCurrency = "USD",
                localCurrency = "USD",
                originValue = priceValue,
                localValue = priceValue,
                code = "standard",
                description = ""
        )
    }
}
