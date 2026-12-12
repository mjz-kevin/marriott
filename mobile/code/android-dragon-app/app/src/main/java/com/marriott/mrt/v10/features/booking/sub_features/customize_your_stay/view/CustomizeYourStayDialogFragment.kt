package com.marriott.mrt.v10.features.booking.sub_features.customize_your_stay.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.booking.sub_features.customize_your_stay.view_model.CustomizeYourStayEvents
import com.marriott.mrt.v10.features.booking.sub_features.customize_your_stay.view_model.CustomizeYourStayViewModel
import com.marriott.mrt.v10.features.booking.sub_features.traveling_with_pets_info.view.TravelingWithPetsInfoFragmentDirections
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Page used to display the Non Room Products available for the selected room of an
 * ACRS hotel.
 *
 * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/892437821/Non-Room+Products+NRPs
 */
@AndroidEntryPoint
class CustomizeYourStayDialogFragment : MarriottBaseComposeBottomSheetDialogFragment<CustomizeYourStayViewModel>() {

    override val viewModel: CustomizeYourStayViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    @Composable
    override fun Content() {
        CustomizeYourStayView(viewModel = viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(viewLifecycleOwner.lifecycle) { event ->
            when (event) {
                CustomizeYourStayEvents.NavigateUp -> navigateUp()
                CustomizeYourStayEvents.NavigateToReviewReservation -> navigateToReviewReservation()
                is CustomizeYourStayEvents.DisplayWarningMessage -> displayWarningMessage(event.errMessage)
                is CustomizeYourStayEvents.NavigateToWebView -> startWebView(event.url)
            }
        }
    }

    private fun navigateToReviewReservation() {
        findNavController().navigateSafe(R.id.action_customizeYourStayDialogFragment_to_reviewReservationFragment)
    }

    private fun startWebView(url: String) {
        webController.openWeb(url, activity) {
            findNavController().navigateSafe(
                    TravelingWithPetsInfoFragmentDirections.actionTravelingWithPetsInfoFragmentToWebFragment(url)
            )
        }
    }

    /**
     * Show warning message when the previously added NRPs are not available due to user
     * selecting a different room
     */
    private fun displayWarningMessage(errMessage: String) {
        MRTSnackbar.makeMessageWithUserDismiss(requireView(), errMessage, respectAnchor = false).show()
    }
}
