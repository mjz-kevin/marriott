package com.marriott.mrt.v10.features.booking.sub_features.rate_verification.view

import android.app.Dialog
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragmentV2
import com.marriott.mrt.v10.features.booking.sub_features.rate_verification.view_model.QRV_VERIFICATION_PAGE_NAME
import com.marriott.mrt.v10.features.booking.sub_features.rate_verification.view_model.RateVerificationEvents
import com.marriott.mrt.v10.features.booking.sub_features.rate_verification.view_model.RateVerificationIntent
import com.marriott.mrt.v10.features.booking.sub_features.rate_verification.view_model.RateVerificationViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Fragment for the rate verification bottom sheet dialog
 */
@AndroidEntryPoint
class RateVerificationFragment : MarriottBaseComposeBottomSheetDialogFragmentV2<RateVerificationViewModel>() {

    override val viewModel: RateVerificationViewModel by viewModels()
    override val pageName = QRV_VERIFICATION_PAGE_NAME

    private val args: RateVerificationFragmentArgs by navArgs()

    @Inject
    lateinit var webController: WebController

    @Composable
    override fun Content() {
        RateVerificationUI.BuildUI(
            state = viewModel.getCurrentComposeState(),
            processIntent = viewModel::processIntent,
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.initRateVerification(args)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(viewLifecycleOwner) { event ->
            when (event) {
                RateVerificationEvents.NavigateBack -> navigateUp()
                is RateVerificationEvents.NavigateToQrvPortal -> openEventLink(event.url)
            }
        }
    }

    private fun openEventLink(url: String) {
        viewModel.processIntent(RateVerificationIntent.OnButtonLoadingChanged(isLoading = true))

        webController.openWeb(
            urlStr = url,
            fragment = this,
            onNavigateComplete = {
                viewModel.processIntent(RateVerificationIntent.OnButtonLoadingChanged(isLoading = false))
            },
        ) {
            findNavController().navigateSafe(
                directions = RateVerificationFragmentDirections.actionRateVerificationFragmentToWebViewFragment(
                    url = it,
                ),
            )
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)

        dialog.window?.let { window ->
            window.setDimAmount(0f)
            window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        }

        return dialog
    }
}
