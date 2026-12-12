package com.marriott.mrt.v10.features.common.mfa.view

import android.os.Bundle
import android.view.View
import androidx.annotation.StringRes
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LoyaltyFragmentMfa10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.core.util.ADAUtils
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.common.main.MainActivity
import com.marriott.mrt.v10.features.common.message_dialog.MessageDialogResult
import com.marriott.mrt.v10.features.common.message_dialog.generic_message_dialog.GenericMessageDialogFragment
import com.marriott.mrt.v10.features.common.message_dialog.view.MessageDialogFragmentArgs
import com.marriott.mrt.v10.features.common.mfa.view_model.MFAEvents
import com.marriott.mrt.v10.features.common.mfa.view_model.MFAViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MFAFragment :
        MarriottBaseViewDataBindingFragment<LoyaltyFragmentMfa10Binding, MFAViewModel>() {

    private val args: MFAFragmentArgs by navArgs()

    companion object {
        private const val ADADelay: Long = 1000
        const val NAVIGATE_TO_KEY = "navigateTo"
        const val IS_TO_UPDATE_AUTH_PREF_KEY = "shouldUpdateAuthPref"
        const val IS_AUTH_PREF_ENABLED_KEY = "isMFAEnabled"
    }

    override val viewModel: MFAViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    override fun getSignInDestinationId() = R.id.myAccountSignedOutFragment

    override fun bindingInflater(): Inflater<LoyaltyFragmentMfa10Binding> =
            LoyaltyFragmentMfa10Binding::inflate

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.setArgs(
                navigateTo = args.navigateTo,
                isMFAEnabled = args.isMFAEnabled,
                shouldUpdateAuthPref = args.shouldUpdateAuthPref,
                hrtRequiredModel = args.hrtRequiredModel
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                is MFAEvents.NavigateToAppAfterSignIn -> navigateBack()
                is MFAEvents.NavigateBackEvent -> navigateToPreviousScreen(
                        event.displayMessage
                )

                is MFAEvents.NavigateToWebView -> navigateToWebView(
                        event.url
                )

                is MFAEvents.OpenNativePhoneDialer -> launchNativePhoneDialer(
                        event.phoneNumber
                )

                is MFAEvents.NavigateVisitHelpCenterEvent -> navigateToHelpCenterFragment(event.url)
                is MFAEvents.DisplayOTPOptionsErrorMessage -> displayErrorMessage(
                        event.errorMessage
                )

                is MFAEvents.ShowMessageDialog -> navigateToMessageDialog(
                        event.title,
                        event.body,
                        event.button
                )

                MFAEvents.ADAVerifyCodeFocus -> {
                    ADAUtils.tryAccessibilityFocusWithDelay(
                            binding.mfaOtpLayout.codeSentViaTextTextView,
                            ADADelay
                    )
                }

                MFAEvents.ADAInvalidCodeFocus -> {
                    ADAUtils.tryAccessibilityFocusWithDelay(
                            binding.mfaOtpLayout.mfaErrorMessageInlineView,
                            ADADelay
                    )
                }

                is MFAEvents.NavigateToUpdatePhoneNumberFragment -> navigateToUpdatePhoneNumberFragment(
                        event.isMFAEnabled,
                        event.shouldUpdateAuthPref
                )

                MFAEvents.DisplaySkipConfirmationDialog -> showContinueWithoutMobileKeyDialog()
                MFAEvents.NavigateToNotificationModalFragment -> navigateToEnableNudgeFragment()
                MFAEvents.NavigateToMarketingConsentFragment -> navigateToMarketingConsentFragment()

            }
        }

        observeMessageDialogResult()
    }

    private fun showContinueWithoutMobileKeyDialog() {
        this.context?.simpleDialog(
                title = R.string.MOBILE_KEY_MFA_SKIP_VERIFICATION_TITLE,
                body = R.string.OTP_CONTINUE_WITHOUT_MOBILE_KEY,
                positive = R.string.CONTINUE_BUTTON_TITLE,
                negative = R.string.GENERAL_DISMISS_BUTTON,
                cancelable = true,
                dialogCallback = { dialogSelection ->
                    when (dialogSelection) {
                        DialogSelection.Positive -> viewModel.onSkipConfirmed()
                        else -> {}
                    }
                }
        )
    }

    private fun navigateToHelpCenterFragment(url: String) {
        webController.openWeb(url, activity) { destinationUrl ->
            findNavController().navigateSafe(
                    MFAFragmentDirections.actionMfaFragmentToWebViewFragment(
                            url = destinationUrl
                    )
            )
        }
    }

    private fun navigateToWebView(url: String) {
        webController.openWeb(url, activity) { destinationUrl ->
            findNavController().navigateSafe(
                    MFAFragmentDirections.actionMfaFragmentToWebViewFragment(
                            url = destinationUrl,
                            title = ""
                    )
            )
        }
    }

    private fun launchNativePhoneDialer(phoneNumber: String) = safeNavigateToDialer(phoneNumber)

    private fun navigateToPreviousScreen(displayMessage: String?) {
        navigateBack()
        (activity as? MainActivity)?.mainCoordinatorLayout?.let { view ->
            displayMessage?.let {
                MRTSnackbar.makeMessageWithUserDismiss(view, it).show()
            }
        }
    }

    private fun navigateToUpdatePhoneNumberFragment(
            isMFAEnabled: Boolean,
            shouldUpdateAuthPref: Boolean
    ) {
        findNavController().navigateSafe(
                R.id.action_mfaFragment_to_updateMobileNumberFragment,
                args = UpdateMobileNumberFragmentArgs(
                        isMFAEnabled = isMFAEnabled,
                        shouldUpdateAuthPref = shouldUpdateAuthPref
                ).toBundle()
        )
    }

    private fun navigateToMessageDialog(
            @StringRes title: Int,
            @StringRes body: Int,
            @StringRes button: Int
    ) {
        val args = MessageDialogFragmentArgs(titleRes = title, bodyRes = body, buttonRes = button)
        findNavController().navigateSafe(R.id.messageDialogFragment, args.toBundle())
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

    private fun navigateToEnableNudgeFragment() {
        findNavController().navigateSafe(MFAFragmentDirections.actionMfaFragmentToEnableNotificationFragment())
    }

    private fun navigateToMarketingConsentFragment() {
        findNavController().navigateSafe(MFAFragmentDirections.actionMfaFragmentToMarketConsentFragment())
    }

}
