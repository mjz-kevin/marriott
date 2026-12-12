package com.marriott.mrt.v10.features.search.sub_features.flex.view_model

import androidx.lifecycle.asFlow
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.core.extensions.getEnumValue
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottNestedViewModel
import com.marriott.mrt.core.vm.NestedVMProvider
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.LARItem
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.convertRatePrice
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.LARRepository
import com.marriott.mrt.v10.core.util.NetworkExtensions.reason
import com.marriott.mrt.v10.core.util.NumberAbbreviationUtils.calendarRateAbbreviateNumber
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.util.Calendar

/**
 * Nested view model to process the LAR call
 * that populates the footer of the flex date booking calendar. Emits data back to parent
 * state when user selects date on the calendar.
 *
 * @param bookingRepository: used for accessing the current search model
 * @param larRepository: used for consuming data from lowest rate by property ID
 * @param contentResolver: used for formatting UI items
 * @param exchangeRateRepository: handles currency conversion
 * @param actions: nested view model actions for interacting with Parent VM
 *
 */
class FlexDateFooterNestedViewModel(
        private val bookingRepository: BookingRepository,
        private val larRepository: LARRepository,
        private val contentResolver: MRTContentResolver,
        private val exchangeRateRepository: ExchangeRateRepository,
        private val actions: FlexDateActions
) : MarriottNestedViewModel<FlexBookingCalendarState>(actions) {

    private var apiErrorLog: ApiError? = null

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    val flexDateFlow = viewState.asFlow()

    override fun buildInitialState() = FlexBookingCalendarState()

    /**
     * Calls the Lowest Available Rate By Property IDs Endpoint and retrieves the lowest rate(either points
     * or cash) for the user's selected dates.
     *
     * @param currentlySelectedStartDate: the user's selected start date
     * @param currentlySelectedEndDate: the user's selected end date
     */
    fun getRateForDates(currentlySelectedStartDate: Calendar, currentlySelectedEndDate: Calendar?) =
        scope.launch {
            val searchModel = bookingRepository.booking().first().search
            val loadingState = larRepository.findLowestRateForPropertyId(
                searchModel,
                Pair(currentlySelectedStartDate, currentlySelectedEndDate)
            )
            val isFullPrice = searchModel.includeTaxesAndFees

            loadingState.value()?.firstOrNull()?.let { item ->
                val rate: Int?
                val currencyLabel: String
                var currencySymbol: String = ""
                val isPointsRate = item.points != null
                if (isPointsRate) {
                    rate = item.points
                    currencyLabel = contentResolver.getString(R.string.POINTS_STAY)
                } else {
                    val ratePrice = item.getLowestRate(isFullPrice)
                    val convertedRate = ratePrice?.convertToBookingCurrency()
                    currencySymbol =
                        convertedRate?.originCurrency?.getEnumValue<CurrencyType>()?.symbol.orEmpty()
                    rate = convertedRate?.originValue?.toInt()
                    currencyLabel = if (convertedRate?.originCurrency?.isNotBlank() == true) {
                        contentResolver.getString(
                            R.string.CURRENCY_PER_NIGHT, convertedRate.originCurrency
                        )
                    } else {
                        ""
                    }
                }

                updateState {
                    copy(
                        rate = rate?.let {
                            contentResolver.calendarRateAbbreviateNumber(
                                decimalFormatter.format(
                                    it
                                )
                            )
                        }?.let { abv ->
                            if (abv.length < 6) {
                                currencySymbol.takeIf { it.length < 2 }.orEmpty() + abv
                            } else abv
                        } ?: "-",
                        formattedCurrency = currencyLabel,
                        includeTaxesAndFees = isFullPrice && !isPointsRate
                    )
                }
                apiErrorLog = null
                actions.logCalendarInfo("selected average rate loaded")
                actions.updateSelectButtonContentDescription()
                handleErrorCases(item = item, rate = rate)

            } ?: run {
                apiErrorLog = loadingState.getApiError()
                actions.logCalendarInfo(
                    "${
                        apiErrorLog?.reason(
                            "Unknown API Error on Flex Dates"
                        )
                    } failure loading average rate for selected dates"
                )
                if (loadingState.isSuccess && loadingState.value().isNullOrEmpty()) {
                    displayError()
                }
            }
        }

    /**
     * Performs a currency conversion based on locality and exchange rate.
     */
    private suspend fun RatePrice.convertToBookingCurrency(): RatePrice =
            exchangeRateRepository.convertRatePrice(
                    this,
                    bookingRepository.booking().first().search.currencyCode
            )

    /**
     * Displays error message based on API error.
     *
     * @param errorMessage: the reported error if there is one
     */
    private fun displayError(errorMessage: String? = null) = actions.sendEvent(
            FlexBookingCalendarEvent.DisplayAlert(
                    errorMessage.getOrDefault(
                            contentResolver.getString(R.string.FLEXIBLE_DATES_UNAVAILABLE_FOR_DATES)
                    )
            )
    )

    /**
     * Helper function for checking for errors based on user's search selections.
     */
    private fun handleErrorCases(item: LARItem, rate: Int?) {
        when {
            item.maxNumberInRooms != null && !item.maxOccupancyMessage.isNullOrEmpty() -> displayError(
                    contentResolver.getString(
                            R.string.MAXIMUM_OCCUPANCY_PER_ROOM_MESSAGE,
                            item.maxNumberInRooms
                    )
            )

            !item.maxOccupancyMessage.isNullOrEmpty() -> displayError(
                    contentResolver.getString(R.string.MAXIMUM_OCCUPANCY_GENERIC_TEXT)
            )

            item.isRatesUnavailable.getOrDefault(true) || rate == null -> displayError(
                    item.maxOccupancyMessage
            )
        }
    }
}

interface FlexDateActions : NestedVMProvider<FlexBookingCalendarEvent> {
    fun getCalendarInfo(): Map<String, Any>
    fun logCalendarInfo(message: String)
    fun updateSelectButtonContentDescription()
}
