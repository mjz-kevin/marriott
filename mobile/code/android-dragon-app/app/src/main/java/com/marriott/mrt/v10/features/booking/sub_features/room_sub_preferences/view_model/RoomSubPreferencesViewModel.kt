package com.marriott.mrt.v10.features.booking.sub_features.room_sub_preferences.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.features.booking.sub_features.room_sub_preferences.view_model.adapter_model.RoomSubPreferencesRadioTileItem
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class RoomSubPreferencesViewModel @Inject constructor(
        private val contentResolver: MRTContentResolver
) : MarriottBaseViewModel<RoomSubPreferencesState, RoomSubPreferencesEvents>() {

    private lateinit var addOns: List<RoomAddOn>
    private var selectedAddOn: RoomAddOn? = null
    private var previousSelection: RoomAddOn? = null

    private fun onRadioTileSelected(addOnId: String?) {
        updateState {
            copy(
                    subPreferencesList = currentState.subPreferencesList.map {
                        if (it.addOnId == addOnId) {
                            addOns.firstOrNull { it.id == addOnId }.let {
                                selectedAddOn = it
                            }
                            it.copy(selected = true)
                        } else it.copy(selected = false)
                    })
        }
    }

    override fun buildInitialState() = RoomSubPreferencesState()

    fun onBackClicked() {
        sendEvent(
                RoomSubPreferencesEvents.NavigateToRoomPreferences(
                        currentState.titleRes, selectedAddOn?.id
                )
        )
    }

    fun buildSubPreferencesTiles(
            @StringRes titleRes: Int,
            addOnList: List<RoomAddOn>,
            selectedId: String?,
            disabledId: String?
    ) {
        addOns = addOnList
        previousSelection = addOns.firstOrNull { it.id == selectedId }
        selectedAddOn = previousSelection // init selected Add on with previous selection if any

        val tileList = addOns.map { addOn ->
            RoomSubPreferencesRadioTileItem(
                    addOnId = addOn.id,
                    selected = selectedId == addOn.id,
                    label = addOn.getAppropriateDescription(contentResolver),
                    isEnabled = addOn.id != disabledId,
                    onTileSelected = { onRadioTileSelected(addOn.id) }
            )
        }.toMutableList()

        //Add in No Preference Radio Tile always to be shown.
        tileList += RoomSubPreferencesRadioTileItem(
                addOnId = null,
                selected = selectedId.isNullOrEmpty(),
                label = contentResolver.getString(R.string.EDIT_ROOM_PREFERENCES_NO_PREFERENCE),
                onTileSelected = { onRadioTileSelected(null) }
        )

        updateState { copy(titleRes = titleRes, subPreferencesList = tileList) }
    }
}
