package com.marriott.mrt.v10.features.search.sub_features.location_input.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.location.LocationFailure
import com.marriott.mrt.v10.core.location.LocationManager
import com.marriott.mrt.v10.core.location.LocationNoGPS
import com.marriott.mrt.v10.core.location.LocationNoPermissions
import com.marriott.mrt.v10.core.location.LocationSuccess
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.search.LocationModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel.SearchUIMode
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PreLoadPropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.ratetype.RateTypeRepository
import com.marriott.mrt.v10.core.repositories.rooms_rates.RoomRateRepository
import com.marriott.mrt.v10.core.repositories.search.PickUpWhereYouLeftOffRepository
import com.marriott.mrt.v10.core.repositories.search.RecentBookingSearchRepository
import com.marriott.mrt.v10.core.repositories.search.RecentViewedRepository
import com.marriott.mrt.v10.core.repositories.search.SearchRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.diffUtil
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import com.marriott.mrt.v10.features.booking.common.SearchResultsUtils
import com.marriott.mrt.v10.features.booking.sub_features.search_location.view_model.SearchLocationAnalytics
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.adapter_item.LocationInputRecentlyViewedTileItemActions
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
@ExperimentalCoroutinesApi
class LocationInputViewModel @Inject constructor(
        private val bookingRepository: BookingRepository,
        private val searchRepository: SearchRepository,
        private val contentResolver: MRTContentResolver,
        private val tripsContentProvider: TripsContentProvider,
        private val pickUpWhereYouLeftOffRepository: PickUpWhereYouLeftOffRepository,
        private val propertyRepository: PropertyRepository,
        private val tripsRepository: TripsRepository,
        private val roomRateRepository: RoomRateRepository,
        private val rateTypeRepository: RateTypeRepository,
        private val dttBookingUtils: DTTBookingUtils,
        private val preLoadPropertyRepository: PreLoadPropertyRepository,
        private val configRepository: ConfigRepository,
        private val analytics: LocationInputAnalytics,
        private val searchLocationAnalytics: SearchLocationAnalytics,
        private val authManager: AuthManager,
        private val locationManager: LocationManager,
        private val dateResolver: MRTDateResolver,
        recentBookingSearchRepository: RecentBookingSearchRepository,
        recentViewedRepository: RecentViewedRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        private val searchResultsUtils: SearchResultsUtils,
        private val cityPickListAnalytics: CityPickListAnalytics
) : MarriottBaseViewModel<LocationInputState, LocationInputEvents>(analytics),
    LocationSuggestionsActions,
    RecentSearchActions,
    PickUpWhereYouLeftOffActions,
    LocationInputRecentlyViewedTileItemActions {

    override val nestedScope: CoroutineScope = viewModelScope
    private var shouldProceedSearchFlow = false

    /*initialize the Pick Up Where You Left Off(PUWYLO) nested view model which will display a users'
    most recent abandoned booking(if applicable).*/
    private val puwyloNestedViewModel: PickUpWhereYouLeftOffNestedViewModel by lazy {
        PickUpWhereYouLeftOffNestedViewModel(
                contentResolver = contentResolver,
                propertyRepository = propertyRepository,
                roomRateRepository = roomRateRepository,
                rateTypeRepository = rateTypeRepository,
                dttBookingUtils = dttBookingUtils,
                bookingRepository = bookingRepository,
                pickUpWhereYouLeftOffRepository = pickUpWhereYouLeftOffRepository,
                tripsContentProvider = tripsContentProvider,
                dateResolver = dateResolver,
                actions = this@LocationInputViewModel
        )
    }

    //initialize the recent search nested view model
    private val recentSearchNestedViewModel: RecentSearchNestedViewModel by lazy {
        RecentSearchNestedViewModel(
                bookingRepository = bookingRepository,
                recentBookingSearchRepository = recentBookingSearchRepository,
                analytics = searchLocationAnalytics,
                actions = this@LocationInputViewModel,
                dateResolver = dateResolver
        )
    }

    //initialize the locationSuggestions nestedVM
    val locationSuggestionsVM: LocationSuggestionsNestedViewModel by lazy {
        LocationSuggestionsNestedViewModel(
                bookingRepository = bookingRepository,
                searchRepository = searchRepository,
                configRepository = configRepository,
                contentResolver = contentResolver,
                actions = this@LocationInputViewModel
        )
    }

    private val cityPickListViewModel: CityPickListNestedViewModel by lazy {
        CityPickListNestedViewModel(
                preLoadPropertyRepository = preLoadPropertyRepository,
                dateResolver = dateResolver,
                bookingRepository = bookingRepository,
                cityPickListAnalytics = cityPickListAnalytics,
                locationInputAnalytics = analytics,
                actions = this@LocationInputViewModel
        )
    }

    private var isPUWYLOEnabled =
            FeatureFlagEntry.PICK_UP_WHERE_YOU_LEFT_OFF_SEARCH_FEATURE.defaultValueAsBoolean

    //Pass through functions for nested VM(s)
    fun onLocationInputQueryTextChanged(newQuery: String) =
            locationSuggestionsVM.onLocationInputQueryTextChange(newQuery)

    fun onTileItemSelected(item: LocationInputOptionItem) =
            locationSuggestionsVM.onTileItemSelected(item.placeId ?: "", item.headlineText)

    fun onClearQueryTextClicked() {
        analytics.trackUri("ClearSearch", MarriottAnalyticsConstants.Common.Value.LOC_HEADER, "Clear Search")
        locationSuggestionsVM.onClearQueryTextClicked()
    }

    fun onRecentSearchClick(id: String) {
        analytics.trackSearchType("RecentSearchesClick", "Recent Search")
        recentSearchNestedViewModel.onRecentSearchClick(id)
    }

    /**
     * Forwards the resolved landing destination so the recent search nested view model knows
     * whether the "run a search with the restored recent search criteria" flow is supported
     * for the screen this dialog was opened from (home / home signed out / search results).
     */
    fun onLandingDestinationResolved(isSupportedLandingDestination: Boolean) {
        recentSearchNestedViewModel.onLandingDestinationResolved(isSupportedLandingDestination)
    }

    fun onDeleteButtonClick(id: String) {
        analytics.trackUri(
                "DeleteAnyRecentSearches",
                MarriottAnalyticsConstants.Common.Value.LOC_BODY,
                "Delete Any Recent Searches"
        )
        recentSearchNestedViewModel.onDeleteButtonClick(id)
    }

    fun onDeleteAllButtonClick() {
        analytics.trackUri(
                "ClearAllRecentSearches",
                MarriottAnalyticsConstants.Common.Value.LOC_BODY,
                "Clear Recent Searches"
        )
        sendEvent(LocationInputEvents.NavigateToConfirmationDeletionSearchHistoryPage)
    }

    fun onEnableRecentSearchesDeleteMode() {
        analytics.trackUri(
                "EnableRecentSearchesDeleteMode",
                MarriottAnalyticsConstants.Common.Value.LOC_BODY,
                "Recent Searches Delete Mode"
        )
    }

    fun onCityItemClick(topCity: UiTopCityItem) {
        analytics.trackSearchFilters("TopCityClick", "City Search")
        cityPickListViewModel.onCityItemClick(topCity)
    }

    // map of generic items and its position for dynamic view update
    private val displayMap: MutableMap<Int, List<GenericItem>> = LinkedHashMap()

    init {
        viewModelScope.launch {
            locationSuggestionsVM.viewStateFlow.collect {
                when (it.viewState) {
                    LocationInputViewStates.SEARCH_QUERY -> {
                        updateState {
                            copy(
                                    searchQuery = it.searchQuery
                            )
                        }
                    }

                    LocationInputViewStates.LOCATION_INPUT_SUGGESTIONS -> {
                        handleLocationSuggestionsItems(it.locationInputOptionItems)
                    }

                    LocationInputViewStates.NONE -> {}
                }
            }
        }
        viewModelScope.launch {
            isPUWYLOEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.PICK_UP_WHERE_YOU_LEFT_OFF_SEARCH_FEATURE
            )
            if (isPUWYLOEnabled && authManager.isUserSignedIn()) {
                deleteInvalidPickUpWhereYouLeftOffRecords()
                puwyloNestedViewModel.puwyloViewStateFlow.collect {
                    stageItemForDisplay(
                            LocationInputViewOrder.PUWYLO_POSITION,
                            it.puwyloTileItems
                    )
                }
            }
        }
        viewModelScope.launch {
            recentSearchNestedViewModel.recentSearchViewStateFlow.collect {
                handleRecentSearchItems(it.recentSearchItems)
            }
        }
        viewModelScope.launch {
            recentViewedRepository.buildLocationInputRecentlyViewedCarousel(
                    actions = this@LocationInputViewModel
            ).collectLatest {
                stageItemForDisplay(
                        LocationInputViewOrder.RECENTLY_VIEWED_POSITION,
                        listOf(it)
                )
            }
        }
        viewModelScope.launch {
            cityPickListViewModel.cityPickListViewStateFlow.collectLatest {
                handleCityPickupList(
                        it.citiesListItems,
                        it.lettersList,
                        it.topCities,
                )
            }
        }
    }

    override fun buildInitialState() = LocationInputState(
            isLocationPermissionNotAllowed = needsLocationPermissions()
    )

    /**
     * Handles selection of a recently viewed item.  If the item is a property, we navigate to hotel details.
     * If the item is a group event, we navigate to the group reservation landing page.
     */
    override fun onRecentlyViewedItemClicked(
            type: RecentViewedRepository.RecentlyViewedType, itemCode: String
    ) {
        searchLocationAnalytics.trackRecentlyViewed()
        when (type) {
            RecentViewedRepository.RecentlyViewedType.PROPERTY -> {
                sendEvent(LocationInputEvents.NavigateToHotelDetails(itemCode))
            }

            RecentViewedRepository.RecentlyViewedType.EVENT -> {
                sendEvent(LocationInputEvents.NavigateToEventDetails(itemCode))
            }
        }
    }

    /**
     * Checks the users active trips to ensure that we do not show a user a property they have
     * already booked, as well as deletes any invalid pick up where you left off records(i.e, search
     * dates have past, or record is over 30 days old).
     */
    private fun deleteInvalidPickUpWhereYouLeftOffRecords() = viewModelScope.launch {
        if (authManager.customerId?.isNotEmpty() == true) {
            val activeTrips = tripsRepository.getTrips(
                    TripStatus.ACTIVE
            ).observeTrips().filterTerminalValues().first().value()?.trips

            val propertyCodes = activeTrips?.map { it.propertyCode }.orEmpty()
            pickUpWhereYouLeftOffRepository.deleteInvalidRecords(propertyCodes)
        }
    }

    /**
     * Populate the display map with the different tiles to display based on view order.
     * Updates the UI based on whether there are auto-suggestions. By default the chip tiles will
     * always be present when there are no auto-suggestions.
     */
    private fun stageItemForDisplay(
            key: Int,
            item: List<GenericItem>
    ) {
        displayMap[key] = item
        if (!displayMap[LocationInputViewOrder.LOCATION_SUGGESTIONS_POSITION].isNullOrEmpty()) {
            val locationSuggestions = displayMap.getValue(
                    LocationInputViewOrder.LOCATION_SUGGESTIONS_POSITION
            )
            updateState {
                copy(
                        locationInputListItems = currentState.locationInputListItems diffUtil locationSuggestions
                )
            }

        } else {
            // Sort the displayMap by keys to ensure the correct order
            val sortedItems = displayMap.toSortedMap().values.flatten()
            updateState {
                copy(
                        locationInputListItems = currentState.locationInputListItems diffUtil sortedItems
                )
            }
        }
    }

    private fun handleLocationSuggestionsItems(
            locationInputOptionItems: List<LocationInputOptionItem>
    ) {
        updateState {
            copy(
                    locationInputOptionItems = locationInputOptionItems
            )
        }
    }

    private fun handleRecentSearchItems(
            recentSearchItems: List<RecentSearchItem>
    ) {
        updateState {
            copy(
                    recentSearchItems = recentSearchItems,
                    isRecentSearchLoading = false
            )
        }
    }


    /**
     * Clear out the selected property model, and sets the pick up where you left off flow
     * variable to false.
     */
    fun clearSelectedProperty() = viewModelScope.launch {
        bookingRepository.updateArea(shouldSave = false) {
            copy(isPickUpWhereYouLeftOffFlow = false, property = null)
        }
    }

    /**
     * Navigates back to the previous screen.
     */
    fun onCancelSearchClicked() {
        analytics.trackUri("CancelClick", MarriottAnalyticsConstants.Common.Value.LOC_HEADER, "Cancel")
        sendEvent(LocationInputEvents.OnCancelSearch)
    }

    fun onLocationClick() {
        analytics.trackSearchType("CurrentLocationClick", "Nearby List Search")
        viewModelScope.launch {
            shouldProceedSearchFlow = true
            if (currentState.isLocationPermissionNotAllowed) {
                sentLocationRationaleDialog()
            } else {
                proceedLocationPermissionRequestAndSearchLogic(SearchUIMode.ListView)
            }
        }
    }

    fun onMapViewClick() {
        analytics.trackSearchType("MapClick", "Nearby Map Search")
        viewModelScope.launch {
            shouldProceedSearchFlow = true
            if (currentState.isLocationPermissionNotAllowed) {
                sentLocationRationaleDialog()
            } else {
                proceedLocationPermissionRequestAndSearchLogic(SearchUIMode.MapView)
            }
        }
    }

    /**
     * To Check if it is location permission request dialog
     * Returns true if it is.
     */
    fun isLocationPermissionRequestResult(titleRes: Int): Boolean =
            searchResultsUtils.isLocationPermissionRequestResult(titleRes)

    fun handleLocationPromissionGrantedFlow(isGranted: Boolean) {
        viewModelScope.launch {
            updateState {
                copy(
                        isLocationPermissionNotAllowed = !isGranted
                )
            }
            shouldProceedSearchFlow = false
            proceedLocationPermissionRequestAndSearchLogic()
            sendEvent(LocationInputEvents.DisplayFullScreenProgressLoader(false))
        }
    }


    private fun needsLocationPermissions() = locationManager.needsLocationPermissions()

    fun onLocationPermissionRequest() {
        sentLocationRationaleDialog()
    }

    private fun sentLocationRationaleDialog() {
        sendEvent(
                LocationInputEvents.ShowLocationRationaleDialog(
                        titleRes = R.string.SEARCH_LOCATION_SERVICES_DISABLED_CN,
                        contentRes = R.string.LOCATION_DIALOG_SUBTITLE_CN,
                        buttonRes = R.string.LOCATION_DIALOG_POSITIVE
                )
        )
    }

    /**
     * Checks if the request for current location returns success, permission denied, or no gps.
     * Updates the location model and navigates to either standard calendar or Your Search if
     * permission granted and user has gps enabled.
     */
    private suspend fun proceedLocationPermissionRequestAndSearchLogic(
            searchUIMode: SearchUIMode = SearchUIMode.ListView
    ) {
        when (val location = locationManager.requestCurrentLocation()) {
            is LocationSuccess -> {
                if (shouldProceedSearchFlow) {
                    //If the user granted location permissions process current location
                    val locationModel = LocationModel.buildNearby(location, contentResolver)

                    updateLocationModel(locationModel, searchUIMode)
                    if (searchUIMode == SearchUIMode.MapView) {
                        sendEvent(LocationInputEvents.NavigateToMapView)
                    } else {
                        sendEvent(LocationInputEvents.NavigateBack)
                    }
                }
            }

            is LocationNoGPS -> {
                //User has their location services turned off, prompt them to turn them on
                sendEvent(LocationInputEvents.LocationDisabledError)
            }

            is LocationNoPermissions -> {
                //User denied location permission, alert them this action needs permissions granted
                sendEvent(LocationInputEvents.LocationPermissionError)
            }

            is LocationFailure -> {
                //Fail silently
                sendEvent(LocationInputEvents.DisplayFullScreenProgressLoader(false))
            }
        }
    }

    fun applyStagingChange(pointsRatesEnabled: Boolean = false) {
        viewModelScope.launch {
            if (pointsRatesEnabled) {
                val bookingModel = bookingRepository.booking().first()
                bookingRepository.updateStaging(false) {
                    copy(
                            rateNameCodes = bookingModel.search.rateNameCodes
                    )
                }
            }
            bookingRepository.applyStagedChanges()
            sendEvent(LocationInputEvents.NavigateToSearchResults)
        }
    }

    /**
     * Updates the location model to be the user's current location. Updates the search query to
     * the localized text string "Current Location".
     *
     * @param locationModel: the location model for the user's current location
     */
    private suspend fun updateLocationModel(
            locationModel: LocationModel,
            searchUIMode: SearchUIMode = SearchUIMode.ListView
    ) {
        val bookingFlow = bookingRepository.booking().first()

        bookingFlow.staging.area.let { area ->
            val isSearchEdited =
                    area.location?.locationName != locationModel.locationName
            val updatedLocation = locationModel.copy(isAutoSuggestion = false)
            bookingRepository.updateStaging(shouldSave = false) {
                copy(
                        searchUIMode = searchUIMode,
                        isSearchEdited = isSearchEdited,
                        area = area.copy(
                                location = updatedLocation,
                                property = null
                        )
                )
            }
        }

        bookingFlow.let { updatedBooking ->
            bookingRepository.saveToDisk(updatedBooking)
        }
    }

    /** CITY pickup list start**/
    private fun handleCityPickupList(
            citiesListItems: List<CityItem>,
            lettersList: List<String>,
            topCities: List<TopCityItem>,
    ) {
        val (withImageItems, withoutImageItems) = topCities.groupTopCities()
        updateState {
            copy(
                    citiesListItems = citiesListItems,
                    lettersList = lettersList,
                    topImageCityItems = withImageItems,
                    topTextCityItems = withoutImageItems,
                    isCityListLoading = false
            )
        }
    }

    private fun List<TopCityItem>.groupTopCities(): Pair<List<UiTopCityItem>, List<UiTopCityItem>> {
        return map {
            UiTopCityItem(
                    cityName = it.cityName,
                    imageUrl = it.imageUrl
            )
        }.partition { item ->
            item.imageUrl != null
        }
    }
    /** CITY pickup list end**/
}
