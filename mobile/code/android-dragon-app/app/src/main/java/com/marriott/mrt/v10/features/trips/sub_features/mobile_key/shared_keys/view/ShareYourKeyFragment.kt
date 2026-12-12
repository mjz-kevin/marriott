package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.snackbar.Snackbar
import com.marriott.components.view_extensions.applyIMEListener
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.startSmsShareIntent
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.NomadFragmentShareYourKey10Binding
import com.marriott.mrt.v10.core.actionable_share.ActionableShareReceiver
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model.ShareYourKeyEvents
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model.ShareYourKeyViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ShareYourKeyFragment :
    MarriottBaseViewDataBindingFragment<NomadFragmentShareYourKey10Binding, ShareYourKeyViewModel>() {

    @Inject
    lateinit var webController: WebController

    override val viewModel: ShareYourKeyViewModel by viewModels()

    private val args: ShareYourKeyFragmentArgs by navArgs()

    override fun getSignInDestinationId(): Int = R.id.tripsSignedOutFragment

    override fun bindingInflater(): Inflater<NomadFragmentShareYourKey10Binding> =
            NomadFragmentShareYourKey10Binding::inflate

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.init(
                tripId = args.tripId
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.root.applyIMEListener()
        viewModel.observeEvents(viewLifecycleOwner.lifecycle) { event ->
            when (event) {
                ShareYourKeyEvents.NavigateBack -> dismissKeyboardAndNavigateBack()
                is ShareYourKeyEvents.DisplayTermsOfUse -> {
                    event.url?.let {
                        displayTermsOfUse(it)
                    }
                }

                ShareYourKeyEvents.DisplayErrorMessage -> displayErrorSharingMessage()
                is ShareYourKeyEvents.NavigateToShare -> requireContext().startSmsShareIntent(
                        body = event.shareKeyContent,
                        broadcastReceiver = ActionableShareReceiver()
                )
            }
        }
    }

    private fun displayTermsOfUse(destinationUrl: String) {
        webController.openWeb(destinationUrl, activity) { url ->
            val action = ShareYourKeyFragmentDirections.actionShareYourKeyFragmentToWebViewFragment(
                    url
            )
            findNavController().navigateSafe(directions = action)
        }
    }

    private fun displayErrorSharingMessage() {
        dismissKeyboard() // This is required; Error Message hides behind popup.
        displayErrorMessage(R.string.MOBILE_KEY_SHARING_KEY_ERROR_MESSAGE, Snackbar.LENGTH_INDEFINITE)
    }
}
