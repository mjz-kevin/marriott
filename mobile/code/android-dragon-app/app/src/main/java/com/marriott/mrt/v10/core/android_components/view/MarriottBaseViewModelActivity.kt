package com.marriott.mrt.v10.core.android_components.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view_models.core.CoreEvents
import com.marriott.mrt.v10.core.android_components.view_models.core.CoreViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.util.DeviceUtils.Intents
import com.marriott.mrt.v10.core.util.DeviceUtils.Versions
import com.marriott.mrt.v10.features.common.config.EnhancedUrgentUpdateDialogFragment
import com.marriott.mrt.v10.features.common.kill_switch.KillSwitchActivity

/**
 * Base activity for all activities in the Marriott app that use a ViewModel.
 * This automatically uses CoreViewModel to refresh critical app data and handle config file changes.
 */
abstract class MarriottBaseViewModelActivity<T : MarriottBaseViewModel<*, *>> : MarriottBaseActivity() {

    private val coreViewModel: CoreViewModel by viewModels()

    protected abstract val viewModel: T

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        coreViewModel.observeEvents(lifecycleScope) {
            when (it) {
                is CoreEvents.DisplayEnhancedUrgentUpdate -> displayEnhancedUrgentUpdate(
                        it.title,
                        it.message,
                        it.iconUrl,
                        it.learnMoreUrl,
                        it.storeUrl
                )

                is CoreEvents.DisplayUrgentUpdate -> displayForcedUpdate(it.message)
                is CoreEvents.DisplaySoftUpdate -> displaySoftUpdate(it.message)
                is CoreEvents.DisplayMessage -> displayMessage(it.message)
                is CoreEvents.NavigateToKillSwitch -> navigateToKillSwitch()
                is CoreEvents.OnInitialRefreshComplete -> onCoreDataRefreshComplete()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshCoreData()
    }

    /**
     * Displays the enhanced urgent update dialog. This is a custom dialog with dynamically set a
     * title, message, icon, store link, and learn more link. This dialog will block the user from
     * interacting with the app and cannot be dismissed because the update is required.
     */
    private fun displayEnhancedUrgentUpdate(
            title: String?,
            message: String?,
            iconUrl: String?,
            learnMoreUrl: String?,
            storeUrl: String?
    ) {
        if (supportFragmentManager.findFragmentByTag(EnhancedUrgentUpdateDialogFragment.tag) == null) {
            val dialogFragment = EnhancedUrgentUpdateDialogFragment.newInstance(
                    title,
                    message,
                    iconUrl,
                    learnMoreUrl,
                    storeUrl
            )
            dialogFragment.show(supportFragmentManager, EnhancedUrgentUpdateDialogFragment.tag)
        }
    }

    /**
     * Displays a simple forced update dialog. This dialog will block the user from interacting with
     * the app and cannot be dismissed because the update is required.
     */
    private fun displayForcedUpdate(message: String?) {
        simpleDialog(
                null,
                message,
                getString(R.string.CONFIG_DOWNLOAD_NOW),
                getString(R.string.CLOSE_BUTTON),
                false
        ) {
            when (it) {
                DialogSelection.Positive -> {
                    updateApp()
                    finish()
                }

                else -> finish()
            }
        }
    }

    /**
     * Displays a simple soft update dialog. This dialog can be dismissed.
     */
    private fun displaySoftUpdate(message: String?) {
        simpleDialog(
                null,
                message,
                getString(R.string.CONFIG_DOWNLOAD_NOW),
                getString(R.string.CLOSE_BUTTON),
                true
        ) {
            coreViewModel.onDismissConfigSoftUpdate()
            (it as? DialogSelection.Positive)?.run { updateApp() }
        }
    }

    /**
     * Displays a simple message dialog. This dialog can be dismissed.
     */
    private fun displayMessage(message: String) {
        simpleDialog(
                null,
                message,
                getString(R.string.GENERAL_OK_BUTTON),
                null
        ) {
            coreViewModel.onDismissConfigMessage()
        }
    }

    private fun updateApp() {
        val browserIntent = Intents.openLink(
                "https://play.google.com/store/apps/details?id=" +
                        Versions.getSimplePackageName()
        )
        if (browserIntent.resolveActivity(packageManager) != null) {
            startActivity(browserIntent)
        } else {
            // No browser found - close the app
            finish()
        }
    }

    fun navigateToKillSwitch() {
        finishAffinity()
        startActivity(Intent(this, KillSwitchActivity::class.java))
    }

    /**
     * Override in implementing classes to modify how and when core data is refreshed. For example,
     * if a consent dialog must be accepted before the app performs any actions, this can be
     * implemented to check for that and called again once that condition is satisfied.
     *
     * @param timeout optional time to wait until falling back to last-known core data values
     */
    open fun refreshCoreData(timeout: Long = Long.MAX_VALUE) {
        CrashReporter.leaveBreadCrumb(
                MarriottBaseViewModelActivity::class.java,
                "refreshCoreData",
                "Starting core data refresh"
        )
        coreViewModel.refreshCoreData(timeout)
    }

    /**
     * Override in implementing classes to handle completion of config refresh. If a blocking event
     * is displayed by config, this won't be called.
     */
    open fun onCoreDataRefreshComplete() {
        CrashReporter.leaveBreadCrumb(
                MarriottBaseViewModelActivity::class.java,
                "onCoreDataRefreshComplete",
                "Core data refresh completed"
        )
        // Initialize brand info
        coreViewModel.initializeBrandInfo()
    }
}
