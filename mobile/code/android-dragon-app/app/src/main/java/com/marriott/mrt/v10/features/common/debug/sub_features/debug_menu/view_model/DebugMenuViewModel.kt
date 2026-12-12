package com.marriott.mrt.v10.features.common.debug.sub_features.debug_menu.view_model

import android.os.Build
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.analytics.service.TrackingService
import com.marriott.mrt.v10.core.config.CmsEnvironment
import com.marriott.mrt.v10.core.config.DEFAULT_CMS_SLUG
import com.marriott.mrt.v10.core.networking.CmsConfigResolver
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_OFF
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_ON
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagModelUpdate
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PreLoadPropertyBuilder
import com.marriott.mrt.v10.core.repositories.properties.PreLoadPropertyRepository
import com.marriott.mrt.v10.core.util.DeviceUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

private const val ONE_MIN: Int = 60

@HiltViewModel
class DebugMenuViewModel @Inject constructor(
        private val authManager: AuthManager,
        private val debugRepository: DebugRepository,
        private val cmsConfigResolver: CmsConfigResolver,
        private val featureFlagRepository: FeatureFlagRepository,
        private val preLoadPropertyRepository: PreLoadPropertyRepository,
        private val trackingService: TrackingService
) : MarriottBaseViewModel<DebugMenuState, DebugMenuEvents>() {

    private val invalidTokenPrefix: String = "INVALID-"
    private val loggingURLKeyword: String = "URLAQA"

    override fun buildInitialState(): DebugMenuState = DebugMenuState()

    init {
        // safety check to ensure debug menu is enabled - shouldn't be needed but just in case
        if (debugRepository.isDebugMenuEnabled.value) {
            initializeDebugMenu()
        } else {
            onClickCloseDebugMenu()
        }
    }

    private fun initializeDebugMenu() = viewModelScope.launch {
        val dsapClusterCode = debugRepository.getDSAPClusterCode()
        val isLoggingURLEnabled: Boolean =
                featureFlagRepository.isFlagEnabled(FeatureFlagEntry.CERT_PINNING_DISABLED)
        val guestServiceID = DeviceUtils.Application.getGuestServiceDeviceId()

        updateState {
            copy(
                    appVersion = DeviceUtils.Versions.getVersionNameWithCode(),
                    device = "(${Build.MANUFACTURER}) ${Build.MODEL}",
                    androidOS = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
                    dsapClusterCode = dsapClusterCode,
                    dsapClusterCodeDescription = getDSAPClusterCodeDescription(dsapClusterCode),
                    loggingURLDescription = getLoggingURLDescription(isLoggingURLEnabled),
                    imageSourceIndicatorEnabled = debugRepository.isImageSourceIndicatorEnabled(),
                    uxlForceSafelistingEnabled = debugRepository.isUXLForceSafelistingEnabled(),
                    uxlOptionalEnvPath = debugRepository.getOptionalUXLPathParam(),
                    deviceID = DeviceUtils.Application.getDeviceId(),
                    customerId = authManager.customerIdOrEmpty,
                    generatedDeviceID = DeviceUtils.Application.getGeneratedDeviceId(),
                    guestServiceID = guestServiceID,
                    isAnalyticsBatchingEnabled = debugRepository.getAnalyticsBatchingEnabled(),
                    isLoadLocalTargetDefaultDataEnabled = debugRepository.getLoadLocalTargetDefaultDataEnabled(),
                    isDeviceNetworkMonitoringEnabled = debugRepository.isDeviceMonitoringEnabled,
                    isEnableDTTUXLMGPHeader = debugRepository.shouldIncludeUXLMGPHeaderForDTT(),
                    isQtMonitorEnabled = debugRepository.isQtMonitorEnabled(),
                    cmsHostDescription = getCmsHostDescription(),
                    cmsSlug = cmsConfigResolver.slug(),
            )
        }
        updateAuthState()
    }

    private fun getDSAPClusterCodeDescription(dsapClusterCode: String?) =
            if (dsapClusterCode.isNullOrEmpty()) "None" else dsapClusterCode

    private fun getCmsHostDescription(): String {
        val environment = cmsConfigResolver.selectedEnvironment()
        return "${environment.label} (${environment.endpoint})"
    }

    fun onClickCmsHost() {
        sendEvent(DebugMenuEvents.NavigateToCmsHostPicker)
    }

    fun onClickCmsSlug() {
        sendEvent(DebugMenuEvents.NavigateToCmsSlugPicker)
    }

    fun setCmsHost(environment: CmsEnvironment) {
        debugRepository.setCmsHostOverride(environment.endpoint)
        updateState {
            copy(cmsHostDescription = "${environment.label} (${environment.endpoint})")
        }
        sendEvent(
                DebugMenuEvents.ShowRestartMessage(
                        "CMS host changed.\nPlease restart the app for changes to take effect."
                )
        )
    }

    fun setCmsSlug(cmsSlug: String?) {
        val trimmedSlug = cmsSlug?.trim().orEmpty()
        if (trimmedSlug.isEmpty()) {
            debugRepository.setCmsSlugOverride(null)
            updateState { copy(cmsSlug = DEFAULT_CMS_SLUG) }
            return
        }
        if (!CmsEnvironment.isValidSlug(trimmedSlug)) {
            sendEvent(
                    DebugMenuEvents.ShowAlert(
                            "Invalid CMS slug. Use 1-64 letters, numbers, hyphens, or underscores."
                    )
            )
            return
        }
        debugRepository.setCmsSlugOverride(trimmedSlug)
        updateState { copy(cmsSlug = trimmedSlug) }
        sendEvent(DebugMenuEvents.ShowMessage("CMS slug updated. Re-open Loyalty to load content."))
    }

    private fun getLoggingURLDescription(enabled: Boolean) = if (enabled) "Disabled" else "Enabled"

    fun updateAuthState() {
        updateState {
            copy(
                    tokenExpirationDetails = getTokenExpirationDetails(),
                    bearerToken = authManager.accessToken,
                    refreshToken = authManager.refreshToken,
            )
        }
    }

    fun onClickCloseDebugMenu() {
        sendEvent(DebugMenuEvents.CloseDebugMenu)
    }

    fun onClickDSAPClusterCode() {
        sendEvent(DebugMenuEvents.NavigateToDSAPClusterCodePicker)
    }

    fun currentCmsEnvironment(): CmsEnvironment = cmsConfigResolver.selectedEnvironment()

    fun onClickFeatureFlags() {
        sendEvent(DebugMenuEvents.NavigateToFeatureFlags)
    }

    fun onClickConfigOverrides() {
        sendEvent(DebugMenuEvents.NavigateToConfigOverrides)
    }

    fun onClickClearRoomDB() {
        sendEvent(DebugMenuEvents.NavigateToClearRoomDB)
    }

    fun onAdobeOverrides() {
        sendEvent(DebugMenuEvents.NavigateToAdobeOverrides)
    }

    fun onClickWebsiteOverrides() {
        sendEvent(DebugMenuEvents.NavigateToWebsiteOverrides)
    }

    fun onClickVirtualizedServices() {
        sendEvent(DebugMenuEvents.NavigateToVirtualizedServices)
    }

    fun onClickDemoVideo() {
        sendEvent(DebugMenuEvents.NavigateToDemoVideo)
    }

    fun onClickBuildPropertyDB() {
        viewModelScope.launch {
            if (PreLoadPropertyBuilder.DEFAULT_JSON_FILE == -1) {
                sendEvent(DebugMenuEvents.NavigateToPropertyDBInstructions)
            } else {
                sendEvent(DebugMenuEvents.ToggleProgressIndicator(true))
                val response = preLoadPropertyRepository.buildDefaultPropertyDataBase()
                sendEvent(DebugMenuEvents.ToggleProgressIndicator(false))
                if (response.isSuccess) {
                    sendEvent(DebugMenuEvents.ShowMessage("Property Database Loaded Successfully."))
                } else {
                    sendEvent(DebugMenuEvents.ShowAlert("Property Database Failed to load."))
                }
            }
        }
    }

    fun onClickThemeDemo() {
        sendEvent(DebugMenuEvents.NavigateToThemeDemo)
    }

    fun onClickComposeThemeDemo() {
        sendEvent(DebugMenuEvents.NavigateToComposeThemeDemo)
    }

    fun onClickLoggingURL() {
        sendEvent(DebugMenuEvents.NavigateToAddLoggingURL)
    }

    fun setLoggingURL(loggingURL: String?) {
        if (loggingURL == loggingURLKeyword) {
            viewModelScope.launch {
                val isEnabled =
                        featureFlagRepository.isFlagEnabled(FeatureFlagEntry.CERT_PINNING_DISABLED)
                val updateCount = featureFlagRepository.updateFeatureFlag(
                        FeatureFlagModelUpdate(
                                flagName = FeatureFlagEntry.CERT_PINNING_DISABLED.flagName,
                                localValue = if (isEnabled) FLAG_OFF else FLAG_ON
                        )
                )

                if (updateCount > 0) {
                    updateState {
                        copy(loggingURLDescription = getLoggingURLDescription(!isEnabled))
                    }
                    sendEvent(
                            DebugMenuEvents.ShowRestartMessage(
                                    "Logging URL changed.\nPlease restart the app for changes to take effect."
                            )
                    )
                }
            }
        }
    }

    fun onImageSourceIndicatorCheckChanged(isChecked: Boolean) {
        if (isChecked != currentState.imageSourceIndicatorEnabled) {
            debugRepository.setImageSourceIndicatorEnabled(isChecked)
            updateState { copy(imageSourceIndicatorEnabled = isChecked) }
            sendEvent(
                    DebugMenuEvents.ShowRestartMessage(
                            "Image Source Indicator changed.\nPlease restart the app for changes to take effect."
                    )
            )
        }
    }

    fun onClickImageCacheManagement() {
        sendEvent(DebugMenuEvents.NavigateToImageCacheManagement)
    }

    fun onUXLForceSafelistingIndicatorCheckChanged(isChecked: Boolean) {
        if (isChecked != currentState.uxlForceSafelistingEnabled) {
            debugRepository.setUXLForceSafelistingEnabled(isChecked)
            updateState { copy(uxlForceSafelistingEnabled = isChecked) }
        }
    }

    fun onEnableDeviceNetworkMonitoring(isChecked: Boolean) {
        if (isChecked != currentState.isDeviceNetworkMonitoringEnabled) {
            debugRepository.isDeviceMonitoringEnabled = isChecked
            updateState { copy(isDeviceNetworkMonitoringEnabled = isChecked) }
            sendEvent(DebugMenuEvents.RequestNotificationPermissionEvent(isChecked))
        }
    }

    /**
     * Responds to the toggle that globally disables model caching.
     */
    fun onEnableNetworkCacheBypass(isChecked: Boolean) {
        if (isChecked != currentState.isModelCachingDisabled) {
            debugRepository.isModelCachingDisabled = isChecked
            updateState { copy(isModelCachingDisabled = isChecked) }
        }
    }

    /**
     * Updates the UI and the [debugRepository] with the UXL environment path param.
     * Also displays a message about restarting the app in order for changes to take effect.
     * @param envPathParam to add to any UXL calls in order to target test environments
     */
    fun updateUXLOptionalEnvPath(envPathParam: String?) {
        debugRepository.setOptionalUXLEnvironmentPath(envPathParam)
        updateState { copy(uxlOptionalEnvPath = envPathParam) }
        sendEvent(
                DebugMenuEvents.ShowRestartMessage(
                        "UXL endpoint changed.\nPlease restart the app for changes to take effect."
                )
        )
    }

    /**
     * Removes the UXL Environment path. Needed because XML databinding doesn't support passing in
     * null or empty string when invoking the [updateUXLOptionalEnvPath] function directly.
     */
    fun removeUXLOptionalEnvPath() {
        updateUXLOptionalEnvPath(null)
    }

    fun onClickTokenExpiration() {
        sendEvent(DebugMenuEvents.NavigateToTokenExpirationMenu)
    }

    fun onClickBearerToken() {
        sendEvent(DebugMenuEvents.NavigateToBearerTokenMenu)
    }

    fun onClickRefreshToken() {
        sendEvent(DebugMenuEvents.NavigateToRefreshTokenMenu)
    }

    fun invalidateTokenExpiration() = viewModelScope.launch {
        authManager.expiresInTimestamp?.run {
            authManager.setExpiresIn(0)
            updateState { copy(tokenExpirationDetails = getTokenExpirationDetails()) }
        }
    }

    fun invalidateBearerToken() = viewModelScope.launch {
        authManager.accessToken?.let { accessToken ->
            if (!accessToken.startsWith(invalidTokenPrefix)) {
                val invalidAccessToken = "$invalidTokenPrefix$accessToken"
                authManager.setAccessToken(invalidAccessToken)
                updateState { copy(bearerToken = invalidAccessToken) }
            }
        }
    }

    fun invalidateRefreshToken() {
        authManager.refreshToken?.let { refreshToken ->
            if (!refreshToken.startsWith(invalidTokenPrefix)) {
                val invalidRefreshToken = "$invalidTokenPrefix$refreshToken"
                authManager.setRefreshToken(invalidRefreshToken)
                updateState { copy(refreshToken = invalidRefreshToken) }
            }
        }
    }

    fun setDSAPClusterCode(dsapClusterCode: String?) {
        debugRepository.setDSAPClusterCode(dsapClusterCode)
        updateState {
            copy(
                    dsapClusterCode = dsapClusterCode,
                    dsapClusterCodeDescription = getDSAPClusterCodeDescription(dsapClusterCode),
            )
        }
    }

    fun onClickJsBridge() {
        sendEvent(DebugMenuEvents.NavigateToWebViewTestPage)
    }

    fun onClickPushNotification() {
        sendEvent(DebugMenuEvents.NavigateToPushNotification)
    }

    fun onClickShare(text: String) {
        sendEvent(DebugMenuEvents.ShowShareMenu(text))
    }

    fun onToggleDebugMenuCheckChanged(isChecked: Boolean) {
        if (isChecked != currentState.isDebugMenuEnabled) {
            debugRepository.setDebugMenuEnabled(isChecked)
            updateState { copy(isDebugMenuEnabled = isChecked) }
        }
    }

    fun onToggleQtMonitorCheckChanged(isChecked: Boolean) {
        if (isChecked != currentState.isQtMonitorEnabled) {
            debugRepository.setQtMonitorEnabled(isChecked)
            updateState { copy(isQtMonitorEnabled = isChecked) }
            trackingService.updateMonitorFloatButtonVisibility()
        }
    }

    fun onToggleAnalyticsCheckChanged(isChecked: Boolean) {
        if (isChecked != currentState.isAnalyticsBatchingEnabled) {
            debugRepository.setAnalyticsBatchingEnabled(isChecked)
            updateState { copy(isAnalyticsBatchingEnabled = isChecked) }
        }
    }

    fun onToggleLoadLocalDefaultTargetDataChanged(isChecked: Boolean) {
        if (isChecked != currentState.isLoadLocalTargetDefaultDataEnabled) {
            debugRepository.setLoadLocalTargetDefaultDataEnabled(isChecked)
            updateState { copy(isLoadLocalTargetDefaultDataEnabled = isChecked) }
        }
    }

    fun onToggleSendUXLMGPDTTHeaderChanged(isChecked: Boolean) {
        if (isChecked != currentState.isEnableDTTUXLMGPHeader) {
            debugRepository.setUXLMGPDTTHeaderIsEnabled(isChecked)
            updateState { copy(isEnableDTTUXLMGPHeader = isChecked) }
        }
    }

    fun notificationPermissionReceived(bool: Boolean) {
        val message = if (bool) {
            "Notification Permission is granted. Please restart the app to monitor the device network."
        } else {
            "Notification Permission is not granted but device monitoring is still enabled and can be accessed " +
                    "through app shortcuts. Please restart the app to monitor the device network."
        }
        // no-op
        sendEvent(DebugMenuEvents.ShowRestartMessage(message))
    }

    private fun getTokenExpirationDetails(): String? {
        val expiresInTimestamp = authManager.expiresInTimestamp
        return if (expiresInTimestamp == null) {
            null
        } else if (authManager.isAccessTokenExpired) {
            "Expired!"
        } else {
            val timeRemainingMillis =
                    expiresInTimestamp - DeviceUtils.Application.currentSystemTimeInMillis()
            "Time remaining: ~" +
                    "${TimeUnit.MILLISECONDS.toMinutes(timeRemainingMillis)}m " +
                    "${TimeUnit.MILLISECONDS.toSeconds(timeRemainingMillis) % ONE_MIN}s"
        }
    }
}
