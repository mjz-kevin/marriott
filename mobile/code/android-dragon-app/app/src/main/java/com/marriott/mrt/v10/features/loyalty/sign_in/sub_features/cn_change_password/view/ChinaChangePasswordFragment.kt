package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LoyaltyFragmentChinaChangePassword10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view_model.ChangePasswordInput
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view_model.ChinaChangePasswordEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view_model.ChinaChangePasswordViewModel
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ChinaChangePasswordFragment : MarriottBaseDataBindingBottomSheetDialogFragment<LoyaltyFragmentChinaChangePassword10Binding, ChinaChangePasswordViewModel>() {

    private val args by navArgs<ChinaChangePasswordFragmentArgs>()

    override val viewModel by viewModels<ChinaChangePasswordViewModel>()

    override fun bindingInflater(): Inflater<LoyaltyFragmentChinaChangePassword10Binding> {
        return LoyaltyFragmentChinaChangePassword10Binding::inflate
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.initViewModel(args)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                ChinaChangePasswordEvent.NavigateBackEvent -> navigateUp()
                ChinaChangePasswordEvent.NavigateToSignIn -> navigateToSignIn()
                is ChinaChangePasswordEvent.NavigateToDialerEvent -> safeNavigateToDialer(it.phoneNumber)
                is ChinaChangePasswordEvent.ShowErrorEvent -> showErrorMsg(it.errorMessage)
                is ChinaChangePasswordEvent.ShowSuccessEvent -> showSuccessMsg(it.successMessage)
                is ChinaChangePasswordEvent.ShowResetPasswordSuccessEvent -> showResetPasswordSuccess(
                        it.successMessage
                )

                is ChinaChangePasswordEvent.NavigateToChangePasswordViaEmail -> navigateToChangePasswordViaEmail(
                    it.changePasswordInput
                )
            }
        }
    }

    private fun navigateToSignIn() {
        if (!findNavController().popBackStack(R.id.signInDialogFragment, true)) {
            navigateUp()
        }
    }

    private fun navigateToChangePasswordViaEmail(changePasswordInput: ChangePasswordInput) {
        findNavController().navigateSafe(
                ChinaChangePasswordFragmentDirections.actionChinaChangePasswordFragmentToChinaChangePasswordViaEmailFragment(
                        changePasswordInput = changePasswordInput
                )
        )
    }

    private fun showResetPasswordSuccess(message: String?) {
        dismissKeyboard()
        message?.let { msg ->
            activity?.window?.decorView?.rootView?.let {
                MRTSnackbar.makeMessageWithUserDismiss(it, msg)
                        .show()
            }
        }
    }

    private fun showSuccessMsg(message: String?) {
        dismissKeyboard()
        message?.let {
            MRTSnackbar.makeMessageWithUserDismiss(binding.root, it)
                    .show()
        }
    }

    private fun showErrorMsg(errorMessage: String?) {
        dismissKeyboard()
        errorMessage?.let {
            MRTSnackbar.makeAlertWithUserDismiss(binding.root, it).show()
        }
    }
}
