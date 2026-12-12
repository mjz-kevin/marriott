package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.education.key_sharing.view_model

import com.marriott.mrt.core.vm.MarriottBaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MobileKeySharingEducationViewModel @Inject constructor(
        mobileKeySharingEducationAnalytics: MobileKeySharingEducationAnalytics
) : MarriottBaseViewModel<MobileKeySharingEducationState, MobileKeySharingEducationEvents>(
        mobileKeySharingEducationAnalytics
) {

    override fun buildInitialState() = MobileKeySharingEducationState()

    fun onCloseClicked() {
        sendEvent(MobileKeySharingEducationEvents.NavigateBack)
    }

}
