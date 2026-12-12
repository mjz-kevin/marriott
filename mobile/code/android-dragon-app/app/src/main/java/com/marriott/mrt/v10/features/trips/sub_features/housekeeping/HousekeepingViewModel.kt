package com.marriott.mrt.v10.features.trips.sub_features.housekeeping

import com.marriott.mrt.core.vm.MarriottBaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HousekeepingViewModel @Inject constructor() : MarriottBaseViewModel<HousekeepingState, HousekeepingEvent>() {

    override fun buildInitialState(): HousekeepingState = HousekeepingState()

    fun navigateBack() {
        sendEvent(HousekeepingEvent.NavigateBack)
    }
}
