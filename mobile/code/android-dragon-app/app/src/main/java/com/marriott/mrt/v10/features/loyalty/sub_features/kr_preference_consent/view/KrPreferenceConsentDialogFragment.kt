package com.marriott.mrt.v10.features.loyalty.sub_features.kr_preference_consent.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LoyaltyFragmentKrPreferenceConsentDialog10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.kr_preference_consent.view_model.KrPreferenceConsentEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.kr_preference_consent.view_model.KrPreferenceConsentViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.view_terms.view.ViewTermsWebViewDialogFragment
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class KrPreferenceConsentDialogFragment : MarriottBaseDataBindingBottomSheetDialogFragment<LoyaltyFragmentKrPreferenceConsentDialog10Binding, KrPreferenceConsentViewModel>() {

    private val args: KrPreferenceConsentDialogFragmentArgs by navArgs()

    override val viewModel: KrPreferenceConsentViewModel by viewModels()

    override fun bindingInflater(): Inflater<LoyaltyFragmentKrPreferenceConsentDialog10Binding> {
        return LoyaltyFragmentKrPreferenceConsentDialog10Binding::inflate
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.setArgs(args.navigateTo, args.labelResId)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        findNavController().getNavigationResult<Boolean>(ViewTermsWebViewDialogFragment.KEY_AGREE_RESULT)
                ?.observe(viewLifecycleOwner) { isAgreed ->
                    if (isAgreed) {
                        viewModel.onTermsAgreed()
                    }
                }

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                KrPreferenceConsentEvent.NavigateToCommunicationPreferencesEvent -> navigateToCommunicationPreferences()
                KrPreferenceConsentEvent.CloseEvent -> navigateUp()
                KrPreferenceConsentEvent.ScrollToTopEvent -> scrollScreenToTop()
                is KrPreferenceConsentEvent.ViewTermsEvent -> openViewTermsWebView(it.termsUrl)
                is KrPreferenceConsentEvent.ShowErrorEvent -> showErrorMsg(it.errorMessage)
                is KrPreferenceConsentEvent.NavigateToGPCPreferencesEvent -> {
                    findNavController().navigateSafe(
                            KrPreferenceConsentDialogFragmentDirections.actionKrPreferenceConsentDialogFragmentToGpcPreferencesFragment(
                                    labelResId = it.labelResId
                            )
                    )
                }
            }
        }
    }

    // Error message is displayed in top portion of screen,
    // On Click of Save button user will not see error message unless scrolled to top.
    private fun scrollScreenToTop() {
        binding.anchorView.fullScroll(View.FOCUS_UP)
    }

    private fun navigateToCommunicationPreferences() {
        findNavController().navigateSafe(
                R.id.action_krPreferenceConsentDialogFragment_to_communicationPreferencesFragment
        )
    }

    private fun openViewTermsWebView(termsUrl: String) {
        //  this fun explicitly for korea where we need to show I agree button, So not using webController.
        val action = KrPreferenceConsentDialogFragmentDirections
                .actionKrPreferenceConsentDialogFragmentToViewTermsWebViewFragment(termsUrl, "", true)
        findNavController().navigateSafe(directions = action)
    }

    private fun showErrorMsg(errorMessage: String?) {
        errorMessage?.let {
            MRTSnackbar.makeAlertWithUserDismiss(binding.root, it).show()
        }
    }

}
