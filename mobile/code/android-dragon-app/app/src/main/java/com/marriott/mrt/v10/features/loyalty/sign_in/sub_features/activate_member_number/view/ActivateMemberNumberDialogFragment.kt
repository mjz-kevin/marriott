package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view_model.ActivateMemberNumberDialogEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view_model.ActivateMemberNumberViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ActivateMemberNumberDialogFragment :
        MarriottBaseComposeBottomSheetDialogFragment<ActivateMemberNumberViewModel>() {
    @Composable
    override fun Content() {
        ActivateMemberNumberDialogView(viewModel)
    }

    override val viewModel: ActivateMemberNumberViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                ActivateMemberNumberDialogEvent.NavigateBackEvent -> navigateUp()
                ActivateMemberNumberDialogEvent.OpenTooltipEvent -> openTooltip()
                is ActivateMemberNumberDialogEvent.NavigateToWebviewActivity -> navigateToWebViewActivity(it.url)
                is ActivateMemberNumberDialogEvent.NavigateToCustomerActivation -> navigateToCustomerActivationFragment(
                        it.email,
                        it.phone
                )

                is ActivateMemberNumberDialogEvent.NavigateToDialer -> safeNavigateToDialer(it.phoneNumber)
                is ActivateMemberNumberDialogEvent.NavigateToProfileAlreadyActivatedErrorDialog -> showProfileAlreadyActivatedErrorDialog(
                    it.userName
                )
            }
        }
    }

    private fun showProfileAlreadyActivatedErrorDialog(userName: String) {
        dismissKeyboard()
        MRTSnackbar.makeMessageWithUserDismiss(
                requireView(),
                R.string.ACTIVATE_ACCOUNT_MEMBER_NUMBER_ALREADY_BE_ACTIVATED_ERR_MSG
        ).addAction(R.string.LOGIN_PAGE_SIGNIN_BUTTON_TITLE, listener = {
                    findNavController().navigateSafe(
                            ActivateMemberNumberDialogFragmentDirections.actionActivateMyAccountDialogFragmentToSignInDialogFragment(
                                    userName = userName
                            )
                    )
                }).show()
    }

    override fun show(manager: FragmentManager, tag: String?) {
        if (isVisible) {
            return
        }
        super.show(manager, tag)
    }

    private fun navigateToCustomerActivationFragment(email: String, phone: String) {
        val activateCustomerAction =
                ActivateMemberNumberDialogFragmentDirections.actionActivateMyAccountDialogFragmentToActivateCustomerDialogFragment(
                        firstName = viewModel.viewState.value?.firstName.toString(),
                        lastName = viewModel.viewState.value?.lastName.toString(),
                        countryCode = viewModel.viewState.value?.selectedCountryCode.toString(),
                        zipCode = viewModel.viewState.value?.zipCode,
                        memberNumber = viewModel.viewState.value?.memberNumber.toString(),
                        email = email,
                        phone = phone
                )

        findNavController().navigateSafe(activateCustomerAction)
    }

    private fun navigateToWebViewActivity(destinationUrl: String) {
        webController.openWeb(destinationUrl, activity) { url ->
            findNavController().navigateSafe(
                    ActivateMemberNumberDialogFragmentDirections.actionActivateMyAccountDialogFragmentToWebViewFragment(
                            url
                    )
            )
        }
    }

    private fun openTooltip() {
        findNavController().navigateSafe(
                ActivateMemberNumberDialogFragmentDirections.actionActivateMyAccountDialogFragmentToMemberNumberTooltipDialogFragment()
        )
    }
}
