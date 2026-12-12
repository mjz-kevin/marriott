package com.marriott.mrt.v10.features.loyalty.account_hub.security_hub.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.common.mfa.view.MFAFragmentArgs
import com.marriott.mrt.v10.features.loyalty.account_hub.security_hub.viewModel.SecurityHubEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.security_hub.viewModel.SecurityHubViewModel
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.JoinDialogFragment
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SecurityHubFragment : MarriottBaseComposeFragment<SecurityHubViewModel>() {

    override val viewModel: SecurityHubViewModel by viewModels()

    @Composable
    override fun Content() {
        SecurityHubView(viewModel)
    }

    override fun getSignInDestinationId(): Int = R.id.myAccountSignedOutFragment


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        findNavController().getNavigationResult<Boolean>(JoinDialogFragment.KEY_TOUCH_ID_RESULT)
                ?.observe(viewLifecycleOwner) { isEnabled ->
                    viewModel.updateBiometrics(isEnabled)
                }
        viewModel.setBiometricOptions()
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is SecurityHubEvent.NavigateToProtectYourAccount -> displayElevatedTokenDialog(
                        MFAFragmentArgs(
                                navigateTo = SecurityHubFragment::class.simpleName.orEmpty(),
                                shouldUpdateAuthPref = true,
                                isMFAEnabled = it.isChecked
                        ).toBundle()
                )
                is SecurityHubEvent.DisplayOtpOptionsErrorMessage -> displayErrorMessage(
                        it.errorMessage
                )
                SecurityHubEvent.NavigateBack -> navigateBack()
                SecurityHubEvent.NavigateToChangePassword -> {
                    findNavController().navigateSafe(
                            SecurityHubFragmentDirections.actionSecurityFragmentToChangePassword()
                    )
                }
                SecurityHubEvent.NavigateToMFAToChangePassword -> displayElevatedTokenDialog()
                SecurityHubEvent.NavigateToPersonalInformation -> {
                    findNavController().navigateSafe(
                            SecurityHubFragmentDirections.actionSecurityFragmentToEditPersonalInformationFragment()
                    )
                }

                is SecurityHubEvent.OnMFAToggleSuccess -> showMessageSnackbarWithUserDismiss(if (it.isMFAEnabled) {
                    getString(R.string.MFA_TWO_STEP_VERIFICATION_TURNED_ON)
                } else {
                    getString(R.string.MFA_TWO_STEP_VERIFICATION_TURNED_OFF)
                })
            }
        }
    }
}
