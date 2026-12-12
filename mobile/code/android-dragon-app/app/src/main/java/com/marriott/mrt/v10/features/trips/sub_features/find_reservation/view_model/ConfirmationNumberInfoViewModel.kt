package com.marriott.mrt.v10.features.trips.sub_features.find_reservation.view_model

import com.marriott.mrt.core.vm.MarriottBaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ConfirmationNumberInfoViewModel @Inject constructor() : MarriottBaseViewModel<ConfirmationNumberInfoDialogState, ConfirmationNumberInfoDialogEvent>() {
    override fun buildInitialState(): ConfirmationNumberInfoDialogState {
        return ConfirmationNumberInfoDialogState()
    }

    fun onCloseButtonClicked() = sendEvent(ConfirmationNumberInfoDialogEvent.NavigateBackEvent)

}
