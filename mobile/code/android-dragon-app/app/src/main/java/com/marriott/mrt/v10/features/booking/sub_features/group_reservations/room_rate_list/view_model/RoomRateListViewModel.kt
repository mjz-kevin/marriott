package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view_model

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_components.theme.brand.BrandConstants
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.isGreaterThan
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_PROPERTY_INFO
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.RoomListScreen.TRANSACTION
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.RoomListScreen.TRANSACTION_LOADING
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.RoomListScreen.TRANSACTION_ROOM_LIST_FAILURE
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.RoomListScreen.TRANSACTION_ROOM_LIST_PROPERTY_INFO_FAILURE
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.TIMER_SCREEN_LOAD
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.TRANSACTION_CANCELLED
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.TRANSACTION_COMPLETED
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.TRANSACTION_FAILED
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.networking.HttpResponseStatus.isHttpStatusCode4XX
import com.marriott.mrt.v10.core.networking.HttpResponseStatus.isHttpStatusCode5XX
import com.marriott.mrt.v10.core.networking.HttpResponseStatus.isHttpStatusCodeSuccess
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.RoomTypeLowestRate
import com.marriott.mrt.v10.core.repositories.booking.BookingDeepLinkBuilder.Companion.BOOKING_DEEP_LINK_TRIP_ID
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.booking.BookingSharedPrefsRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.rooms_rates.RoomRateRepository
import com.marriott.mrt.v10.core.repositories.search.RecentViewedRepository
import com.marriott.mrt.v10.core.util.CrashReporterUtils.getRoomRatesMomentData
import com.marriott.mrt.v10.core.util.CrashReporterUtils.logRLMBreadcrumb
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.ReservationUtils
import com.marriott.mrt.v10.features.booking.common.RoomRateUtils
import com.marriott.mrt.v10.features.booking.sub_features.custom_brands.utils.CustomBrand
import com.marriott.mrt.v10.features.booking.sub_features.custom_brands.utils.CustomBrandHeaderInfo
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view.adapter_items.RoomRateListErrorMessageActions
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view.adapter_items.RoomRateListErrorMessageItem
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view.adapter_items.RoomRateListErrorScenario
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view.adapter_items.RoomRateListErrorScenario.EDIT_GUESTS
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view.adapter_items.RoomRateListErrorScenario.NEW_DATES
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view.adapter_items.RoomRateListErrorScenario.RETRY
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view.adapter_items.RoomRateTileActions
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view.adapter_items.RoomRateTileItem
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view.adapter_items.AccessibleRoomMessageItem
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume

@HiltViewModel
class RoomRateListViewModel @Inject constructor(
    override val bookingRepository: BookingRepository,
    override val contentResolver: MRTContentResolver,
    override val tripsContentProvider: TripsContentProvider,
    override val exchangeRateRepository: ExchangeRateRepository,
    override val propertyRepository: PropertyRepository,
    override val featureFlagRepository: FeatureFlagRepository,
    private val bookingSharedRepo: BookingSharedPrefsRepository,
    private val roomRateRepository: RoomRateRepository,
    private val recentViewedRepository: RecentViewedRepository,
    private val configRepository: ConfigRepository,
    private val roomRateUtils: RoomRateUtils,
    private val reservationUtils: ReservationUtils,
    private val dateResolver: MRTDateResolver,
    private val brandInfo: BrandInfo,
    private val analytics: RoomRateListAnalytics,
    private val tracker: RoomRateListOnePageTracker,
    savedStateHandle: SavedStateHandle,
) : MarriottBaseViewModel<RoomRateListState, RoomRateListEvents>(analytics),
    RoomRateTileActions,
    RoomRateListDependencyProvider,
    RoomRateListErrorMessageActions {

    companion object {
        const val REFRESH_ROOM_RATES = "refreshRoomRates"
    }

    private val bookingFlow = bookingRepository.booking()

    // used to check for the changes in booking model that would affect rates.
    private var cachedPropertyInfo: PropertyInfoModel? = null
    private var roomsHashCode: Int = -1

    private var isMGPSearchModalsEnabled: Boolean =
        FeatureFlagEntry.MGP_SEARCH_MODALS_REDESIGN.defaultValueAsBoolean
    private var isMandatoryFeesTooltipEnabled: Boolean =
        FeatureFlagEntry.MANDATORY_FEES_TOOLTIP.defaultValueAsBoolean

    init {
        viewModelScope.launch {
            val tripId = savedStateHandle.get<String>(BOOKING_DEEP_LINK_TRIP_ID)
            if (tripId.isNullOrEmpty().not()) {
                val result = initializeBookingFromReservation(tripId)
                if (result) initialize()
            } else {
                initialize()
            }
        }
    }

    private fun initialize() {
        initializePropertyInfo()
        initializeFFs()
        initializeHeader()
        initializeRooms()
        observeApplyingStagedChanges()
    }

    override fun buildInitialState() = RoomRateListState()

    /**
     * Populates the [BookingModel] with the attributes of the reservation tied to [confirmationNumber].
     * Displays full screen progress loader while fetching relevant information.
     *
     * @param confirmationNumber of the reservation to be modified
     */
    suspend fun initializeBookingFromReservation(confirmationNumber: String) =
        suspendCancellableCoroutine { continuation ->
            sendEvent(RoomRateListEvents.DisplayFullScreenProgressLoader(true))
            viewModelScope.launch {
                bookingRepository.createDeepLinkBookingModelFromTrip(confirmationNumber).collect {
                    when (it) {
                        is LoadingState.Success -> {
                            sendEvent(RoomRateListEvents.DisplayFullScreenProgressLoader(false))
                            continuation.resume(true)
                        }

                        is LoadingState.Error -> {
                            sendEvent(RoomRateListEvents.DisplayFullScreenProgressLoader(false))
                            sendEvent(
                                RoomRateListEvents.DisplayErrorMessage(
                                    R.string.API_ERROR_API_IS_DOWN_MESSAGE,
                                    true
                                )
                            )
                            continuation.resume(false)
                        }

                        is LoadingState.Loading -> {
                            // keep waiting
                        }
                    }
                }
            }
        }

    override fun onRoomDetailsSelected(roomModel: RoomProductModel?) {
        viewModelScope.launch {
            tracker.trackRoomDetailClick(roomModel)
            bookingRepository.updateRoomRate {
                copy(selectedRate = roomModel)
            }
            sendEvent(RoomRateListEvents.NavigateToRoomDetails)
        }
    }

    override fun onRoomSelected(roomType: RoomTypeLowestRate) {
        viewModelScope.launch {
            val saved = saveRate(roomType)
            analytics.trackSelectRoomClick()
            tracker.trackBookClick(roomType.roomDescription)
            if (saved) sendEvent(RoomRateListEvents.NavigateToReviewReservationPage)
        }
    }

    override fun onRateDetailsSelected(roomType: RoomTypeLowestRate) {
        viewModelScope.launch {
            analytics.trackRateDetailClick()
            tracker.trackRateDetailClick()
            val saved = saveRate(roomType)
            if (saved) sendEvent(RoomRateListEvents.NavigateToRateDetails)
        }
    }

    private suspend fun saveRate(roomType: RoomTypeLowestRate): Boolean {
        bookingRepository.updateRoomRate { copy(selectedRoom = roomType) }
        return if (roomType.roomProducts.size == 1 && roomType.roomProducts.first().productRates.size == 1) {
            bookingRepository.updateRoomRate { copy(selectedRate = roomType.roomProducts.first()) }
            true
        } else {
            // normally it should not happen, if it does, simply not navigate
            false
        }
    }

    override fun onMandatoryFeesDetailsSelected() {
        cachedPropertyInfo?.propertyCode?.let {
            sendEvent(RoomRateListEvents.NavigateToFeeDetails(propertyCode = it))
        }
    }

    override fun onErrorActionSelected(errorType: RoomRateListErrorScenario) {
        when (errorType) {
            RETRY -> forceRefreshRoomsOnError()
            EDIT_GUESTS -> onRoomsGuestsClicked()
            NEW_DATES -> onDatesClicked()
        }
    }

    override fun onCleared() {
        CrashReporter.endTransactionTimerProperty(TRANSACTION_LOADING, TIMER_SCREEN_LOAD)
        endEmbraceMoment(TRANSACTION_CANCELLED)
        super.onCleared()
    }

    fun onBackClicked() = sendEvent(RoomRateListEvents.NavigateBack)

    fun onHotelClicked() {
        analytics.trackHotelDetailsClick()
        tracker.trackHotelDetailsClick()
        sendEvent(RoomRateListEvents.NavigateToHotelDetails)
    }

    fun onDatesClicked() {
        analytics.trackCalendarClick()
        tracker.trackCalendarClick()
        sendEvent(RoomRateListEvents.NavigateToCalendar)
    }

    fun onRoomsGuestsClicked() {
        analytics.trackRoomsAndGuestClick()
        tracker.trackRoomsAndGuestClick()
        sendEvent(RoomRateListEvents.NavigateToRoomsAndGuests(isMGPSearchModalsEnabled))
    }

    /**
     * Navigates user to custom brands bottom sheet
     */
    fun onCustomBrandsHeaderButtonClicked() {
        cachedPropertyInfo?.brandCode?.let { brandCode ->
            val brandName = CustomBrand.getBrandNameFromCode(brandCode).orEmpty()
            analytics.trackCustomBrandsHeaderButtonClick(brandName)

            sendEvent(RoomRateListEvents.NavigateToCustomBrandInfo(brandCode, analytics.pageName()))
        }
    }

    /**
     * Sends user to the full image view screen
     */
    fun onGalleryImageClicked(roomTypeLowestRate: RoomTypeLowestRate?, item: RoomGalleryTileComposeItem) {
        tracker.trackRoomCardClick(roomTypeLowestRate?.roomDescription)
        sendEvent(
            RoomRateListEvents.NavigateToPhotoFragment(
                category = roomTypeLowestRate?.roomTypeId,
                imageUrl = item.imageURL
            )
        )
    }

    /**
     *  Refreshes the rooms.
     */
    fun refreshRooms(
        forceRefresh: Boolean = false
    ) = viewModelScope.launch {
        requestRoomRates(forceRefresh)
        updateState { copy(isRefreshing = false) }
    }

    fun removePetsFromBooking() {
        viewModelScope.launch {
            bookingRepository.updateTravelerDetails {
                copy(isSearchingWithPets = false)
            }
        }
    }

    /**
     * Updates the Toolbar visibility and focusability of attributes for TalkBack ADA.
     * Called based on the scroll / expanded status of the bottom sheet.
     */
    fun setToolbarVisibility(isVisible: Boolean) = updateState {
        copy(
            isToolbarVisible = isVisible
        )
    }

    /**
     * When there is a reservation error, user will be redirected to this VM,
     * Where we will force refresh on their rooms so they can make another attempt at booking
     */
    fun forceRefreshRoomsOnError() {
        refreshRooms(forceRefresh = true)
    }

    /**
     * Force refresh on pulldown and keep all currently selected filters
     */
    fun forceRefreshRoomsOnPullDown() {
        updateState { copy(isRefreshing = true) }
        refreshRooms(forceRefresh = true)
    }

    /**
     * If the user changes anything in the staging then apply it to the search model.
     * This is because they will not be going back to "Your Search" to explicitly hit "Apply".
     *
     * Keep this active in background, since even on RateList if the user changes
     * T&F then we will want to immediately apply it.
     */
    private fun observeApplyingStagedChanges() = viewModelScope.launch {
        if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_YOUR_SEARCH_REDESIGN)) {
            bookingFlow.distinctUntilChangedBy { it.staging }.collect {
                bookingRepository.applyStagedChanges()
            }
        }
    }

    /**
     * Updates the screen header with the hotel image, name, and logo whenever
     * the selected property changes.
     */
    private fun initializePropertyInfo() = viewModelScope.launch {
        bookingFlow.distinctUntilChangedBy {
            it.search.area.property?.propertyCode
        }.collect { booking ->
            val loadingState = propertyRepository.getPropertyInformation(
                booking.search.area.property?.propertyCode.orEmpty()
            ).observeProperty().filterTerminalValues().first()

            loadingState.value()?.let { propertyInfo ->
                cachedPropertyInfo = propertyInfo
                analytics.trackState(propertyInfo.propertyCode, booking)
                tracker.trackMarshaCode(marshaCode = propertyInfo.propertyCode)
                val customBrandInfo: CustomBrandHeaderInfo? = getCustomBrandHeaderInfo(propertyInfo)

                val hotelNameContentDescription = customBrandInfo?.let { brandInfo ->
                    "${propertyInfo.propertyName}, ${brandInfo.customBrandDescription}"
                } ?: "${propertyInfo.propertyName}, ${
                    contentResolver.getString(
                        R.string.MOBILE_KEY_SHARED_KEY_HOTEL_DETAILS_LINK
                    )
                }"

                val brandLogo = brandInfo.getBrandLogo(
                    propertyInfo.brandCode,
                    propertyInfo.propertyCode,
                    propertyInfo.hasUniqueLogo
                )

                updateState {
                    copy(
                        brandCode = propertyInfo.brandCode,
                        brandName = propertyInfo.brandName,
                        propertyHasUniqueLogo = propertyInfo.hasUniqueLogo,
                        propertyCode = propertyInfo.propertyCode,
                        hotelImageUrl = propertyInfo.getPrimaryImage()?.imageUrl,
                        imageCaption = propertyInfo.getPrimaryImage()?.alternateText,
                        hotelName = propertyInfo.propertyName,
                        hotelNameContentDescription = hotelNameContentDescription,
                        customBrandHeaderInfo = customBrandInfo,
                        isPropertyLoading = false,
                        brandLogo = brandLogo
                    )
                }

                // update this property's last viewed time
                cachedPropertyInfo?.let { updateLastViewedTime(it) }

                // display studio res dialogue if applicable
                displayStudioResDialogue(propertyInfo)

                // display custom brand dialogue if applicable
                displayCustomBrandDialogue(propertyInfo)

            } ?: run {
                sendEvent(
                    RoomRateListEvents.DisplayError(
                        message = contentResolver.getString(R.string.GENERAL_RETRY_MESSAGE),
                        navigateBack = true
                    )
                )
                CrashReporter.logWarning(
                    TRANSACTION_LOADING,
                    TRANSACTION_ROOM_LIST_PROPERTY_INFO_FAILURE,
                    CrashReporter.getErrorInfo(error = loadingState.getApiError())
                )
            }
        }
    }

    /**
     * Displays the Studio Res dialog if applicable.
     * Should be refactored to use [autoShowCustomBrandDialogue] in the future.
     *
     * Business Rules:
     * 1. StudioRes FeatureFlag must be true
     * 2. Brand code must match StudioRes code
     * 3. User has not flagged dialog as do not show.
     */
    private suspend fun displayStudioResDialogue(propertyInfo: PropertyInfoModel) {
        if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_STUDIO_RES_FEATURE)) {
            if (propertyInfo.brandCode == BrandConstants.BRAND_RS &&
                !bookingSharedRepo.getStudioResShowDialogFlag()
            ) {
                sendEvent(RoomRateListEvents.NavigateToStudioRes)
            }
        }
    }

    /**
     * Automatically displayed the Custom Brand dialogue if both FF's are enabled
     * AND this is the first time the user has visited a property with this brand.
     */
    private suspend fun displayCustomBrandDialogue(propertyInfo: PropertyInfoModel) {
        val customBrandFF = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.MRT_CUSTOM_BRANDS_FEATURE
        )
        val customBrandDialogueFF = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.MRT_CUSTOM_BRANDS_SHOW_BOTTOM_SHEET_FEATURE
        )
        if (customBrandFF && customBrandDialogueFF) {
            propertyInfo.brandCode?.let { brandCode ->
                val config = configRepository.config().first()
                if (CustomBrand.getBrandFromCode(brandCode, config) != null &&
                    bookingSharedRepo.getCustomBrandDialogDisplayFlag(brandCode)
                ) {
                    //analytics
                    val brandName = CustomBrand.getBrandNameFromCode(brandCode)
                    analytics.trackCustomBrandsHeaderButtonClick(brandName.orEmpty())

                    // show custom brand info dialogue
                    sendEvent(
                        RoomRateListEvents.NavigateToCustomBrandInfo(
                            brandCode,
                            analytics.pageName()
                        )
                    )

                    // disable auto-display for this brand in the future
                    bookingSharedRepo.setCustomBrandDialogDisplayFlag(brandCode, false)
                }
            }
        }
    }

    /**
     * Updates the bottom sheet header UI if the dates / # rooms / # guests changes.
     */
    private fun initializeHeader() = viewModelScope.launch {
        bookingFlow.distinctUntilChangedBy {
            it.search.startDate.hashCode().toString() +
                it.search.endDate.hashCode().toString() +
                it.search.numberOfRooms.hashCode().toString() +
                it.search.numberOfGuests.hashCode().toString() +
                it.search.isSearchingWithPets.hashCode().toString()
        }.collect { booking ->
            val selectedDatesText = reservationUtils.getStayDates(
                booking.search.startDate,
                booking.search.endDate,
                R.string.DATE_MONTH_SINGLE_DAY_SHORT
            ).orEmpty()

            val roomsAndGuestsText = tripsContentProvider.getRoomsGuestsAndPetsShortLabel(
                booking.search.numberOfRooms,
                booking.search.numberOfGuests,
                booking.search.isSearchingWithPets
            )

            val propertyPolicyLoadingState =
                booking.search.area.property?.propertyCode?.let { propertyCode ->
                    propertyRepository.getPolicyInformation(
                        propertyCode
                    ).observeProperty().filterTerminalValues().first()
                }

            if (booking.search.isSearchingWithPets && propertyPolicyLoadingState?.isSuccess == true) {
                propertyPolicyLoadingState.value()?.let { policy ->
                    if (!policy.petsAllowed || !policy.hasPetData()) {
                        sendEvent(RoomRateListEvents.DisplayContinueWithoutPetsDialog)
                    }
                }
            }

            updateState {
                copy(
                    datesSelected = selectedDatesText,
                    roomsAndGuestsSelected = roomsAndGuestsText
                )
            }
        }
    }

    /**
     * Updates the list of available room based on the user's search criteria.
     */
    private fun initializeRooms() {
        // if the booking model changes --> refetch the new rooms
        viewModelScope.launch {
            bookingFlow.distinctUntilChangedBy { booking ->
                booking.search.searchSessionKey()
            }.collectLatest {
                requestRoomRates(false)
            }
        }

        // if the room results change OR user toggles Standard Rates --> update this UI
        viewModelScope.launch {
            combine(
                bookingFlow.distinctUntilChangedBy { it.roomRate.highlightStandardRates },
                roomRateRepository.roomResults
            ) { _, rooms ->
                rooms
            }.collectLatest {
                when (it) {
                    is LoadingState.Success -> processRooms(it.value)
                    is LoadingState.Error -> handleRoomProductsError(it)
                    is LoadingState.Loading -> showSkeletonLoaderOnRooms()
                }
            }
        }
    }

    private fun initializeFFs() {
        viewModelScope.launch {
            val isOnePageRlmEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_ONE_PAGE_RLM
            )
            updateState {
                copy(
                    isOnePageRlmEnabled = isOnePageRlmEnabled
                )
            }
            isMGPSearchModalsEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MGP_SEARCH_MODALS_REDESIGN
            )
            isMandatoryFeesTooltipEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MANDATORY_FEES_TOOLTIP
            )
        }
    }

    private suspend fun getCustomBrandHeaderInfo(
        propertyInfo: PropertyInfoModel
    ) = if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_CUSTOM_BRANDS_FEATURE)) {
        val config = configRepository.config().first()

        CustomBrand.getBrandFromCode(
            propertyInfo.brandCode.orEmpty(),
            config
        )?.brandInfo?.let { brandInfo ->
            CustomBrandHeaderInfo(
                customBrandDescription = contentResolver.getString(
                    brandInfo.roomlistHeaderDescriptionRes
                ),
                customBrandButtonText = contentResolver.getString(
                    brandInfo.roomlistHeaderButtonRes
                )
            )
        }
    } else {
        null
    }

    /**
     * Re-fetches the list of available rooms, passing in search attributes from [booking].
     */
    private suspend fun requestRoomRates(forceRefresh: Boolean) {
        val booking = bookingFlow.first()
        CrashReporter.startTransaction(tag = TRANSACTION_LOADING, shouldRestart = false)
        CrashReporter.startTransactionTimerProperty(TRANSACTION_LOADING, TIMER_SCREEN_LOAD)

        if (
            !roomRateUtils.verifyValidSearchCriteria(booking.search, isRedesignEnabled = true)
        ) {
            // If for any reason the dates or propertyID is null, display error on screen and do not continue
            displayErrorIfEntryParametersAreNull()
        } else {
            roomRateRepository.findAvailableRooms(
                booking,
                emptyList(),
                forceRefresh
            )
        }
    }

    private fun showSkeletonLoaderOnRooms() {
        updateState {
            copy(
                roomCardListItems = listOf(
                    SkeletonLoaderItem(R.layout.list_item_room_list_room_tile_skeleton_10)
                )
            )
        }
    }

    private suspend fun RoomRateListViewModel.handleRoomProductsError(
        loadingState: LoadingState.Error<List<RoomTypeLowestRate>>
    ) {
        val errorType = getErrorType(loadingState)
        val maxNumberMessage = getMaxOccupancyMessage(errorType)
        showError(errorType, maxNumberMessage)

        CrashReporter.endTransactionTimerProperty(
            TRANSACTION_LOADING,
            TIMER_SCREEN_LOAD
        )
        endEmbraceMoment(
            endReason = TRANSACTION_FAILED,
            maxOccupancyExceeded = errorType == EDIT_GUESTS,
            apiError = loadingState.error
        )
        CrashReporter.logWarning(
            TRANSACTION_LOADING,
            TRANSACTION_ROOM_LIST_FAILURE,
            CrashReporter.getErrorInfo(error = loadingState.error)
        )
    }

    /**
     * Hides the progress loader view and displays an error message via Snackbar.
     * Additionally, updates the RV content with error messaging.
     */
    private fun displayErrorIfEntryParametersAreNull() {
        showError(
            errorType = RETRY,
            maxOccupancyMessage = contentResolver.getString(
                R.string.REVIEW_RESERVATION_MODIFY_BOOKING_ERROR_TEXT
            )
        )
        sendEvent(
            RoomRateListEvents.DisplayError(
                message = contentResolver.getString(
                    R.string.API_ERROR_API_IS_DOWN_MESSAGE
                ),
                navigateBack = true
            )
        )
    }

    /**
     * Method formats the maximum occupancy message from the property maxNumberInRooms.
     * Fall back to the RoomListErrorScenario message.
     */
    private fun getMaxOccupancyMessage(
        errorType: RoomRateListErrorScenario
    ) = if (errorType == EDIT_GUESTS) {
        cachedPropertyInfo?.maxNumberInRooms?.let {
            contentResolver.getString(R.string.MAXIMUM_OCCUPANCY_PER_ROOM_MESSAGE, it)
        }
    } else {
        null
    }

    /**
     * Method determines the error type based on the response status and response body.
     */
    private suspend fun getErrorType(
        response: LoadingState<List<RoomTypeLowestRate>>
    ): RoomRateListErrorScenario {
        val noResult = response.value().isNullOrEmpty()
        val status = response.getApiError()?.httpStatus

        return when {
            status.isHttpStatusCode5XX() -> RETRY
            status.isHttpStatusCode4XX() && noResult && isMaxOccupancyExceeded() -> EDIT_GUESTS
            status.isHttpStatusCode4XX() && noResult -> NEW_DATES
            status.isHttpStatusCodeSuccess() && noResult -> NEW_DATES
            else -> NEW_DATES
        }
    }

    /**
     * Method checks whether the maximum occupancy is exceeded.
     */
    private suspend fun isMaxOccupancyExceeded(): Boolean {
        return bookingFlow.first().search.numberOfGuests.isGreaterThan(
            cachedPropertyInfo?.maxNumberInRooms
        ).getOrFalse()
    }

    /**
     * Builds the Room Cards UI based on the types of [rooms] available.
     */
    private fun processRooms(rooms: List<RoomTypeLowestRate>) = viewModelScope.launch {
        if (roomsHashCode == rooms.hashCode() && rooms.isNotEmpty()) {
            // if the rooms to be shown has not changed, just update the existing rates on them
            updateRatesOnExistingRooms(bookingFlow.first())
            return@launch // do NOT proceed with the rest of the logic
        }

        // hold onto the new rooms hashCode for next comparison
        roomsHashCode = rooms.hashCode()

        if (rooms.isEmpty()) {
            // successful response but emptyList --> no rooms match applied filters
            // Since for group booking, filters are removed, so it should really not happen, just show no room error.
            showError(NEW_DATES)
            return@launch
        }

        // calling repo for the edge case where the rooms data comes back before the property data
        val property = cachedPropertyInfo ?: propertyRepository.getPropertyInformation(
            bookingFlow.first().search.area.property?.propertyCode.orEmpty()
        ).observeProperty()
            .addTransactionTimerProperty(TRANSACTION, PROPERTY_TIMER_PROPERTY_INFO)
            .filterTerminalValues()
            .first().value()

        val isMaxHotel = property?.isMaxHotel
            ?: false

        val isLuxuryHotel = brandInfo.isLuxuryBrand(property?.brandCode)

        val roomTypeItems = rooms.buildRoomTileItems(isLuxuryHotel)
        val roomListItems = mutableListOf<Any>().apply {
            AccessibleRoomMessageItem.getMessageItem(
                isERS = roomRateRepository.isErs,
                hasAccessibleRoomAttributes = roomRateRepository.hasAccessibleRoomAttributes,
                isMaxHotel = isMaxHotel
            )?.let {
                // add if there is a relevant accessibility message to display to user
                add(it)
            }
            addAll(roomTypeItems)
        }

        updateState {
            copy(
                roomCardListItems = roomListItems
            )
        }

        CrashReporter.endTransactionTimerProperty(TRANSACTION_LOADING, TIMER_SCREEN_LOAD)
        bookingFlow.first().search.logRLMBreadcrumb(
            this@RoomRateListViewModel::class.java,
            TRANSACTION_LOADING,
            cachedPropertyInfo?.maxNumberInRooms,
            dateResolver
        )

        endEmbraceMoment(
            endReason = TRANSACTION_COMPLETED,
            isERS = roomRateRepository.isErs,
            totalProductCount = rooms.size
        )
    }

    /**
     * Used to update the pricing on existing rooms without regenerating the GenericItems.
     * This is used whenever the Standard Rates chip is toggled.
     */
    private fun updateRatesOnExistingRooms(booking: BookingModel) {
        currentState.roomCardListItems.forEach {
            (it as? RoomRateTileItem)?.let { roomTileItem ->
                roomTileItem.buildPricing(booking)
            }
        }
    }

    /**
     * Update this property's most recently viewed time.
     */
    private suspend fun updateLastViewedTime(propertyInfo: PropertyInfoModel) {
        recentViewedRepository.updatePropertyLatestViewTime(propertyInfo.propertyCode)
    }

    private suspend fun List<RoomTypeLowestRate>.buildRoomTileItems(
        isLuxuryHotel: Boolean
    ): List<RoomRateTileItem> =
        map { roomType ->
            RoomRateTileItem(
                mandatoryFeeLabel = roomType.dailyMandatoryFeeRate?.let {
                    roomRateUtils.getMandatoryFeeLabel(it)
                },
                roomTypeLowestRate = roomType,
                mandatoryFeeTooltipFFEnabled = isMandatoryFeesTooltipEnabled,
                isLuxuryHotel = isLuxuryHotel,
                actions = this@RoomRateListViewModel,
                dependencies = this@RoomRateListViewModel
            )
        }

    private fun showError(errorType: RoomRateListErrorScenario, maxOccupancyMessage: String? = null) {
        updateState {
            copy(
                roomCardListItems = listOf(
                    RoomRateListErrorMessageItem(
                        errorType = errorType,
                        maxOccupancyError = maxOccupancyMessage,
                        contentResolver = contentResolver,
                        actions = this@RoomRateListViewModel
                    )
                )
            )
        }
    }

    /**
     * End embrace moment - ends the embrace transaction for Room List Loading
     *
     * @param endReason - reason for which the transaction was terminated
     */
    private fun endEmbraceMoment(
        endReason: String,
        isERS: Boolean? = null,
        totalProductCount: Int? = null,
        maxOccupancyExceeded: Boolean? = null,
        apiError: ApiError? = null
    ) {
        viewModelScope.launch {
            val booking = bookingFlow.first()
            CrashReporter.endTransaction(
                tag = TRANSACTION_LOADING,
                endReason = endReason,
                properties = booking.search.getRoomRatesMomentData(
                    isERS,
                    totalProductCount,
                    apiError,
                    maxOccupancyExceeded
                )
            )
        }
    }
}
