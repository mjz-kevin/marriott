package com.marriott.mrt.v10.features.loyalty.sub_features.one_click_join.view

import android.content.DialogInterface
import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LoyaltyFragmentOneClickJoin10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.core.persistence.models.join.PrefillJoinUserInfo
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.JoinDialogFragmentDirections
import com.marriott.mrt.v10.features.loyalty.sign_in.view.SignInDialogFragmentArgs
import com.marriott.mrt.v10.features.loyalty.sub_features.one_click_join.view_model.OneClickJoinEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.one_click_join.view_model.OneClickJoinViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class OneClickJoinFragment :
    MarriottBaseDataBindingBottomSheetDialogFragment<LoyaltyFragmentOneClickJoin10Binding, OneClickJoinViewModel>() {

    @Inject
    lateinit var webController: WebController

    override val viewModel: OneClickJoinViewModel by viewModels()

    private val args by navArgs<OneClickJoinFragmentArgs>()

    override fun bindingInflater(): Inflater<LoyaltyFragmentOneClickJoin10Binding> =
            LoyaltyFragmentOneClickJoin10Binding::inflate

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.initData(args.pageSource)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Remove RecyclerView's default animation effect
        binding.joinScreenComplianceRecyclerView.itemAnimator = null

        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                OneClickJoinEvents.NavigateBack -> navigateUp()
                OneClickJoinEvents.NavigateToSignIn -> navigateToSignIn()
                is OneClickJoinEvents.OpenWebViewEvent -> openDestinationUrlInWebView(event.destinationUrl)
                is OneClickJoinEvents.ViewTermsEvent -> openViewTermsWebView(event.termsUrl)
                is OneClickJoinEvents.ShowErrorEvent -> showErrorMsg(event.message)
                is OneClickJoinEvents.NavigateToJoinMarriott -> navigateToJoinMarriott(event.prefillJoinUserInfo)
                is OneClickJoinEvents.DuplicatePhoneAndEmailAddressErrorEvent -> showDuplicatePhoneAndEmailErrorDialog(
                        event.username,
                        event.errorMessage
                )
                is OneClickJoinEvents.ShowSuccessEvent -> showSuccessMsg(event.successMessage)
                is OneClickJoinEvents.NavigateToDialer -> safeNavigateToDialer(event.phoneNumber)
            }
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        viewModel.postSignInStatus()
    }

    private fun navigateToJoinMarriott(prefillJoinUserInfo: PrefillJoinUserInfo?) {
        findNavController().navigateSafe(
                OneClickJoinFragmentDirections.actionOneClickJoinFragmentToJoinDialogFragment(
                        prefillJoinUserInfo
                )
        )
    }

    private fun navigateToSignIn() {
        findNavController().navigateSafe(
                OneClickJoinFragmentDirections.actionOneClickJoinFragmentToSignInDialogFragment()
        )
    }

    private fun openDestinationUrlInWebView(destinationUrl: String) {
        webController.openWeb(destinationUrl, activity) { url ->
            val action =
                    OneClickJoinFragmentDirections.actionOneClickJoinFragmentToViewTermsWebViewFragment(
                            destinationUrl
                    )
            findNavController().navigateSafe(directions = action)
        }
    }

    private fun openViewTermsWebView(termsUrl: String) {
        //  this fun explicitly for korea where we need to show I agree button, So not using webController.
        val action = JoinDialogFragmentDirections
                .actionJoinDialogFragmentToViewTermsWebViewFragment(termsUrl, termsUrl, true)
        findNavController().navigateSafe(directions = action)
    }

    private fun showErrorMsg(errorMessage: String?) {
        dismissKeyboard()
        errorMessage?.let {
            MRTSnackbar.makeAlertWithUserDismiss(binding.root, it).show()
        }
    }

    private fun showSuccessMsg(message: String?) {
        dismissKeyboard()
        message?.let {
            MRTSnackbar.makeAlertWithUserDismiss(binding.root, message)
                    .show()
        }
    }

    private fun showDuplicatePhoneAndEmailErrorDialog(userName: String, errorMessage: String) {
        dismissKeyboard()
        MRTSnackbar.makeAlertWithUserDismiss(binding.root, errorMessage)
                .addAction(R.string.LOGIN_PAGE_SIGNIN_BUTTON_TITLE, listener = {
                    navigateUp()
                    findNavController().navigateSafeNestedGraph(
                            R.id.sign_in,
                            R.id.signInDialogFragment,
                            args = SignInDialogFragmentArgs(userName = userName).toBundle()
                    )
                })
                .show()
    }
}
