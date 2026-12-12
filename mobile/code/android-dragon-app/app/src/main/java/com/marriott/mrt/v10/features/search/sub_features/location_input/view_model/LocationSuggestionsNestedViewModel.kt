package com.marriott.mrt.v10.features.search.sub_features.location_input.view_model

import androidx.lifecycle.asFlow
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.cleanToEnglishAndChinese
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottNestedViewModel
import com.marriott.mrt.core.vm.NestedVMProvider
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.config.CitySuggestionMapping
import com.marriott.mrt.v10.core.persistence.models.search.LocationModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchLocationsModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.search.SearchRepository
import com.marriott.mrt.v10.core.repositories.search.observeLocation
import com.marriott.mrt.v10.core.util.CitySuggestionMappingUtils.resolveDisplayName
import com.marriott.mrt.v10.core.util.ValidationUtils
import com.marriott.mrt.v10.core.util.filterTerminalValues
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class LocationSuggestionsNestedViewModel(
        private val bookingRepository: BookingRepository,
        private val searchRepository: SearchRepository,
        private val configRepository: ConfigRepository,
        private val contentResolver: MRTContentResolver,
        private val actions: NestedVMProvider<LocationInputEvents>
) : MarriottNestedViewModel<LocationInputState>(actions) {

    private var searchJob: Job? = null
    private var sensitiveDestinationWordList: List<String>? = null
    private var citySuggestionMappings: Map<String, CitySuggestionMapping>? = null

    companion object {
        const val SEARCH_DELAY_MILLIS: Long = 500
        const val SEARCH_MIN_CHARACTERS_CHINESE = 1
        const val SEARCH_MIN_CHARACTERS_JAPANESE = 1
        const val SEARCH_MIN_CHARACTERS_KOREAN = 2
        const val SEARCH_MIN_CHARACTERS_DEFAULT = 3
    }

    val viewStateFlow = viewState.asFlow().distinctUntilChanged()

    init {
        initializeSelectedLocation()
        scope.launch {
            val config = configRepository.config().first()
            sensitiveDestinationWordList = config.sensitiveDestinationWordList
            citySuggestionMappings = config.citySuggestionMappings
        }
    }

    override fun buildInitialState() = LocationInputState()

    /**
     * Dispatches the event when the location item is selected
     */
    fun onTileItemSelected(
            placeId: String,
            headline: String
    ) {
        actions.sendEvent(LocationInputEvents.DisplayFullScreenProgressLoader(true))
        onLocationSuggestionSelected(placeId, headline)
    }

    /**
     * Clear the search query and auto-suggestions list.
     */
    fun onClearQueryTextClicked() {
        updateState {
            copy(
                    searchQuery = "",
                    viewState = LocationInputViewStates.SEARCH_QUERY

            )
        }
        updateState {
            copy(
                    locationInputOptionItems = emptyList(),
                    viewState = LocationInputViewStates.LOCATION_INPUT_SUGGESTIONS
            )
        }

    }

    fun onLocationInputQueryTextChange(newQuery: String) {
        updateState {
            copy(
                    searchQuery = newQuery,
                    viewState = LocationInputViewStates.SEARCH_QUERY
            )
        }
        if (searchJob?.isActive == true) {
            searchJob?.cancel()
        }

        searchJob = scope.launch {
            delay(SEARCH_DELAY_MILLIS)
            if (isQueryLongerThanMinCharsBasedOnLanguage(newQuery)
                && !containsSensitiveWords(newQuery)
            ) {
                searchRepository.getSearchLocations(newQuery)
                        .observeLocation().filterTerminalValues().first().value()
                        ?.let { location ->
                            updateLocationSuggestions(location)
                        } ?: run {
                    actions.sendEvent(
                            LocationInputEvents.DisplayErrorMessage(
                                    contentResolver.getString(
                                            R.string.OOPS_SOMETHING_WENT_WRONG
                                    )
                            )
                    )
                }
            } else {
                updateLocationSuggestions(SearchLocationsModel(queryText = newQuery))
            }

        }
    }

    /**
     * Uses the provided [SelectedPropertyModel] retrieved based on MARSHA code and
     * updates the [BookingModel]. Navigates to the next screen using
     * updated booking information.
     */
    private fun marshaCodeSearch(property: SelectedPropertyModel) {
        scope.launch {
            bookingRepository.updateArea {
                copy(
                        location = null,
                        property = property
                )
            }

            val bookingFlow = bookingRepository.booking().first()
            bookingFlow.let { updatedBooking ->
                bookingRepository.saveToDisk(updatedBooking)
                navigateToNextScreen(updatedBooking.staging.startDate)
            }
        }
    }

    /**
     * Updates the view state with the new query and builds the location suggestions from the
     * geolocation API.
     */
    private fun updateLocationSuggestions(searchLocations: SearchLocationsModel) {
        scope.launch {
            updateState {
                copy(
                        searchQuery = searchLocations.queryText,
                        viewState = LocationInputViewStates.SEARCH_QUERY
                )
            }

            val locationSuggestions = mutableListOf<LocationInputOptionItem>()

            searchLocations.suggestions.forEachIndexed { index, model ->
                val displayName = resolveDisplayName(
                        query = searchLocations.queryText,
                        locationName = model.locationName,
                        mappings = citySuggestionMappings,
                )
                val item = LocationInputOptionItem(
                        headlineText = displayName,
                        placeId = model.id,
                        highlightIndex = getHighLightIndex(
                                displayName,
                                searchLocations.queryText
                        ),
                        isLastItem = index == searchLocations.suggestions.size - 1,
                )
                locationSuggestions.add(item)
            }
            //update parent VM with location suggestions
            updateState {
                copy(
                        locationInputOptionItems = locationSuggestions,
                        viewState = LocationInputViewStates.LOCATION_INPUT_SUGGESTIONS
                )
            }
        }
    }

    /**
     * Handles the selected location suggestion. If the API fails, display an error message.
     */
    private fun onLocationSuggestionSelected(placeId: String, headline: String) = scope.launch {
        searchRepository.getLocation(placeId, headline)
                .observeLocation().filterTerminalValues().first().let {
                    it.value()?.let { location ->
                        onLocationModelChanged(location)
                    } ?: run {
                        actions.sendEvent(
                                LocationInputEvents.DisplayFullScreenProgressLoader(false)
                        )
                        val errorMessage = it.getApiError()?.message ?: (
                                contentResolver.getString(R.string.OOPS_SOMETHING_WENT_WRONG)
                                )
                        actions.sendEvent(LocationInputEvents.DisplayErrorMessage(errorMessage))
                    }
                }
    }

    /**
     * Update [BookingModel] in [BookingRepository] with selected [LocationModel] and
     * remove the previous property selection, if there was one.
     * If the selected [LocationModel] is a property, then update the [SelectedPropertyModel] instead.
     * Then redirect to the appropriate screen.
     */
    private fun onLocationModelChanged(location: LocationModel) {
        scope.launch {
            searchRepository.refreshSearchLocationSessionID()

            val bookingFlow = bookingRepository.booking().first()

            // reset recent search id to allow new recent searches to appear on location input
            if (bookingFlow.staging.recentSearchId != null) {
                bookingRepository.updateStaging { copy(recentSearchId = null) }
            }

            // remove location.propertyCode check logic. Before search flow change, if the suggestion is property,
            // app should return as a property and open RLM page directly. Now whatever the suggestion is,
            // always open search result and show hotel list base on this location.
            bookingFlow.staging.area.let { area ->
                val isSearchEdited =
                        area.location?.locationPrimaryKey != location.locationPrimaryKey
                val updatedLocation = location.copy(isAutoSuggestion = true)
                bookingRepository.updateStaging(false) {
                    copy(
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
                navigateToNextScreen(updatedBooking.staging.startDate)
            }
        }
    }

    /**
     * Pre-fill the search query with the selected location and list of location suggestions.
     */
    private fun initializeSelectedLocation() = scope.launch {
        bookingRepository.booking().collect { booking ->
            val areaModel = booking.staging.area
            /*if user clicks on pick up where you left off card, we do not want to show the selected property
            in the search bar*/
            if (areaModel.isLocationOrPropertySelected && !booking.search.area.isPickUpWhereYouLeftOffFlow) {
                updateState {
                    copy(
                            searchQuery = "",
                            viewState = LocationInputViewStates.SEARCH_QUERY
                    )
                }
            }
        }
    }

    /**
     * Determines the correct next screen in the flow and navigates there.
     */
    private fun navigateToNextScreen(startDate: Long?) {
        actions.sendEvent(LocationInputEvents.DisplayFullScreenProgressLoader(false))
        val navEvent = when {
            startDate != null -> LocationInputEvents.NavigateBack
            else -> LocationInputEvents.NavigateToCalendar
        }
        actions.sendEvent(navEvent)
    }

    /**
     * Function returns the highlight text index if suggestion text contains the user query for
     * the search location suggestions.
     */
    private fun getHighLightIndex(suggestion: String, query: String): Pair<Int, Int> {
        //TODO the current behavior for this function is to map the whole string not by individual characters, checking with UX to verify this behavior is what we want
        val startIndex = suggestion.indexOf(query, ignoreCase = true)
        val endIndex = (startIndex.zeroOrNegativeToNull() ?: startIndex) + query.length
        return Pair(startIndex, endIndex)
    }

    /**
     * Determines if the search query is longer than the required character minimum,
     * based on the language of input text.
     */
    private fun isQueryLongerThanMinCharsBasedOnLanguage(query: String): Boolean =
            query.length >= when {
                ValidationUtils.isChineseInput(query) -> SEARCH_MIN_CHARACTERS_CHINESE
                ValidationUtils.isJapaneseInput(query) -> SEARCH_MIN_CHARACTERS_JAPANESE
                ValidationUtils.isKoreanInput(query) -> SEARCH_MIN_CHARACTERS_KOREAN
                else -> SEARCH_MIN_CHARACTERS_DEFAULT
            }

    private fun containsSensitiveWords(query: String): Boolean {
        val wordsList = sensitiveDestinationWordList.orEmpty()
        if (wordsList.isEmpty()) return false

        val cleanedQuery = query.cleanToEnglishAndChinese()

        return wordsList.any { words ->
            words.isNotBlank() && cleanedQuery.contains(words, ignoreCase = false)
        }
    }
}

interface LocationSuggestionsActions : NestedVMProvider<LocationInputEvents>
