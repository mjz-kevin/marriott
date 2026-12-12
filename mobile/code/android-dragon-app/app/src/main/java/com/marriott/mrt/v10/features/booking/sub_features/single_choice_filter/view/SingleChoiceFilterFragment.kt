package com.marriott.mrt.v10.features.booking.sub_features.single_choice_filter.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.booking.sub_features.single_choice_filter.view_model.SingleChoiceFilterEvents
import com.marriott.mrt.v10.features.booking.sub_features.single_choice_filter.view_model.SingleChoiceFilterViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SingleChoiceFilterFragment :
        MarriottBaseComposeBottomSheetDialogFragment<SingleChoiceFilterViewModel>() {

    override val viewModel: SingleChoiceFilterViewModel by viewModels()

    private val args: SingleChoiceFilterFragmentArgs by navArgs()

    @Composable
    override fun Content() {
        SingleChoiceFilterView(viewModel = viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.initializedChoiceInfo(args.filterType)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                SingleChoiceFilterEvents.NavigateBack -> navigateUp()
            }
        }
    }
}
