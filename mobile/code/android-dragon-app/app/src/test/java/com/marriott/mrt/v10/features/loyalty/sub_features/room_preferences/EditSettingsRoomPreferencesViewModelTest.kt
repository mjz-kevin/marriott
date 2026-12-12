package com.marriott.mrt.v10.features.loyalty.sub_features.room_preferences

import com.marriott.mrt.R
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.edit_room_preferences.view_model.EditSettingsRoomPreferencesEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.edit_room_preferences.view_model.EditSettingsRoomPreferencesState
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.edit_room_preferences.view_model.EditSettingsRoomPreferencesViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.utils.RoomSubPreferencesModel
import org.junit.Test

class EditSettingsRoomPreferencesViewModelTest :
    MarriottBaseViewModelTest<EditSettingsRoomPreferencesState, EditSettingsRoomPreferencesEvents, EditSettingsRoomPreferencesViewModel>() {

    override fun viewModelProvider() = EditSettingsRoomPreferencesViewModel()

    @Test
    fun `given viewmodel is initialized when building initial state then expect default initial state object`() {
        //given
        setupViewModel()

        //when
        val registeredPromotionDetailState = viewModel.buildInitialState()

        //then
        registeredPromotionDetailState.titleRes isEqualTo R.string.EDIT_ROOM_PREFERENCES_ROOM_TYPE

    }

    @Test
    fun `given viewmodel is initialized when categoryCode = {Room} and selectedId = {Room} then check requested state objects correctly updated`() {
        //given
        val addOnsList = listOf(RoomSubPreferencesModel("Room", "new Hotel", "description", "Room"))

        setupViewModel()
        //when
        viewModel.buildTiles(R.string.EDIT_ROOM_PREFERENCES_ROOM_TYPE, addOnsList, "Room")

        //then
        currentState.list.isNotEmpty() isEqualTo true
        currentState.list[0] isEqualTo "description"
        currentState.titleRes isEqualTo R.string.EDIT_ROOM_PREFERENCES_ROOM_TYPE
    }

    @Test
    fun `given viewmodel is initialized when radio button then check requested state objects correctly updated`() {
        //given
        val addOnsList = listOf(RoomSubPreferencesModel("Room", "new Hotel", "description", "Room"))

        setupViewModel()
        //when
        viewModel.buildTiles(R.string.EDIT_ROOM_PREFERENCES_ROOM_TYPE, addOnsList, "Room")
        viewModel.onItemSelected("description")

        //then
        currentState.list[0] isEqualTo "description"

    }

    @Test
    fun `given viewmodel is initialized when clicked back with titleRes = {Accessibility} and check box is selected then verify event is triggered`() {
        //given
        val addOnsList = listOf(RoomSubPreferencesModel("Room", "new Hotel", "description", "Room"))

        setupViewModel()
        //when
        viewModel.buildTiles(R.string.EDIT_ROOM_PREFERENCES_ACCESSIBILITY, addOnsList, "Room")
        viewModel.onBackClicked()

        verifyEvent(
                EditSettingsRoomPreferencesEvents.NavigateBackWithAddOn(
                        R.string.EDIT_ROOM_PREFERENCES_ACCESSIBILITY,
                        addOnsList[0].code
                )
        )
    }

    @Test
    fun `given viewmodel is initialized when clicked back with titleRes = {Accessibility} and checkbox is not selected  then verify event is triggered`() {
        //given
        val addOnsList = listOf(RoomSubPreferencesModel("Room", "new Hotel", "description", "Room"))

        setupViewModel()
        //when
        viewModel.buildTiles(R.string.EDIT_ROOM_PREFERENCES_ACCESSIBILITY, addOnsList, "Rooms")

        viewModel.onBackClicked()

        verifyEvent(
                EditSettingsRoomPreferencesEvents.NavigateBackWithAddOn(
                        R.string.EDIT_ROOM_PREFERENCES_ACCESSIBILITY,
                        null

                )
        )
    }
}
