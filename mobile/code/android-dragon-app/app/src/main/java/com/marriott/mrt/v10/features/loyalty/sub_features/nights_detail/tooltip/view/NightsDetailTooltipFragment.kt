package com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.tooltip.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.tooltip.view_model.NightsDetailTooltipEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.tooltip.view_model.NightsDetailTooltipViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class NightsDetailTooltipFragment : MarriottBaseComposeBottomSheetDialogFragment<NightsDetailTooltipViewModel>() {

    @Inject
    lateinit var webController: WebController

    @Composable
    override fun Content() {
        NightsDetailTooltipView(viewModel)
    }

    override val viewModel: NightsDetailTooltipViewModel by viewModels()

    val args: NightsDetailTooltipFragmentArgs by navArgs()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is NightsDetailTooltipEvent.NavigateBack -> navigateUp()
                is NightsDetailTooltipEvent.NavigateToMissingStayFillForm -> navigateToWeb(it.url)
            }
        }
        viewModel.updatingNightsDetailTooltipStateObject(args.headerLabel)
    }

    private fun navigateToWeb(url: String) {
        webController.openWeb(url, activity) {
            findNavController().navigateSafe(
                    NightsDetailTooltipFragmentDirections.actionNightsDetailTooltipFragmentToWebViewFragment(url)
            )
        }
        dismiss()
    }

}
