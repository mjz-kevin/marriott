package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.need_help.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.need_help.view_model.NeedHelpDialogEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.need_help.view_model.NeedHelpDialogViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class NeedHelpDialogFragment :
        MarriottBaseComposeBottomSheetDialogFragment<NeedHelpDialogViewModel>() {
    @Inject
    lateinit var webController: WebController

    private val args: NeedHelpDialogFragmentArgs by navArgs()

    @Composable
    override fun Content() {
        NeedHelpDialogView(viewModel)
    }

    override val viewModel: NeedHelpDialogViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) { needHelpDialogEvent ->
            when (needHelpDialogEvent) {
                NeedHelpDialogEvent.NavigateBackEvent -> navigateUp()
                NeedHelpDialogEvent.NavigateForgotPasswordEvent -> navigateToForgotPasswordFragment()
                NeedHelpDialogEvent.NavigateForgotMemberNumberEvent -> navigateToForgotMemberNumberFragment()
                is NeedHelpDialogEvent.NavigateToDialerEvent -> safeNavigateToDialer(needHelpDialogEvent.phoneNumber)
                is NeedHelpDialogEvent.NavigateVisitHelpCenterEvent -> navigateToHelpCenterFragment(
                        needHelpDialogEvent.url
                )
            }
        }
    }

    private fun navigateToHelpCenterFragment(helpCenterUrl: String) {
        webController.openWeb(helpCenterUrl, activity) { url ->
            findNavController().navigateSafe(
                    NeedHelpDialogFragmentDirections.actionNeedHelpDialogFragmentToWebViewFragment(url)
            )
        }
    }

    private fun navigateToForgotMemberNumberFragment() {
        findNavController().navigateSafe(R.id.action_needHelpDialogFragment_to_lookUpMemberNumberDialogFragment)
    }

    private fun navigateToForgotPasswordFragment() {
        findNavController().navigateSafe(
                NeedHelpDialogFragmentDirections.actionNeedHelpDialogFragmentToResetPasswordDialogFragment(
                        userName = args.userName
                )
        )
    }

}
