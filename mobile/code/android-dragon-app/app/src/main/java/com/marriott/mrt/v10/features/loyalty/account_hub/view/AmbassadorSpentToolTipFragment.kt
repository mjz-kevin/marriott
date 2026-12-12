package com.marriott.mrt.v10.features.loyalty.account_hub.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.AmbassadorSpentToolTipViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.AmbassadorSpentTooltipEvents
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AmbassadorSpentToolTipFragment :
        MarriottBaseComposeBottomSheetDialogFragment<AmbassadorSpentToolTipViewModel>() {
    @Composable
    override fun Content() {
        AmbassadorSpentToolTipView(viewModel)
    }

    override val viewModel: AmbassadorSpentToolTipViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                AmbassadorSpentTooltipEvents.DismissToolTip -> navigateUp()
            }
        }
    }

}
