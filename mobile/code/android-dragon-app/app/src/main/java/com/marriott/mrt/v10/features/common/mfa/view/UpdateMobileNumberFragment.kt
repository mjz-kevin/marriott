package com.marriott.mrt.v10.features.common.mfa.view

import android.os.Bundle
import android.view.View
import androidx.core.view.doOnLayout
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.dropDownDialog
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LoyaltyFragmentUpdateMobileNumber10Binding
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.features.common.main.MainActivity
import com.marriott.mrt.v10.features.common.mfa.view_model.UpdateMobileNumberEvent
import com.marriott.mrt.v10.features.common.mfa.view_model.UpdateMobileNumberViewModel
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class UpdateMobileNumberFragment : MarriottBaseViewDataBindingFragment<LoyaltyFragmentUpdateMobileNumber10Binding, UpdateMobileNumberViewModel>() {

    private val args: UpdateMobileNumberFragmentArgs by navArgs()

    override val viewModel: UpdateMobileNumberViewModel by viewModels()

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    override fun bindingInflater(): Inflater<LoyaltyFragmentUpdateMobileNumber10Binding> {
        return LoyaltyFragmentUpdateMobileNumber10Binding::inflate
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.startEmbraceTransaction()
        viewModel.setArgs(shouldUpdateAuthPref = args.shouldUpdateAuthPref, isMFAEnabled = args.isMFAEnabled)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is UpdateMobileNumberEvent.NavigateCloseEvent -> handleCloseEvent(
                        it.confirmationMessage,
                )

                is UpdateMobileNumberEvent.ShowDialingCode -> openDialingCodeDropDown(it.dropDownList)
                is UpdateMobileNumberEvent.ShowErrorEvent -> showErrorMessage(it.errorMessage)
            }
        }

        // recheck the validity of all inputs
        viewModel.viewState.observe(viewLifecycleOwner) {
            viewModel.checkInputValidity()
        }

        view.doOnLayout {
            binding.updatePhoneEditText.minHeight = binding.updatePhoneNumberIdentifierTextView.height
        }

        activity?.onBackPressedDispatcher?.addCallback(
                viewLifecycleOwner,
                object : androidx.activity.OnBackPressedCallback(true) {
                    override fun handleOnBackPressed() {
                        handleCloseEvent()
                    }
                }
        )
    }

    override fun onDestroyView() {
        viewModel.endEmbraceTransaction()
        super.onDestroyView()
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

    private fun handleCloseEvent(confirmationMessage: String = "") {
        if (confirmationMessage.isNotEmpty()) {
            MRTSnackbar.makeMessageWithUserDismiss(binding.root, confirmationMessage).show()
        }
        if (args.isFromMFANudge && (activity is MainActivity)) {
            (activity as MainActivity).onEnhancedSecurityNudgeClosed()
        }
        findNavController().navigateUp()
    }

    private fun showErrorMessage(errorMessage: String?) {
        errorMessage?.let {
            MRTSnackbar.makeAlertWithUserDismiss(binding.root, it).show()
        }
    }
}
