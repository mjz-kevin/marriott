package com.marriott.mrt.v10.core.android_components.view_models.core

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.hasExpired
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.kill_switch.KillSwitchRepository
import com.marriott.mrt.v10.core.repositories.kill_switch.killSwitchCachePolicy
import com.marriott.mrt.v10.core.repositories.kill_switch.observeKillSwitch
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.util.DeviceUtils.Versions
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import javax.inject.Inject

/**
 * ViewModel provided to all Activities that extend [com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewModelActivity]. This handles
 * refreshing core data for the app such as config, feature flag, and kill switch data.
 */
@HiltViewModel
class CoreViewModel @Inject constructor(
        private val killSwitchRepository: KillSwitchRepository,
        private val configRepository: ConfigRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        private val brandInfo: BrandInfo
) : MarriottBaseViewModel<CoreState, CoreEvents>() {

    private val tag = CoreViewModel::class.java.simpleName

    private var isInitialRefresh = true
    private var isConfigDialogDisplayed = false

    init {
        viewModelScope.launch {
            // Observe kill switch for changes and navigate to kill switch screen when on.
            // Anywhere that refreshes the kill Switch (SplashScreenViewModel, refreshCoreDate(),
            // and KillSwitchInterceptor) will be handled here
            killSwitchRepository.killSwitchFlow().filterNotNull().collect { killSwitchModel ->
                // Ignore the model if it's too old and wait for the next refresh. This ensures the
                // user won't immediately be navigated to Kill UI because it was on the last time
                // they opened the app. If the refresh call fails, the last known value will be
                // used here again and won't be expired.
                if (!killSwitchModel.hasExpired(killSwitchCachePolicy) && killSwitchModel.isKillSwitchOn()) {
                    sendEvent(CoreEvents.NavigateToKillSwitch)
                }
            }
        }
    }

    override fun buildInitialState() = CoreState()

    /**
     * Call to refresh core application data. This handles refreshing the kill switch, config data,
     * and feature flags. In most cases this should be called during the resume event of the view.
     *
     * @param timeout optional time to wait until falling back to last-known core data values
     */
    fun refreshCoreData(timeout: Long = Long.MAX_VALUE) {
        viewModelScope.launch {
            try {
                withTimeout(timeout) { handleCoreDataFresh() }
            } catch (e: TimeoutCancellationException) {
                TLogger.e(tag, "Core data refresh timed out - using last known values.", e)
                handleCoreDataLastKnown()
            }
        }
    }

    /**
     * Call to handle core data refresh.
     *
     * @param isKillSwitchOn function to check kill switch status
     * @param refreshConfigModel function to get [ConfigModel]
     * @param refreshFeatureFlags function to refresh feature flags
     */
    private suspend fun handleCoreData(
            isKillSwitchOn: suspend () -> Boolean,
            refreshConfigModel: suspend () -> ConfigModel?,
            refreshFeatureFlags: suspend () -> Unit
    ) {
        if (!isKillSwitchOn()) {
            val configModel = refreshConfigModel()
            updateConfigControlledExpiry(configModel)
            val blockedByConfig = handleConfigData(configModel)
            refreshFeatureFlags()

            if (isInitialRefresh) {
                isInitialRefresh = false
                if (!blockedByConfig) {
                    sendEvent(CoreEvents.OnInitialRefreshComplete)
                }
            }
        }
    }

    /**
     * Call to handle core data refresh. This will attempt to use fresh data if cache is expired.
     */
    private suspend fun handleCoreDataFresh() = handleCoreData(
            isKillSwitchOn = {
                killSwitchRepository.killSwitch()
                        .observeKillSwitch().filterTerminalValues()
                        .firstOrNull()?.value()?.isKillSwitchOn() ?: false
            },
            refreshConfigModel = {
                configRepository.refreshConfig()
            },
            refreshFeatureFlags = {
                featureFlagRepository.refreshAllFeatureFlags()
            }
    )

    /**
     * Call to handle core data refresh. This should be used if the timeout has expired and we need
     * to fallback to last-known data.
     */
    private suspend fun handleCoreDataLastKnown() = handleCoreData(
            isKillSwitchOn = {
                val isOn = killSwitchRepository.lastKnownKillSwitch()?.isKillSwitchOn() ?: false
                if (isOn) {
                    sendEvent(CoreEvents.NavigateToKillSwitch)
                }
                isOn
            },
            refreshConfigModel = {
                configRepository.lastKnownConfig()
            },
            refreshFeatureFlags = { }
    )

    /**
     * Handle config data to show any messages, updates, etc.
     * @return true if config is blocking refresh completion
     */
    private fun handleConfigData(configModel: ConfigModel?): Boolean = configModel?.let {
        isConfigDialogDisplayed ||
                it.shouldDisplayEnhancedUpdateDialog() ||
                it.shouldDisplayUrgentUpdateDialog() ||
                it.shouldDisplaySoftUpdateDialog() ||
                it.shouldDisplayConfigNotification()
    } ?: false

    private fun ConfigModel.shouldDisplayConfigNotification(): Boolean {
        notification?.let { notificationModel ->
            if (Versions.isNewerVersion(
                            notificationModel.messageVersion,
                            this.lastShownNotificationVersion
                    ) &&
                    !notificationModel.message.isNullOrEmpty()
            ) {
                isConfigDialogDisplayed = true
                sendEvent(CoreEvents.DisplayMessage(notificationModel.message))
                return true
            }
        }
        return false
    }

    private fun ConfigModel.shouldDisplaySoftUpdateDialog(): Boolean {
        softUpdate?.let { softUpdateModel ->
            if (Versions.isNewerVersion(softUpdateModel.minAppVersion) &&
                    Versions.isNewerVersion(
                            softUpdateModel.minAppVersion,
                            this.lastShownSoftUpdateVersion
                    )
            ) {
                isConfigDialogDisplayed = true
                sendEvent(CoreEvents.DisplaySoftUpdate(softUpdateModel.message))
                return true
            }
        }
        return false
    }

    private fun ConfigModel.shouldDisplayUrgentUpdateDialog(): Boolean {
        urgentUpdate?.let { urgentUpdateModel ->
            if (Versions.isNewerVersion(urgentUpdateModel.minAppVersion)) {
                isConfigDialogDisplayed = true
                sendEvent(CoreEvents.DisplayUrgentUpdate(urgentUpdateModel.message))
                return true
            }
        }
        return false
    }

    private fun ConfigModel.shouldDisplayEnhancedUpdateDialog(): Boolean {
        enhancedUrgentUpdate?.let { enhancedUrgentUpdateModel ->
            if (Versions.isNewerVersion(enhancedUrgentUpdateModel.minAppVersion)) {
                isConfigDialogDisplayed = true
                sendEvent(
                        CoreEvents.DisplayEnhancedUrgentUpdate(
                                enhancedUrgentUpdateModel.title,
                                enhancedUrgentUpdateModel.message,
                                enhancedUrgentUpdateModel.iconUrl,
                                enhancedUrgentUpdateModel.learnMoreUrl,
                                enhancedUrgentUpdateModel.storeUrl
                        )
                )
                return true
            }
        }
        return false
    }

    /**
     * Takes in the config model as it is updated and updates the various expiry values that
     * are controlled by the config call.
     */
    private fun updateConfigControlledExpiry(configModel: ConfigModel?) {
        configModel?.let {
            LookupsRepository.LOOKUPS_EXPIRY_TIME = it.lookUpsExpiry
            PropertyRepository.PROPERTY_EXPIRY_TIME = it.propertyDetailsExpiry
        }
    }

    fun onDismissConfigSoftUpdate() {
        isConfigDialogDisplayed = false
        viewModelScope.launch {
            configRepository.updateLastShownSoftUpdateVersion()
        }
        sendEvent(CoreEvents.OnInitialRefreshComplete)
    }

    fun onDismissConfigMessage() {
        isConfigDialogDisplayed = false
        viewModelScope.launch {
            configRepository.updateLastShownNotification()
        }
        sendEvent(CoreEvents.OnInitialRefreshComplete)
    }

    fun initializeBrandInfo() {
        brandInfo.initialize()
    }
}
