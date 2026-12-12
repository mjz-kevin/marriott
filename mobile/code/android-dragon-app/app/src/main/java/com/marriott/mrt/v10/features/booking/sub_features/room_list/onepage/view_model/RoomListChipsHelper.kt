package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.NestedVMProvider
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_POINTS
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_STANDARD
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items.RoomFilterChipTileItem
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items.RoomFilterChipType
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items.SearchSpecialRatesChipTileItem
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsFilterActions
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsFilterCarouselTileItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Nested VM to encapsulate the logic of setting up the various chip button / filters
 * available on the Room List header.
 */
class RoomListChipsHelper(
    override val bookingRepository: BookingRepository,
    override val contentResolver: MRTContentResolver,
    override val featureFlagRepository: FeatureFlagRepository,
    private val analytics: RoomListAnalytics,
    private val tracker: RoomListOnePageTracker,
    private val actions: RoomListChipsActions,
    private val scope: () -> CoroutineScope,
    private val currentState: () -> RoomListChipsState,
    private val updateState: (RoomListChipsState.() -> RoomListChipsState) -> Unit,
) : RoomListChipsDependencyProvider,
    SearchResultsFilterActions {

    private val bookingFlow = bookingRepository.booking()

    // these are the chips that ALWAYS display by default but there are
    // other chips that may also be visible based on certain conditions
    private val chipsDisplayMap = mutableMapOf<Int, Any>(
        RoomListChipsViewOrder.USE_POINTS to RoomFilterChipTileItem(
            chipType = RoomFilterChipType.SEARCH_WITH_POINTS,
        ),
        RoomListChipsViewOrder.SPECIAL_RATES to SearchSpecialRatesChipTileItem(),
        RoomListChipsViewOrder.INCLUDE_TAXES_AND_FEES to RoomFilterChipTileItem(
            chipType = RoomFilterChipType.INCLUDE_TAXES_AND_FEES,
        )
    )

    private val standardChip by lazy {
        RoomFilterChipTileItem(
            chipType = RoomFilterChipType.STANDARD_CASH_RATES_ONLY,
        )
    }

    private val pointsRate by lazy {
        Pair(contentResolver.getString(R.string.SEARCH_RATE_POINTS), CODE_POINTS)
    }

    companion object {
        private const val DELAY = 100L
    }

    init {
        scope().launch {
            if (bookingFlow.first().search.isGroupEventSearch) {
                // remove points and special rates chips for group reservations
                chipsDisplayMap.remove(RoomListChipsViewOrder.USE_POINTS)
                chipsDisplayMap.remove(RoomListChipsViewOrder.SPECIAL_RATES)
                chipsDisplayMap.remove(RoomListChipsViewOrder.INCLUDE_TAXES_AND_FEES)
            } else if (featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.ROOM_LIST_STANDARD_RATES_FILTER
                )
            ) {
                // add the Standard Rates chip when the FF is ON
                chipsDisplayMap[RoomListChipsViewOrder.STANDARD_RATES] = standardChip
            }

            updateFilterChips()
        }
    }

    fun onSpecialRatesChipClicked() {
        analytics.trackSpecialRatesClick()
        tracker.trackSpecialRatesClick()
        scope().launch {
            actions.sendEvent(
                RoomListEvents.NavigateToSpecialRates(
                    featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MGP_SEARCH_MODALS_REDESIGN
                    )
                )
            )
        }
    }

    fun onPointsChipToggled(isChecked: Boolean) {
        scope().launch {
            val rateNameCodes = bookingFlow.first().search.rateNameCodes.let { rateCodes ->
                if (isChecked) {
                    rateCodes.toMutableList().plus(pointsRate)
                } else {
                    rateCodes.filter { it.second != CODE_POINTS }.ifEmpty {
                        listOf(contentResolver.getString(R.string.SEARCH_RATE_LOWEST_REGULAR) to CODE_STANDARD)
                    }
                }
            }
            bookingRepository.updateSearch { copy(rateNameCodes = rateNameCodes) }
            analytics.trackPointsClick(isChecked)
            tracker.trackPointsClick(isChecked)
        }
    }

    fun onStandardRatesChipToggled(isChecked: Boolean) {
        scope().launch {
            bookingRepository.updateRoomRate { copy(highlightStandardRates = isChecked) }
            actions.onStandardRatesChipToggled(isChecked)
            analytics.trackStandardRatesClick(isChecked)
        }
    }

    fun onIncludeTaxesAndFeesChipToggled(isChecked: Boolean) {
        scope().launch {
            bookingRepository.updateSearch { copy(includeTaxesAndFees = isChecked) }
            analytics.trackIncludeTaxesAndFeesClick()
            tracker.trackIncludeTaxesAndFeesClick(isChecked)
        }
    }

    override fun onFilterButtonClicked(filterLabel: String) {
        actions.onFilterButtonClicked()
    }

    /**
     * Function to update room type filter count that gets updated by nav arguments
     *
     * @param count - Total number of selected room filters
     */
    fun updateFilterCount(count: Int, isFilterAvailable: Boolean) {
        updateState { copy(filterCount = count) }
        updateRoomTypeChip(isFilterAvailable)
    }

    /**
     * Function to show/hide room type chip. Show when property(ERS) has available room filters
     * and we are not within a group booking flow.
     *
     * @param isFilterAvailable - if true add room type chip tile in the chipsList.
     */
    fun updateRoomTypeChip(isFilterAvailable: Boolean) {
        scope().launch {
            if (isFilterAvailable && !bookingFlow.first().search.isGroupEventSearch) {
                chipsDisplayMap[RoomListChipsViewOrder.ROOM_TYPE] = getRoomTypeChip()
            } else {
                chipsDisplayMap.remove(RoomListChipsViewOrder.ROOM_TYPE)
            }
            updateFilterChips()
        }
    }

    /**
     * Changed this from a val to a getter as we need to ensure that each time the current state
     * filter count gets updated that the item also gets updated.
     */
    private fun getRoomTypeChip(): SearchResultsFilterCarouselTileItem =
        SearchResultsFilterCarouselTileItem(
            filterLabel = contentResolver.getString(
                R.string.EDIT_ROOM_PREFERENCES_ROOM_TYPE
            ),
            filterCount = currentState().filterCount,
            action = this@RoomListChipsHelper
        )

    /**
     * Updates the viewState [chipListItems] with all the filter chips present in
     * [chipsDisplayMap] in order to display on UI.
     */
    private suspend fun updateFilterChips() {
        updateState {
            copy(chipListItems = chipsDisplayMap.toSortedMap().values.toList())
        }

        // scroll to first chip after waiting for RV adapter items to update
        delay(DELAY)
    }
}

interface RoomListChipsActions : NestedVMProvider<RoomListEvents> {
    /**
     * Navigates to Room Filters screen for ERS properties
     */
    fun onFilterButtonClicked()

    /**
     * Toggles whether or not the cash rates displayed should be Standard rates only.
     */
    fun onStandardRatesChipToggled(isChecked: Boolean)
}

data class RoomListChipsState(
    val chipListItems: List<Any> = emptyList(),
    val filterCount: Int? = 0
)

/**
 * The display order of the Room List chips shown in the horizontal carousel.
 */
data object RoomListChipsViewOrder {
    const val ROOM_TYPE = 0
    const val USE_POINTS = 1
    const val STANDARD_RATES = 2
    const val SPECIAL_RATES = 3
    const val INCLUDE_TAXES_AND_FEES = 4
}
