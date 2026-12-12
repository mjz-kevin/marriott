package com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.trips.GuestServiceModel
import com.marriott.mrt.v10.core.persistence.models.trips.ServiceRequestCategoryType
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.persistence.models.trips.isChatSupported
import com.marriott.mrt.v10.core.repositories.chat.ChatRepository
import com.marriott.mrt.v10.core.repositories.chat.observeChat
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.util.DateUtils.isInFuture
import com.marriott.mrt.v10.core.util.DateUtils.isSameDayAs
import com.marriott.mrt.v10.core.util.DateUtils.isToday
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.getFormattedNumber
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.adapter_model.ServiceOptionsCommentBoxListItem
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.adapter_model.ServiceOptionsItem
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.adapter_model.ServiceOptionsSectionHeaderItem
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.adapter_model.ServiceOptionsStepperListItem
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.adapter_model.ServiceOptionsWakeUpCallActions
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.adapter_model.ServiceOptionsWakeUpCallListItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class ServiceOptionsViewModel @Inject constructor(
        private val applicationScope: CoroutineScope,
        private val tripsRepository: TripsRepository,
        private val propertyRepository: PropertyRepository,
        private val chatRepository: ChatRepository,
        private val mrtDateResolver: MRTDateResolver,
        private val mrtContentResolver: MRTContentResolver,
        private val analytics: ServiceOptionsAnalytics
) : MarriottBaseViewModel<ServiceOptionsState, ServiceOptionsEvents>(analytics),
    ServiceOptionsWakeUpCallActions {

    companion object {
        private const val MAX_12_HOUR_OPTION_FOR_NEXT_DAY_WAKE_UP_CALL_TIME_ON_CHECKOUT_DATE = 4
        private const val MAX_24_HOUR_OPTION_FOR_NEXT_DAY_WAKE_UP_CALL_TIME_ON_CHECKOUT_DATE = 16
    }

    private lateinit var tripId: String
    private lateinit var itemId: String
    private var trip: Trip? = null
    private var categoryType: ServiceRequestCategoryType? = null
    private lateinit var propertyPhoneNumber: String
    private var checkInDate: Calendar? = null
    private var checkOutDate: Calendar? = null

    override fun buildInitialState() = ServiceOptionsState()

    /**
     * If the Check-In date is in the future, then we show the Check-In date on the first date
     * picker and the next day on the second date picker. Else, if the current date falls under stay
     * duration then we show the same date on the first date picker and the next day on the second
     * date picker.
     *
     * If the date selected is the same as today, then the default time shown will be 30mins from
     * the current time. Otherwise, it will be 6 AM.
     *
     * On the day of the Check-Out date the user will be shown only a single date picker and he can
     * select anytime till 4 PM on the time picker.
     */
    override fun onWakeUpCallClicked() {
        val isTodayCheckOutDay = checkOutDate?.isToday() == true

        var minDateTime = getEarliestWakeUpCallTime()
        var defaultTime = getDefaultTime(minDateTime)
        val maxDateTime = getMaximumWakeUpCallTime(
                minDateTime = minDateTime,
                isTodayCheckOutDay = isTodayCheckOutDay
        )
        //If the minDateTime exceeds the maxDateTime, then we consider the maxDateTime for default
        // and min conditions. This happens when current time passes the max time allowed.
        if (minDateTime > maxDateTime) {
            minDateTime = maxDateTime
            defaultTime = maxDateTime
        }

        sendEvent(
                ServiceOptionsEvents.NavigateToWakeUpCallTimeDialog(
                        title = currentState.pageTitle,
                        startDate = minDateTime,
                        minTime = minDateTime,
                        maxTime = maxDateTime,
                        default = defaultTime,
                        //When current day is the Check-Out day, we just need to show only current
                        // date on the Time Picker.
                        showSingleDatePicker = isTodayCheckOutDay
                )
        )
    }

    fun navigateBack() = sendEvent(ServiceOptionsEvents.NavigateBack)

    fun onSubmitButtonClick() = submitOrderServiceRequest()

    fun isValetServiceRequestCategory() =
            (categoryType == ServiceRequestCategoryType.VALET_CATEGORY)

    /**
     * Callback when user selects an arrival time from time picker.
     *
     * @param selectedDateTime the selected date and time
     */
    fun setWakeUpCallTimeSelections(
            selectedDateTime: Calendar,
    ) {
        val dateString = mrtDateResolver.dateToString(
                date = selectedDateTime.time,
                formatResolver = R.string.DATE_DAY_WEEK_MONTH_DAY_SHORT
        )
        val timeString = mrtDateResolver.getStandardTimeFromDate(selectedDateTime.time)
        if (dateString != null) {
            currentState.serviceOptionItems.filterIsInstance<ServiceOptionsWakeUpCallListItem>()
                    .first().apply {
                updateState {
                    currentState.copy(serviceOptionItems = currentState.serviceOptionItems.map {
                        if (it is ServiceOptionsWakeUpCallListItem) {
                            it.copy(
                                    wakeUpCallTime = mrtContentResolver.getString(
                                            R.string.STAY_SERVICES_WAKE_UP_CALL_SELECTED_TIME,
                                            dateString,
                                            timeString.uppercase()
                                    ),
                                    hintText = null
                            )
                        }
                        else it
                    }
                    )
                }
                wakeUpCallDateTimeForAPI = selectedDateTime.time
            }
        }
    }

    internal fun init(
            tripId: String,
            categoryId: String
    ) {
        this.tripId = tripId
        this.categoryType = ServiceRequestCategoryType.getServiceCategoryType(categoryId)
        updateSubmitButtonText()
        viewModelScope.launch {
            //Getting itemId and propertyCode from Trips model.
            tripsRepository.getTrips(status = TripStatus.ACTIVE).observeTrips()
                    .filterSuccessfulValues().firstOrNull()
                    ?.getTripById(tripId)?.let { trip ->
                        this@ServiceOptionsViewModel.trip = trip
                        itemId = trip.itemId
                        checkInDate = mrtDateResolver.genericDateParse(trip.startDate)?.let {
                            Calendar.getInstance().apply {
                                time = it
                            }
                        }
                        checkOutDate = mrtDateResolver.genericDateParse(trip.endDate)?.let {
                            Calendar.getInstance().apply {
                                time = it
                            }
                        }
                        val tripsDetailsFlow = tripsRepository.getTripDetails(tripId)
                                .observeTripDetails().distinctUntilChanged().filterTerminalValues()
                        //We take the tripDetails and propertyInfo, using tripDetails we take
                        // the guestServices and with the propertyInfo we take the brandCode
                        // for giving brand color for icons and the phone number.
                        val propertyInfoFlow =
                                propertyRepository.getPropertyInformation(trip.propertyCode)
                                        .observeProperty().filterTerminalValues()
                        combine(
                                tripsDetailsFlow, propertyInfoFlow
                        ) { tripDetailsModel, propertyInfoModel ->
                            Pair(tripDetailsModel, propertyInfoModel)
                        }.collect {
                            if (isRequestAdditionalService()) {
                                processGuestServicesForRequestAdditional(
                                        guestServices = it.first.value()?.guestServices,
                                        isChatSupported = it.first.value()
                                                ?.isChatSupported() == true,
                                        brandCode = it.second.value()?.brandCode
                                )
                            } else {
                                processGuestServicesForRequestServices(
                                        guestServices = it.first.value()?.guestServices,
                                        isChatSupported = it.first.value()
                                                ?.isChatSupported() == true
                                )
                            }
                            propertyPhoneNumber = it.second.value()?.let { propertyInfo ->
                                getFormattedNumber(
                                        propertyInfo.phones.firstOrNull(),
                                        propertyInfo.countryCode
                                )
                            }.orEmpty()
                            addAnalytics(currentState.pageTitle)
                        }
                    }
        }
    }

    private fun updateSubmitButtonText() {
        updateState {
            copy(
                    submitRequestButtonTextResourceId = when (categoryType) {
                        ServiceRequestCategoryType.VALET_CATEGORY -> R.string.STAY_SERVICES_REQUEST_CAR_TITLE
                        ServiceRequestCategoryType.WAKEUP_CALL_CATEGORY -> R.string.STAY_SERVICES_WAKE_ME_TITLE
                        ServiceRequestCategoryType.LUGGAGE_CATEGORY -> R.string.STAY_SERVICES_REQUEST_ASSISTANCE_BUTTON_TITLE
                        else -> R.string.STAY_SERVICES_SUBMIT_BUTTON_TITLE
                    },
                    loadingButtonTextResourceId = if (categoryType == ServiceRequestCategoryType.VALET_CATEGORY ||
                        categoryType == ServiceRequestCategoryType.LUGGAGE_CATEGORY
                    ) {
                        R.string.STAY_SERVICES_SUBMIT_REQUESTING_TITLE
                    } else {
                        R.string.STAY_SERVICES_SUBMIT_LOADING_TITLE
                    }
            )
        }
    }

    private fun isWakeUpCallServiceRequestCategory() =
            (categoryType == ServiceRequestCategoryType.WAKEUP_CALL_CATEGORY)

    /**
     * Creating the tile items and updating the state variables for Request Additional
     */
    private fun processGuestServicesForRequestAdditional(
            guestServices: List<GuestServiceModel>?,
            isChatSupported: Boolean,
            brandCode: String?
    ) {
        guestServices?.let { guestServiceModelList ->
            guestServiceModelList.filter {
                it.categoryCode == categoryType?.code
            }.takeIf { it.isNotEmpty() }?.sortedBy { it.description }?.let {
                val serviceOptionItems = mutableListOf<ServiceOptionsItem>()
                serviceOptionItems += getStepperListItem(it, brandCode)
                //Adding comment box
                if (isChatSupported) {
                    serviceOptionItems += ServiceOptionsCommentBoxListItem()
                }
                updateState {
                    copy(
                            pageTitle = it.first().categoryDescription,
                            serviceOptionItems = currentState.serviceOptionItems.union(
                                    serviceOptionItems
                            ).toList(),
                            isRequestAdditional = true
                    )
                }
            }
        }
    }

    /**
     * Creating the tile item with description and comment box
     */
    private fun processGuestServicesForRequestServices(
            guestServices: List<GuestServiceModel>?,
            isChatSupported: Boolean
    ) {
        guestServices?.takeIf { it.isNotEmpty() }?.let { guestServiceModelList ->
            val serviceOptionItems = mutableListOf<ServiceOptionsItem>()
            val pageTitle = guestServiceModelList.firstOrNull {
                it.categoryCode == categoryType?.code
            }?.categoryDescription.orEmpty()
            getSectionHeaderItem(categoryType)?.let {
                serviceOptionItems += it
            }
            //Adding Valet Number Edit Box
            if (isValetServiceRequestCategory()) {
                serviceOptionItems += ServiceOptionsCommentBoxListItem(
                        isValetServiceRequestCategory = true
                )
            } else if (isWakeUpCallServiceRequestCategory()) {
                val wakeUpCallDateTimeForAPI = getEarliestWakeUpCallTime().time
                serviceOptionItems += ServiceOptionsWakeUpCallListItem(
                        wakeUpCallDateTimeForAPI = wakeUpCallDateTimeForAPI,
                        hintText = mrtContentResolver.getString(
                                R.string.STAY_SERVICES_WAKE_UP_CALL_HINT_MESSAGE
                        ),
                        subCategoryText = guestServiceModelList.firstOrNull {
                            it.categoryCode == categoryType?.code
                        }?.description.orEmpty(),
                        actions = this
                )
            }
            //Adding comment box
            if (isChatSupported) {
                serviceOptionItems += ServiceOptionsCommentBoxListItem()
            }
            updateState {
                copy(
                        pageTitle = pageTitle,
                        serviceOptionItems = serviceOptionItems
                )
            }
        }
    }

    /**
     * Maps the List<GuestServiceModel> to tile items
     */
    private fun getStepperListItem(
            guestServiceModelList: List<GuestServiceModel>,
            brandCode: String?
    ): List<ServiceOptionsStepperListItem> {
        val serviceRequestsList = guestServiceModelList.map {
            ServiceOptionsStepperListItem(
                    categoryType = ServiceRequestCategoryType.getServiceCategoryType(it.id),
                    title = it.description,
                    brandCodeForIcon = brandCode,
                    maxItemCount = it.maxCount
            )
        }
        //Last item does not show divider
        serviceRequestsList.last().apply {
            setShowDivider(false)
        }
        return serviceRequestsList
    }

    /**
     * Creates the tile item with description
     */
    private fun getSectionHeaderItem(
            categoryType: ServiceRequestCategoryType?
    ): ServiceOptionsSectionHeaderItem? {
        val titleTextResourceId = when (categoryType) {
            ServiceRequestCategoryType.HOUSEKEEPING_CATEGORY -> R.string.STAY_SERVICES_HOUSEKEEPING_NOTE_BODY
            ServiceRequestCategoryType.VALET_CATEGORY -> R.string.STAY_SERVICES_VALET_DESCRIPTION
            ServiceRequestCategoryType.LUGGAGE_CATEGORY -> R.string.STAY_SERVICES_LUGGAGE_NOTE_BODY_LABEL
            ServiceRequestCategoryType.WAKEUP_CALL_CATEGORY -> R.string.STAY_SERVICES_WAKE_UP_CALL_DESCRIPTION
            ServiceRequestCategoryType.LAUNDRY_DRY_CLEANING_CATEGORY -> R.string.STAY_SERVICES_LAUNDRY_NOTE_BODY
            ServiceRequestCategoryType.CRIB_DELIVERY_CATEGORY -> R.string.STAY_SERVICES_CRIB_NOTE_BODY
            ServiceRequestCategoryType.SHOE_SHINE_CATEGORY -> R.string.STAY_SERVICES_SHOE_SHINE_NOTE_BODY
            else -> 0
        }
        if (titleTextResourceId != 0) {
            return ServiceOptionsSectionHeaderItem(
                    description = titleTextResourceId
            )
        }
        return null
    }

    /**
     * For submitting the Service Request
     *
     * If the current category is under Request Additional then we may need to send the subcategory
     * list along with the quantity of each type. Else, just send the category code.
     *
     * If the user has entered any comments then we may need to submit the Service Request via Chat
     * Services.
     *
     * If the current category type is Request Additional and if nothing is selected, then show a
     * message that the user hasn't selected any item.
     *
     */
    private fun submitOrderServiceRequest() {
        if (!validateValetForm() || !validateWakeUpCallService()) {
            return
        }

        val commentBoxString = currentState.serviceOptionItems
                .filterIsInstance<ServiceOptionsCommentBoxListItem>()
                .firstOrNull { !it.isValetServiceRequestCategory }
                ?.commentBoxText?.value.orEmpty()

        val isChatMessageAdded = commentBoxString.isNotEmpty()

        //Service Requests Category Name Ex. Towels
        var chatMessage = "${currentState.pageTitle}\n"

        //Populate the service options
        val serviceOptionList: MutableList<ServiceOptions> = mutableListOf()
        if (isRequestAdditionalService()) {
            currentState.serviceOptionItems.filterIsInstance<ServiceOptionsStepperListItem>()
                    .filter { it.isItemSelected() }.map {
                        serviceOptionList += ServiceOptions(
                                categoryType = it.categoryType,
                                quantity = it.itemCountLD.value
                        )
                        if (isChatMessageAdded) {
                            //Ex.  - Hand Towel: 1
                            chatMessage += " - ${it.title}: ${it.itemCountLD.value}\n"
                        }
                    }
            if (serviceOptionList.isEmpty()) {
                sendEvent(ServiceOptionsEvents.DisplayNoSelectionInfoMessage)
                return
            }
        } else {
            //For fetching the valet number
            val comment = if (isValetServiceRequestCategory()) {
                val valetCommentBoxListItem = currentState.serviceOptionItems
                        .filterIsInstance<ServiceOptionsCommentBoxListItem>()
                        .first { it.isValetServiceRequestCategory }

                if (isChatMessageAdded) {
                    //Valet number Ex.  - 55600
                    chatMessage += " - ${valetCommentBoxListItem.commentBoxText.value}\n"
                }
                valetCommentBoxListItem.commentBoxText.value
            } else {
                null
            }

            //For fetching the wake-up call time
            val dueDate = if (isWakeUpCallServiceRequestCategory()) {
                val wakeUpCallListItem = currentState.serviceOptionItems
                        .filterIsInstance<ServiceOptionsWakeUpCallListItem>()
                        .first()

                if (isChatMessageAdded) {
                    //Wake-UpCall time Ex. - Set Time: Mar 31, 10:30 AM
                    chatMessage += " - ${wakeUpCallListItem.subCategoryText}: ${wakeUpCallListItem.wakeUpCallTime}\n"
                }
                wakeUpCallListItem.wakeUpCallDateTimeForAPI
            } else {
                null
            }
            serviceOptionList += ServiceOptions(
                    categoryType = categoryType,
                    comment = comment,
                    dueDate = dueDate
            )
        }

        //If the user has entered the comments, then we should submit the Service request on the chat
        if (isChatMessageAdded) {
            chatMessage += "\n" + commentBoxString
            submitServiceRequestViaChat(chatMessage)
        } else {
            submitOrderServiceRequestAPI(serviceOptionList)
        }
    }

    /**
     * Service Request submitted through chat. First, we need to call chatRepo.getChat(), so that
     * setting up tokens, authorizing, etc will be done if required. Then we can send the chat message.
     */
    private fun submitServiceRequestViaChat(chatMessage: String) {
        viewModelScope.launch {
            updateState { copy(isSubmitButtonLoading = true) }
            chatRepository.getChat(confirmationNumber = tripId)
                    .observeChat().filterTerminalValues().first().run {
                        val loadingStateChatMessage = chatRepository.sendChatMessage(
                                messageText = chatMessage,
                                confirmationNumber = tripId
                        )
                        if (loadingStateChatMessage.isSuccess) {
                            updateState { copy(isSubmitButtonLoading = false) }
                            sendEvent(
                                    ServiceOptionsEvents.DisplayServiceRequestSubmissionViaChatSuccessMessage
                            )
                        } else if (loadingStateChatMessage.isError) {
                            updateState { copy(isSubmitButtonLoading = false) }
                            sendEvent(
                                    ServiceOptionsEvents.DisplayServiceRequestSubmissionErrorMessage(
                                            phoneNumber = propertyPhoneNumber
                                    )
                            )
                        }
                    }
        }
    }

    private fun submitOrderServiceRequestAPI(
            serviceOptionList: List<ServiceOptions>
    ) {
        analytics.trackSubmitServiceRequestAction(
                categoryDescription = currentState.pageTitle
        )
        updateState { copy(isSubmitButtonLoading = true) }
        viewModelScope.launch {
            trip?.let {
                val result = tripsRepository.createOrderServiceRequest(
                        trip = it,
                        serviceOptionList = serviceOptionList
                )
                if (result.isSuccess) {
                    forceRefreshTripDetailsData()
                    sendEvent(ServiceOptionsEvents.DisplayServiceRequestSubmissionSuccessMessage)
                } else {
                    analytics.trackAPIError(
                            error = result.getApiError()?.message,
                            categoryDescription = currentState.pageTitle
                    )
                    sendEvent(
                            ServiceOptionsEvents.DisplayServiceRequestSubmissionErrorMessage(
                                    phoneNumber = propertyPhoneNumber
                            )
                    )
                }
                updateState { copy(isSubmitButtonLoading = false) }
            }
        }
    }

    /**
     * If the Category type is Towels/Bedding and Pillow/Bath Amenities/Room Amenities then its
     * considered as Request Additional. So,this method will return true else false.
     */
    private fun isRequestAdditionalService() = when (categoryType) {
        ServiceRequestCategoryType.TOWELS_CATEGORY,
        ServiceRequestCategoryType.BEDDING_AND_PILLOW_CATEGORY,
        ServiceRequestCategoryType.BATH_AMENITIES_CATEGORY,
        ServiceRequestCategoryType.ROOM_AMENITIES_CATEGORY -> true

        else -> false
    }

    /**
     * If the category type is Valet and if the Valet number is not entered, show a message to the user
     */
    private fun validateValetForm(): Boolean {
        if (isValetServiceRequestCategory() &&
            currentState.serviceOptionItems.filterIsInstance<ServiceOptionsCommentBoxListItem>()
                    .first { it.isValetServiceRequestCategory }.commentBoxText.value.isNullOrEmpty()
        ) {
            //Display Valet Number Missing Info
            sendEvent(ServiceOptionsEvents.DisplayValetNumberMissingInfoMessage)
            return false
        }
        return true
    }

    /**
     * If the category type is Wake-Up Call and if the time is not selected, show a message to the user
     */
    private fun validateWakeUpCallService(): Boolean {
        if (isWakeUpCallServiceRequestCategory() &&
            currentState.serviceOptionItems.filterIsInstance<ServiceOptionsWakeUpCallListItem>()
                    .first().wakeUpCallTime.isNullOrEmpty()
        ) {
            //Display Wake-Up Call time missing info message
            sendEvent(ServiceOptionsEvents.DisplayWakeUpCallMissingInfoMessage)
            return false
        }
        return true
    }

    /**
     * If the Check-In date is a future date, then earliest time the user can select will be 12 AM
     * on the Check-In date. Else, the earliest time will be 30 mins from the current time.
     */
    private fun getEarliestWakeUpCallTime() = checkInDate?.takeIf { it.time.isInFuture() }
            ?: Calendar.getInstance().apply {
                add(Calendar.MINUTE, 30)
                //Rounding to nearest quarter time
                val mod = get(Calendar.MINUTE) % 15
                add(Calendar.MINUTE, if (mod < 8) -mod else 15 - mod)
            }

    /**
     *  If the next day is the same as the Check-Out day, then the maximum time will be till 4 PM
     *  on the next day. Else, the maximum time will be till 11:59 PM.
     */
    private fun getMaximumWakeUpCallTime(
            minDateTime: Calendar,
            isTodayCheckOutDay: Boolean
    ): Calendar {
        //Checking if the next day is a Check-Out day.
        val isNextDaySameAsCheckOutDate = !isTodayCheckOutDay && checkOutDate?.let { it ->
            Calendar.getInstance().apply {
                minDateTime.time.also { time = it }
                add(Calendar.DAY_OF_YEAR, 1)
            }.isSameDayAs(it)
        } ?: false

        return Calendar.getInstance().apply {
            minDateTime.time.also { time = it }
            if (!isTodayCheckOutDay) {
                //Max time will be on the next day
                add(Calendar.DAY_OF_YEAR, 1)
            }
            if (isTodayCheckOutDay || isNextDaySameAsCheckOutDate) {
                //On the day of the Check-Out the max allowed time will be 4PM.
                set(
                        Calendar.HOUR_OF_DAY,
                        MAX_24_HOUR_OPTION_FOR_NEXT_DAY_WAKE_UP_CALL_TIME_ON_CHECKOUT_DATE
                )
                set(
                        Calendar.HOUR,
                        MAX_12_HOUR_OPTION_FOR_NEXT_DAY_WAKE_UP_CALL_TIME_ON_CHECKOUT_DATE
                )
                set(Calendar.MINUTE, 0)
            } else {
                //Max allowed time will be 11:59 PM
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.HOUR, 11)
                set(Calendar.MINUTE, 59)
            }
            set(Calendar.AM_PM, 1)
        }
    }

    /**
     * If the Check-In date is a future date, then we show the default time as 6 AM. Else, 30 mins
     * from the current time.
     */
    private fun getDefaultTime(minDateTime: Calendar) =
            checkInDate?.takeIf { it.time.isInFuture() }?.let {
                Calendar.getInstance().apply {
                    it.time.also { time = it }
                    //Default allowed time will be 6 AM
                    set(Calendar.HOUR_OF_DAY, 6)
                    set(Calendar.HOUR, 6)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.AM_PM, 0)
                }
            } ?: minDateTime

    /**
     * Force refreshing the trip details, so that we can see the latest services requested by the
     * user on the My Requests screen.
     */
    private fun forceRefreshTripDetailsData() {
        applicationScope.launch {
            tripsRepository.forceRefreshTripDetails(tripId)
        }
    }

    private fun addAnalytics(categoryDescription: String) {
        viewModelScope.launch {
            analytics.trackState(categoryDescription)
        }
    }
}