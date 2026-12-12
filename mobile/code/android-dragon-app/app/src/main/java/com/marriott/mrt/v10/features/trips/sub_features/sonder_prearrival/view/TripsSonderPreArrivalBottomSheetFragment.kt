package com.marriott.mrt.v10.features.trips.sub_features.sonder_prearrival.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.NomadFragmentSonderPrearrivalBottomSheet10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.features.trips.sub_features.sonder_prearrival.view_model.TripsSonderPreArrivalBottomSheetEvents
import com.marriott.mrt.v10.features.trips.sub_features.sonder_prearrival.view_model.TripsSonderPreArrivalBottomSheetViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class TripsSonderPreArrivalBottomSheetFragment : MarriottBaseDataBindingBottomSheetDialogFragment<NomadFragmentSonderPrearrivalBottomSheet10Binding, TripsSonderPreArrivalBottomSheetViewModel>() {

    @Inject
    lateinit var webController: WebController

    override val viewModel: TripsSonderPreArrivalBottomSheetViewModel by viewModels()

    val args: TripsSonderPreArrivalBottomSheetFragmentArgs by navArgs()

    override fun bindingInflater(): Inflater<NomadFragmentSonderPrearrivalBottomSheet10Binding> =
            NomadFragmentSonderPrearrivalBottomSheet10Binding::inflate

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.init(confirmationNumber = args.confirmationNumber)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                TripsSonderPreArrivalBottomSheetEvents.NavigateBack -> dismissDialog()
                is TripsSonderPreArrivalBottomSheetEvents.NavigateToWeb -> navigateToWeb(event.url)

            }
        }
    }

    private fun dismissDialog() {
        navigateUp()
    }

    private fun navigateToWeb(webUrl: String) = webController
            .openWeb(webUrl, activity) { url ->
                findNavController().navigateSafe(
                        TripsSonderPreArrivalBottomSheetFragmentDirections
                                .actionTripsSonderPreArrivalBottomSheetToWebViewFragment(
                                        url
                                )
                )
            }
}
