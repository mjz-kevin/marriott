package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_stay.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LoyaltyFragmentEarnRedeemInfo10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_stay.view_model.EarnRedeemInfoDialogEvents
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_stay.view_model.EarnRedeemInfoDialogViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class EarnRedeemInfoBottomSheetFragment :
    MarriottBaseDataBindingBottomSheetDialogFragment<LoyaltyFragmentEarnRedeemInfo10Binding, EarnRedeemInfoDialogViewModel>() {

    @Inject
    lateinit var webController: WebController

    override val viewModel: EarnRedeemInfoDialogViewModel by viewModels()

    val args: EarnRedeemInfoBottomSheetFragmentArgs by navArgs()

    override fun bindingInflater(): Inflater<LoyaltyFragmentEarnRedeemInfo10Binding> {
        return LoyaltyFragmentEarnRedeemInfo10Binding::inflate
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is EarnRedeemInfoDialogEvents.NavigateToWeb -> navigateToWeb(it.url)
                EarnRedeemInfoDialogEvents.OnCloseClicked -> {
                    navigateUp()
                }
            }
        }
        viewModel.setStayEarnRedeemPointsType(args.offerTag)
    }

    private fun navigateToWeb(url: String) {
        webController.openWeb(url, activity) {
            findNavController().navigateSafe(
                    EarnRedeemInfoBottomSheetFragmentDirections.actionEarnRedeemInfoBottomSheetFragmentToWebViewFragment(
                            url
                    )
            )
        }
    }
}
