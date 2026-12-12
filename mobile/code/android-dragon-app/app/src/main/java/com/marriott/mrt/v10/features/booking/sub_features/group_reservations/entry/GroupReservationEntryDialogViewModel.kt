package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.entry

import androidx.lifecycle.SavedStateHandle
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class GroupReservationEntryDialogViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
) : MarriottBaseViewModel<Unit, GroupReservationEntryEvents>() {

    private val deeplink = GroupReservationEntryDialogFragmentArgs.fromSavedStateHandle(savedStateHandle).deeplink

    override fun buildInitialState() = Unit

    fun closeDialog() {
        sendEvent(GroupReservationEntryEvents.NavigateBackEvent)
    }

    fun onCtaClick() {
        sendEvent(GroupReservationEntryEvents.OpenLink(deeplink = deeplink))
    }
}
