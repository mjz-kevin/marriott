package com.marriott.mrt.v10.features.search.sub_features.location_input.view_model

import androidx.lifecycle.asFlow
import com.marriott.mrt.core.vm.MarriottNestedViewModel
import com.marriott.mrt.core.vm.NestedVMProvider
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.search.RecentBookingSearchRepository
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.sub_features.search_location.view_model.SearchLocationAnalytics
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class RecentSearchNestedViewModel(
        private val bookingRepository: BookingRepository,
        private val recentBookingSearchRepository: RecentBookingSearchRepository,
        private val analytics: SearchLocationAnalytics,
        private val actions: NestedVMProvider<LocationInputEvents>,
        private val dateResolver: MRTDateResolver
) : MarriottNestedViewModel<RecentSearchState>(actions) {

    val recentSearchViewStateFlow = viewState.asFlow().distinctUntilChanged()

    /**
     * Whether the screen this location input dialog was opened from supports running a search
     * with the restored recent search criteria (home / home signed out / search results).
     * Resolved by the hosting fragment once the back stack entry is known.
     */
    private var isSupportedLandingDestination = false

    init {
        addRecentSearchTiles()
    }

    override fun buildInitialState() = RecentSearchState()

    /**
     * Records whether the landing destination supports the restored-recent-search flow.
     */
    fun onLandingDestinationResolved(isSupported: Boolean) {
        isSupportedLandingDestination = isSupported
    }

    /**
     * Handles on click navigation events when the user clicks on a recent search tile item.
     * Navigates the user to either the search results page, your search, or the
     * calendar.
     *
     * @param id: the primary key to identify the recent search stored in the Dao
     */
    fun onRecentSearchClick(id: String) {
        if (isSupportedLandingDestination) {
            analytics.trackRecentSearches()
            actions.sendEvent(LocationInputEvents.NavigateBackWithRecentSearch(recentSearchId = id))
            return
        }
        scope.launch {
            recentBookingSearchRepository.getRecentBookingSearchesFlow().first()
                    .find { it.id == id }?.let { recentSearchModel ->
                        var restoredSearchModel = recentSearchModel.toBookingSearchModel(
                                existing = bookingRepository.getFreshBooking().staging,
                                existingOffer = null
                        )

                        if (restoredSearchModel.startDate == null) {
                            restoredSearchModel = restoredSearchModel.copy(
                                startDate = DateUtils.getTodayCalendar().timeInMillis,
                                endDate = DateUtils.getTomorrowCalendar().timeInMillis,
                            )
                        }

                        val bookingModel = bookingRepository.booking().first().copy(
                                staging = restoredSearchModel
                        )
                        bookingRepository.updateBooking { bookingModel }

                        analytics.trackRecentSearches()
                        actions.sendEvent(LocationInputEvents.NavigateBack)
                    }
        }
    }

    fun onDeleteButtonClick(id: String) {
        scope.launch {
            recentBookingSearchRepository.getRecentBookingSearchesFlow().first()
                    .find { it.id == id }?.let { recentSearchModel ->
                        recentBookingSearchRepository.deleteRecentBookingSearchEntry(
                                recentSearchModel
                        )
                    }
        }
    }

    /**
     * Adds the recent search tiles to the Location Input screen based on user's
     * past search history.
     */
    private fun addRecentSearchTiles() = scope.launch {
        recentBookingSearchRepository.getRecentBookingSearchesFlow().collect { searchModelList ->
            val recentSearchItems = searchModelList.map { recentSearchModel ->
                recentSearchModel.toRecentSearchItem(dateResolver)
            }

            updateState {
                copy(
                        recentSearchItems = recentSearchItems
                )
            }
        }
    }

}

interface RecentSearchActions : NestedVMProvider<LocationInputEvents>
