package com.marriott.mrt.v10.features.trips.sub_features.find_reservation.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.trips.sub_features.find_reservation.view_model.ConfirmationNumberInfoDialogEvent
import com.marriott.mrt.v10.features.trips.sub_features.find_reservation.view_model.ConfirmationNumberInfoViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ConfirmationNumberInfoFragment :
    MarriottBaseComposeBottomSheetDialogFragment<ConfirmationNumberInfoViewModel>() {
    @Composable
    override fun Content() {
        ConfirmationNumberInfoView(viewModel)
    }

    override val viewModel: ConfirmationNumberInfoViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                ConfirmationNumberInfoDialogEvent.NavigateBackEvent -> navigateUp()
            }
        }
    }
}
