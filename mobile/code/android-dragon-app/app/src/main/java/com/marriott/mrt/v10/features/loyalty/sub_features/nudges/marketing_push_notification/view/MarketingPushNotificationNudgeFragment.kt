package com.marriott.mrt.v10.features.loyalty.sub_features.nudges.marketing_push_notification.view

import android.Manifest
import android.content.DialogInterface
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.core.app.ActivityCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.openApplicationNotificationSettings
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.core.push_notification.push_handling.createNotificationChannels
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.marketing_push_notification.view_model.MarketingPushNotificationNudgeEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.marketing_push_notification.view_model.MarketingPushNotificationNudgeViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 *
 * Fragment which contains the UI for Promotion Push Consent Dialog
 */
@AndroidEntryPoint
class MarketingPushNotificationNudgeFragment :
        MarriottBaseComposeBottomSheetDialogFragment<MarketingPushNotificationNudgeViewModel>() {

    override val viewModel: MarketingPushNotificationNudgeViewModel by viewModels()

    private val notificationPermission =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) {
                if (it) {
                    //create notification channels now that the permission is received.
                    context?.createNotificationChannels()
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS).not() && it.not()) {
                    // If user clicks 'Don't allow' button in native alert multiple times (permission is denied permanently)
                    // shouldShowRequestPermissionRationale() will return false,
                    viewModel.permissionDeniedPermanently()
                }
                viewModel.notificationPermissionReceived(it)
            }

    @Composable
    override fun Content() {
        MarketingPushNotificationNudgeView(viewModel = viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                MarketingPushNotificationNudgeEvents.ClosePromotionNudgeDialog -> dismiss()
                MarketingPushNotificationNudgeEvents.RequestNotificationPermission -> requestNotificationPermission()
                MarketingPushNotificationNudgeEvents.DisplayNavigateToAppSettings -> displayNavigateToAppSettingsDialog()
            }
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        /* Storing current Millis to SharedPrefs on dialog dismiss */
        viewModel.storeCurrentDateToSharedPrefs()
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            context?.createNotificationChannels()
            viewModel.notificationPermissionReceived(true)//permission not needed for older devices.
        }
    }

    private fun displayNavigateToAppSettingsDialog() {
        if (activity?.let {
                    ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.POST_NOTIFICATIONS).not()
                } == true
        ) {
            // If user clicks 'Don't allow' button in native alert multiple times (permission is denied permanently)
            // shouldShowRequestPermissionRationale() will return false,
            context?.simpleDialog(
                    body = getString(R.string.COMMUNICATION_PREFERENCES_NOTIFICATION_REQUEST_ACCESS_BODY),
                    positive = getString(R.string.GENERAL_OK_BUTTON),
                    negative = getString(R.string.GENERAL_DISMISS_BUTTON)
            ) {
                if (it == DialogSelection.Positive) {
                    // navigate the user to their app settings to grant permission there.
                    requireContext().openApplicationNotificationSettings()
                }
            }
        }
    }

}
