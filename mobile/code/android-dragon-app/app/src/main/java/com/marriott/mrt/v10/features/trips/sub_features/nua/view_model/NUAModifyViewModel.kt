package com.marriott.mrt.v10.features.trips.sub_features.nua.view_model

import com.marriott.mrt.core.vm.MarriottBaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * ViewModel for the NUA Modify Bottom Sheet.
 * Handles the user's selections and providing those back to the UI for processing.
 */
@HiltViewModel
class NUAModifyViewModel @Inject constructor() :
        MarriottBaseViewModel<NUAModifyState, NUAModifyEvent>() {

    override fun buildInitialState() = NUAModifyState()

    /**
     * Called from Fragment to set the Brand Code for the items we are viewing.
     */
    fun setBrandCode(brandCode: String?) = updateState {
        copy(brandCode = brandCode)
    }

    /**
     * Called from the View when the user Selects to Cancel NUA Request.
     */
    fun onCancelClicked() {
        sendEvent(NUAModifyEvent.Cancel)
    }

    /**
     * Called from the View when the user Selects to Modify NUA Request.
     */
    fun onModifyClicked() {
        sendEvent(NUAModifyEvent.Modify)
    }

}
