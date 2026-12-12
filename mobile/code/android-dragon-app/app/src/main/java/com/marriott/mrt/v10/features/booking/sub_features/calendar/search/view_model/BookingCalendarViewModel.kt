package com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view_model

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DateUtils.calculateNumberOfNights
import com.marriott.mrt.v10.core.util.DateUtils.isSameDayAs
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.MbopOfferSearchCriteriaHelper
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatCal
import com.marriott.mrt.v10.features.booking.common.CalendarOfferDetails
import com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view.BookingCalendarDialogFragmentArgs
import com.marriott.mrt.v10.ui.common.calendar_view.CalendarHolidayDateBuilder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Calendar
import javax.inject.Inject

/**
 * BookingCalendarViewModel
 *
 * In the previous version, the calendar picker was a custom view with mainly self-contained business logic.
 * Outside of state, communication went from the calendar picker to this viewmodel, and then up to the fragment
 * and then back to the calendar picker.
 * The new version is a composable with its own viewmodel which is maintained here as a nested viewmodel. The only
 * events passed up to the fragment are for navigation or top level snackbar events. Communication is now kept
 * between this viewmodel and the nested viewmodel.
 *
 * This specific viewmodel is used for [com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view.ComposeCalendarDialogView]
 * which is the non-flex calendar specific date picker. This composable uses a common
 * [com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view.CalendarPickerView] and
 * [com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view.CalendarDayItemView] for the calendar portions,
 * using [com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view_model.CalendarPickerViewModel] interface and
 * [CalendarPickerState] to define the common nested viewmodel and state.
 * The nested viewmodel here [CalendarPickerNestedViewModel] is a [com.marriott.mrt.core.vm.MarriottNestedViewModel] and is
 * specific to the non-flex calendar and contains the relevant business logic that used to reside in [CalendarDialogView].
 *
 * Communication between the viewmodels is faciliated by the [com.marriott.mrt.core.vm.NestedVMProvider] using [CalendarPickerActions]
 *
 */
@HiltViewModel
class BookingCalendarViewModel @Inject constructor(
        val bookingRepository: BookingRepository,
        private val contentResolver: MRTContentResolver,
        private val dateResolver: MRTDateResolver,
        private val featureFlagRepository: FeatureFlagRepository,
        private val analytics: BookingCalendarAnalytics,
        savedStateHandle: SavedStateHandle
) : CalendarPickerActions,
    MarriottBaseViewModel<BookingCalendarState, BookingCalendarEvent>(analytics) {

    override val nestedScope: CoroutineScope = viewModelScope
    private val selectedDateFormat by lazy {
        dateResolver.getDateFormatter(R.string.DATE_DAY_MONTH_DAY_WEEK_SHORT)
    }
    var editMode: Boolean = false

    // after selecting a date range , if moveToNextAfterApplying = true , go to next page , else popup itself
    var moveToNextAfterApplying: Boolean = false
    var currentlySelectedStartDate: Calendar = DateUtils.getTodayCalendar()
    var currentlySelectedEndDate: Calendar? = DateUtils.getTomorrowCalendar()

    private val calendarArgs = BookingCalendarDialogFragmentArgs.fromSavedStateHandle(savedStateHandle)
    private val applyChangesToSearch = calendarArgs.applyChangesToSearch
    private val isFromHotelDetailsOffer = calendarArgs.isFromHotelDetailsOffer

    val calendarPickerVM: CalendarPickerNestedViewModel by lazy {
        CalendarPickerNestedViewModel(
            bookingRepository,
            dateResolver,
            this@BookingCalendarViewModel
        )
    }

    override fun buildInitialState() = BookingCalendarState(
        formattedStartDate = selectedDateFormat.formatCal(currentlySelectedStartDate),
        formattedEndDate = selectedDateFormat.formatCal(currentlySelectedEndDate),
        buttonLabel = contentResolver.getString(R.string.BOOK_FOR_TONIGHT),
        buttonContentDescription = contentResolver.getString(R.string.BOOK_FOR_TONIGHT),
    )

    init {
        val bookingCalendarDialogFragmentArgs = BookingCalendarDialogFragmentArgs.fromSavedStateHandle(
                savedStateHandle
        )
        editMode = bookingCalendarDialogFragmentArgs.standardCalendarIsEditMode
        moveToNextAfterApplying = bookingCalendarDialogFragmentArgs.moveToNextAfterApplying

        initChinaCalendarHoliday()
        getPreviouslySelectedDates()
        setFlexCalendarAvailability()
        updateStateWithOfferIfNeeded()
    }

    override fun onDatesSelected(startDate: Calendar, endDate: Calendar?) {
        currentlySelectedStartDate = startDate
        currentlySelectedEndDate = endDate

        updateAfterNewDates()
    }

    /**
     * Cancel button from the header
     */
    fun cancel() {
        analytics.trackCancelClick()
        sendEvent(BookingCalendarEvent.CancelSearch)
    }

    fun onDialogCancellableChanged(isCancellable: Boolean) {
        sendEvent(BookingCalendarEvent.DialogCancellable(isCancellable))
    }

    /**
     * Selection of continue button and dates.
     */
    fun continueSelected() = viewModelScope.launch {
        val startDate = currentlySelectedStartDate.timeInMillis

        //use currently selected end date, if none start date plus 1 day.
        val endDate = currentlySelectedEndDate?.timeInMillis
            ?: (currentlySelectedStartDate.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, 1)
            }.timeInMillis

        val flexibleDate = currentState.flexibleDate
        // check if offers FF is on
        val isOfferAvailable = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE)

        var searchModel = bookingRepository.booking().first().staging
        searchModel = searchModel.copy(startDate = startDate, endDate = endDate)

        analytics.trackApplyClick(flexibleDate)

        // show nudge if we're in an offer flow and have selected invalid dates
        if (isOfferAvailable && searchModel.areDatesValidForOffer() == false) {
            showOfferConditionUnmetMessage()
            return@launch
        }

        // show nudge if we're in a groups flow and have selected invalid dates
        if (searchModel.isGroupEventSearch && !searchModel.areSelectedDatesAvailable()) {
            showGroupEventNudge()
            return@launch
        }

        bookingRepository.updateStaging(shouldSave = applyChangesToSearch) {
            copy(
                startDate = startDate,
                endDate = endDate,
                flexibleDate = flexibleDate
            )
        }

        val booking = bookingRepository.booking().first()
        val areaModel = booking.staging.area
        bookingRepository.saveToDisk(booking)

        // flex dates enabled + already chose offer
        val offerSelected = isOfferAvailable && booking.staging.flexibleDate &&
                areaModel.offer != null && areaModel.property != null

        when {
            editMode && areaModel.isLocationOrPropertySelected && booking.staging.flexibleDate -> {
                sendEvent(BookingCalendarEvent.NavigateToFlexCalendar)
            }

            (editMode && areaModel.isLocationOrPropertySelected && !booking.staging.flexibleDate) ||
                    booking.roomRate.getRateProductId() != null -> {
                // user was on LAR / RLM / ReviewRes and just modified dates so restore where they were
                sendEvent(BookingCalendarEvent.NavigateUp)
            }

            offerSelected -> {
                sendEvent(BookingCalendarEvent.NavigateToFlexCalendar)
            }

            // (booking.staging.isCategorySearch || areaModel.isMBOPAnywhereSearch || areaModel.isLocationOrPropertySelected) same as areaModel.hasAreaDefined
            areaModel.hasAreaDefined -> {
                // from offer detail
                if (moveToNextAfterApplying) {
                    // copy from SearchOptionsViewModel onSelectFindHotels
                    // in onSelectFindHotels isPropertySelected has higher priority than areaModel.hasAreaDefined
                    val isPropertySelected = areaModel.isPropertySelected &&
                            !areaModel.isMBOPAnywhereSearch &&
                            !booking.search.isCategorySearch
                    if (isPropertySelected) {
                        if (booking.search.flexibleDate) {
                            sendEvent(BookingCalendarEvent.NavigateToFlexCalendar)
                        } else {
                            if (isFromHotelDetailsOffer) {
                                applyHotelDetailsOffer()
                            }
                            sendEvent(BookingCalendarEvent.NavigateToRoomList)
                        }
                    } else {
                        if (isFromHotelDetailsOffer) {
                            applyHotelDetailsOffer()
                            sendEvent(BookingCalendarEvent.NavigateToRoomList)
                        } else {
                            sendEvent(BookingCalendarEvent.NavigateToSearchResults)
                        }
                    }
                } else {
                    sendEvent(BookingCalendarEvent.NavigateUp)
                }
            }

            else -> {
                sendEvent(BookingCalendarEvent.NavigateToLocation)
            }
        }
    }

    fun onFlexDateClicked() {
        updateState { copy(flexibleDate = !currentState.flexibleDate) }
        updateAfterNewDates()
    }

    fun doWhenCalendarReady(timeout: Long = 1000, postCalJob: () -> Unit) = viewModelScope.launch {
        if (calendarPickerVM.viewState.value?.calendarReady == true) {
            postCalJob()
        } else {
            withTimeoutOrNull(timeout) {
                while (calendarPickerVM.viewState.value?.calendarReady != true) {
                    delay(75)
                }
                postCalJob()
            }
        }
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
        sendEvent(BookingCalendarEvent.DisplayErrorMessage(message))
    }

    /**
     * If the user has selected an offer this displays a message card the user to select
     * valid dates within the offer range with the minimum nights for the stay.
     */
    private fun updateStateWithOfferIfNeeded() = viewModelScope.launch {
        bookingRepository.booking().first().staging.area.offer?.let { offer ->
            val offerDetails = CalendarOfferDetails(
                title = offer.title,
                dateRangeString = dateResolver.dateRangeFormatter(offer.stayStartDate, offer.stayEndDate),
                nights = offer.minimumStay.getOrDefault(1)
            )
            calendarPickerVM.setAvailableDates(offer.stayStartDate.toCalendar(), offer.stayEndDate.toCalendar())
            updateState {
                copy(offerDetails = offerDetails)
            }
        }
    }

    /**
     * If the user is within a group event flow that has restricted date selection to within
     * an available range, this displays a message nudging the user to select valid
     * dates within that range.
     */
    private fun showGroupEventNudge() = viewModelScope.launch {
        val search = bookingRepository.booking().first().staging
        if (search.availableStartDate != null && search.availableEndDate != null) {
            val formattedDateRange =
                dateResolver.stayDateFormatter(search.availableStartDate, search.availableEndDate)
            val message = contentResolver.getString(
                R.string.CALENDAR_GROUP_EVENT_DATE_SELECTION_VALIDATION,
                formattedDateRange
            )
            sendEvent(BookingCalendarEvent.DisplayMessage(message))
        }
    }

    private fun initChinaCalendarHoliday() {
        viewModelScope.launch(Dispatchers.Main) {
            val holidayDates = withContext(Dispatchers.IO) {
                CalendarHolidayDateBuilder.build()
            }

            calendarPickerVM.setCalendarHolidayDays(holidayDates)
        }
    }

    private fun getPreviouslySelectedDates() {
        viewModelScope.launch {
            val search = bookingRepository.booking().first().staging

            if (search.startDate != null && search.endDate != null) {
                currentlySelectedStartDate = search.startDate.getOrDefault().toCalendar()
                currentlySelectedEndDate = search.endDate.getOrDefault().toCalendar()
                //update our items of the new date.
                updateAfterNewDates(isPreviouslySelected = true)
                // Loading previously selected dates, set in calendar and scroll to position
                // But need to check corner case, in group booking, the available end date could be the same date as
                // the available start date, in which case the end date > available end date. Do not set the selected
                // end date in this case.
                if (search.isGroupEventSearch &&
                    search.availableEndDate != null &&
                    search.availableEndDate < search.endDate
                ) {
                    currentlySelectedEndDate = null
                }

                calendarPickerVM.setSelectedDates(currentlySelectedStartDate, currentlySelectedEndDate)
            }
            else {
                // No previously selected dates, just set current dates and do not scroll
                calendarPickerVM.setSelectedDates(currentlySelectedStartDate, currentlySelectedEndDate, false)
            }

            updateState {
                copy(
                    flexibleDate = search.flexibleDate
                )
            }
        }
    }

    /**
     * Sets availability of the flexible dates option based on whether
     * we are currently within a group booking flow.
     */
    private fun setFlexCalendarAvailability() = viewModelScope.launch {
        val search = bookingRepository.booking().first().staging

        // if this is a group booking, set the appropriate flag to disable flex dates
        if (search.isGroupEventSearch) {
            // set flag in booking state
            updateState {
                copy(
                    isGroupEventBooking = true
                )
            }
        }
    }

    private fun updateAfterNewDates(isPreviouslySelected: Boolean = false) {
        updateState {
            val formattedEndDate = currentlySelectedEndDate?.let {
                selectedDateFormat.formatCal(it)
            }

            val numOfNights =
                currentlySelectedStartDate.calculateNumberOfNights(currentlySelectedEndDate)

            val isBookForTonight = numOfNights == 1 &&
                    currentlySelectedStartDate isSameDayAs DateUtils.getTodayCalendar()

            val bookingButtonLabel: String
            val bookingButtonCD: String

            when {
                currentState.flexibleDate -> {
                    contentResolver.getString(R.string.FLEXIBLE_DATES_CONTINUE_WITH_FLEXIBLE_DATES)
                        .apply {
                            bookingButtonLabel = this
                            bookingButtonCD = this
                        }
                }

                isBookForTonight -> {
                    contentResolver.getString(R.string.BOOK_FOR_TONIGHT).apply {
                        bookingButtonLabel = this
                        bookingButtonCD = this
                    }
                }

                else -> {
                    bookingButtonLabel = contentResolver.getQuantityString(
                        R.plurals.CONTINUE_WITH_NIGHTS_FORMAT,
                        numOfNights,
                        numOfNights
                    )

                    bookingButtonCD = if (formattedEndDate != null) {
                        "$bookingButtonLabel: $formattedStartDate - $formattedEndDate"
                    } else {
                        bookingButtonLabel
                    }
                }
            }

            copy(
                formattedStartDate = selectedDateFormat.formatCal(currentlySelectedStartDate),
                formattedEndDate = formattedEndDate,
                numberOfNights = numOfNights,
                buttonLabel = bookingButtonLabel,
                buttonContentDescription = bookingButtonCD
            )
        }

        if (currentlySelectedEndDate != null && !isPreviouslySelected) {
            //both start and end selected. Send announcement for ADA
            sendEvent(BookingCalendarEvent.SendDatesSelectedADAAnnouncement)
        }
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