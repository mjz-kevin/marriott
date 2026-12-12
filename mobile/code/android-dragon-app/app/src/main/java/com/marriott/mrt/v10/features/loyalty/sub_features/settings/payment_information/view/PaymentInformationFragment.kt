package com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewModelComposableFragmentV2
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view_model.PaymentInformationEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view_model.PaymentInformationViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PaymentInformationFragment :
    MarriottBaseViewModelComposableFragmentV2<PaymentInformationViewModel>() {

    override val viewModel: PaymentInformationViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    @Composable
    override fun Content() {
        PaymentInformationUi()
            .BuildUI(
                state = viewModel.getCurrentComposeState(),
                processIntent = viewModel::processIntent,
            )
    }

    override fun getSignInDestinationId(): Int = R.id.myAccountSignedOutFragment

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(viewLifecycleOwner) {
            when (it) {
                PaymentInformationEvents.NavigateBack -> navigateBack()
                PaymentInformationEvents.NavigateToAddCard -> {
                    findNavController().navigateSafe(
                        resId = R.id.action_paymentInformationFragment_to_loyaltyAddEditPaymentInfoFragment,
                    )
                }

                is PaymentInformationEvents.NavigateToEditCard -> {
                    findNavController().navigateSafe(
                        directions = PaymentInformationFragmentDirections.actionPaymentInformationFragmentToLoyaltyAddEditPaymentInfoFragment(
                            paymentMethodId = it.id,
                        ),
                    )
                }

                is PaymentInformationEvents.NavigateToCoBrandWebView -> navigateToCoBrandWebViewFragment(
                    webViewUrl = it.destinationUrl,
                )
            }
        }
    }

    /**
     * Check if url is a deeplink if not navigate to the CoBrandWebFragment
     */
    private fun navigateToCoBrandWebViewFragment(webViewUrl: String) {
        webController.openWeb(
            urlStr = webViewUrl,
            fragment = this,
            useChromeTab = false,
        ) {
            findNavController().navigateSafe(
                directions = PaymentInformationFragmentDirections.actionPaymentInformationFragmentToCoBrandWebFragment(
                    webUrl = webViewUrl,
                ),
            )
        }
    }
}
