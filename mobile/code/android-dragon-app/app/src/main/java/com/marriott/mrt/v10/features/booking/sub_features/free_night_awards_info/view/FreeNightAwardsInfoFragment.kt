package com.marriott.mrt.v10.features.booking.sub_features.free_night_awards_info.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.core.persistence.models.carts.FreeNightAwardModel
import com.marriott.mrt.v10.features.booking.sub_features.free_night_awards_info.view_model.FreeNightAwardsInfoEvents
import com.marriott.mrt.v10.features.booking.sub_features.free_night_awards_info.view_model.FreeNightAwardsInfoViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FreeNightAwardsInfoFragment : MarriottBaseComposeBottomSheetDialogFragment<FreeNightAwardsInfoViewModel>() {

    override val viewModel: FreeNightAwardsInfoViewModel by viewModels()

    @Composable
    override fun Content() {
        FreeNightAwardsInfoView(viewModel = viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                FreeNightAwardsInfoEvents.NavigateBack -> navigateUp()
                FreeNightAwardsInfoEvents.DisplayErrorMessage -> displayErrorMessage(
                        errorMessage = getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
                )
            }
        }

        val awardsList: List<FreeNightAwardModel>? = arguments?.let {
            FreeNightAwardsInfoFragmentArgs.fromBundle(it).eligibleFNAsList?.toList()
        }

        viewModel.populateFNAs(awardsList ?: emptyList())

        arguments?.clear()
    }
}
