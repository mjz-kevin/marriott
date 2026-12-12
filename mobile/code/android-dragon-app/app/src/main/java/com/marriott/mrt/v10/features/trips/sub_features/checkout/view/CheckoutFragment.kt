package com.marriott.mrt.v10.features.trips.sub_features.checkout.view

import android.os.Bundle
import android.view.View
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.distinctUntilChanged
import androidx.lifecycle.map
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.NomadFragmentCheckout10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.features.trips.sub_features.checkout.view_model.CheckoutEvents
import com.marriott.mrt.v10.features.trips.sub_features.checkout.view_model.CheckoutViewModel
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CheckoutFragment :
    MarriottBaseViewDataBindingFragment<NomadFragmentCheckout10Binding, CheckoutViewModel>() {

    private val args: CheckoutFragmentArgs by navArgs()

    companion object {
        const val CHECK_OUT_CONFIRMATION_NUMBER = "tripId"
    }

    override val viewModel: CheckoutViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.init(args.tripId)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(viewLifecycleOwner.lifecycle) {
            when (it) {
                CheckoutEvents.NavigateBack -> dismissKeyboardAndNavigateBack()
                CheckoutEvents.DismissKeyboard -> dismissKeyboard()
                is CheckoutEvents.ShowErrorEvent -> showErrorMsg(it.errorMessage)
                is CheckoutEvents.NavigateToGuestExperience -> navigateToGuestExperience(it.tripsId)
            }
        }

        viewModel.viewState
                .map { it.headerIcon }.distinctUntilChanged()
                .observe(viewLifecycleOwner) { headerIcon ->
                    ContextCompat.getDrawable(requireContext(), headerIcon)?.let { drawable ->
                        binding.includedHeaderLayout.collapsableHeaderBackImageView.setImageDrawable(drawable)
                        viewModel.viewState.value?.headerIconContentDescription?.let { contentDescriptionRes ->
                            binding.includedHeaderLayout.collapsableHeaderBackImageView.contentDescription = getString(contentDescriptionRes)
                        }
                    }
                }
    }

    override fun bindingInflater(): Inflater<NomadFragmentCheckout10Binding> {
        return NomadFragmentCheckout10Binding::inflate
    }

    override fun getSignInDestinationId() = R.id.tripsSignedOutFragment

    private fun navigateToGuestExperience(tripsId: String) = findNavController().navigateSafe(
            CheckoutFragmentDirections.actionCheckOutFragmentToGuestExperienceFragment(tripsId)
    )

    private fun showErrorMsg(errorMessage: String?) {
        errorMessage?.let {
            MRTSnackbar.makeAlertWithUserDismiss(binding.root, it).show()
        }
    }
}
