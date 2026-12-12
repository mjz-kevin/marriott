package com.marriott.mrt.v10.features.search.sub_features.flex.view_model

import androidx.lifecycle.asFlow
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottNestedViewModel
import com.marriott.mrt.core.vm.NestedVMProvider
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.RoomTypeLowestRate
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.convertRatePrice
import com.marriott.mrt.v10.core.repositories.rooms_rates.RoomRateRepository
import com.marriott.mrt.v10.core.repositories.rooms_rates.observeRoomRates
import com.marriott.mrt.v10.core.util.NumberAbbreviationUtils.abbreviateNumber
import com.marriott.mrt.v10.core.util.StringConstants
import com.marriott.mrt.v10.core.util.filterTerminalValues
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.util.Calendar

/**
 * Nested view model to process the DTT search products by property call
 * that populates the footer of the flex date booking calendar. Emits data back to parent
 * state when user selects date on the calendar.
 *
 * @param bookingRepository: used for accessing the current search model
 * @param roomRateRepository: used for consuming data from DTT Search Products By Property
 * @param contentResolver: used for formatting UI items
 * @param exchangeRateRepository: handles currency conversion
 * @param actions: DTT nested view model actions for interacting with Parent VM
 *
 */
class DTTFlexDateFooterNestedViewModel(
        private val bookingRepository: BookingRepository,
        private val roomRateRepository: RoomRateRepository,
        private val contentResolver: MRTContentResolver,
        private val exchangeRateRepository: ExchangeRateRepository,
        private val actions: DTTFlexDateActions
) : MarriottNestedViewModel<FlexBookingCalendarState>(actions) {

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    private var getRateJob: Job? = null

    val dTTFlexDateFlow = viewState.asFlow()

    override fun buildInitialState() = FlexBookingCalendarState()

    /**
     * Calls the DTT Search Products By Property Endpoint and retrieves the lowest rate(either points
     * or cash) for the user's selected dates.
     *
     * @param currentlySelectedStartDate: the user's selected start date
     * @param currentlySelectedEndDate: the user's selected end date
     */
    fun getRateForDates(currentlySelectedStartDate: Calendar, currentlySelectedEndDate: Calendar?) {
        getRateJob?.cancel()
        getRateJob = scope.launch {
            val bookingModel = bookingRepository.booking().first()
            val search = bookingModel.search.copy(
                    startDate = currentlySelectedStartDate.timeInMillis,
                    endDate = currentlySelectedEndDate?.timeInMillis
            )
            /*Only want a copy of the booking model to check rates for dates selected on the calendar.
                 We only want to update the dates selected from the calendar when the user clicks the select button, which is handled
                 in FlexBookingCalendarViewModel.*/
            val updatedBookingModel = bookingModel.copy(search = search)
            // This will update roomRateRepository.roomResults which will trigger the collect in updateRateAndCurrency()

            val roomsLoadingState =
                    roomRateRepository.getAvailableRooms(updatedBookingModel, true)
                            .observeRoomRates().filterTerminalValues().first()
            when (roomsLoadingState) {
                is LoadingState.Success -> {
                    // Grab the first room since rooms will be sorted by ascending price
                    roomsLoadingState.value.rooms.firstOrNull()?.let {
                        val roomTypeLowestRate = RoomTypeLowestRate(listOf(it), null)
                        updateRateAndCurrency(roomTypeLowestRate, updatedBookingModel)
                    }
                }

                is LoadingState.Error -> {
                    displayError()
                    actions.logCalendarInfo("Failed to load footer rate for selected dates")
                }

                else -> {}
            }
        }
    }

    /**
     * Update the rate and currency based on the lowest [roomTypeLowestRate] and the [booking].
     * @param roomTypeLowestRate the room type lowest rate to pull the rate from
     * @param booking the booking model
     */
    private suspend fun updateRateAndCurrency(
            roomTypeLowestRate: RoomTypeLowestRate,
            booking: BookingModel
    ) {
        val rate = if (booking.search.includeTaxesAndFees) {
            roomTypeLowestRate.fullCashPriceRate
        } else {
            roomTypeLowestRate.baseCashPriceRate
        }?.convertToBookingCurrency()
        val numOfRooms = booking.search.numberOfRooms.toDouble()
        val numOfNights = actions.getNumberOfStayNights().toDouble()
        val isSearchingWithPoints = booking.search.isSearchingWithPoints()

        val price = when {
            isSearchingWithPoints -> roomTypeLowestRate.lowestPoints?.points?.toDouble()
            booking.search.includeTaxesAndFees -> calculateRate(
                    rate = rate?.originValue,
                    numOfRooms = numOfRooms,
                    numOfNights = numOfNights
            )

            else -> rate?.originValue?.plus(
                    roomTypeLowestRate.dailyMandatoryFeeRate?.originValue.getOrDefault()
            )
        }?.zeroOrNegativeToNull()

        val formattedRate = price?.let {
            contentResolver.abbreviateNumber(decimalFormatter.format(it.toInt()))
        } ?: StringConstants.DASH_STRING

        val formattedCurrency = if (isSearchingWithPoints) {
            contentResolver.getString(R.string.POINTS_STAY)
        } else {
            rate?.originCurrency?.let {
                contentResolver.getString(R.string.CURRENCY_PER_NIGHT, it)
            }.orEmpty()
        }

        updateState {
            copy(
                    rate = formattedRate,
                    formattedCurrency = formattedCurrency,
                    includeTaxesAndFees = booking.search.includeTaxesAndFees && !isSearchingWithPoints
            )
        }
        actions.logCalendarInfo("Footer rate loaded")
        actions.updateSelectButtonContentDescription()
    }

    /**
     * Calculates the average nightly rate based on price, rooms, and night stayed.
     * @param rate - total rate
     * @param numOfRooms - number of rooms selected
     * @param numOfNights - number of nights in stay
     * @return the average rate per room per night
     */
    private fun calculateRate(
            rate: Double?,
            numOfRooms: Double,
            numOfNights: Double
    ): Double? {
        return rate?.let {
            it / numOfRooms / numOfNights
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
}

interface DTTFlexDateActions : NestedVMProvider<FlexBookingCalendarEvent> {
    fun getCalendarInfo(): Map<String, Any>
    fun logCalendarInfo(message: String)
    fun updateSelectButtonContentDescription()
    fun getNumberOfStayNights(): Int
}
