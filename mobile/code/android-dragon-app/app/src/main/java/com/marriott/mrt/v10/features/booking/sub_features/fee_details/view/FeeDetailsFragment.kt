package com.marriott.mrt.v10.features.booking.sub_features.fee_details.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.booking.sub_features.fee_details.view_model.FeeDetailsEvents
import com.marriott.mrt.v10.features.booking.sub_features.fee_details.view_model.FeeDetailsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FeeDetailsFragment : MarriottBaseComposeBottomSheetDialogFragment<FeeDetailsViewModel>() {

    override val viewModel: FeeDetailsViewModel by viewModels()

    private val args: FeeDetailsFragmentArgs by navArgs()

    @Composable
    override fun Content() {
        FeeDetailsView(viewModel = viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.initializeFeeDetails(propertyCode = args.propertyId)

        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                FeeDetailsEvents.NavigateBack -> navigateUp()
                FeeDetailsEvents.DisplayErrorMessage -> displayErrorMessage(
                        errorMessageResId = R.string.API_ERROR_API_IS_DOWN_MESSAGE,
                        navigateBack = true
                )
            }
        }
    }
}
