package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view

import android.content.DialogInterface
import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.dropDownDialog
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view_model.ActivateCustomerDialogEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view_model.ActivateCustomerViewModel
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.view.JoinVerifyCodeDialogFragmentArgs
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ActivateCustomerDialogFragment :
    MarriottBaseComposeBottomSheetDialogFragment<ActivateCustomerViewModel>() {

    override val viewModel: ActivateCustomerViewModel by viewModels()

    @Inject
    lateinit var authManager: AuthManager

    @Inject
    lateinit var webController: WebController

    /**
     * This variable is used by refresh token flow.Should not be used for other purpose
     */
    private var signInStatus: AuthStatus = AuthStatus.UserNotSignedIn

    val args: ActivateCustomerDialogFragmentArgs by navArgs()

    @Composable
    override fun Content() {
        ActivateCustomerDialogView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.updateUserData(
                args.firstName,
                args.lastName,
                args.countryCode,
                args.zipCode,
                args.memberNumber,
                args.email,
                args.phone
        )
        viewModel.viewState.observe(viewLifecycleOwner) {
            viewModel.checkIsSubmitReady()
        }
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                ActivateCustomerDialogEvent.NavigateBackEvent -> navigateUp()
                is ActivateCustomerDialogEvent.NavigateHomeEvent -> {
                    signInStatus = AuthStatus.UserSignedInSuccess
                    this.dismiss()
                }

                is ActivateCustomerDialogEvent.NavigateToWebviewActivity -> navigateToWebViewActivity(
                        it.url
                )

                is ActivateCustomerDialogEvent.NavigateToDialer -> safeNavigateToDialer(it.phoneNumber)

                is ActivateCustomerDialogEvent.ShowDialingCode -> openDialingCodeDropDown(
                        it.dropDownList
                )

                is ActivateCustomerDialogEvent.NavigateToJoinVerifyCodeDialogFragment -> navigateToJoinVerifyCodeDialogFragment(
                        it.phone,
                        it.transactionId,
                        it.checkAccountAssociation
                )

                is ActivateCustomerDialogEvent.ShowErrorEvent -> showErrorMsg(it.errorMessage)
            }
        }
    }

    override fun show(manager: FragmentManager, tag: String?) {
        if (isVisible) {
            return
        }
        super.show(manager, tag)
    }

    private fun navigateToWebViewActivity(webUrl: String) {
        webController.openWeb(webUrl, activity) { url ->
            findNavController().navigateSafe(
                    ActivateCustomerDialogFragmentDirections.actionActivateCustomerDialogFragmentToWebViewFragment(
                            url
                    )
            )
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        authManager.postSignInStatus(signInStatus)
    }

    private fun openDialingCodeDropDown(countryList: List<String>) {
        context?.dropDownDialog(
                R.string.FORM_DIALING_PREFIX_FIELD_PICKER_TITLE,
                countryList.toTypedArray(),
                R.style.MaterialAlertDialog_DropdownMenu
        ) { _, selection ->
            viewModel.handleDialingCountryCodeSelectionChanged(selection)
        }
    }

    private fun navigateToJoinVerifyCodeDialogFragment(
            phone: String,
            transactionId: String,
            checkAccountAssociation: Boolean
    ) {
        findNavController().navigateSafeNestedGraph(
                R.id.sign_in,
                R.id.joinVerifyCodeDialogFragment,
                args = JoinVerifyCodeDialogFragmentArgs(
                        phone = phone,
                        transactionId = transactionId,
                        checkAccountAssociation = checkAccountAssociation
                ).toBundle()
        )
    }

    private fun showErrorMsg(errorMessage: String) {
        dismissKeyboard()
        MRTSnackbar.makeAlertAutoDismiss(requireView(), errorMessage).show()
    }
}
