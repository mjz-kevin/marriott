package com.marriott.mrt.v10.features.common.debug.sub_features.debug_menu.view

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidViewBinding
import androidx.core.app.NotificationManagerCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.google.android.material.snackbar.Snackbar
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.demo.BonvoyComponentDemoActivity
import com.marriott.mrt.bonvoy_components.layouts.CollapsableHeaderScreen
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyGeneralDimens
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.customViewDialog
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.core.extensions.singleChoiceDialog
import com.marriott.mrt.core.extensions.startShareIntent
import com.marriott.mrt.core.push.NotificationTypes
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LayoutCmsSlugPicker10Binding
import com.marriott.mrt.databinding.LayoutDsapClusterCodePicker10Binding
import com.marriott.mrt.databinding.PlatformDebugMenu10Binding
import com.marriott.mrt.databinding.PlatformLayoutAddLoggingUrl10Binding
import com.marriott.mrt.v10.core.actionable_share.ActionableShareReceiver
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewModelComposableFragment
import com.marriott.mrt.v10.core.config.CmsEnvironment
import com.marriott.mrt.v10.core.config.EndpointConstants
import com.marriott.mrt.v10.features.common.debug.sub_features.debug_menu.view_model.DebugMenuEvents
import com.marriott.mrt.v10.features.common.debug.sub_features.debug_menu.view_model.DebugMenuViewModel
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import com.marriott.mrt.v10.ui.demo.kotlin.ThemeDemoActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * The main menu for the Debug Menu. This presents helpful information about the app version,
 * tokens, and IDs as well as tools for managing things like feature flags, exploring the app's
 * themes/styles, etc.
 */
@AndroidEntryPoint
class DebugMenuFragment :
    MarriottBaseViewModelComposableFragment<DebugMenuViewModel>() {

    override val viewModel: DebugMenuViewModel by viewModels()

    /**
     * Composable content for the Debug Menu screen.
     *
     * This function sets up the UI for the debug menu, utilizing the [CollapsableHeaderScreen]
     * composable to provide a collapsing header and scrollable content area.  It displays
     * options and settings related to debugging and development.  The content itself is
     * inflated using [AndroidViewBinding] with [PlatformDebugMenu10Binding].
     */
    @Composable
    override fun Content() {
        CollapsableHeaderScreen(
            title = "Debug Menu",
            onNavigationClick = {
                navigateBack()
            },
            leftIconNavigationResource = R.drawable.ic_arrow_back_10,
            leftNavigationContentDescriptionResource = R.string.BACK_ADA
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(
                        enabled = true,
                        state = rememberScrollState()
                    )
                    .padding(top = paddingValues.calculateTopPadding()),
                verticalArrangement = Arrangement.spacedBy(LocalBonvoyGeneralDimens.current.space_none)
            ) {
                AndroidViewBinding(PlatformDebugMenu10Binding::inflate) {
                    viewModel = this@DebugMenuFragment.viewModel
                    gql = EndpointConstants.GQL
                    lifecycleOwner = this@DebugMenuFragment.viewLifecycleOwner
                }
            }
        }
    }

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    private val notificationPermission =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) {
                createDeviceMonitoringNotificationChannel()
                viewModel.notificationPermissionReceived(it)
            }

    private fun createDeviceMonitoringNotificationChannel() {
        val transactionsChannel =
                NotificationChannel(
                        NotificationTypes.CHANNEL_ID_ON_DEVICE_MONITORING,
                        "On Device Network Monitoring",
                        NotificationManager.IMPORTANCE_LOW,
                )
        NotificationManagerCompat.from(requireContext())
                .createNotificationChannels(listOf(transactionsChannel))
    }

    @Suppress("LongMethod")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is DebugMenuEvents.NavigateToDSAPClusterCodePicker ->
                    navigateToDSAPClusterCodePicker()

                is DebugMenuEvents.NavigateToCmsHostPicker ->
                    navigateToCmsHostPicker()

                is DebugMenuEvents.NavigateToCmsSlugPicker ->
                    navigateToCmsSlugPicker()

                is DebugMenuEvents.NavigateToFeatureFlags ->
                    findNavController().navigateSafe(
                            R.id.action_debugMenuFragment_to_featureFlagsFragment
                    )

                is DebugMenuEvents.NavigateToConfigOverrides ->
                    findNavController().navigateSafe(
                            R.id.action_debugMenuFragment_to_configOverridesFragment
                    )

                is DebugMenuEvents.NavigateToWebsiteOverrides ->
                    findNavController().navigateSafe(
                            R.id.action_debugMenuFragment_to_websiteOverridesFragment
                    )

                is DebugMenuEvents.NavigateToClearRoomDB ->
                    findNavController().navigateSafe(
                            R.id.action_debugMenuFragment_to_clearRoomDBFragment
                    )
                is DebugMenuEvents.NavigateToWebViewTestPage ->
                    findNavController().navigateSafe(
                        DebugMenuFragmentDirections.actionDebugMenuFragmentToWebViewTestFragment(
                            "file:///android_asset/JsBridgeTestHtml.html",
                            "WebView Testing"
                        )
                    )

                is DebugMenuEvents.NavigateToPushNotification ->
                    findNavController().navigateSafe(
                            R.id.action_debugMenuFragment_to_pushNotificationConsoleFragment
                    )

                is DebugMenuEvents.NavigateToPropertyDBInstructions ->
                    navigateToPropertyDBInstructions()

                is DebugMenuEvents.NavigateToThemeDemo ->
                    startActivity(Intent(context, ThemeDemoActivity::class.java))

                is DebugMenuEvents.NavigateToComposeThemeDemo ->
                    startActivity(Intent(context, BonvoyComponentDemoActivity::class.java))

                is DebugMenuEvents.NavigateToTokenExpirationMenu ->
                    navigateToTokenExpirationMenu()

                is DebugMenuEvents.NavigateToBearerTokenMenu ->
                    navigateToBearerTokenMenu()

                is DebugMenuEvents.NavigateToRefreshTokenMenu ->
                    navigateToRefreshTokenMenu()

                is DebugMenuEvents.ToggleProgressIndicator -> toggleFullScreenLoaderVisibility(
                        it.show
                )

                is DebugMenuEvents.NavigateToAddLoggingURL ->
                    navigateToAddLoggingURL()

                is DebugMenuEvents.NavigateToImageCacheManagement ->
                    navigateToImageCacheManagement()

                is DebugMenuEvents.ShowShareMenu -> context?.startShareIntent(
                        text = it.text,
                        broadcastReceiver = ActionableShareReceiver()
                )

                is DebugMenuEvents.ShowMessage ->
                    MRTSnackbar.makeMessageAutoDismiss(
                            requireView(),
                            it.message,
                            Snackbar.LENGTH_INDEFINITE
                    ).show()

                is DebugMenuEvents.ShowRestartMessage ->
                    MRTSnackbar.makeMessageWithUserDismiss(requireView(), it.message)
                            .addAction("Restart") { restartApp() }
                            .show()

                is DebugMenuEvents.ShowAlert ->
                    MRTSnackbar.makeAlertWithUserDismiss(
                            requireView(),
                            it.message,
                            Snackbar.LENGTH_INDEFINITE
                    ).show()

                is DebugMenuEvents.CloseDebugMenu -> activity?.finish()
                DebugMenuEvents.NavigateToAdobeOverrides -> findNavController().navigateSafe(
                        R.id.action_debugMenuFragment_to_adobeOverridesFragment
                )

                DebugMenuEvents.NavigateToVirtualizedServices -> findNavController().navigateSafe(
                        R.id.action_debugMenuFragment_to_virtualizedServicesFragment
                )

                DebugMenuEvents.NavigateToDemoVideo -> findNavController().navigateSafe(
                        R.id.action_debugMenuFragment_to_demoVideoFragment
                )

                is DebugMenuEvents.RequestNotificationPermissionEvent -> if (it.isEnabled) {
                    requestNotificationPermission()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.updateAuthState()
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            createDeviceMonitoringNotificationChannel()
            viewModel.notificationPermissionReceived(true)//permission not needed for older devices.
        }
    }

    private fun navigateToDSAPClusterCodePicker() {
        val binding: LayoutDsapClusterCodePicker10Binding = DataBindingUtil.inflate(
                LayoutInflater.from(context),
                R.layout.layout_dsap_cluster_code_picker_10,
                view as ViewGroup,
                false
        )
        binding.dsapClusterCodeTextInputLayout.editText?.setText(
                viewModel.viewState.value?.dsapClusterCode
        )
        context?.customViewDialog(
                title = "DSAP Cluster Code",
                view = binding.root,
                positive = "Apply",
                negative = "Cancel",
                cancelable = true,
                dialogCallback = { dialogSelection ->
                    (dialogSelection as? DialogSelection.Positive)?.let {
                        viewModel.setDSAPClusterCode(
                                binding.dsapClusterCodeTextInputLayout.editText?.text?.toString()
                                        ?.trim()
                        )
                    }
                }
        )
    }

    private fun navigateToCmsHostPicker() {
        val environments = CmsEnvironment.entries
        val labels = environments.map { environment ->
            "${environment.label} (${environment.endpoint})"
        }.toTypedArray()
        val currentIndex = environments.indexOf(viewModel.currentCmsEnvironment()).coerceAtLeast(0)
        context?.singleChoiceDialog(
                title = "CMS Host",
                positive = "Apply",
                negative = "Cancel",
                singleChoiceList = labels,
                defaultChoice = currentIndex,
        ) { button, selection ->
            if (button is DialogSelection.Positive) {
                viewModel.setCmsHost(environments[selection])
            }
        }
    }

    private fun navigateToCmsSlugPicker() {
        val binding: LayoutCmsSlugPicker10Binding = DataBindingUtil.inflate(
                LayoutInflater.from(context),
                R.layout.layout_cms_slug_picker_10,
                view as ViewGroup,
                false
        )
        binding.cmsSlugTextInputLayout.editText?.setText(viewModel.viewState.value?.cmsSlug)
        context?.customViewDialog(
                title = "CMS Slug",
                view = binding.root,
                positive = "Apply",
                negative = "Cancel",
                cancelable = true,
                dialogCallback = { dialogSelection ->
                    (dialogSelection as? DialogSelection.Positive)?.let {
                        viewModel.setCmsSlug(
                                binding.cmsSlugTextInputLayout.editText?.text?.toString()
                        )
                    }
                }
        )
    }

    private fun navigateToPropertyDBInstructions() {
        context?.simpleDialog(
                title = "How To Build Property DB",
                body = "1. Add the json file you wish to use app/res/raw directory: Example, App/res/raw/mrt_preload.json\n" +
                        " (Current DB was built off the json file in app>preload>mrt_preload.json.)\n\n" +
                        "2. Increment \"version\" on the PreLoadDatabase.kt\n\n" +
                        "3. Open PreLoadPropertyBuilder.kt and change DEFAULT_JSON_FILE to replace -1 with the resource added in step 1.\n\n" +
                        "4. In the Debug Menu, select \"Build Property DB\".\n" +
                        " (This will open the JSON file, and store it to the Database.)\n\n" +
                        "5. Download the database. You can find the database under Device File Explorer Tab - Search under Data Directory Data>Data>com.marriott.mrt_test>Databases>PreLoadDatabase.DB\n\n" +
                        "6. Save the DB file to the project's app>assets>Database> folder. Note you may need to clean the project for Android Studio to build with the new DB file.\n\n" +
                        "7. TEST! Launch the app and ensure the database is functioning as expected.\n\n",
                positive = "OK"
        )
    }

    private fun navigateToTokenExpirationMenu() {
        context?.simpleDialog(
                title = "Expire Bearer Token",
                body = "Expire the Bearer token based on its expiration value. This will result in refresh token call before the next DSAP call that requires authentication.",
                positive = "Expire",
                negative = "Close",
                dialogCallback = { dialogSelection ->
                    (dialogSelection as? DialogSelection.Positive)?.let { viewModel.invalidateTokenExpiration() }
                }
        )
    }

    private fun navigateToBearerTokenMenu() {
        context?.simpleDialog(
                title = "Invalidate Bearer Token",
                body = "Invalidate the Bearer token to trigger a 401 response from the next DSAP request that requires authentication.",
                positive = "Invalidate",
                negative = "Close",
                dialogCallback = { dialogSelection ->
                    (dialogSelection as? DialogSelection.Positive)?.let { viewModel.invalidateBearerToken() }
                }
        )
    }

    private fun navigateToRefreshTokenMenu() {
        context?.simpleDialog(
                title = "Invalidate Refresh Token",
                body = "Invalidate the Refresh token to force the user to sign in again after the next DSAP 401 response.",
                positive = "Invalidate",
                negative = "Close",
                dialogCallback = { dialogSelection ->
                    (dialogSelection as? DialogSelection.Positive)?.let { viewModel.invalidateRefreshToken() }
                }
        )
    }

    private fun navigateToAddLoggingURL() {
        val binding: PlatformLayoutAddLoggingUrl10Binding = DataBindingUtil.inflate(
                LayoutInflater.from(context),
                R.layout.platform_layout_add_logging_url_10,
                view as ViewGroup,
                false
        )
        context?.customViewDialog(
                title = "Add Logging URL",
                view = binding.root,
                positive = "OK",
                negative = "Cancel",
                cancelable = true,
                dialogCallback = { dialogSelection ->
                    (dialogSelection as? DialogSelection.Positive)?.let {
                        viewModel.setLoggingURL(binding.loggingUrlEditText.text?.toString()?.trim())
                    }
                }
        )
    }

    private fun navigateToImageCacheManagement() {
        val choices = arrayOf("Clear All", "Clear Memory", "Clear Disk")
        context?.singleChoiceDialog(
                title = "Image Cache Management",
                positive = "Confirm",
                negative = "Close",
                singleChoiceList = choices
        ) { button, selection ->
            if (button is DialogSelection.Positive) {
                when (selection) {
                    0 -> {
                        Glide.get(requireContext()).clearMemory()
                        lifecycleScope.launch(Dispatchers.IO) {
                            Glide.get(MainApplication.instance).clearDiskCache()
                            withContext(Dispatchers.Main) {
                                MRTSnackbar.makeMessageWithUserDismiss(
                                        requireView(),
                                        "Image cache cleared"
                                ).show()
                            }
                        }
                    }

                    1 -> {
                        Glide.get(requireContext()).clearMemory()
                        MRTSnackbar.makeMessageWithUserDismiss(
                                requireView(),
                                "Image memory cache cleared"
                        ).show()
                    }

                    2 -> {
                        lifecycleScope.launch(Dispatchers.IO) {
                            Glide.get(MainApplication.instance).clearDiskCache()
                            withContext(Dispatchers.Main) {
                                MRTSnackbar.makeMessageWithUserDismiss(
                                        requireView(),
                                        "Image disk cache cleared"
                                ).show()
                            }
                        }
                    }
                }
            }
        }
    }

    private fun restartApp() {
        context?.let { context ->
            context.packageManager.getLaunchIntentForPackage(context.packageName)?.let { intent ->
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                context.startActivity(intent)
                Runtime.getRuntime().exit(0)
            }
        }
    }
}
