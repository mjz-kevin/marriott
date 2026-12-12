package com.marriott.mrt.v10.features.booking.sub_features.traveling_with_pets_info.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.booking.sub_features.traveling_with_pets_info.view_model.TravelingWithPetsInfoEvents
import com.marriott.mrt.v10.features.booking.sub_features.traveling_with_pets_info.view_model.TravelingWithPetsInfoViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class TravelingWithPetsInfoFragment : MarriottBaseComposeBottomSheetDialogFragment<TravelingWithPetsInfoViewModel>() {

    override val viewModel: TravelingWithPetsInfoViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    @Composable
    override fun Content() {
        TravelingWithPetsInfoView(viewModel = viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                TravelingWithPetsInfoEvents.NavigateBack -> navigateUp()
                is TravelingWithPetsInfoEvents.NavigateToWebView -> startWebView(it.url)
            }
        }
    }

    private fun startWebView(url: String) {
        webController.openWeb(url, activity) {
            findNavController().navigateSafe(
                    TravelingWithPetsInfoFragmentDirections.actionTravelingWithPetsInfoFragmentToWebFragment(url)
            )
        }
    }
}
