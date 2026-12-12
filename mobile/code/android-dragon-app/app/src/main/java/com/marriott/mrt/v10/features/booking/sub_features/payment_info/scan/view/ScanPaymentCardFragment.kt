package com.marriott.mrt.v10.features.booking.sub_features.payment_info.scan.view

import android.os.Bundle
import android.view.View
import androidx.camera.core.ExperimentalGetImage
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewModelComposableFragmentV2
import com.marriott.mrt.v10.core.util.payments.CreditCard
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.scan.view_model.ScanPaymentCardEvents
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.scan.view_model.ScanPaymentCardViewModel
import com.marriott.mrt.v10.ui.common.navigation.removeNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint

const val SCAN_CAMERA_KEY = "scanCameraBundleKey"

@ExperimentalGetImage
@AndroidEntryPoint
class ScanPaymentCardFragment : MarriottBaseViewModelComposableFragmentV2<ScanPaymentCardViewModel>() {

    override val viewModel: ScanPaymentCardViewModel by viewModels()

    override fun getSignInDestinationId(): Int = DESTINATION_NO_SIGN_IN_REQUIRED

    @Composable
    override fun Content() {
        ScanPaymentCardUi().BuildUI(
            state = viewModel.getCurrentComposeState(),
            processIntent = viewModel::processIntent,
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(viewLifecycleOwner) {
            when (it) {
                is ScanPaymentCardEvents.NavigateBack -> navigateBack()
                is ScanPaymentCardEvents.OnResultsAcquired -> navigateToAddEditPayments(it.card)
            }
        }
    }

    private fun navigateToAddEditPayments(card: CreditCard?) {
        findNavController().setNavigationResult(SCAN_CAMERA_KEY, card)
        navigateBack()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        findNavController().removeNavigationResult<CreditCard>(SCAN_CAMERA_KEY)
    }
}
