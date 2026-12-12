package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_partners.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LoyaltyFragmentEarnRedeemPartner10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_partners.view_model.EarnRedeemPartnerEvents
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_partners.view_model.EarnRedeemPartnerViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.view.EarnRedeemFragmentDirections
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class EarnRedeemPartnerDialogFragment :
    MarriottBaseDataBindingBottomSheetDialogFragment<LoyaltyFragmentEarnRedeemPartner10Binding, EarnRedeemPartnerViewModel>() {

    @Inject
    lateinit var webController: WebController

    private val args: EarnRedeemPartnerDialogFragmentArgs by navArgs()

    override fun bindingInflater(): Inflater<LoyaltyFragmentEarnRedeemPartner10Binding> =
            LoyaltyFragmentEarnRedeemPartner10Binding::inflate

    override val viewModel: EarnRedeemPartnerViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.showEarnRedeemPartnerData(args.partnerType, args.pageType)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is EarnRedeemPartnerEvents.NavigateBack -> dismiss()

                is EarnRedeemPartnerEvents.NavigateToWeb -> navigateToWeb(it.url)
            }
        }
    }

    private fun navigateToWeb(url: String) {
        webController.openWeb(url, activity) { destinationUrl ->
            findNavController().navigateSafe(
                    EarnRedeemFragmentDirections.actionEarnRedeemFragmentToWebViewFragment(
                            destinationUrl
                    )
            )
        }
    }
}
