package com.marriott.mrt.v10.features.loyalty.actionable_sharing.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.ActionableSharingEvents
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.ActionableSharingViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ActionableSharingFragment : MarriottBaseComposeBottomSheetDialogFragment<ActionableSharingViewModel>() {

    companion object {
        private val TAG = ActionableSharingFragment::class.java.simpleName
    }

    @Composable
    override fun Content() {
        ActionableSharingView(viewModel)
    }

    override val viewModel: ActionableSharingViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                ActionableSharingEvents.NavigateCloseEvent -> navigateUp()
            }
        }
    }
}
