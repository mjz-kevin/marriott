package com.marriott.mrt.v10.features.trips.sub_features.charge_summary.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.TripsFragmentChargeSummaryDialog10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.features.common.message_dialog.generic_message_dialog.GenericMessageDialogFragment
import com.marriott.mrt.v10.features.common.message_dialog.view_model.MessageDialogEvents
import com.marriott.mrt.v10.features.trips.sub_features.charge_summary.view_model.ChargeSummaryViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * Bottom sheet fragment that displays a summary of charges
 */
@AndroidEntryPoint
class ChargeSummaryFragment :
    GenericMessageDialogFragment<
            ChargeSummaryFragmentArgs,
            TripsFragmentChargeSummaryDialog10Binding,
            ChargeSummaryViewModel
            >() {

    override val args: ChargeSummaryFragmentArgs by navArgs()

    override val viewModel: ChargeSummaryViewModel by viewModels()

    override fun bindingInflater(): Inflater<TripsFragmentChargeSummaryDialog10Binding> =
            TripsFragmentChargeSummaryDialog10Binding::inflate

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                is MessageDialogEvents.DismissDialog -> dismiss()
            }
        }
    }
}
