package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.change_password.view

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LoyaltyFragmentLoggedOutChangePassword10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.change_password.view_model.LoggedOutChangePasswordEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.change_password.view_model.LoggedOutChangePasswordViewModel
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.JoinDialogFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.biometrics.view.BiometricDialogFragment
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoggedOutChangePasswordDialogFragment : MarriottBaseDataBindingBottomSheetDialogFragment<
        LoyaltyFragmentLoggedOutChangePassword10Binding,
        LoggedOutChangePasswordViewModel
        >() {

    companion object {
        const val CHANGE_PASSWORD_RESET_TOKEN = "CHANGE_PASSWORD_RESET_TOKEN"
        const val RESET_PASSWORD_SUCCESS_RESULT = "RESET_PASSWORD_SUCCESS_RESULT"
    }

    override fun bindingInflater(): Inflater<LoyaltyFragmentLoggedOutChangePassword10Binding> {
        return LoyaltyFragmentLoggedOutChangePassword10Binding::inflate
    }

    override val viewModel: LoggedOutChangePasswordViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val resetToken = arguments?.getString(CHANGE_PASSWORD_RESET_TOKEN)
        resetToken?.let {
            viewModel.setResetToken(it)
        }
        // clear any arguments so they aren't re-used.
        arguments?.clear()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setFragmentResultListener(BiometricDialogFragment.BIOMETRIC_RESULT_KEY) { _, bundle ->
            when (bundle.getInt(BiometricDialogFragment.BIOMETRIC_BODY_KEY, -1)) {
                BiometricDialogFragment.BIOMETRIC_AUTHENTICATED -> {
                    viewModel.onBiometricAuthenticated()
                }

                BiometricDialogFragment.BIOMETRIC_ERROR -> {
                    viewModel.onBiometricError()
                }

                BiometricDialogFragment.BIOMETRIC_CANCELLED -> {
                    viewModel.onBiometricCancelled()
                }
            }
        }

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                LoggedOutChangePasswordEvent.NavigateBackEvent -> navigateUp()
                LoggedOutChangePasswordEvent.NavigateToSignIn -> navigateToSignIn()
                LoggedOutChangePasswordEvent.NavigateToBiometricDialog -> navigateToBiometricDialogFragment()
                is LoggedOutChangePasswordEvent.UpdateTouchId -> updateTouchId(it.isEnabled)
                is LoggedOutChangePasswordEvent.ShowErrorEvent -> showErrorMessage(it.errorMessage)
            }
        }

        viewModel.viewState.observe(viewLifecycleOwner) {
            viewModel.checkIsSubmitReady()
        }
    }

    private fun updateTouchId(enabled: Boolean) {
        findNavController().setNavigationResult(JoinDialogFragment.KEY_TOUCH_ID_RESULT, enabled)
    }

    private fun navigateToSignIn() {
        setFragmentResult(RESET_PASSWORD_SUCCESS_RESULT, bundleOf())

        val navOptions: NavOptions = navOptions {
            popUpTo(R.id.loggedOutChangePasswordDialogFragment) {
                inclusive = true
            }
        }
        findNavController().navigateSafeNestedGraph(R.id.sign_in, R.id.signInDialogFragment, navOptions = navOptions)
    }

    private fun navigateToBiometricDialogFragment() {
        findNavController().navigateSafeNestedGraph(R.id.sign_in, R.id.biometricDialogFragment)
    }

    private fun showErrorMessage(errorMessage: String?) {
        errorMessage?.let {
            MRTSnackbar.makeAlertWithUserDismiss(binding.root, it).show()
        }
    }
}
