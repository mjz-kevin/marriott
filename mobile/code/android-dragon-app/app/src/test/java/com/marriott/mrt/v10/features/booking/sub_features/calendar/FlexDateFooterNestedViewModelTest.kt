package com.marriott.mrt.v10.features.booking.sub_features.calendar

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseNestedViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.LARItem
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.LARRateModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.LARRepository
import com.marriott.mrt.v10.core.util.NumberAbbreviationUtils.calendarRateAbbreviateNumber
import com.marriott.mrt.v10.core.util.StringConstants
import com.marriott.mrt.v10.features.search.sub_features.flex.view_model.FlexBookingCalendarEvent
import com.marriott.mrt.v10.features.search.sub_features.flex.view_model.FlexBookingCalendarState
import com.marriott.mrt.v10.features.search.sub_features.flex.view_model.FlexDateActions
import com.marriott.mrt.v10.features.search.sub_features.flex.view_model.FlexDateFooterNestedViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import java.text.DecimalFormat
import java.util.Calendar

class FlexDateFooterNestedViewModelTest :
    MarriottBaseNestedViewModelTest<FlexBookingCalendarState, FlexDateFooterNestedViewModel>() {

    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val larRepository: LARRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val exchangeRateRepository: ExchangeRateRepository = mockk(relaxed = true)
    private val actions: FlexDateActions = mockk(relaxed = true)

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    override fun viewModelProvider(): FlexDateFooterNestedViewModel {
        every {
            actions.nestedScope
        } returns testScope

        return FlexDateFooterNestedViewModel(
                bookingRepository = bookingRepository,
                larRepository = larRepository,
                contentResolver = contentResolver,
                exchangeRateRepository = exchangeRateRepository,
                actions = actions
        )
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
    fun `given user selects new dates adn cash rate, when the API successfully returns results, then state is updated`() {
        val dates = getStartEndDate()
        val model = BookingModel()

        val fullPrice = getRatePrices(200.0)
        val nightlyRate = getRatePrices(150.0)
        val larRateModel = DataDefaults.defaultData<LARRateModel>().copy(
            lowestRateFullPrice = fullPrice,
            lowestRate = nightlyRate,
            points = null
        )
        val larItem = DataDefaults.defaultData<LARItem>().copy(rates = larRateModel)

        coEvery { bookingRepository.booking() } returns flowOf(model)

        coEvery {
            larRepository.findLowestRateForPropertyId(searchModel = SearchModel(), dateRange = dates)
        } returns LoadingState.Success(
                listOf(larItem)
        )
        setupViewModel()

        viewModel.getRateForDates(dates.first, dates.second)

        val abvRate = contentResolver.calendarRateAbbreviateNumber(
            decimalFormatter.format(larRateModel.lowestRateFullPrice?.originValue?.toInt())
        )
        val formattedRate = abvRate?.let { abv ->
            if (abv.length < 6) "$$abv" else abv
        }

        currentState.rate isEqualTo formattedRate
        currentState.includeTaxesAndFees isEqualTo true

    }

    @Test
    fun `given user selects new dates and points rate, when the API successfully returns results, then state is updated`() {
        val dates = getStartEndDate()
        val model = BookingModel()

        val pointsRate = 1000
        val fullPrice = getRatePrices(200.0)
        val nightlyRate = getRatePrices(150.0)
        val larRateModel = DataDefaults.defaultData<LARRateModel>().copy(
            lowestRateFullPrice = fullPrice,
            lowestRate = nightlyRate,
            points = pointsRate
        )
        val larItem = DataDefaults.defaultData<LARItem>().copy(rates = larRateModel)

        coEvery { bookingRepository.booking() } returns flowOf(model)

        coEvery {
            larRepository.findLowestRateForPropertyId(searchModel = SearchModel(), dateRange = dates)
        } returns LoadingState.Success(
                listOf(larItem)
        )
        val formattedRate = contentResolver.calendarRateAbbreviateNumber(
                decimalFormatter.format(pointsRate)
        )
        setupViewModel()

        viewModel.getRateForDates(dates.first, dates.second)

        currentState.rate isEqualTo formattedRate
        currentState.formattedCurrency isEqualTo contentResolver.getString(R.string.POINTS_STAY)
        currentState.includeTaxesAndFees isEqualTo false

    }

    @Test
    fun `given user selects new dates, when the API fails, then error message shown`() {
        val dates = getStartEndDate()

        val model = BookingModel()

        coEvery { bookingRepository.booking() } returns flowOf(model)

        coEvery {
            larRepository.findLowestRateForPropertyId(searchModel = SearchModel(), dateRange = dates)
        } returns LoadingState.Success(
                emptyList()
        )

        every { contentResolver.getString(any()) } returns "error"

        setupViewModel()
        viewModel.getRateForDates(dates.first, dates.second)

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
