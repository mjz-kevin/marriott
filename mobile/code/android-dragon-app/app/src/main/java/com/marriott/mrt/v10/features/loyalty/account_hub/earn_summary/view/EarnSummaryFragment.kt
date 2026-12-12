package com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LoyaltyFragmentEarnSummary10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view.AccountHubBenefitsFragmentArgs
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.view_model.EarnSummaryEvents
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.view_model.EarnSummaryViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class EarnSummaryFragment :
    MarriottBaseDataBindingBottomSheetDialogFragment<LoyaltyFragmentEarnSummary10Binding, EarnSummaryViewModel>() {

    private val args: EarnSummaryFragmentArgs by navArgs()

    @Inject
    lateinit var webController: WebController

    override fun bindingInflater(): Inflater<LoyaltyFragmentEarnSummary10Binding> {
        return LoyaltyFragmentEarnSummary10Binding::inflate
    }

    override val viewModel: EarnSummaryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.init(
                propertyCode = args.propertyCode,
                brandCode = args.brandCode
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                EarnSummaryEvents.NavigateBackEvent -> navigateUp()
                EarnSummaryEvents.NavigateToAccountActivity -> navigateToAccountActivityFragment()
                is EarnSummaryEvents.NavigateToBenefits -> navigateToBenefitsFragment(
                        it.levelCode
                )

                is EarnSummaryEvents.NavigateToCoBrandWebView -> navigateToCoBrandWebViewFragment(
                        it.url
                )

                is EarnSummaryEvents.NavigateToWebView -> navigationToWebView(it.url)
            }
        }
    }

    private fun navigateToCoBrandWebViewFragment(url: String) {
        webController.openWeb(urlStr = url, activity = activity, useChromeTab = false) {
            findNavController().navigateSafe(
                    EarnSummaryFragmentDirections.actionLoyaltyEarningsFragmentToCoBrandWebFragment(
                            webUrl = url
                    )
            )
        }
    }

    private fun navigateToBenefitsFragment(levelCode: String) {
        findNavController().navigateSafe(
                resId = R.id.action_loyaltyEarningsFragment_to_benefitsFragment,
                args = AccountHubBenefitsFragmentArgs(
                        benefitsLevel = levelCode
                ).toBundle()
        )
    }

    private fun navigateToAccountActivityFragment() {
        findNavController().navigateSafe(
                R.id.action_loyaltyEarningsFragment_to_accountActivityFragment
        )
    }

    private fun navigationToWebView(url: String) = webController.openWeb(url, activity) {
        findNavController().navigateSafe(
                EarnSummaryFragmentDirections.actionLoyaltyEarningsFragmentToWebViewFragment(
                        url
                )
        )
    }
}
