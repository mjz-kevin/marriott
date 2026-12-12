package com.marriott.mrt.v10.features.booking.sub_features.room_filter.view_model

import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomAttribute
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * ViewModel for Rooms and Rates -> Filter Screen
 */
@HiltViewModel
class RoomFilterViewModel @Inject constructor() :
    MarriottBaseComposeViewModel<RoomFilterState, RoomFilterEvents, RoomFilterIntent>() {

    private var initialSelectedFilters: List<String> = emptyList()

    override fun buildInitialState() = RoomFilterState()

    override fun processIntent(intent: RoomFilterIntent) {
        when (intent) {
            is RoomFilterIntent.Initialize -> initializeFilterOptions(
                filterOptions = intent.filterOptions,
                selectedFilters = intent.selectedFilters,
            )

            RoomFilterIntent.NavigateBack -> sendEvent(RoomFilterEvents.NavigateBack)
            RoomFilterIntent.ClearAll -> clearAllFilters()
            RoomFilterIntent.ShowResults -> showResults()
            is RoomFilterIntent.ToggleFilter -> toggleFilter(intent.id)
        }
    }

    private fun showResults() {
        val selectedFilters = currentState.filterItems
            .filter { it.isChecked }
            .map { it.id }
        val filtersNotChanged = initialSelectedFilters.toSet() == selectedFilters.toSet()
        if (filtersNotChanged) {
            sendEvent(RoomFilterEvents.NavigateBack)
        } else {
            sendEvent(RoomFilterEvents.ApplyFilters(selectedFilters))
        }
    }

    private fun clearAllFilters() {
        updateState {
            copy(filterItems = filterItems.map { it.copy(isChecked = false) })
        }
    }

    private fun toggleFilter(id: String) {
        updateState {
            copy(
                filterItems = filterItems.map { item ->
                    if (item.id == id) item.copy(isChecked = !item.isChecked) else item
                },
            )
        }
    }

    private fun initializeFilterOptions(
        filterOptions: List<RoomAttribute>,
        selectedFilters: List<String>,
    ) {
        initialSelectedFilters = selectedFilters
        val checkboxes = filterOptions.sortedBy { it.category }
            .mapNotNull { attribute ->
                attribute.name?.let { name ->
                    RoomFilterItem(
                        id = attribute.id,
                        // could not use contains here otherwise it would partial match IDs
                        isChecked = selectedFilters.find { attribute.id == it } != null,
                        subheading = attribute.category,
                        label = name,
                    )
                }
            }
        updateState { copy(filterItems = checkboxes) }
    }
}
