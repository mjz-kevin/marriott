package com.marriott.mrt.v10.features.loyalty.sub_features.nudges.enable_notification.view

import android.Manifest
import android.content.DialogInterface
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.core.extensions.openApplicationNotificationSettings
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.core.push_notification.push_handling.createNotificationChannels
import com.marriott.mrt.v10.features.common.main.MainActivity
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.enable_notification.view_model.EnableNotificationViewEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.enable_notification.view_model.EnableNotificationViewModel
import com.marriott.mrt.v10.ui.common.views.ProgressDialogFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EnableNotificationNudgeFragment :
        MarriottBaseComposeBottomSheetDialogFragment<EnableNotificationViewModel>() {

    override val viewModel: EnableNotificationViewModel by viewModels()

    @Composable
    override fun Content() {
        EnableNotificationNudgeView(viewModel = viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                EnableNotificationViewEvent.NavigateCloseEvent -> navigateUp()
                is EnableNotificationViewEvent.DisplayProgressLoader -> toggleLoaderVisibility(it.isVisible)
                is EnableNotificationViewEvent.RequestNotificationPermission -> requestNotificationPermission(
                        it.isPermissionDeniedPermanently
                )

                is EnableNotificationViewEvent.DismissDialog -> navigateUp()
                else -> {}
            }
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        viewModel.onDismissDialog()
        (activity as? MainActivity)?.onEnableNotificationDialogClosed()
        super.onDismiss(dialog)

        /* Storing current Millis to SharedPrefs on dialog dismiss */
        viewModel.storeCurrentDateToSharedPrefs()
    }

    private fun toggleLoaderVisibility(isVisible: Boolean) {
        if (isVisible) {
            ProgressDialogFragment.show(fragmentManager = childFragmentManager)
        } else {
            ProgressDialogFragment.dismiss(childFragmentManager)
        }
    }

    private fun requestNotificationPermission(isPermissionDeniedPermanently: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // If Notification permission is denied permanently, we are taking user to Settings
            // else showing prompt to allow permission for notification.
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            if (isPermissionDeniedPermanently) {
                requireContext().openApplicationNotificationSettings()
            }
        } else {
            context?.createNotificationChannels()
            viewModel.notificationPermissionReceived(true)//permission not needed for older devices.
        }
    }

    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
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
}
