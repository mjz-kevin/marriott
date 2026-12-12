package com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.add_edit.view

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ExperimentalGetImage
import androidx.compose.runtime.Composable
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.core.util.payments.CreditCard
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.scan.view.SCAN_CAMERA_KEY
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.add_edit.view_model.LoyaltyAddEditPaymentInfoEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.add_edit.view_model.LoyaltyAddEditPaymentInfoViewModel
import com.marriott.mrt.v10.features.trips.common.actiondialog.ActionDialogResult
import com.marriott.mrt.v10.features.trips.common.actiondialog.view.ActionDialogFragment
import com.marriott.mrt.v10.features.trips.common.actiondialog.view.ActionDialogFragmentArgs
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
@ExperimentalGetImage
class LoyaltyAddEditPaymentInfoFragment :
        MarriottBaseComposeFragment<LoyaltyAddEditPaymentInfoViewModel>() {

    companion object {
        private val TAG by lazy { LoyaltyAddEditPaymentInfoFragment::class.simpleName }
        private const val SCAN_CAMERA_PERMISSION: String = Manifest.permission.CAMERA
    }

    override val viewModel: LoyaltyAddEditPaymentInfoViewModel by viewModels()

    @Composable
    override fun Content() {
        LoyaltyAddEditPaymentInfoView(viewModel = viewModel)
    }
    
    private val args: LoyaltyAddEditPaymentInfoFragmentArgs by navArgs()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeRationaleDialogResult()

        viewModel.updateScanCardVisibility()

        findNavController().getNavigationResult<CreditCard>(SCAN_CAMERA_KEY)?.observe(viewLifecycleOwner) { card ->
            viewModel.populateScanResults(card = card)
        }

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                LoyaltyAddEditPaymentInfoEvents.NavigateBack -> navigateBack()
                LoyaltyAddEditPaymentInfoEvents.NavigateToCameraScanCard -> navigateToCameraScanCard()
                LoyaltyAddEditPaymentInfoEvents.ShowDeleteConfirmationDialog -> showDeleteConfirmationDialog()
                LoyaltyAddEditPaymentInfoEvents.ShowCameraPermissionReminder -> showCameraPermissionReminder()
                LoyaltyAddEditPaymentInfoEvents.RequestCameraPermission -> requestCameraPermissionLauncher.launch(
                    SCAN_CAMERA_PERMISSION
                )
                is LoyaltyAddEditPaymentInfoEvents.DisplayFullScreenProgressLoader -> toggleFullScreenLoaderVisibility(
                        it.isVisible
                )
                is LoyaltyAddEditPaymentInfoEvents.DisplayErrorMessage -> {
                    showAlertSnackbarWithUserDismiss(it.errorMessage)
                    if (it.navigateBack) {
                        navigateBack()
                    }
                }
            }
        }
        
        viewModel.initializeAddEditMode(args.paymentMethodId)

        // recheck the validity of all inputs
        viewModel.viewState.observe(viewLifecycleOwner) {
            viewModel.checkInputValidity()
        }
    }
    
    override fun getSignInDestinationId() = R.id.myAccountSignedOutFragment

    private fun navigateToCameraScanCard() {
        if (hasCameraPermissions(requireActivity())) {
            findNavController().navigateSafe(R.id.action_loyaltyAddEditPaymentInfoFragment_to_scanPaymentCardFragment)
        } else {
            viewModel.handleCameraPermissionReminderCheck()
        }
    }

    private fun showCameraPermissionReminder() {
        ActionDialogFragmentArgs(
                iconRes = R.drawable.ic_camera_10,
                titleRes = R.string.CREDIT_CARD_CAMERA_PERMISSION_TITLE,
                subtitleRes = R.string.CREDIT_CARD_CAMERA_PERMISSION_DESCRIPTION,
                buttonRes = R.string.CREDIT_CARD_CAMERA_PERMISSION_ENABLE_BUTTON_TEXT,
                brandCode = ""
        ).let {
            findNavController().navigateSafeNestedGraph(
                    nestedGraphId = R.id.shared_components_10,
                    resId = R.id.actionDialogFragment,
                    args = it.toBundle(),
            )
        }
    }

    private fun showDeleteConfirmationDialog() {
        context?.simpleDialog(
                title = R.string.CREDIT_CARD_REMOVE_ALERT_TITLE,
                body = R.string.CREDIT_CARD_REMOVE_THIS_CARD,
                positive = R.string.CREDIT_CARD_DELETE_BUTTON,
                negative = R.string.CANCEL_BUTTON_TITLE
        ) {
            (it as? DialogSelection.Positive)?.let { viewModel.deleteCardFromProfile() }
        }
    }

    private fun hasCameraPermissions(context: Context) =
            ContextCompat.checkSelfPermission(
                    context,
                    SCAN_CAMERA_PERMISSION
            ) == PackageManager.PERMISSION_GRANTED

    private val requestCameraPermissionLauncher =
            registerForActivityResult(
                    ActivityResultContracts.RequestPermission()
            ) { isGranted: Boolean ->
                if (isGranted) {
                    navigateToCameraScanCard()
                }
            }

    private fun observeRationaleDialogResult() {
        findNavController().getNavigationResult<ActionDialogResult?>(ActionDialogFragment.ACTION_DIALOG_RESULT)
                ?.observe(viewLifecycleOwner) { dialogResult ->
                    dialogResult?.let { result ->
                        if (result.titleRes == R.string.CREDIT_CARD_CAMERA_PERMISSION_TITLE) {
                            if (result.positivePressed == true) {
                                // If users clicked the button "Enable Now", show loading dialog
                                requestCameraPermissionLauncher.launch(SCAN_CAMERA_PERMISSION)
                            }
                        }
                        findNavController().setNavigationResult(
                                ActionDialogFragment.ACTION_DIALOG_RESULT,
                            null
                        )
                    }
                }
    }
}
