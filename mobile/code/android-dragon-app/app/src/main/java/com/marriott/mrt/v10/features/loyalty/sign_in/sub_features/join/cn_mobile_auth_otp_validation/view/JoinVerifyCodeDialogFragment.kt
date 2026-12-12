package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.snackbar.BaseTransientBottomBar.BaseCallback
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.FragmentJoinVerifyCodeDialog10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.view_model.JoinVerifyCodeDialogEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.view_model.JoinVerifyCodeDialogViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class JoinVerifyCodeDialogFragment :
        MarriottBaseDataBindingBottomSheetDialogFragment<FragmentJoinVerifyCodeDialog10Binding, JoinVerifyCodeDialogViewModel>() {

    override val viewModel: JoinVerifyCodeDialogViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    private val args: JoinVerifyCodeDialogFragmentArgs by navArgs()

    override fun bindingInflater(): Inflater<FragmentJoinVerifyCodeDialog10Binding> {
        return FragmentJoinVerifyCodeDialog10Binding::inflate
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.initArgs(args)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                JoinVerifyCodeDialogEvent.NavigateBackEvent -> navigateUp()
                is JoinVerifyCodeDialogEvent.NavigateVisitHelpCenterEvent -> navigateToHelpCenterFragment(
                        it.helpCenterUrl
                )
                is JoinVerifyCodeDialogEvent.NavigateToDialer -> safeNavigateToDialer(it.phoneNumber)
                is JoinVerifyCodeDialogEvent.ShowErrorEvent -> showErrorMsg(it.errorMessage)
                is JoinVerifyCodeDialogEvent.ShowSuccessEvent -> showSuccessMsg(it.successMessage)
                is JoinVerifyCodeDialogEvent.RegisterMobilePhoneErrorEvent -> showRegisterMobilePhoneError(
                    it.errorMessage
                )
                is JoinVerifyCodeDialogEvent.RegisterMobilePhoneSuccessEvent -> showRegisterMobilePhoneSuccess(
                    it.successMessage
                )
            }
        }
    }

    private fun navigateToHelpCenterFragment(helpCenterUrl: String) {
        webController.openWeb(helpCenterUrl, activity) { url ->
            val action = JoinVerifyCodeDialogFragmentDirections.actionJoinVerifyCodeDialogFragmentToViewTermsWebViewFragment(
                    url
            )
            findNavController().navigateSafe(directions = action)
        }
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
            MRTSnackbar.makeMessageWithUserDismiss(binding.root, message)
                    .show()
        }
    }

    private fun showRegisterMobilePhoneError(message: String) {
        dismissKeyboard()
        activity?.window?.decorView?.rootView?.let {
            MRTSnackbar.makeAlertWithUserDismiss(it, message).show()
        }
        navigateUp()
    }

    private fun showRegisterMobilePhoneSuccess(message: String) {
        dismissKeyboard()
        activity?.window?.decorView?.rootView?.let {
            MRTSnackbar.makeMessageWithUserDismiss(it, message)
                    .apply {
                        if (args.isProfileRefresh) {
                            addCallback(object : BaseCallback<MRTSnackbar>() {
                                override fun onDismissed(
                                        transientBottomBar: MRTSnackbar?,
                                        event: Int
                                ) {
                                    super.onDismissed(transientBottomBar, event)
                                    transientBottomBar?.removeCallback(this)
                                    viewModel.sendProfileRefreshSuccessEvent()
                                }
                            })
                        }
                    }.show()
        }
        navigateUp()
    }
}
