package com.marriott.mrt.v10.features.booking.sub_features.room_filter

import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.features.booking.sub_features.room_filter.view_model.RoomFilterEvents
import com.marriott.mrt.v10.features.booking.sub_features.room_filter.view_model.RoomFilterState
import com.marriott.mrt.v10.features.booking.sub_features.room_filter.view_model.RoomFilterViewModel
import com.marriott.mrt.v10.utils.FakeModels
import org.junit.Test

class RoomFilterViewModelTest :
        MarriottBaseViewModelTest<RoomFilterState, RoomFilterEvents, RoomFilterViewModel>() {

    override fun viewModelProvider(): RoomFilterViewModel = RoomFilterViewModel()

    @Test
    fun `initial state check`() {
        setupViewModel()
        RoomFilterState() isEqualTo viewModel.buildInitialState()
    }

    @Test
    fun `verify basic events`() {
        setupViewModel()
        viewModel.onBackClicked()
        viewModel.onShowResultsClicked()
//        verifyEvents(
//                RoomRatesFilterEvents.NavigateBack,
//                RoomRatesFilterEvents.ApplyFilters(any())
//        )
    }

/*
    @Test
    fun `show results button submits selected filters`() {
        val selectedFilters = listOf("A1", "B4")

        setupViewModel()

        viewModel.initializeFilterOptions(
                filterOptions = listOf(
                        FakeModels.roomAttribute(id = "A1", category = "Accessibility"),
                        FakeModels.roomAttribute(id = "C7", category = "Room"),
                        FakeModels.roomAttribute(id = "B4", category = "Bed")
                ),
                selectedFilters = selectedFilters
        )

        viewModel.onShowResultsClicked()
        verifyEvents(RoomRatesFilterEvents.ApplyFilters(selectedFilters))
    }
*/
    @Test
    fun `clear all button unselects all filters`() {
        setupViewModel()

        viewModel.initializeFilterOptions(
                filterOptions = listOf(
                        FakeModels.roomAttribute(id = "A1"),
                        FakeModels.roomAttribute(id = "C7"),
                        FakeModels.roomAttribute(id = "B4"),
                        FakeModels.roomAttribute(id = "A3B9")
                ),
                selectedFilters = listOf("A1", "B4")
        )

        viewModel.onClearAllClicked()

        currentState.filterItems.forEach {
            it.isChecked.value.isFalse()
        }
    }

    @Test
    fun `display pre-selected filters sorted by categories`() {
        val first = FakeModels.roomAttribute(
                id = "A1",
                category = "Accessibility"
        )
        val second = FakeModels.roomAttribute(
                id = "A1B9",
                category = "Accessibility"
        )
        val third = FakeModels.roomAttribute(
                id = "B4",
                category = "Bed"
        )
        val last = FakeModels.roomAttribute(
                id = "C7",
                category = "Room"
        )

        setupViewModel()

        viewModel.initializeFilterOptions(
                filterOptions = listOf(first, last, third, second),
                selectedFilters = listOf(first.id, third.id)
        )

        first.id isEqualTo currentState.filterItems[0].id
        currentState.filterItems[0].isChecked.value.isTrue()

        second.id isEqualTo currentState.filterItems[1].id
        currentState.filterItems[1].isChecked.value.isFalse()

        third.id isEqualTo currentState.filterItems[2].id
        currentState.filterItems[2].isChecked.value.isTrue()

        last.id isEqualTo currentState.filterItems[3].id
        currentState.filterItems[3].isChecked.value.isFalse()
    }

    @Test
    fun `filter subheadings grouped by category description`() {
        val expected = listOf(
                FakeModels.roomAttribute(
                        id = "A1",
                        category = "Accessibility",
                        name = "Hearing Accessible Room"
                ),
                FakeModels.roomAttribute(
                        id = "A1B9",
                        category = "Accessibility",
                        name = "Mobility Accessible Room, Tub, Hearing Accessible Room"
                ),
                FakeModels.roomAttribute(
                        id = "B4",
                        category = "Bed",
                        name = "2 Twin Beds"
                ),
                FakeModels.roomAttribute(
                        id = "C7",
                        category = "Room",
                        name = "Feather free room"
                )
        )

        setupViewModel()

        viewModel.initializeFilterOptions(
                filterOptions = listOf(expected[0], expected[3], expected[2], expected[1]),
                selectedFilters = listOf(expected[0].id, expected[2].id)
        )

        currentState.filterItems.forEachIndexed { index, item ->
            expected[index].name isEqualTo item.label
            expected[index].category isEqualTo item.subheading
        }
    }

    @Test
    fun `room attributes size of three, two selected`() {
        val expected = listOf(
                FakeModels.roomAttribute(
                        id = "A1",
                        category = "Accessibility",
                        name = "Hearing Accessible Room"
                ),
                FakeModels.roomAttribute(
                        id = "B4",
                        category = "Bed",
                        name = "2 Twin Beds"
                ),
                FakeModels.roomAttribute(
                        id = "C7",
                        category = "Room",
                        name = "Feather free room"
                )
        )

        setupViewModel()

        viewModel.initializeFilterOptions(
                filterOptions = listOf(expected[0], expected[2], expected[1]),
                selectedFilters = listOf(expected[0].id, expected[2].id)
        )

        expected.size isEqualTo currentState.filterItems.size
    }
}
