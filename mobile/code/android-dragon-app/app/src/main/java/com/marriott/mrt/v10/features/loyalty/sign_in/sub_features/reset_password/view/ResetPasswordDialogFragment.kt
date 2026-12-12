package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.reset_password.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view_model.ChangePasswordInput
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.reset_password.view_model.ResetPasswordDialogEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.reset_password.view_model.ResetPasswordDialogViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * https://marriott.invisionapp.com/console/N.App-Redesign---Loyalty-ckqn0bnyt7gzh01v2q5lyyey3/ckqn0n774gw7z01y4yncphp2t/inspect
 */

@AndroidEntryPoint
class ResetPasswordDialogFragment :
        MarriottBaseComposeBottomSheetDialogFragment<ResetPasswordDialogViewModel>() {

    override val viewModel: ResetPasswordDialogViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    private val tooltipBottomSheetDialog by lazy {
        BottomSheetDialog(requireContext(), R.style.BottomSheetDialog_Rounded)
    }

    private val args: ResetPasswordDialogFragmentArgs by navArgs()

    companion object {
        const val SUCCESS_MESSAGE_RESULT_KEY = "SUCCESS_MESSAGE_RESULT_KEY"
    }

    @Composable
    override fun Content() {
        ResetPasswordDialogView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.initUserName(args.userName)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                ResetPasswordDialogEvent.NavigateBackEvent -> navigateUp()
                ResetPasswordDialogEvent.NavigateToMemberNumberLookUp -> navigateToLookUpMemberNumber()
                ResetPasswordDialogEvent.PhoneNumberUnverifiedEvent -> showPhoneNumberUnverifiedEvent()
                ResetPasswordDialogEvent.SuccessMessageEvent -> displaySuccessMessage()
                is ResetPasswordDialogEvent.NavigateVisitHelpCenterEvent -> navigateToHelpCenterFragment(
                        it.helpCenterUrl
                )

                is ResetPasswordDialogEvent.NavigateToDialer -> safeNavigateToDialer(it.phoneNumber)
                is ResetPasswordDialogEvent.NavigationToChangePassword -> navigationToChangePassword(
                    it.changePasswordInput,
                    it.showViaEmailChangePassword
                )
                ResetPasswordDialogEvent.DismissKeyboardEvent -> dismissKeyboard()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (tooltipBottomSheetDialog.isShowing) {
            tooltipBottomSheetDialog.dismiss()
        }
    }

    private fun showPhoneNumberUnverifiedEvent() {
        MRTSnackbar.makeMessageWithUserDismiss(requireView(), R.string.FORGOT_PASSWORD_PHONE_HAS_NOT_VERIFIED)
                .addAction(R.string.LOGIN_PAGE_CUSTOMER_SUPPORT_BUTTON_TITLE, listener = {
                    viewModel.onVisitHelpCenterClicked()
                })
                .show()
    }

    private fun navigateToHelpCenterFragment(helpCenterUrl: String) {
        webController.openWeb(helpCenterUrl, activity) { url ->
            val action = ResetPasswordDialogFragmentDirections.actionResetPasswordDialogFragmentToWebViewFragment(
                    url
            )
            findNavController().navigateSafe(directions = action)
        }
    }

    private fun navigateToLookUpMemberNumber() {
        findNavController().navigateSafe(R.id.action_resetPasswordDialogFragment_to_lookUpMemberNumberDialogFragment)
    }

    private fun displaySuccessMessage() {
        setFragmentResult(SUCCESS_MESSAGE_RESULT_KEY, bundleOf())

        /**
         * Pop back stack until SignIn Dialog Node.
         * Note: we cannot pass startDestinationId here as param
         * because parent graph is source graph we navigate not the SignIn graph.
         */
        findNavController().popBackStack(R.id.signInDialogFragment, false)

    }

    private fun navigationToChangePassword(changePasswordInput: ChangePasswordInput, showViaEmailChangePassword: Boolean) {
        findNavController().navigateSafe(
                ResetPasswordDialogFragmentDirections.actionResetPasswordDialogFragmentToChinaChangePasswordFragment(
                        changePasswordInput = changePasswordInput,
                        showViaEmailChangePassword = showViaEmailChangePassword
                )
        )
    }
}
