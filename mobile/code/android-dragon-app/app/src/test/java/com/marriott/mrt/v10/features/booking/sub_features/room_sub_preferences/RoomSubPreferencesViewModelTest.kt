package com.marriott.mrt.v10.features.booking.sub_features.room_sub_preferences

import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory
import com.marriott.mrt.v10.features.booking.sub_features.room_sub_preferences.view_model.RoomSubPreferencesEvents
import com.marriott.mrt.v10.features.booking.sub_features.room_sub_preferences.view_model.RoomSubPreferencesState
import com.marriott.mrt.v10.features.booking.sub_features.room_sub_preferences.view_model.RoomSubPreferencesViewModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test

class RoomSubPreferencesViewModelTest : MarriottBaseViewModelTest<RoomSubPreferencesState, RoomSubPreferencesEvents, RoomSubPreferencesViewModel>() {

    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)

    override fun viewModelProvider(): RoomSubPreferencesViewModel = RoomSubPreferencesViewModel(contentResolver)

    private val addOns =
        listOf(
            FakeModels.roomAddOn().copy(
                id = "ID1",
                description = "Desc1",
                categoryCode = RoomPreferenceCategory.BED.id
            ),
            FakeModels.roomAddOn().copy(
                id = "ID2",
                description = "Desc2",
                categoryCode = RoomPreferenceCategory.BED.id
            ),
            FakeModels.roomAddOn().copy(id = "ID3", description = "Desc3", categoryCode = RoomPreferenceCategory.BED.id)
        )

    @Before
    fun setUp() {
        every { bookingRepository.booking() } returns flowOf(BookingModel())
        coEvery { bookingRepository.updateBooking(any()) } returns Unit
    }

    @Test
    fun `initial state check`() {
        setupViewModel()
        currentState.subPreferencesList.isEmpty().isTrue()
    }

    /*
    @Test
    fun `verify basic events`() {
        setupViewModel()
        viewModel.onBackClicked()

        verifyEvents(RoomSubPreferencesEvents.NavigateToRoomPreferences(currentState.titleRes, "1261"))
    }

    @Test
    fun `check default is no preference, all other radio buttons unselected when one is selected`() {
        every {
            contentResolver.getString(any())
        } returns "String"

        setupViewModel()

        viewModel.buildSubPreferencesTiles(0, addOnList = addOns, selectedId = null, disabledId = null)

        //Add Ons + No Preference Tile
        currentState.subPreferencesList.size isEqualTo addOns.size + 1

        // No Preference is checked.
        currentState.subPreferencesList.filter { it.buttonSelected.value == true }.size isEqualTo 1
        currentState.subPreferencesList.last().buttonSelected.value.isTrue()

        val radioTileId = currentState.subPreferencesList.first().getItemId()
        viewModel.onRadioTileSelected(radioTileId.toString())

        // only the last item is checked
        currentState.subPreferencesList.filter { it.buttonSelected.value == true }.size isEqualTo 1
        currentState.subPreferencesList.first().buttonSelected.value.isTrue()
    }
*/
    @Test
    fun `check selected ID is selected if passed`() {
        every {
            contentResolver.getString(any())
        } returns "String"

        setupViewModel()

        viewModel.buildSubPreferencesTiles(0, addOnList = addOns, selectedId = "ID3", disabledId = null)

        // only the last item is checked
        1 isEqualTo currentState.subPreferencesList.filter { it.selected == true }.size
        currentState.subPreferencesList[2].selected.isTrue()
    }

    @Test
    fun `check disable ID is not clickable if passed`() {
        every {
            contentResolver.getString(any())
        } returns "String"

        setupViewModel()

        viewModel.buildSubPreferencesTiles(0, addOnList = addOns, selectedId = null, disabledId = "ID2")

        // only the last item is checked
        1 isEqualTo currentState.subPreferencesList.filter { it.selected == true }.size
        currentState.subPreferencesList[1].isEnabled.isFalse()
    }

}
