package com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.view

import android.os.Bundle
import android.view.View
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view.AccountHubBenefitsFragmentArgs
import com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.view_model.NightsDetailEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.view_model.NightsDetailViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class NightsDetailFragment :
        MarriottBaseComposeFragment<NightsDetailViewModel>() {

    override val viewModel: NightsDetailViewModel by viewModels()
    override fun getSignInDestinationId() = R.id.myAccountSignedOutFragment

    @Inject
    lateinit var webController: WebController

    @Composable
    override fun Content() {
        NightsDetailView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                NightsDetailEvent.NavigateBack -> navigateBack()
                is NightsDetailEvent.NavigateToLifetimeStatus -> navigateToLifetimeStatusFragment()
                is NightsDetailEvent.NavigateToAccountActivity -> navigateToAccountActivityFragment()
                is NightsDetailEvent.NavigateToBenefits -> navigateToBenefitsFragment(event.benefitLevel)
                is NightsDetailEvent.OpenNightsDetailTooltip -> {
                    openNightsDetailTooltipFragment(event.tooltipHeaderLabelRes)
                }
                is NightsDetailEvent.NightsDetailOnFirstFailureEvent -> event.errorMessage?.let {
                    displayErrorMessage(it)
                }

                is NightsDetailEvent.OpenMissingStayTooltip -> navigateToMissingStayTooltip(event.tooltipHeaderLabelRes)

                is NightsDetailEvent.NightsDetailBearWithUsMessagingLearnMore -> openLinkInWebView(
                        event.learnMoreUrl.orEmpty()
                )
            }
        }
    }

    /**
     * Navigate to LifetimeStatusFragment
     */
    private fun navigateToLifetimeStatusFragment() {
        findNavController().navigateSafe(R.id.action_nightsDetailFragment_to_lifetimeStatusFragment)
    }

    /**
     * Navigate to AccountActivityFragment
     */
    private fun navigateToAccountActivityFragment() {
        findNavController().navigateSafe(R.id.action_nightsDetailFragment_to_accountActivityFragment)
    }

    /**
     * Navigate to BenefitsFragment
     */
    private fun navigateToBenefitsFragment(benefitLevel: String) {
        findNavController().navigateSafe(
                resId = R.id.action_nightsDetailFragment_to_benefitsFragment,
                args = AccountHubBenefitsFragmentArgs(
                    benefitsLevel = benefitLevel
                ).toBundle()
        )
    }

    /**
     * Open NightsDetailTooltipFragment
     * @param headerLabelTextRes
     */
    private fun openNightsDetailTooltipFragment(@StringRes headerLabelTextRes: Int) {
        findNavController().navigateSafe(
                NightsDetailFragmentDirections.actionNightsDetailFragmentToNightsDetailTooltipFragment(
                        headerLabel = headerLabelTextRes
                )
        )
    }

    private fun navigateToMissingStayTooltip(tooltipHeaderLabelRes: Int) {
        findNavController().navigateSafe(
                NightsDetailFragmentDirections.actionNightsDetailFragmentToNightsDetailTooltipFragment(
                        headerLabel = tooltipHeaderLabelRes
                )
        )
    }

    /**
     * This function responsible to open the Web link
     * @param url
     */
    private fun openLinkInWebView(url: String) {
        webController.openWeb(url, activity) { destinationUrl ->
            findNavController().navigateSafe(
                    NightsDetailFragmentDirections.actionNightsDetailFragmentToWebViewFragment(destinationUrl)
            )
        }
    }
}
