package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.eaa.view

import android.content.DialogInterface
import android.os.Bundle
import android.view.View
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.common.message_dialog.MessageDialogResult
import com.marriott.mrt.v10.features.common.message_dialog.generic_message_dialog.GenericMessageDialogFragment
import com.marriott.mrt.v10.features.common.message_dialog.view.MessageDialogFragmentArgs
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.eaa.view_model.EAAMFAEvents
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.eaa.view_model.EAAMFAViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class EAAMFAFragment :
    MarriottBaseComposeBottomSheetDialogFragment<EAAMFAViewModel>() {

    private val args: EAAMFAFragmentArgs by navArgs()

    companion object {
        const val EAA_MFA_RESULT = "EAA_MFA_RESULT"
        const val EAA_FIRST_SIGN_IN_RESULT = "EAA_FIRST_SIGN_IN_RESULT"
        private const val ADADelay: Long = 1000
    }

    override val viewModel: EAAMFAViewModel by viewModels()

    @Composable
    override fun Content() {
        EAAMFAView(viewModel = viewModel)
    }

    @Inject
    lateinit var webController: WebController

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.setEAAMFAArgs(args)
        observeMessageDialogResult()
        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                is EAAMFAEvents.NavigateBackEvent -> {
                    findNavController().setNavigationResult(
                            EAA_FIRST_SIGN_IN_RESULT,
                            event.isFirstSignIn
                    )
                    navigateUp(event.displayMessage)
                }

                is EAAMFAEvents.NavigateToApp -> {
                    // navigating back to the app after successfully completing OTP, closing
                    // sign in dialog if it's still open behind the OTP screen
                    if (!findNavController().popBackStack(R.id.signInDialogFragment, true)) {
                        navigateUp()
                    }
                }

                is EAAMFAEvents.NavigateToTermsAndConditions -> navigateToTermsAndConditions(
                        event.url
                )

                is EAAMFAEvents.OpenNativePhoneDialer -> launchNativePhoneDialer(event.phoneNumber)
                is EAAMFAEvents.NavigateVisitHelpCenterEvent -> navigateToHelpCenterFragment(
                        event.url
                )

                is EAAMFAEvents.DisplayOTPOptionsErrorMessage -> displayErrorMessage(
                        event.errorMessage
                )

                is EAAMFAEvents.ShowMessageDialog -> navigateToMessageDialog(
                        event.title,
                        event.body,
                        event.button
                )

                is EAAMFAEvents.NavigateToWebView -> navigateToWebView(url = event.url)
                else -> Unit
            }
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        viewModel.onDialogDismiss()
        super.onDismiss(dialog)
    }

    private fun navigateToHelpCenterFragment(url: String) {
        webController.openWeb(url, activity) { destinationUrl ->
            findNavController().navigateSafe(
                    EAAMFAFragmentDirections.actionEaaMFAFragmentToWebViewFragment(
                            url = destinationUrl
                    )
            )
        }
    }

    private fun navigateToTermsAndConditions(url: String) {
        webController.openWeb(url, activity) { destinationUrl ->
            findNavController().navigateSafe(
                    EAAMFAFragmentDirections.actionEaaMFAFragmentToWebViewFragment(
                            url = destinationUrl
                    )
            )
        }
    }

    private fun navigateToWebView(url: String) {
        webController.openWeb(url, activity) { destinationUrl ->
            findNavController().navigateSafe(
                    EAAMFAFragmentDirections.actionEaaMFAFragmentToWebViewFragment(
                            url = destinationUrl
                    )
            )
        }
    }

    private fun launchNativePhoneDialer(phoneNumber: String) = safeNavigateToDialer(phoneNumber)

    private fun navigateToMessageDialog(
            @StringRes title: Int,
            @StringRes body: Int,
            @StringRes button: Int
    ) {
        val args = MessageDialogFragmentArgs(titleRes = title, bodyRes = body, buttonRes = button)
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.sign_in,
                resId = R.id.messageDialogFragment,
                args = args.toBundle()
        )
    }

    private fun observeMessageDialogResult() =
            findNavController().getNavigationResult<MessageDialogResult?>(
                    GenericMessageDialogFragment.MESSAGE_DIALOG_RESULT
            )
                    ?.observe(viewLifecycleOwner) { dialogResult ->
                        dialogResult?.let {
                            viewModel.handleMessage(
                                    buttonRes = it.buttonRes,
                                    buttonPressed = it.buttonPressed
                            )
                            findNavController().setNavigationResult(
                                    GenericMessageDialogFragment.MESSAGE_DIALOG_RESULT,
                                    null
                            )
                        }
                    }

    private fun navigateUp(displayMessage: String?) {
        displayMessage?.let {
            findNavController().setNavigationResult(EAA_MFA_RESULT, it)
        }
        navigateUp()
    }
}
