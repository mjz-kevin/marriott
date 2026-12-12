package com.marriott.mrt.v10.features.loyalty.account_hub.viewModel

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AmbassadorSpentToolTipViewModel @Inject constructor(
        private val contentResolver: MRTContentResolver
) : MarriottBaseViewModel<AmbassadorSpentTooltipViewState, AmbassadorSpentTooltipEvents>() {
    override fun buildInitialState(): AmbassadorSpentTooltipViewState =
            AmbassadorSpentTooltipViewState(
                    bodyText = contentResolver.getString(R.string.ANNUAL_QUALIFYING_SPENT_INFO)
            )

    fun onDismiss() {
        sendEvent(AmbassadorSpentTooltipEvents.DismissToolTip)
    }
}
