package com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.AccountHubBenefitsEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.AccountHubBenefitsViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubBenefitsTileItem
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AccountHubBenefitsFragment :
        MarriottBaseComposeFragment<AccountHubBenefitsViewModel>() {

    @Inject
    lateinit var webController: WebController

    override val viewModel: AccountHubBenefitsViewModel by viewModels()

    val args: AccountHubBenefitsFragmentArgs by navArgs()

    override fun getSignInDestinationId(): Int = DESTINATION_NO_SIGN_IN_REQUIRED

    @Composable
    override fun Content() {
        AccountHubBenefitsView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is AccountHubBenefitsEvent.OnBackClicked -> navigateBack()

                is AccountHubBenefitsEvent.NavigateToPartnerBenefitsBottomSheet -> navigateToBenefitDialog(
                        it.benefit
                )

                is AccountHubBenefitsEvent.NavigateToCoBrandWebView -> navigateToCoBrandWebViewFragment(
                        it.url
                )
            }
        }
        viewModel.handleBenefitArgRedirection(args.benefitsLevel)
    }

    private fun navigateToBenefitDialog(benefit: AccountHubBenefitsTileItem) {
        findNavController().navigateSafe(
                AccountHubBenefitsFragmentDirections.actionAccountHubBenefitsFragmentToBenefitBottomSheet(
                        benefit
                )
        )
    }

    /**
     * Check if url is a deeplink if not navigate to the CoBrandWebFragment
     */
    private fun navigateToCoBrandWebViewFragment(url: String) {
        webController.openWeb(urlStr = url, activity = activity, useChromeTab = false) {
            findNavController().navigateSafe(
                    AccountHubBenefitsFragmentDirections.actionAccountHubBenefitsFragmentToCoBrandWebFragment(
                            webUrl = url
                    )
            )
        }
    }
}
