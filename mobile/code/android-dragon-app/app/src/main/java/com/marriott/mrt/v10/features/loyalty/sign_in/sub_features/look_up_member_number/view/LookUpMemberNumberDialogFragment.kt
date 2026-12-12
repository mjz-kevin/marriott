package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.look_up_member_number.view

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.flexbox.FlexDirection
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LoyaltyFragmentLookUpMemberNumberDialog10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.look_up_member_number.view_model.LookUpMemberNumberDialogEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.look_up_member_number.view_model.LookUpMemberNumberDialogViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class LookUpMemberNumberDialogFragment : MarriottBaseDataBindingBottomSheetDialogFragment<LoyaltyFragmentLookUpMemberNumberDialog10Binding, LookUpMemberNumberDialogViewModel>() {

    @Inject
    lateinit var webController: WebController

    override val viewModel: LookUpMemberNumberDialogViewModel by viewModels()

    companion object {
        const val LOOK_UP_MEMBER_NUMBER_SUCCESS_MESSAGE_BODY_KEY = "LOOK_UP_MEMBER_NUMBER_SUCCESS_MESSAGE_BODY_KEY"
        const val LOOK_UP_MEMBER_NUMBER_SUCCESS_MESSAGE_RESULT_KEY = "LOOK_UP_MEMBER_NUMBER_SUCCESS_MESSAGE_RESULT_KEY"
    }

    override fun bindingInflater(): Inflater<LoyaltyFragmentLookUpMemberNumberDialog10Binding> {
        return LoyaltyFragmentLookUpMemberNumberDialog10Binding::inflate
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        interchangeFirstAndLastName()
        viewModel.observeEvents(lifecycleScope) { lookUpMemberNumberDialogEvent ->
            when (lookUpMemberNumberDialogEvent) {
                LookUpMemberNumberDialogEvent.NavigateBackEvent -> navigateUp()
                is LookUpMemberNumberDialogEvent.NavigateVisitHelpCenterEvent -> navigateToWebViewActivity(
                        lookUpMemberNumberDialogEvent.helpCenterUrl
                )

                is LookUpMemberNumberDialogEvent.NavigatePrivacyStatementEvent -> navigateToWebViewActivity(
                        lookUpMemberNumberDialogEvent.destinationUrl
                )

                is LookUpMemberNumberDialogEvent.NavigateToSignIn -> navigateSignInDialogFragment(
                        lookUpMemberNumberDialogEvent.successMsg
                )

                is LookUpMemberNumberDialogEvent.NavigateToDialerEvent -> dialPhoneNumber(
                    lookUpMemberNumberDialogEvent.phoneNumber
                )
                is LookUpMemberNumberDialogEvent.DismissKeyboard -> dismissKeyboard()
            }
        }
    }

    /**
     * This function attempts to launch the phone dialer with the phone number
     * If no dialer app is found on the device, a message is shown to the user
     * indicating that no app is available to make calls
     */
    private fun dialPhoneNumber(phoneNumber: String) = safeNavigateToDialer(phoneNumber)

    private fun navigateSignInDialogFragment(successMsg: String) {
        val bundle = bundleOf(
                LOOK_UP_MEMBER_NUMBER_SUCCESS_MESSAGE_BODY_KEY to successMsg
        )
        setFragmentResult(LOOK_UP_MEMBER_NUMBER_SUCCESS_MESSAGE_RESULT_KEY, bundle)
        findNavController().popBackStack(R.id.signInDialogFragment, false)
    }

    private fun interchangeFirstAndLastName() {
        val isChineseLocale = LocaleUtils.isMainlandChinaLocale()
        if (isChineseLocale) {
            binding.lookUpMemberNumberNameFlexboxlayout.flexDirection = FlexDirection.ROW_REVERSE
        }
    }

    /**
     * Function to open the privacy statement link in a webview
     * @param destinationUrl
     */
    private fun navigateToWebViewActivity(destinationUrl: String) {
        webController.openWeb(destinationUrl, activity) { url ->
            val action = LookUpMemberNumberDialogFragmentDirections.actionLookUpMemberNumberDialogFragmentToWebViewFragment(
                    url
            )
            findNavController().navigateSafe(directions = action)
        }
    }
}
