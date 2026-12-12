package com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.AccountHubBenefitBottomSheetViewEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.AccountHubBenefitBottomSheetViewIntent
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.AccountHubBenefitsBottomSheetViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AccountHubBenefitsBottomSheetFragment : MarriottBaseComposeBottomSheetDialogFragment<AccountHubBenefitsBottomSheetViewModel>() {

    private val args by navArgs<AccountHubBenefitsBottomSheetFragmentArgs>()

    @Inject
    lateinit var webController: WebController

    @Composable
    override fun Content() {
        AccountHubBenefitDialog(viewModel)
    }

    override val viewModel: AccountHubBenefitsBottomSheetViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.updatePartnerBenefitDetails(args.benefit)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is AccountHubBenefitBottomSheetViewEvent.DismissBottomSheet -> navigateUp()
                is AccountHubBenefitBottomSheetViewEvent.OnCtaClicked -> navigateToWebView(it.ctaLink)
            }
        }
    }

    private fun navigateToWebView(ctaLink: String) {
        viewModel.processIntent(AccountHubBenefitBottomSheetViewIntent.LoadingIntent(isLoading = true))

        val isDidiLink = ctaLink.contains("/didi", ignoreCase = true) ||
            ctaLink.contains(AppConfig.MIDIDI_DOMAIN, ignoreCase = true)

        if (isDidiLink) {
            viewModel.processIntent(AccountHubBenefitBottomSheetViewIntent.LoadingIntent(isLoading = false))
            webController.openWeb(urlStr = ctaLink, fragment = this)
        } else {
            webController.openWeb(ctaLink, activity) {
                findNavController().navigateSafe(
                    AccountHubBenefitsBottomSheetFragmentDirections.actionAccountHubBenefitsBottomSheetFragmentToWebViewFragment(
                        ctaLink
                    )
                )
            }
        }
    }
}
