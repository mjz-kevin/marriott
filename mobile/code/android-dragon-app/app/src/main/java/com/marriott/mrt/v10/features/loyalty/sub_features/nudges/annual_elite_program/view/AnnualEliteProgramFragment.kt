package com.marriott.mrt.v10.features.loyalty.sub_features.nudges.annual_elite_program.view

import android.content.DialogInterface
import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.common.main.MainActivity
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.annual_elite_program.view_model.AnnualEliteProgramEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.annual_elite_program.view_model.AnnualEliteProgramViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AnnualEliteProgramFragment : MarriottBaseComposeBottomSheetDialogFragment<AnnualEliteProgramViewModel>() {

    override val viewModel: AnnualEliteProgramViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    @Composable
    override fun Content() {
        AnnualEliteProgramView(viewModel = viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                AnnualEliteProgramEvent.DismissDialog -> navigateUp()
                AnnualEliteProgramEvent.PromotionAndOffersClicked -> navigateToPromotionsListFragment()
                is AnnualEliteProgramEvent.CreditCardClicked -> navigateToCreditCard(it.url)
                is AnnualEliteProgramEvent.LearnMoreClicked -> navigateToWebViewActivity(it.url)
            }
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        viewModel.storeCurrentDateToSharedPrefs()
    }

    override fun onDestroyView() {
        if (activity is MainActivity) {
            (activity as MainActivity).onAnnualEliteProgramInterruptClosed()
        }
        super.onDestroyView()
    }

    private fun navigateToPromotionsListFragment() {
        val action = AnnualEliteProgramFragmentDirections.actionAnnualEliteProgramFragmentToPromotionLandingFragment(
                promotionId = ""
        )
        findNavController().navigateSafe(action)
    }

    private fun navigateToWebViewActivity(webUrl: String) {
        webController.openWeb(webUrl, activity) { url ->
            findNavController().navigateSafe(
                    AnnualEliteProgramFragmentDirections.actionAnnualEliteProgramFragmentToWebViewFragment(url)
            )
        }
    }

    private fun navigateToCreditCard(url: String) {
        webController.openWeb(url, activity) {
            findNavController().navigateSafe(
                    AnnualEliteProgramFragmentDirections.actionAnnualEliteProgramFragmentToWebViewFragment(it)
            )
        }
    }

}
