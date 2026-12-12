package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.snackbar.Snackbar
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.NomadFragmentMobileKeySharedKeysInvitation10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.features.common.main.MainActivity
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model.SharedMobileKeysInvitationEvents
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model.SharedMobileKeysInvitationViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MobileKeySharedKeysInvitationFragment :
    MarriottBaseDataBindingBottomSheetDialogFragment<NomadFragmentMobileKeySharedKeysInvitation10Binding, SharedMobileKeysInvitationViewModel>() {

    private val args: MobileKeySharedKeysInvitationFragmentArgs by navArgs()

    override val viewModel: SharedMobileKeysInvitationViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    companion object {
        val TAG = MobileKeySharedKeysInvitationFragment::class.simpleName
    }

    override fun bindingInflater(): Inflater<NomadFragmentMobileKeySharedKeysInvitation10Binding> =
            NomadFragmentMobileKeySharedKeysInvitation10Binding::inflate

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.setToken(args.sharedKeyToken)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(viewLifecycleOwner.lifecycle) { event ->
            when (event) {
                SharedMobileKeysInvitationEvents.Close -> navigateBack()
                is SharedMobileKeysInvitationEvents.DisplayTermsOfUse ->
                    event.url?.let {
                        displayTermsOfUse(it)
                    }

                SharedMobileKeysInvitationEvents.DisplayPhotoIdRequiredDialog -> showPhotoIdRequirementDialog()
                SharedMobileKeysInvitationEvents.DisplaySharedKeyUnavailableDialog -> showSharedKeyUnavailableDialog()
                SharedMobileKeysInvitationEvents.DisplayErrorMessage -> displayErrorMessage(
                        R.string.MOBILE_KEY_SHARING_RECIPIENT_INVITE_ERROR_MESSAGE
                )

                SharedMobileKeysInvitationEvents.DisplayAcceptedDialog -> displayAcceptedDialog()
                SharedMobileKeysInvitationEvents.SuccessDismissDialog -> dismiss()
            }
        }
    }

    private fun showPhotoIdRequirementDialog() {
        context?.simpleDialog(
                title = R.string.MOBILE_KEY_SHARING_RECIPIENT_INVITE_PHOTO_ID_REQUIREMENT_DIALOG_TITLE,
                body = R.string.MOBILE_KEY_SHARING_RECIPIENT_INVITE_PHOTO_ID_REQUIREMENT_DIALOG_MESSAGE,
                positive = R.string.CONTINUE_BUTTON_TITLE,
                negative = R.string.GENERAL_DISMISS_BUTTON,
        ) { dialogSelection ->
            when (dialogSelection) {
                DialogSelection.Positive ->
                    viewModel.onPhotoIdRequiredDialogClicked(true)

                DialogSelection.Negative -> {
                    viewModel.onPhotoIdRequiredDialogClicked(false)
                }

                DialogSelection.Cancel -> {
                    viewModel.onPhotoIdRequiredDialogClicked(false)
                }
            }
        }
    }

    private fun showSharedKeyUnavailableDialog() {
        context?.simpleDialog(
                title = R.string.MOBILE_KEY_SHARING_RECIPIENT_INVITE_EXPIRED_TOKEN_DIALOG_TITLE,
                body = R.string.MOBILE_KEY_SHARING_RECIPIENT_INVITE_EXPIRED_TOKEN_DIALOG_MESSAGE,
                positive = R.string.GENERAL_DISMISS_BUTTON,
                cancelable = false
        ) { dialogSelection ->
            when (dialogSelection) {
                DialogSelection.Positive -> dismiss()
                else -> {}
            }
        }
    }

    private fun displayTermsOfUse(destinationUrl: String) {
        webController.openWeb(destinationUrl, activity) { url ->
            val action = MobileKeySharedKeysInvitationFragmentDirections.actionMobileKeySharedKeysInvitationFragmentToViewTermsWebViewFragment(
                    url
            )
            findNavController().navigateSafe(directions = action)
        }
    }

    // Once we have an accepted key display persistent toast message.
    private fun displayAcceptedDialog() {
        //we want the snack bar to be still shown behind this fragment.
        (activity as? MainActivity)?.mainCoordinatorLayout?.let { view ->
            MRTSnackbar.makeMessageWithUserDismiss(
                    view,
                    R.string.MOBILE_KEY_SHARED_INVITATION_ACCEPTED_MESSAGE,
                    Snackbar.LENGTH_INDEFINITE
            ).show()
        }
    }
}
