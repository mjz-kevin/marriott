package com.marriott.mrt.v10.features.loyalty.sub_features.settings.change_password.view

import android.os.Bundle
import android.view.View
import androidx.annotation.StringRes
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.marriott.components.view_extensions.applyIMEListener
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LoyaltyFragmentMyAccountChangePassword10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.features.common.main.MainActivity
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.JoinDialogFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.biometrics.view.BiometricDialogFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.change_password.view_model.ChangePasswordEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.change_password.view_model.ChangePasswordViewModel
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ChangePasswordFragment :
    MarriottBaseViewDataBindingFragment<LoyaltyFragmentMyAccountChangePassword10Binding, ChangePasswordViewModel>() {

    override val viewModel: ChangePasswordViewModel by viewModels()

    override fun getSignInDestinationId(): Int = R.id.myAccountSignedOutFragment

    override fun bindingInflater(): Inflater<LoyaltyFragmentMyAccountChangePassword10Binding> =
            LoyaltyFragmentMyAccountChangePassword10Binding::inflate

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        handleInputFieldsVisibility()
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

        viewModel.setBiometricOptions()

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                ChangePasswordEvent.NavigateToBiometricDialog -> navigateToBiometricDialogFragment()
                ChangePasswordEvent.NavigateCloseEvent -> navigateBack()
                is ChangePasswordEvent.ShowSuccessEvent -> displaySuccessMessage(it.successMessage)
                is ChangePasswordEvent.UpdateTouchId -> updateTouchId(it.isEnabled)
                is ChangePasswordEvent.ShowErrorEvent -> showErrorMessage(it.errorMessage)
            }
        }
    }

    /* This method helps ensure better user experience when
     * users go through Change Password flow.
     * Confirm Password field will be scrolled up to make sure
     * it is visible to the user while soft keyboard is displayed.
     */
    private fun handleInputFieldsVisibility() {
        val anchorView = binding.anchorView
        val textInputLayout = binding.confirmPasswordTextInputLayout
        val touchIdToggle = binding.changePasswordEnableTouchSwitchView
        // applying on last field in the NestedScrollView to avoid empty bottom padding
        // when the "Submit" CTA is hidden while soft keyboard is shown.
        touchIdToggle.applyIMEListener()
        val vtObserver = anchorView.viewTreeObserver
        if (vtObserver.isAlive) {
            vtObserver.addOnGlobalLayoutListener {
                if (textInputLayout.hasFocus()) {
                    anchorView.post {
                        // Confirm Password field will be hidden behind soft keyboard
                        // navigate to the bottom of NestedScrollView.
                        anchorView.smoothScrollTo(0, anchorView.bottom)
                    }
                }
            }
        }
    }

    private fun updateTouchId(enabled: Boolean) {
        findNavController().setNavigationResult(JoinDialogFragment.KEY_TOUCH_ID_RESULT, enabled)
    }

    private fun navigateToBiometricDialogFragment() {
        findNavController().navigateSafe(
                R.id.action_loyaltyChangePasswordFragment_to_biometricDialogFragment
        )
    }

    private fun showErrorMessage(errorMessage: String?) {
        dismissKeyboard()
        val message = if (errorMessage.isNullOrBlank()) {
            getString(R.string.OOPS_SOMETHING_WENT_WRONG)
        } else {
            errorMessage
        }
        MRTSnackbar.makeAlertWithUserDismiss(binding.root, message).show()
    }

    private fun displaySuccessMessage(@StringRes msg: Int) {
        (activity as? MainActivity)?.mainCoordinatorLayout?.let { view ->
            MRTSnackbar.makeMessageWithUserDismiss(view, msg, Snackbar.LENGTH_SHORT).show()
        }
    }
}
