package com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.edit_room_preferences.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.utils.RoomSubPreferencesModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class EditSettingsRoomPreferencesViewModel @Inject constructor() :
    MarriottBaseViewModel<EditSettingsRoomPreferencesState, EditSettingsRoomPreferencesEvents>() {

    private var addOns: List<RoomSubPreferencesModel>? = null

    override fun buildInitialState(): EditSettingsRoomPreferencesState =
            EditSettingsRoomPreferencesState(R.string.EDIT_ROOM_PREFERENCES_ROOM_TYPE)

    fun buildTiles(
            @StringRes titleRes: Int,
            addOnsList: List<RoomSubPreferencesModel>,
            selectedId: String?
    ) {
        addOns = addOnsList

        updateState {
            copy(
                    titleRes = titleRes,
                    list = addOnsList.mapNotNull { it.description },
                    selectedItem = addOnsList.firstOrNull { it.code == selectedId }?.description
            )
        }
    }

    fun onItemSelected(it: String?) {
        updateState { copy(selectedItem = it) }
    }

    fun onBackClicked() {
        /**
         * Get the selected AddOn model for accessibility category depends on check box selection.
         * selectedAddOn will be null when check box is unchecked
         */

        val addOn = addOns?.firstOrNull {
            it.description.equals(currentState.selectedItem, true)
        }
        sendEvent(
                EditSettingsRoomPreferencesEvents.NavigateBackWithAddOn(
                        currentState.titleRes,
                        addOn?.code
                )
        )
    }
}
