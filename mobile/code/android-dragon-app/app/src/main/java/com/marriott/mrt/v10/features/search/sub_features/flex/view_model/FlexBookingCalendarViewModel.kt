package com.marriott.mrt.v10.features.search.sub_features.flex.view_model

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getEnumValue
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.separateEachCharacter
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.FlexCalendarScreen.TRANSACTION
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.RLM
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import com.marriott.mrt.v10.core.persistence.models.offer.OfferModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.convertRatePrice
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.LARRepository
import com.marriott.mrt.v10.core.repositories.rooms_rates.RoomRateRepository
import com.marriott.mrt.v10.core.util.DateIterator
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DateUtils.calculateNumberOfNights
import com.marriott.mrt.v10.core.util.DateUtils.day
import com.marriott.mrt.v10.core.util.DateUtils.firstDayOfMonth
import com.marriott.mrt.v10.core.util.DateUtils.getDayOfMonth
import com.marriott.mrt.v10.core.util.DateUtils.getMonth
import com.marriott.mrt.v10.core.util.DateUtils.isSameDayAs
import com.marriott.mrt.v10.core.util.DateUtils.lastDayOfMonth
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.MbopOfferSearchCriteriaHelper
import com.marriott.mrt.v10.core.util.NetworkExtensions.reason
import com.marriott.mrt.v10.core.util.NumberAbbreviationUtils.calendarRateAbbreviateNumber
import com.marriott.mrt.v10.core.util.StringConstants
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatCal
import com.marriott.mrt.v10.core.util.date.formatMs
import com.marriott.mrt.v10.features.booking.common.CalendarOfferDetails
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import com.marriott.mrt.v10.features.search.sub_features.flex.view.FlexBookingCalendarDialogFragmentArgs
import com.marriott.mrt.v10.ui.common.calendar_view.CalendarDay
import com.marriott.mrt.v10.ui.common.calendar_view.CalendarHolidayDateBuilder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.ZoneId
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * FlexBookingCalendarViewModel
 *
 * In the previous version, the calendar picker was a custom view with mainly self-contained business logic.
 * Outside of state, communication went from the calendar picker to this viewmodel, and then up to the fragment
 * and then back to the calendar picker.
 * The new version is a composable with its own viewmodel which is maintained here as a nested viewmodel. The only
 * events passed up to the fragment are for navigation or top level snackbar events. Communication is now kept
 * between this viewmodel and the nested viewmodel.
 *
 * This specific viewmodel is used for [com.marriott.mrt.v10.features.search.sub_features.flex.view.ComposeFlexCalendarDialogView]
 * which is the flex-calendar specific date picker. This composable uses a common
 * [com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view.CalendarPickerView] and
 * [com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view.CalendarDayItemView] for the calendar portions,
 * using the [com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view_model.CalendarPickerViewModel] interface and
 * [com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view_model.CalendarPickerState] to define the
 * common nested viewmodel and state.
 * The nested viewmodel here [FlexCalendarPickerNestedViewModel] is a [com.marriott.mrt.core.vm.MarriottNestedViewModel] and is
 * specific to the flex calendar and contains the relevant business logic that used to reside in [CalendarDialogView].
 *
 * Communication between the viewmodels is faciliated by the [com.marriott.mrt.core.vm.NestedVMProvider] using [FlexCalendarPickerActions]
 */
@HiltViewModel
class FlexBookingCalendarViewModel @Inject constructor(
        private val bookingRepository: BookingRepository,
        private val dateResolver: MRTDateResolver,
        private val contentResolver: MRTContentResolver,
        private val larRepository: LARRepository,
        roomRateRepository: RoomRateRepository,
        private val exchangeRateRepository: ExchangeRateRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        private val dttBookingUtils: DTTBookingUtils,
        analytics: FlexBookingCalendarAnalytics,
        savedStateHandle: SavedStateHandle
) : MarriottBaseViewModel<FlexBookingCalendarState, FlexBookingCalendarEvent>(
        analytics
),
    FlexCalendarPickerActions,
    DTTFlexDateActions,
    FlexDateActions {

    override val nestedScope: CoroutineScope = viewModelScope
    private val selectedDateFormat by lazy {
        dateResolver.getDateFormatter(R.string.DATE_DAY_WEEK_MONTH_DAY_SHORT)
    }
    private val flexibleDateFormat by lazy {
        dateResolver.getDateFormatter(R.string.DATE_MONTH_DAY_SHORT)
    }
    private val apiDateFormat by lazy {
        dateResolver.getDateFormatter(R.string.API_DEFAULT_FORMAT)
    }
    private val monthYearDateFormat by lazy {
        dateResolver.getDateFormatter(R.string.DATE_MONTH_YEAR_LONG)
    }
    private val footerDateMonthDayFormat by lazy {
        dateResolver.getDateFormatter(R.string.DATE_MONTH_DAY)
    }
    private val footerDateDayOnly by lazy {
        dateResolver.getDateFormatter(R.string.DATE_DAY_ONLY)
    }

    var isRetried: Boolean = false
    private var isRetryErrorShown: Boolean = false
    private var lastFailedMonth: Calendar? = null
    private var currentlySelectedStartDate: Calendar = DateUtils.getTodayCalendar()
    private var currentlySelectedEndDate: Calendar? = DateUtils.getTomorrowCalendar()
    private val loadedDays = mutableMapOf<String, List<CalendarDay>>()
    private val monthsLoading = mutableSetOf<String>()
    private val minPricesForMonth = mutableMapOf<String, Pair<String, List<Int>>>()
    private var apiErrorLog: ApiError? = null
    private val dTTFooterNestedViewModel: DTTFlexDateFooterNestedViewModel by lazy {
        DTTFlexDateFooterNestedViewModel(
                bookingRepository = bookingRepository,
                roomRateRepository = roomRateRepository,
                contentResolver = contentResolver,
                exchangeRateRepository = exchangeRateRepository,
                actions = this
        )
    }
    private val flexDateFooterNestedViewModel: FlexDateFooterNestedViewModel by lazy {
        FlexDateFooterNestedViewModel(
                bookingRepository = bookingRepository,
                larRepository = larRepository,
                contentResolver = contentResolver,
                exchangeRateRepository = exchangeRateRepository,
                actions = this
        )
    }
    val flexCalendarPickerVM: FlexCalendarPickerNestedViewModel by lazy {
        FlexCalendarPickerNestedViewModel(
                dateResolver,
                this@FlexBookingCalendarViewModel
        )
    }

    private var offerModel: OfferModel? = null
    private val isFromHotelDetailsOffer = FlexBookingCalendarDialogFragmentArgs
        .fromSavedStateHandle(savedStateHandle)
        .isFromHotelDetailsOffer

    companion object {
        private const val MAX_RATE_LENGTH = 5
    }

    override fun buildInitialState() = FlexBookingCalendarState(
            selectButtonContentDescription = contentResolver.getString(R.string.RATE_SELECT_TITLE),
            formattedStartDate = selectedDateFormat.formatCal(currentlySelectedStartDate),
            formattedEndDate = selectedDateFormat.formatCal(currentlySelectedEndDate),
    )

    override fun onCleared() {
        super.onCleared()
        endEmbraceMoment()
    }

    /**
     * Logs calendar info to Embrace about the booking data, user selections
     * and any API error(s) that may have occurred.
     * Only logs while the Embrace moment is active.
     */
    override fun logCalendarInfo(message: String) = CrashReporter.logInfo(
            message = message,
            properties = getCalendarInfo(),
            tag = TRANSACTION
    )

    /**
     *  Returns the current state embrace info for logging
     *  */
    override fun getCalendarInfo(): Map<String, Any> = mutableMapOf<String, Any>().apply {
        this["selected dates"] = currentState.formattedStartEndDate
        this["average cost"] = "${currentState.rate} ${currentState.formattedCurrency}"
        putAll(CrashReporter.getErrorInfo(error = apiErrorLog))
    }

    /**
     * Includes in the selected dates and price and currency in the content description for
     * the Select Button.
     */
    override fun updateSelectButtonContentDescription() {
        val contentDescription = listOf(
                contentResolver.getString(R.string.RATE_SELECT_TITLE),
                currentState.formattedStartEndDate,
                currentState.rate,
                currentState.formattedCurrency
        ).joinToString()
        if (currentState.selectButtonContentDescription != contentDescription) {
            updateState { copy(selectButtonContentDescription = contentDescription) }
        }
    }

    /**
     * Gets the number of stay nights based on the current start and end date selections.
     */
    override fun getNumberOfStayNights() =
            Date(currentlySelectedStartDate.timeInMillis.getOrDefault())
                    .calculateNumberOfNights(Date(currentlySelectedEndDate?.timeInMillis.getOrDefault()))

    init {
        initChinaCalendarHoliday()
        getPreviouslySelectedDates()
        viewModelScope.launch {
            dTTFooterNestedViewModel.dTTFlexDateFlow.collect {
                updateState {
                    copy(
                            rate = it.rate,
                            formattedCurrency = it.formattedCurrency,
                            includeTaxesAndFees = it.includeTaxesAndFees
                    )
                }
            }
        }
        viewModelScope.launch {
            flexDateFooterNestedViewModel.flexDateFlow.collect {
                updateState {
                    copy(
                            rate = it.rate,
                            formattedCurrency = it.formattedCurrency,
                            includeTaxesAndFees = it.includeTaxesAndFees
                    )
                }
            }
        }
        updateStateWithOfferIfNeeded()
    }

    fun onDialogCancellableChanged(isCancellable: Boolean) {
        sendEvent(FlexBookingCalendarEvent.DialogCancellable(isCancellable))
    }

    override fun onDatesSelected(startDate: Calendar, endDate: Calendar?) {
        currentlySelectedStartDate = startDate
        currentlySelectedEndDate = endDate

        updateAfterNewDates()
    }

    override fun onMonthVisible(month: Calendar) {
        if (shouldLoadMonthData(month)) {
            loadRatesForMonth(month)
        }
    }

    private fun shouldLoadMonthData(month: Calendar): Boolean {
        val key = month.getKeyName()
        val isMonthAlreadyHandled = loadedDays.containsKey(key) || monthsLoading.contains(key)
        return isMonthValidForOffer(month) && !isMonthAlreadyHandled
    }

    private fun isMonthValidForOffer(month: Calendar): Boolean {
        val offerEndDay = offerModel?.stayEndDate?.toCalendar()?.lastDayOfMonth() ?: return true
        return month.lastDayOfMonth() <= offerEndDay
    }

    /**
     * Selection of continue button and dates.
     */
    fun continueSelected() {
        viewModelScope.launch {
            val startDate = currentlySelectedStartDate.timeInMillis

            //use currently selected end date, if none start date plus 1 day.
            val endDate = if (currentlySelectedEndDate == null) {
                DateUtils.getNextCalendarDay(startDate = currentlySelectedStartDate).timeInMillis
            } else {
                currentlySelectedEndDate?.timeInMillis
            }

            bookingRepository.updateSearch {
                copy(
                        startDate = startDate,
                        endDate = endDate
                )
            }

            // check if offers FF is on
            val isOfferAvailable =
                    featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE)
            val model: BookingModel = bookingRepository.booking().first()

            if (isOfferAvailable && model.search.areDatesValidForOffer() == false) {
                showOfferConditionUnmetMessage()
            } else {
                if (isFromHotelDetailsOffer) {
                    applyHotelDetailsOffer()
                }
                endEmbraceMoment(RLM)
                sendEvent(FlexBookingCalendarEvent.NavigateToRoomList)
            }
        }
    }

    fun startEmbraceTransaction() {
        viewModelScope.launch {
            CrashReporter.startTransactionTimerProperty(TRANSACTION, TRANSACTION)
            CrashReporter.startTransaction(TRANSACTION, getBookingInfo(), false)
        }
    }

    fun onBackClicked() {
        endEmbraceMoment(cancelled = true)
        sendEvent(FlexBookingCalendarEvent.NavigateBack)
    }

    private suspend fun applyHotelDetailsOffer() {
        val offer = bookingRepository.booking().first().staging.area.offer ?: return
        val shouldSave = !featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_YOUR_SEARCH_REDESIGN)
        MbopOfferSearchCriteriaHelper.applyForHotelDetailsOffer(
            bookingRepository = bookingRepository,
            contentResolver = contentResolver,
            offer = offer,
            shouldSave = shouldSave,
        )
    }

    private fun showOfferConditionUnmetMessage() {
        val message = contentResolver.getString(R.string.CALENDAR_OFFER_DATE_CONDITION_UNMET)
        sendEvent(FlexBookingCalendarEvent.DisplayErrorMessage(message))
    }

    /**
     * If the user has selected an offer this displays a message card the user to select
     * valid dates within the offer range with the minimum nights for the stay.
     */
    private fun updateStateWithOfferIfNeeded() = viewModelScope.launch {
        bookingRepository.booking().first().search.area.offer?.let { offer ->
            offerModel = offer
            val offerDetails = CalendarOfferDetails(
                title = offer.title,
                dateRangeString = dateResolver.dateRangeFormatter(offer.stayStartDate, offer.stayEndDate),
                nights = offer.minimumStay.getOrDefault(1)
            )
            flexCalendarPickerVM.setAvailableDates(offer.stayStartDate.toCalendar(), offer.stayEndDate.toCalendar())
            updateState {
                copy(offerDetails = offerDetails)
            }
        }
    }

    /**
     * Fetches map of calendar dates and the corresponding lowest rates for each day.
     *
     * Triple<RatePointsPrice?, RatePrice?, RatePrice?>>
     *              1: RatePointsPrice? - points rate, if applicable when searching for points rates
     *              2: RatePrice? - cash rate without taxes & fees
     *              3: RatePrice? - full price cash rate WITH taxes and fees included
     */
    private suspend fun loadLowestAvailableRateForMonth(
            month: Calendar
    ): LoadingState<Map<String, Triple<RatePointsPrice?, RatePrice?, RatePrice?>>> {
        val bookingModel = bookingRepository.booking().first()

        /*rates on calendar should only ever show average nightly price. Previously we were dividing
        the multi-room rate returned by the endpoint by num rooms. However dtt does not support
        returning a multi-room rate, leading to price discrepancies b/w calendar rate and lar/rlm rates. */
        val updatedBookingModel =
                bookingModel.copy(
                        search = bookingModel.search.copy(
                                travelerDetails = bookingModel.search.travelerDetails.copy(
                                        numberOfRooms = 1
                                )
                        )
                )

        return larRepository.getCalendarRatesForMonth(
                updatedBookingModel,
                dateRange = Pair(startDateForMonth(month), endDateForMonth(month))
        )
    }

    private fun initChinaCalendarHoliday() {
        viewModelScope.launch(Dispatchers.Main) {
            val holidayDates = withContext(Dispatchers.IO) {
                CalendarHolidayDateBuilder.build()
            }

            flexCalendarPickerVM.setCalendarHolidayDays(holidayDates)
        }
    }

    private fun getPreviouslySelectedDates() {
        viewModelScope.launch {
            val booking = bookingRepository.booking().first()

            if (booking.search.startDate != null && booking.search.endDate != null) {
                currentlySelectedStartDate = booking.search.startDate.getOrDefault().toCalendar()
                currentlySelectedEndDate = booking.search.endDate.getOrDefault().toCalendar()

                updateAfterNewDates(isPreviouslySelected = true)
                // Loading previously selected dates, set in calendar and scroll to position
                flexCalendarPickerVM.setSelectedDates(
                        currentlySelectedStartDate,
                        currentlySelectedEndDate
                )
            } else {
                // No previously selected dates, just set current dates and do not scroll
                flexCalendarPickerVM.setSelectedDates(
                        currentlySelectedStartDate,
                        currentlySelectedEndDate,
                        false
                )
            }

            updateState {
                copy(
                        hotelName = booking.search.area.property?.propertyName.orEmpty()
                )
            }
        }
    }

    private fun updateAfterNewDates(isPreviouslySelected: Boolean = false) {
        updateState {
            val formattedEndDate = currentlySelectedEndDate?.let {
                selectedDateFormat.formatCal(it)
            }
            var startEndDate =
                    flexibleDateFormat.formatMs(currentlySelectedStartDate.timeInMillis)
            currentlySelectedEndDate?.let {
                val numOfNightsString =
                        contentResolver.getString(
                                R.string.FLEXIBLE_DATES_NUM_NIGHTS_FORMAT,
                                currentlySelectedStartDate.calculateNumberOfNights(currentlySelectedEndDate)
                        )

                startEndDate = customStartEndDateFormat(
                        currentlySelectedStartDate.timeInMillis,
                        it.timeInMillis
                ).plus(numOfNightsString)
            }

            copy(
                    formattedStartDate = selectedDateFormat.formatCal(currentlySelectedStartDate),
                    formattedEndDate = formattedEndDate,
                    formattedStartEndDate = startEndDate,
                    rate = StringConstants.DASH_STRING,
                    formattedCurrency = ""
            )
        }
        updateSelectButtonContentDescription()

        // For some reason the compose version causes the getRateForDates() to execute before the ADA check, causing
        // currentlySelectedEndDate to be updated, triggering an incorrect ADA event. Swapping order to resolve since
        // ADA check does not affect anything beyond it
        if (currentlySelectedEndDate != null && !isPreviouslySelected) {
            //both start and end selected. Send announcement for ADA
            sendEvent(FlexBookingCalendarEvent.SendDatesSelectedADAAnnouncement)
        }
        getRateForDates()

    }

    private fun customStartEndDateFormat(startDate: Long, endDate: Long): String {
        val localStartDate = Date(startDate).toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
        val localEndDate = Date(endDate).toInstant().atZone(ZoneId.systemDefault()).toLocalDate()

        val startDateStr = footerDateMonthDayFormat.format(Date(startDate))
        var endDateStr = ""
        if (localStartDate.month == localEndDate.month) {
            endDateStr = footerDateDayOnly.format(Date(endDate))
        } else {
            endDateStr = footerDateMonthDayFormat.format(Date(endDate))
        }
        return startDateStr.plus("-").plus(endDateStr)
    }

    /**
     * Based on DTT products FF uses either the DTTFooterNestedViewModel or
     * FlexDateFooterNestedViewModel to update state.
     */
    private fun getRateForDates() = viewModelScope.launch {
        //if end date is null(user never selected end date from calendar), set the end date to current date + 1 day
        if (currentlySelectedEndDate == null) {
            currentlySelectedEndDate = DateUtils.getNextCalendarDay(currentlySelectedStartDate)
        }

        val isDTTEnabled = dttBookingUtils.isDTTEnabledForFlexDatesWithRampUp(
                propertyId = bookingRepository.booking().first().propertyCode.orEmpty(),
                featureFlag = FeatureFlagEntry.MRT_DTT_FLEX_DATE_FOOTER_FEATURE
        )
        if (isDTTEnabled) {
            //use DTT nested VM which calls DTT Search Products By Property for footer data
            dTTFooterNestedViewModel.getRateForDates(
                    currentlySelectedStartDate,
                    currentlySelectedEndDate
            )
        } else {
            //follow current state implementation using LAR by product Ids for footer data
            flexDateFooterNestedViewModel.getRateForDates(
                    currentlySelectedStartDate,
                    currentlySelectedEndDate
            )
        }
    }

    /**
     *  Updates rates for the last failed month on retry call.
     */
    fun loadFailedRates() {
        lastFailedMonth?.let { loadRatesForMonth(it) }
    }

    /**
     * Updates rates for the month.
     *
     * Triple<RatePointsPrice?, RatePrice?, RatePrice?>>
     *              1: RatePointsPrice? - points rate, if applicable when searching for points rates
     *              2: RatePrice? - cash rate without taxes & fees
     *              3: RatePrice? - full price cash rate WITH taxes and fees included
     */
    private fun loadRatesForMonth(month: Calendar) {
        //loading started for month, track to prevent duplicate loads
        monthsLoading.add(month.getKeyName())

        viewModelScope.launch {
            val monthlyTag =
                    month.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.getDefault())
                            .orEmpty() + " Rates"
            CrashReporter.startTransactionTimerProperty(TRANSACTION, monthlyTag)

            var ratesResponse: LoadingState<Map<String, Triple<RatePointsPrice?, RatePrice?, RatePrice?>>>
            var priceMap: Map<String, Triple<RatePointsPrice?, RatePrice?, RatePrice?>>?
            var isFullPrice = false
            withContext(Dispatchers.IO) {
                val bookingSearch = bookingRepository.booking().first().search
                isFullPrice = bookingSearch.includeTaxesAndFees
                ratesResponse = loadLowestAvailableRateForMonth(month)
                priceMap = ratesResponse.value()
            }
            if (priceMap?.isNotEmpty() == true) {
                val minRate = priceMap.minOf {
                    (if (!isFullPrice && it.value.second != null) it.value.second else it.value.third)?.originValue?.toInt()
                            .getOrDefault(
                                    Int.MAX_VALUE
                            )
                }
                val minPoints = priceMap.minOf {
                    it.value.first?.points.getOrDefault(Int.MAX_VALUE)
                }

                priceMap.mapNotNull {
                    try {
                        val calendarDay = apiDateFormat.parse(it.key)?.toCalendar()?.day()
                        val isMinRate: Boolean
                        val subText: String?
                        var subTextContentDescription: String?

                        if (minPoints != Int.MAX_VALUE) {
                            // searching with points
                            val ratePoints = it.value.first?.points
                            isMinRate = ratePoints == minPoints
                            subText = contentResolver.calendarRateAbbreviateNumber(ratePoints.toString())
                            subTextContentDescription = contentResolver.getString(
                                    R.string.POINTS, ratePoints.toString()
                            )

                            if (isMinRate) {
                                // track the lowest points price for this day
                                rememberMinPriceForMonth(month, minPoints, null, calendarDay)
                                // add "lowest rate" to end of content description
                                subTextContentDescription =
                                        subTextContentDescription.appendLowestRatesContentDescription()
                            }

                        } else {
                            // searching for cash rates
                            /*not all property systems return values for totalPricing.rateAmounts(field used to populate the second value in priceMap).
                            If this value is null, will fallback to the rateDetails.rateAmounts(third value in priceMap)*/
                            val ratePrice = if (!isFullPrice && it.value.second != null) {
                                it.value.second
                            } else {
                                // display price per room (for T&F ON we are getting total price)
                                it.value.third
                            }
                            isMinRate = ratePrice?.originValue?.toInt() == minRate

                            subText = ratePrice?.let {
                                ratePriceString(ratePrice)
                            }.getOrDefault(StringConstants.DASH_STRING)

                            subTextContentDescription = ratePrice?.convertToBookingCurrency()
                                    ?.getContentDescription()

                            if (isMinRate) {
                                // track the lowest converted rate price for this day
                                ratePrice?.convertToBookingCurrency().let { converted ->
                                    rememberMinPriceForMonth(
                                            month,
                                            converted?.originValue.getOrDefault().toInt(),
                                            converted?.originCurrency,
                                            calendarDay
                                    )
                                }
                                // add "lowest rate" to end of content description
                                subTextContentDescription =
                                        subTextContentDescription?.appendLowestRatesContentDescription()
                            }
                        }
                        lastFailedMonth = null
                        calendarDay?.let { day ->
                            CalendarDay(
                                    day = day,
                                    subText = subText,
                                    subTextContentDescription = subTextContentDescription,
                                    subTextColorRes = if (isMinRate) R.color.success_text else null
                            )
                        }
                    } catch (e: Exception) {
                        null
                    }
                }.let {
                    apiErrorLog = null
                    CrashReporter.endTransactionTimerProperty(TRANSACTION, monthlyTag)
                    CrashReporter.endTransactionTimerProperty(TRANSACTION, TRANSACTION)
                    logCalendarInfo("calendar rates loaded")
                    updateRatesForMonth(month, it)
                }
            } else {
                updateRatesForMonth(
                        month,
                        emptyList()
                ) // remove loading state and show no rates

                // when retry fails: fallback to generic error message
                if (isRetried) {
                    displayError()
                } else {
                    lastFailedMonth = month
                    // for avoiding multiple retry messages
                    if (!isRetryErrorShown) {
                        sendEvent(FlexBookingCalendarEvent.DisplayRetryAlert)
                        isRetryErrorShown = true
                    }
                }

                apiErrorLog = ratesResponse.getApiError()
                val errorMessage = apiErrorLog?.reason("Unknown API Error on Flex Dates")
                logCalendarInfo("$errorMessage Failure loading calendar rates")
            }
            //loading complete, remove from loading tracker
            monthsLoading.remove(month.getKeyName())
        }
    }

    /**
     * Remembers the days of the month with this lowest price (either points or cash currency).
     *
     * @param currency - the currency of this min price, is null when using points
     * @param dayOfMonth - the day of the month to remember this min price for
     */
    private fun rememberMinPriceForMonth(
            month: Calendar,
            quantity: Int,
            currency: String? = null,
            dayOfMonth: Calendar?
    ) {
        dayOfMonth?.getDayOfMonth()?.let { day ->
            val lowestPrice = if (currency != null) {
                // for cash pricing append the price and currency
                listOf(quantity.toString(), currency.separateEachCharacter()).joinToString()
            } else {
                // points
                contentResolver.getString(R.string.POINTS, quantity.toString())
            }
            val listOfDays: List<Int> =
                    minPricesForMonth[month.getKeyName()]?.second.orEmpty() + day
            minPricesForMonth[month.getKeyName()] = Pair(lowestPrice, listOfDays)
        }
    }

    /**
     * Logs embrace moments end scenario with current state info and endReasons,
     * Can be any of these apiFailure/failTransaction, user closed/cancelledTransaction,
     * and success/endTransaction scenarios.
     */
    private fun endEmbraceMoment(
            endReason: String? = null,
            cancelled: Boolean = false
    ) {
        val propertyInfo = getCalendarInfo()
        val momentEndReason = endReason ?: apiErrorLog?.reason("Unknown API Error on Flex Dates")
        when {
            cancelled -> CrashReporter.cancelledTransaction(TRANSACTION, propertyInfo)
            apiErrorLog != null -> CrashReporter.failTransaction(
                    TRANSACTION,
                    momentEndReason,
                    propertyInfo
            )

            else -> CrashReporter.endTransaction(TRANSACTION, momentEndReason, propertyInfo)
        }
        apiErrorLog = null
    }

    /**
     * Returns the booking embrace info for logging
     * */
    private suspend fun getBookingInfo(): Map<String, Any> {
        val booking = bookingRepository.booking().first()
        return mutableMapOf<String, Any>().apply {
            this["tax and fee included"] = booking.search.includeTaxesAndFees == true
            this["numRooms"] = booking.search.numberOfRooms
            this["numGuests"] = booking.search.numberOfGuests
            this["isSearchingWithPets"] = booking.search.isSearchingWithPets
            this["rateCodes"] = booking.search.getRateCodes()
            booking.search.area.offer?.clusterCode?.let {
                this["offerCode"] = it
            }
            booking.search.area.property?.propertyCode?.let {
                this["propertyCode"] = it
            }
        }
    }

    /**
     * Returns the lowest price summary for the month.
     * ex. "May 2023, Lowest Rates on 12, 15, 19 starting at 200 USD"
     *
     * If the lowest prices for the month have not yet been loaded will just return
     * the full month and year and indicate that rates are still loading.
     * ex. "December 2023, Loading Rates"
     */
    private fun getLowestPriceSummaryForMonth(month: Calendar): String {
        val monthYear = monthYearDateFormat.formatCal(month)

        return minPricesForMonth[month.getKeyName()]?.let {
            val lowestPrice = it.first
            val listOfDays = it.second

            contentResolver.getString(
                    R.string.FLEXIBLE_DATES_MONTH_PRICE_SUMMARY_ADA,
                    monthYear, listOfDays.joinToString(), lowestPrice
            )
        } ?: listOf(
                monthYear,
                contentResolver.getString(R.string.FLEXIBLE_DATES_LOADING_RATES_ADA)
        ).joinToString()
    }

    private suspend fun ratePriceString(ratePrice: RatePrice) = try {
        val convertedRate = ratePrice.convertToBookingCurrency()
        val currencySymbol =
                convertedRate.originCurrency.getEnumValue<CurrencyType>()?.symbol.orEmpty()
        val rateString =
                contentResolver.calendarRateAbbreviateNumber(convertedRate.originValue.toInt().toString())

        val currencyString =
                if ((rateString?.length.getOrDefault() + currencySymbol.length) <= MAX_RATE_LENGTH && currencySymbol.length < 2) {
                    currencySymbol
                } else {
                    ""
                }

        contentResolver.getString(
                R.string.FLEXIBLE_DATES_RATE_FORMAT,
                currencyString,
                rateString.orEmpty()
        )
    } catch (e: Exception) {
        StringConstants.DASH_STRING
    }

    private fun updateRatesForMonth(month: Calendar, rates: List<CalendarDay>) {
        val startDate = startDateForMonth(month)
        val iterator =
                DateIterator(startDate, month.lastDayOfMonth())
        val ratesForMonth = mutableListOf<CalendarDay>()

        while (iterator.hasNext()) {
            val iteratedDate = iterator.next()

            ratesForMonth += rates.firstOrNull {
                it.day.isSameDayAs(iteratedDate)
            } ?: CalendarDay(
                    day = iteratedDate,
                    subText = StringConstants.DASH_STRING
            )
        }

        loadedDays[month.getKeyName()] = ratesForMonth
        flexCalendarPickerVM.setCalendarDays(ratesForMonth)
        flexCalendarPickerVM.setCalendarMonthContentDescription(
                Pair(
                        month.getMonth(),
                        getLowestPriceSummaryForMonth(month)
                )
        )
    }

    private fun startDateForMonth(month: Calendar): Calendar {
        val firstDayOfMonth = month.firstDayOfMonth()
        val today = DateUtils.getTodayCalendar()

        return if (today.after(firstDayOfMonth)) {
            today
        } else {
            firstDayOfMonth
        }
    }

    private fun endDateForMonth(month: Calendar): Calendar {
        val lastDayOfMonth = month.lastDayOfMonth()
        val kDate = DateUtils.getKDate()

        return if (lastDayOfMonth.after(kDate)) {
            kDate
        } else {
            lastDayOfMonth
        }
    }

    private fun displayError(errorMessage: String? = null) = sendEvent(
            FlexBookingCalendarEvent.DisplayAlert(
                    errorMessage.getOrDefault(
                            contentResolver.getString(R.string.FLEXIBLE_DATES_UNAVAILABLE_FOR_DATES)
                    )
            )
    )

    private suspend fun RatePrice.convertToBookingCurrency(): RatePrice =
            exchangeRateRepository.convertRatePrice(
                    this,
                    bookingRepository.booking().first().search.currencyCode
            )

    /**
     * Converts this [RatePrice] object into a screen reader friendly string indicating the
     * amount (without decimals) and the currency code (read character by character).
     *
     * ex. 1234 USD -> "One thousand two hundred thirty four U-S-D"
     */
    private fun RatePrice.getContentDescription(): String = listOf(
            this.originValue.toInt().toString(),
            this.originCurrency.separateEachCharacter()
    ).joinToString()

    /**
     * Appends "Lowest Rate of the Month" to the end of this string.
     */
    private fun String.appendLowestRatesContentDescription() = listOf(
            this,
            contentResolver.getString(R.string.FLEXIBLE_DATES_LOWEST_RATE_OF_MONTH_ADA)
    ).joinToString()

    /**
     * Utility convert a Calendar object to the Key name used to track its progress on the screen
     */
    private fun Calendar.getKeyName(): String {
        return get(Calendar.MONTH).toString() + get(Calendar.YEAR).toString()
    }

    fun focusCta() {
        viewModelScope.launch {
            updateState {
                copy(focusCta = true)
            }
            delay(500)
            updateState {
                copy(focusCta = false)
            }
        }
    }
}