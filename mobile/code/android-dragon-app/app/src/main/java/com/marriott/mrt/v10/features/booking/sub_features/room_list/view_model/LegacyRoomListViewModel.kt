package com.marriott.mrt.v10.features.booking.sub_features.room_list.view_model

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.bonvoy_components.theme.brand.BrandConstants
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.isGreaterThan
import com.marriott.mrt.core.resolver.MRTContentResolver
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
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view.adapter_items.AccessibleRoomMessageItem
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view.adapter_items.RoomListComposeItem
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view.adapter_items.RoomListErrorMessageItem
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view.adapter_items.RoomListErrorScenario
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view.adapter_items.RoomListErrorScenario.CHANGE_FILTERS
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view.adapter_items.RoomListErrorScenario.EDIT_GUESTS
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view.adapter_items.RoomListErrorScenario.NEW_DATES
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view.adapter_items.RoomListErrorScenario.RETRY
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view.adapter_items.RoomListOfferToggleItem
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view.adapter_items.RoomListSkeletonItem
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view.adapter_items.RoomTileItem
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume

@HiltViewModel
class LegacyRoomListViewModel @Inject constructor(
    override val bookingRepository: BookingRepository,
    override val contentResolver: MRTContentResolver,
    override val tripsContentProvider: TripsContentProvider,
    override val exchangeRateRepository: ExchangeRateRepository,
    override val propertyRepository: PropertyRepository,
    override val featureFlagRepository: FeatureFlagRepository,
    override val roomRateUtils: RoomRateUtils,
    private val bookingSharedRepo: BookingSharedPrefsRepository,
    private val roomRateRepository: RoomRateRepository,
    private val recentViewedRepository: RecentViewedRepository,
    private val configRepository: ConfigRepository,
    private val reservationUtils: ReservationUtils,
    private val dateResolver: MRTDateResolver,
    private val brandInfo: BrandInfo,
    private val analytics: RoomListAnalytics,
    private val tracker: RoomListTracker,
    savedStateHandle: SavedStateHandle,
) : MarriottBaseComposeViewModel<RoomListState, RoomListEvents, RoomListIntent>(analytics),
    RoomListDependencyProvider,
    RoomListChipsActions {

    override val nestedScope: CoroutineScope = viewModelScope

    companion object {
        const val REFRESH_ROOM_RATES = "refreshRoomRates"
    }

    private val bookingFlow = bookingRepository.booking()
    private var hasOfferRooms = false

    // used to check for the changes in booking model that would affect rates.
    private var cachedPropertyInfo: PropertyInfoModel? = null

    private var isMGPSearchModalsEnabled: Boolean =
        FeatureFlagEntry.MGP_SEARCH_MODALS_REDESIGN.defaultValueAsBoolean
    private var isMandatoryFeesTooltipEnabled: Boolean =
        FeatureFlagEntry.MANDATORY_FEES_TOOLTIP.defaultValueAsBoolean

    val roomListChipsHelper: RoomListChipsHelper by lazy {
        RoomListChipsHelper(
            bookingRepository = bookingRepository,
            contentResolver = contentResolver,
            featureFlagRepository = featureFlagRepository,
            analytics = analytics,
            actions = this@LegacyRoomListViewModel,
            scope = ::viewModelScope,
            currentState = currentState::roomListChipsState,
            updateState = ::updateChipsStateState,
        )
    }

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
        initOfferToggleState()
    }

    override fun buildInitialState() = RoomListState()

    override fun processIntent(intent: RoomListIntent) {
        when (intent) {
            RoomListIntent.OnBackClicked -> onBackClicked()
            RoomListIntent.OnCustomBrandsHeaderButtonClicked -> onCustomBrandsHeaderButtonClicked()
            RoomListIntent.OnDatesClicked -> onDatesClicked()
            RoomListIntent.OnHotelClicked -> onHotelClicked()
            RoomListIntent.OnMandatoryFeesDetailsSelected -> onMandatoryFeesDetailsSelected()
            is RoomListIntent.OnRoomDetailsSelected -> onRoomDetailsSelected(intent.roomModel)
            is RoomListIntent.OnRoomSelected -> onRoomSelected(intent.roomTypeLowestRate)
            is RoomListIntent.OnRoomPicClicked -> onPicClicked(intent.roomTypeLowestRate)
            RoomListIntent.OnRoomsGuestsClicked -> onRoomsGuestsClicked()
            is RoomListIntent.OnErrorActionSelected -> onErrorActionSelected(intent.errorType)
            RoomListIntent.OnRefresh -> forceRefreshRoomsOnPullDown()
            is RoomListIntent.OnPointsChipToggled -> roomListChipsHelper.onPointsChipToggled(intent.isChecked)
            is RoomListIntent.OnStandardRatesChipToggled ->
                roomListChipsHelper.onStandardRatesChipToggled(intent.isChecked)

            RoomListIntent.OnSpecialRatesChipClicked -> roomListChipsHelper.onSpecialRatesChipClicked()
            is RoomListIntent.OnFilterButtonClicked -> roomListChipsHelper.onFilterButtonClicked(intent.filterLabel)
            is RoomListIntent.OnOfferToggle -> onOfferRoomsToggle(intent.offerToggled)
        }
    }

    private fun updateChipsStateState(updateFunction: RoomListChipsState.() -> RoomListChipsState) {
        updateState {
            copy(
                roomListChipsState = updateFunction(roomListChipsState),
            )
        }
    }

    /**
     * Populates the [BookingModel] with the attributes of the reservation tied to [confirmationNumber].
     * Displays full screen progress loader while fetching relevant information.
     *
     * @param confirmationNumber of the reservation to be modified
     */
    suspend fun initializeBookingFromReservation(confirmationNumber: String) =
        suspendCancellableCoroutine { continuation ->
            sendEvent(RoomListEvents.DisplayFullScreenProgressLoader(true))
            viewModelScope.launch {
                bookingRepository.createDeepLinkBookingModelFromTrip(confirmationNumber).collect {
                    when (it) {
                        is LoadingState.Success -> {
                            sendEvent(RoomListEvents.DisplayFullScreenProgressLoader(false))
                            continuation.resume(true)
                        }

                        is LoadingState.Error -> {
                            sendEvent(RoomListEvents.DisplayFullScreenProgressLoader(false))
                            sendEvent(
                                RoomListEvents.DisplayErrorMessage(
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

    /**
     * Navigates to Room Filters screen for ERS properties
     */
    override fun onFilterButtonClicked() {
        viewModelScope.launch {
            val allAttributes = roomRateRepository.allRoomAttributes
            if (allAttributes.isEmpty()) return@launch // only navigate if there are room attributes to filter by
            analytics.trackFilterClick()
            sendEvent(RoomListEvents.NavigateToFilters(allAttributes, currentState.selectedFilters))
        }
    }

    /**
     * Toggles whether or not the cash rates displayed should be Standard rates only.
     */
    override fun onStandardRatesChipToggled(isChecked: Boolean) {
        viewModelScope.launch {
            requestRoomRates(false)
        }
    }

    private fun onRoomDetailsSelected(roomModel: RoomProductModel?) {
        viewModelScope.launch {
            bookingRepository.updateRoomRate {
                copy(selectedRate = roomModel)
            }
            sendEvent(RoomListEvents.NavigateToRoomDetails)
        }
    }

    private fun onPicClicked(roomTypeLowestRate: RoomTypeLowestRate) {
        saveRateAndNavigate(roomTypeLowestRate)
    }

    private fun onRoomSelected(roomTypeLowestRate: RoomTypeLowestRate) {
        trackRoomSelected(roomTypeLowestRate)
        saveRateAndNavigate(roomTypeLowestRate)
    }

    private fun onMandatoryFeesDetailsSelected() {
        cachedPropertyInfo?.propertyCode?.let {
            sendEvent(RoomListEvents.NavigateToFeeDetails(propertyCode = it))
        }
    }

    private fun onErrorActionSelected(errorType: RoomListErrorScenario) {
        when (errorType) {
            CHANGE_FILTERS -> onFilterButtonClicked()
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

    fun onBackClicked() = sendEvent(RoomListEvents.NavigateBack)

    private fun onOfferRoomsToggle(offerRoomsToggled: Boolean) {
        updateState {
            copy(
                isShowingOfferOnlyRooms = offerRoomsToggled
            )
        }
    }

    fun onHotelClicked() {
        analytics.trackHotelDetailsClick()
        sendEvent(RoomListEvents.NavigateToHotelDetails)
    }

    fun onDatesClicked() {
        analytics.trackCalendarClick()

        viewModelScope.launch {
            val search = bookingFlow.first().search
            // CNAPP-1369 MBOP flow show the flexible calendar by default
            if (search.flexibleDate || search.area.offer != null) {
                sendEvent(RoomListEvents.NavigateToFlexCalendar)
            } else {
                sendEvent(RoomListEvents.NavigateToCalendar)
            }
        }
    }

    fun onRoomsGuestsClicked() {
        analytics.trackRoomsAndGuestClick()
        sendEvent(RoomListEvents.NavigateToRoomsAndGuests(isMGPSearchModalsEnabled))
    }

    /**
     * Navigates user to custom brands bottom sheet
     */
    fun onCustomBrandsHeaderButtonClicked() {
        cachedPropertyInfo?.brandCode?.let { brandCode ->
            val brandName = CustomBrand.getBrandNameFromCode(brandCode).orEmpty()
            analytics.trackCustomBrandsHeaderButtonClick(brandName)

            sendEvent(RoomListEvents.NavigateToCustomBrandInfo(brandCode, analytics.pageName()))
        }
    }

    /**
     * Applies the [selectedFilters] to the Rooms displayed AND then refreshes the rooms.
     */
    fun updateFilters(
        selectedFilters: List<String>,
        forceRefresh: Boolean = false
    ) = viewModelScope.launch {
        val previousFilters = currentState.selectedFilters
        roomListChipsHelper.updateFilterCount(
            count = selectedFilters.size,
            isFilterAvailable = roomRateRepository.allRoomAttributes.isNotEmpty()
        )
        updateState { copy(selectedFilters = selectedFilters) }

        requestRoomRates(forceRefresh)

        if (selectedFilters != previousFilters) {
            // only submit analytics if the chosen filters changed
            val filterNames = roomRateRepository.allRoomAttributes.filter {
                selectedFilters.contains(it.id)
            }.joinToString(separator = "|") { it.name.orEmpty() }
            analytics.trackFilterApply(filterNames)
        }

        updateState {
            copy(isRefreshing = false)
        }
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
        updateFilters(selectedFilters = emptyList(), forceRefresh = true)
    }

    /**
     * Force refresh on pulldown and keep all currently selected filters
     */
    private fun forceRefreshRoomsOnPullDown() {
        updateState {
            copy(isRefreshing = true)
        }
        updateFilters(selectedFilters = currentState.selectedFilters, forceRefresh = true)
    }

    private fun saveRateAndNavigate(roomType: RoomTypeLowestRate) = viewModelScope.launch {
        // When room card clicked with Offer-Only toggle on, remove non-offer products
        val roomTypeLA = when {
            currentState.isShowingOfferOnlyRooms -> roomType.copy(roomProducts = roomType.getOfferOnlyRoomProducts())
            else -> roomType
        }
        bookingRepository.updateRoomRate { copy(selectedRoom = roomTypeLA) }
        analytics.trackSelectRoomClick()
        sendEvent(RoomListEvents.NavigateToRateListPage)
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
                trackPropertyAndBooking(propertyInfo, booking)

                val customBrandInfo: CustomBrandHeaderInfo? = getCustomBrandHeaderInfo(propertyInfo)

                val hotelNameContentDescription = customBrandInfo?.let { brandInfo ->
                    "${propertyInfo.propertyName}, ${brandInfo.customBrandDescription}"
                } ?: "${propertyInfo.propertyName}, ${
                    contentResolver.getString(
                        R.string.MOBILE_KEY_SHARED_KEY_HOTEL_DETAILS_LINK
                    )
                }"

                val brandLogo = brandInfo.getBrandLogo(
                    brandCode = propertyInfo.brandCode,
                    propertyCode = propertyInfo.propertyCode,
                    propertyHasUniqueLogo = propertyInfo.hasUniqueLogo,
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
                    RoomListEvents.DisplayError(
                        message = contentResolver.getString(R.string.GENERAL_RETRY_MESSAGE),
                        navigateBack = true
                    )
                )
                CrashReporter.logWarning(
                    title = TRANSACTION_LOADING,
                    message = TRANSACTION_ROOM_LIST_PROPERTY_INFO_FAILURE,
                    properties = CrashReporter.getErrorInfo(error = loadingState.getApiError()),
                )
            }
        }
    }

    private fun trackRoomList(rooms: List<RoomTypeLowestRate>) {
        viewModelScope.launch {
            val selectedAttributes = roomRateRepository.allRoomAttributes
                .filter { currentState.selectedFilters.contains(it.id) }
            tracker.trackRoomListInfo(
                roomSize = rooms.size,
                booking = bookingFlow.first(),
                selectedAttributes = selectedAttributes,
            )
        }
    }

    private fun trackRoomSelected(roomTypeLowestRate: RoomTypeLowestRate) {
        tracker.trackRoomSelected(roomTypeLowestRate)
    }

    private fun trackPropertyAndBooking(
        propertyInfo: PropertyInfoModel,
        booking: BookingModel
    ) {
        tracker.trackMarshaCode(marshaCode = propertyInfo.propertyCode)
        analytics.trackState(propertyInfo.propertyCode, booking)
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
                sendEvent(RoomListEvents.NavigateToStudioRes)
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
                        RoomListEvents.NavigateToCustomBrandInfo(
                            brandCode = brandCode,
                            pageName = analytics.pageName(),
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
                startDate = booking.search.startDate,
                endDate = booking.search.endDate,
                dateFormat = R.string.DATE_MONTH_SINGLE_DAY_SHORT,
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
                        sendEvent(RoomListEvents.DisplayContinueWithoutPetsDialog)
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
                hasOfferRooms = it.search.area.offer != null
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
            isMGPSearchModalsEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MGP_SEARCH_MODALS_REDESIGN
            )
            isMandatoryFeesTooltipEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MANDATORY_FEES_TOOLTIP
            )
        }
    }

    private fun initOfferToggleState() {
        viewModelScope.launch {
            val shouldOfferInitialToggleOn = bookingFlow.first().search.area.offer != null
            updateState {
                copy(isShowingOfferOnlyRooms = shouldOfferInitialToggleOn)
            }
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
                booking = booking,
                selectedFilters = currentState.selectedFilters,
                forceRefresh = forceRefresh,
            )
        }
    }

    private fun showSkeletonLoaderOnRooms() {
        val skeletonItems = listOf(RoomListSkeletonItem())
        updateState {
            copy(
                roomCardListItems = skeletonItems,
                offerCardListItems = skeletonItems
            )
        }
    }

    private suspend fun LegacyRoomListViewModel.handleRoomProductsError(
        loadingState: LoadingState.Error<List<RoomTypeLowestRate>>
    ) {
        trackRoomList(emptyList())
        val errorType = getErrorType(loadingState)
        val maxNumberMessage = getMaxOccupancyMessage(errorType)
        showError(errorType, maxNumberMessage)

        CrashReporter.endTransactionTimerProperty(
            transactionTag = TRANSACTION_LOADING,
            timePropertyKey = TIMER_SCREEN_LOAD,
        )
        endEmbraceMoment(
            endReason = TRANSACTION_FAILED,
            maxOccupancyExceeded = errorType == EDIT_GUESTS,
            apiError = loadingState.error
        )
        CrashReporter.logWarning(
            title = TRANSACTION_LOADING,
            message = TRANSACTION_ROOM_LIST_FAILURE,
            properties = CrashReporter.getErrorInfo(error = loadingState.error),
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
            RoomListEvents.DisplayError(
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
        errorType: RoomListErrorScenario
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
    ): RoomListErrorScenario {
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
     * Checks currently selected filters against available filters and removes any not in available
     * filters, then updates filters if filters have changed in any way
     */
    private fun compareCurrentAndAvailableFilters() {
        val availableFilters = roomRateRepository.allRoomAttributes.map { it.id }
        val updatedFilters = currentState.selectedFilters.filter {
            availableFilters.contains(it)
        }

        if (updatedFilters != currentState.selectedFilters) {
            updateFilters(selectedFilters = updatedFilters)
        }
    }

    /**
     * Builds the Room Cards UI based on the types of [rooms] available.
     */
    @SuppressWarnings("LongMethod")
    private fun processRooms(rooms: List<RoomTypeLowestRate>) = viewModelScope.launch {
        trackRoomList(rooms)
        if (rooms.isEmpty()) {
            // successful response but emptyList --> no rooms match applied filters
            showError(CHANGE_FILTERS)
            return@launch
        }

        compareCurrentAndAvailableFilters()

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

        val isWithOffer = bookingFlow.first().search.area.offer != null

        val roomTypeItems = rooms.buildRoomTileItems(isLuxuryHotel)
        val roomListItems = mutableListOf<RoomListComposeItem>().apply {
            AccessibleRoomMessageItem.getMessageItem(
                isERS = roomRateRepository.isErs,
                hasAccessibleRoomAttributes = roomRateRepository.hasAccessibleRoomAttributes,
                isMaxHotel = isMaxHotel
            )?.let {
                // add if there is a relevant accessibility message to display to user
                add(it)
            }
            if (isWithOffer) {
                add(RoomListOfferToggleItem())
            }
            addAll(roomTypeItems)
        }

        if (isWithOffer) {
            var offerListItems = roomListItems.filter {
                when {
                    it is RoomTileItem -> it.roomTypeLowestRate.hasOffer
                    else -> true
                }
            }
            if (!offerListItems.any { it is RoomTileItem }) {
                // Handle MBop error NEW_DATES here, since it does not affect ALL_ROOMS
                offerListItems = offerListItems + RoomListErrorMessageItem(errorType = NEW_DATES)
            }
            updateState {
                copy(
                    offerCardListItems = offerListItems,
                )
            }
        } else {
            updateState {
                // User can remove offer cluster code, so reset it
                copy(isShowingOfferOnlyRooms = false)
            }
        }

        roomListChipsHelper.updateRoomTypeChip(roomRateRepository.allRoomAttributes.isNotEmpty())
        updateState {
            copy(
                roomCardListItems = roomListItems,
            )
        }

        CrashReporter.endTransactionTimerProperty(TRANSACTION_LOADING, TIMER_SCREEN_LOAD)
        bookingFlow.first().search.logRLMBreadcrumb(
            currentClass = this@LegacyRoomListViewModel::class.java,
            methodName = TRANSACTION_LOADING,
            maxNumberInRooms = cachedPropertyInfo?.maxNumberInRooms,
            dateResolver = dateResolver,
        )

        endEmbraceMoment(
            endReason = TRANSACTION_COMPLETED,
            isERS = roomRateRepository.isErs,
            totalProductCount = rooms.size
        )
    }

    /**
     * Update this property's most recently viewed time.
     */
    private suspend fun updateLastViewedTime(propertyInfo: PropertyInfoModel) {
        recentViewedRepository.updatePropertyLatestViewTime(propertyInfo.propertyCode)
    }

    private suspend fun List<RoomTypeLowestRate>.buildRoomTileItems(
        isLuxuryHotel: Boolean
    ): List<RoomTileItem> =
        map { roomType ->
            RoomTileItem(
                mandatoryFeeLabel = roomType.dailyMandatoryFeeRate?.let {
                    roomRateUtils.getMandatoryFeeLabel(it)
                },
                roomTypeLowestRate = roomType,
                mandatoryFeeTooltipFFEnabled = isMandatoryFeesTooltipEnabled,
                isLuxuryHotel = isLuxuryHotel,
            )
        }

    /**
     * With the redesign for MBop Offer case, error ui will be like:
     * 1. RETRY or EDIT_GUESTS: just show Error Info without AccessibleRoomMessage or RoomListOfferToggle ui
     * 2. CHANGE_FILTERS: Room list page's data must have been fetched successfully,but user selected filters which
     *    leads to empty rooms, so just keep AccessibleRoomMessage or RoomListOfferToggle ui if any
     * 3. NEW_DATES: for ALL_ROOMS case, it happens only if error occurs when fetching room list data And we need to
     *    keep AccessibleRoomMessage if any, and RoomListOfferToggle ui if it has MBop offer. See Jira ticket:
     *    CNAPP-4550.
     *    For MBOP_ROOMS case, it could also happen if we have no MBop rooms, but this case is handled separately,
     *    because it does not affect ALL_ROOMS case.
     */
    private fun showError(errorType: RoomListErrorScenario, maxOccupancyMessage: String? = null) {
        roomListChipsHelper.updateRoomTypeChip(roomRateRepository.allRoomAttributes.isNotEmpty())
        if (!hasOfferRooms) {
            updateState {
                copy(
                    roomCardListItems = listOf(
                        RoomListErrorMessageItem(
                            errorType = errorType,
                            maxOccupancyError = maxOccupancyMessage,
                        )
                    )
                )
            }
            return
        }

        val itemsOnError = when (errorType) {
            RETRY, EDIT_GUESTS -> listOf(
                RoomListErrorMessageItem(errorType = errorType, maxOccupancyError = maxOccupancyMessage)
            )

            CHANGE_FILTERS -> currentState.roomCardListItems.filter { item ->
                item is AccessibleRoomMessageItem || item is RoomListOfferToggleItem
            } + RoomListErrorMessageItem(errorType = errorType, maxOccupancyError = maxOccupancyMessage)

            NEW_DATES -> currentState.roomCardListItems.filterIsInstance<AccessibleRoomMessageItem>() +
                listOf(
                    RoomListOfferToggleItem(),
                    RoomListErrorMessageItem(errorType = errorType, maxOccupancyError = maxOccupancyMessage)
                )
        }
        updateState {
            copy(
                roomCardListItems = itemsOnError,
                offerCardListItems = itemsOnError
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
                    isERS = isERS,
                    totalProductCount = totalProductCount,
                    apiError = apiError,
                    maxOccupancyExceeded = maxOccupancyExceeded,
                )
            )
        }
    }
}
