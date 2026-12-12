package com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.view

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.core.push_notification.push_handling.createNotificationChannels
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.CommunicationPreferencesViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.CommunicationPreferencesViewModelEvent
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CommunicationPreferencesFragment :
        MarriottBaseComposeFragment<CommunicationPreferencesViewModel>() {

    override val viewModel: CommunicationPreferencesViewModel by viewModels()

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
        CommunicationPreferencesView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is CommunicationPreferencesViewModelEvent.NavigateBack -> navigateBack()
                is CommunicationPreferencesViewModelEvent.PreferencesSavedSuccessfully -> {
                    toggleFullScreenLoaderVisibility(false)
                    navigateBack()
                }

                is CommunicationPreferencesViewModelEvent.DisplayError -> {
                    toggleFullScreenLoaderVisibility(false)
                    it.errorMsg.let { showAlertSnackbarWithUserDismiss(it) }
                }

                is CommunicationPreferencesViewModelEvent.DisplayFullScreenProgressLoader -> toggleFullScreenLoaderVisibility(
                        it.isVisible
                )

                CommunicationPreferencesViewModelEvent.RequestNotificationPermission -> requestNotificationPermission()
            }
        }
    }

    override fun getSignInDestinationId() = R.id.myAccountSignedOutFragment

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            context?.createNotificationChannels()
            viewModel.notificationPermissionReceived(true)//permission not needed for older devices.
        }
    }
}
