package com.marriott.mrt.v10.core.repositories.debug

import android.content.ComponentName
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import androidx.core.content.edit
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.v10.core.config.CmsEnvironment
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants.DebugPrefs
import com.marriott.mrt.v10.core.persistence.daos.config.ConfigDao
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.features.common.debug.DebugActivity
import com.marriott.mrt.v10.features.common.debug.sub_features.clear_room_db.view_model.RoomDBTable
import com.marriott.mrt.v10.features.common.debug.sub_features.push_notification.PushPayloadEntry
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/**
 * Repository used to check if the debug menu is enabled, to toggle that enabled state, and for
 * accessing/manipulating some of the data provided by the debug menu.
 */
@Singleton
class DebugRepository @Inject constructor(
        @ApplicationContext private val context: Context,
        @Named(DebugPrefs.NAME) val debugSharedPrefs: SharedPreferences,
        private val websiteOverridesBuilder: WebsiteOverridesBuilder,
        private val configOverridesBuilder: ConfigOverridesBuilder,
        private val clearRoomDBTableRepository: ClearRoomDBTableRepository,
        private val configDao: ConfigDao
) {

    private val _isDebugMenuEnabled: MutableStateFlow<Boolean> =
            MutableStateFlow(isDebugActivityEnabled())

    /**
     * Check if the Debug Menu is enabled. This exposes the actual enabled state of DebugActivity.
     */
    val isDebugMenuEnabled: StateFlow<Boolean> = _isDebugMenuEnabled

    private val _pushPayloadHistory: MutableStateFlow<List<PushPayloadEntry>> =
            MutableStateFlow(emptyList())

    /**
     * In-memory history of the raw push payloads (JSON) received from the push service. Retained
     * only for the current process lifetime and surfaced by the debug push notification console,
     * most recent first.
     */
    val pushPayloadHistory: StateFlow<List<PushPayloadEntry>> = _pushPayloadHistory

    /**
     * Record a raw push payload received from the push service. The newest entry is kept first.
     * No-op for blank payloads.
     */
    fun addPushPayload(rawJson: String?) {
        val json = rawJson?.takeIf { it.isNotBlank() } ?: return
        val entry = PushPayloadEntry(json = json, receivedAt = System.currentTimeMillis())
        _pushPayloadHistory.value = listOf(entry) + _pushPayloadHistory.value
    }

    /**
     * Enable or disable access to the Debug Menu. This toggles the enabled state for DebugActivity.
     * This state is held by the Android OS, so it persists even if the app is upgraded or the app's
     * storage is cleared, which can be helpful for testing various upgrade, initial launch, etc.
     * scenarios.
     */
    fun setDebugMenuEnabled(enabled: Boolean): Boolean {
        val isEnabled = when {
            DeviceUtils.BonvoyBuildConfig.isGoldBuild() -> false
            enabled -> {
                context.packageManager.setComponentEnabledSetting(
                        ComponentName(context, DebugActivity::class.java),
                        PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                        PackageManager.DONT_KILL_APP
                )
                true
            }

            else -> {
                context.packageManager.setComponentEnabledSetting(
                        ComponentName(context, DebugActivity::class.java),
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP
                )
                false
            }
        }
        _isDebugMenuEnabled.tryEmit(isEnabled)
        return isEnabled
    }

    /**
     * Returns whether the Analytics Batching is currently enabled or disabled
     */
    fun getAnalyticsBatchingEnabled(): Boolean =
            debugSharedPrefs.getBoolean(DebugPrefs.Keys.ANALYTICS_BATCH_ENABLED, true)

    /**
     * Enable or disable access the analytics batching from DebugMenu
     */
    fun setAnalyticsBatchingEnabled(enabled: Boolean) {
        debugSharedPrefs.edit {
            putBoolean(DebugPrefs.Keys.ANALYTICS_BATCH_ENABLED, enabled)
        }
    }

    /**
     * Get the cluster code that should be added as a query parameter to all EAPI/GQL requests. This
     * is just the cluster code value, not the parameter name (ex. qa1).
     */
    fun getDSAPClusterCode(): String? =
            debugSharedPrefs.getString(DebugPrefs.Keys.DSAP_CLUSTER_CODE, null)

    /**
     * Set the cluster code that should be added as a query parameter to all EAPI/GQL requests.
     *
     * @param dsapClusterCode The cluster code to use or null if no code should be added.
     */
    fun setDSAPClusterCode(dsapClusterCode: String?) {
        debugSharedPrefs.edit().putString(DebugPrefs.Keys.DSAP_CLUSTER_CODE, dsapClusterCode)
                .apply()
    }

    /**
     * Raw CMS host override stored from the Debug Menu. Callers must resolve this through
     * [com.marriott.mrt.v10.core.networking.CmsConfigResolver] so production builds ignore it
     * and only allow-listed hosts are used.
     */
    fun getCmsHostOverride(): String? =
            debugSharedPrefs.getString(DebugPrefs.Keys.CMS_HOST_OVERRIDE, null)

    fun setCmsHostOverride(cmsHost: String?) {
        val allowedHost = cmsHost.takeIf { CmsEnvironment.isAllowedHost(it) }
        debugSharedPrefs.edit().let { editor ->
            if (allowedHost == null) {
                editor.remove(DebugPrefs.Keys.CMS_HOST_OVERRIDE)
            } else {
                editor.putString(DebugPrefs.Keys.CMS_HOST_OVERRIDE, allowedHost)
            }.apply()
        }
    }

    /**
     * Raw CMS slug override stored from the Debug Menu. Callers must resolve this through
     * [com.marriott.mrt.v10.core.networking.CmsConfigResolver] so production builds always use
     * the compile-time default slug.
     */
    fun getCmsSlugOverride(): String? =
            debugSharedPrefs.getString(DebugPrefs.Keys.CMS_SLUG_OVERRIDE, null)

    fun setCmsSlugOverride(cmsSlug: String?) {
        val allowedSlug = cmsSlug?.trim()?.takeIf { CmsEnvironment.isValidSlug(it) }
        debugSharedPrefs.edit().let { editor ->
            if (allowedSlug == null) {
                editor.remove(DebugPrefs.Keys.CMS_SLUG_OVERRIDE)
            } else {
                editor.putString(DebugPrefs.Keys.CMS_SLUG_OVERRIDE, allowedSlug)
            }.apply()
        }
    }

    /**
     * Check if image source indicators should be shown on images in the app. This is read by
     * MarriottGlideModule to control the indicators.
     */
    fun isImageSourceIndicatorEnabled(): Boolean =
            debugSharedPrefs.getBoolean(DebugPrefs.Keys.IS_IMAGE_SOURCE_INDICATOR_ENABLED, false)

    /**
     * Set whether or not image source indicators should be shown on images in the app.
     */
    fun setImageSourceIndicatorEnabled(enabled: Boolean) {
        debugSharedPrefs.edit()
                .putBoolean(DebugPrefs.Keys.IS_IMAGE_SOURCE_INDICATOR_ENABLED, enabled).apply()
    }

    /**
     * Check if UXL signatures should be validated in lower environments. This will always return
     * false for PROD builds because validation can't be "forced" there since it's always required.
     */
    fun isUXLForceSafelistingEnabled(): Boolean =
            !BuildConfig.IS_PROD && debugSharedPrefs.getBoolean(
                    DebugPrefs.Keys.IS_UXL_FORCE_SAFELISTING_ENABLED, false
            )

    /**
     * Set whether or not UXL signatures should be validated in lower environments. This value will
     * be ignored for PROD builds because validation is always required there.
     */
    fun setUXLForceSafelistingEnabled(enabled: Boolean) {
        debugSharedPrefs.edit()
                .putBoolean(DebugPrefs.Keys.IS_UXL_FORCE_SAFELISTING_ENABLED, enabled).apply()
    }

    /**
     * Returns the optional UXL path parameter to determine which test environment should be targeted.
     * This is a development environment for the GQL/UXL team that QA and Dev may need to use.
     * Additionally, this option is only available for NON-Production builds.
     *      CI                      (/v1/graph/ci/query)
     *      CI-Experimental         (/v1/graph/ci-experimental/query)
     *      Experimental            (/v1/graph/experimental/query)
     */
    fun getOptionalUXLPathParam(): String? = debugSharedPrefs.getString(
            DebugPrefs.Keys.OPTIONAL_UXL_ENVIRONMENT_PATH,
            null
    )?.takeIf { !BuildConfig.IS_PROD }?.orNull()

    /**
     * Saves the optional UXL environment path parameter.
     * When [uxlEnv] is null or empty will remove the SharedPrefs.
     */
    fun setOptionalUXLEnvironmentPath(uxlEnv: String?) {
        debugSharedPrefs.edit().let {
            if (uxlEnv?.orNull() != null) {
                it.putString(DebugPrefs.Keys.OPTIONAL_UXL_ENVIRONMENT_PATH, uxlEnv)
            } else {
                // remove the value in Shared Prefs
                it.remove(DebugPrefs.Keys.OPTIONAL_UXL_ENVIRONMENT_PATH)
            }.apply()
        }
    }

    /**
     * Function that takes in an Adobe Target preference and outputs what has been saved
     * by someone in the debug menu.
     */
    fun getDEMParameterPreference(key: String): String? {
        return debugSharedPrefs.getString("${DebugPrefs.Keys.DEM_PREFIX}$key", null)
    }

    /**
     * Function to set Adobe Target Parameter preferences
     */
    fun setDEMParameterPreference(key: String, value: String?) {
        debugSharedPrefs.edit().putString("${DebugPrefs.Keys.DEM_PREFIX}$key", value).apply()
    }

    /**
     * Returns a boolean to indicate whether virtualized services are enabled or not.
     */
    fun isVirtualizedServicesEnabled(): Boolean {
        return getVirtualizedServiceURL().isNullOrEmpty().not()
    }

    /**
     * Returns the virtualized service URL for swapping
     */
    fun getVirtualizedServiceURL(): String? {
        return debugSharedPrefs.getString(DebugPrefs.Keys.VIRTUAL_URL_OVERRIDE, null)
    }

    /**
     * When enabling Virtualized Services, you must provide a URL to either remote or local host IP Address
     */
    fun setVirtualizedServicesURL(url: String?) {
        debugSharedPrefs.edit().putString(DebugPrefs.Keys.VIRTUAL_URL_OVERRIDE, url).apply()
    }

    /**
     * Returns the virtualized service port for use when virtualized services are enabled
     */
    fun getVirtualizedServicePort(): Int? {
        return debugSharedPrefs.getString(DebugPrefs.Keys.VIRTUAL_URL_PORT, null)?.toIntOrNull()
    }

    /**
     * When enabling Virtualized Services, you must provide a port for the virtualized services.
     */
    fun setVirtualizedServicesPort(port: Int?) {
        debugSharedPrefs.edit().putString(DebugPrefs.Keys.VIRTUAL_URL_PORT, port?.toString())
                .apply()
    }

    /**
     * Returns a boolean to indicate whether partial virtualized services are enabled or not.
     */
    fun isPartialVirtualizedServicesEnabled(): Boolean {
        return debugSharedPrefs.getBoolean(DebugPrefs.Keys.PARTIAL_VIRTUAL_ENABLED_OVERRIDE, false)
    }

    /**
     * A boolean to indicate whether partial virtualized services are enabled or not.
     */
    fun setPartialVirtualizedServicesEnabled(isEnabled: Boolean) {
        debugSharedPrefs.edit()
                .putBoolean(DebugPrefs.Keys.PARTIAL_VIRTUAL_ENABLED_OVERRIDE, isEnabled).apply()
    }

    /**
     * Returns the names of services to use virtualized services
     */
    fun getPartialVirtualizedServices(): Set<String>? {
        return debugSharedPrefs.getStringSet(DebugPrefs.Keys.PARTIAL_VIRTUAL_OVERRIDE, null)
    }

    /**
     * List of services that will hit virtual services
     */
    fun setPartialVirtualizedServices(services: Set<String>?) {
        debugSharedPrefs.edit().putStringSet(DebugPrefs.Keys.PARTIAL_VIRTUAL_OVERRIDE, services)
                .apply()
    }

    /**
     * Returns whether all target data is loaded from local default json if true. This is useful
     * for mocking target calls when developing and testing the home and booking screen
     */
    fun getLoadLocalTargetDefaultDataEnabled(): Boolean =
            debugSharedPrefs.getBoolean(DebugPrefs.Keys.LOAD_LOCAL_TARGET_DEFAULT_DATA, false)

    /**
     * Set target data to be loaded from local default json or from respective APIs
     */
    fun setLoadLocalTargetDefaultDataEnabled(enabled: Boolean) {
        debugSharedPrefs.edit {
            putBoolean(DebugPrefs.Keys.LOAD_LOCAL_TARGET_DEFAULT_DATA, enabled)
        }
    }

    /**
     * Returns whether to include the uxl-mgp header for DTT calls, this gives us flexibility for
     * this once required header
     */
    fun shouldIncludeUXLMGPHeaderForDTT(): Boolean =
            debugSharedPrefs.getBoolean(DebugPrefs.Keys.SEND_UXL_MGP_DTT_HEADER, false)

    /**
     * Enables header uxl-mgp = true to be sent for DTT calls, this was previously required for
     * lower environment DTT LAR calls
     */
    fun setUXLMGPDTTHeaderIsEnabled(enabled: Boolean) {
        debugSharedPrefs.edit {
            putBoolean(DebugPrefs.Keys.SEND_UXL_MGP_DTT_HEADER, enabled)
        }
    }

    /**
     * Returns whether the Quick Tracking SDK monitor is enabled.
     */
    fun isQtMonitorEnabled(): Boolean =
            debugSharedPrefs.getBoolean(DebugPrefs.Keys.IS_QT_MONITOR_ENABLED, false)

    /**
     * Enable or disable the Quick Tracking SDK monitor from the Debug Menu.
     */
    fun setQtMonitorEnabled(enabled: Boolean) {
        debugSharedPrefs.edit {
            putBoolean(DebugPrefs.Keys.IS_QT_MONITOR_ENABLED, enabled)
        }
    }

    /**
     * Get a map of all website overrides that have been set up. The key will be the original url
     * with any parameters (ex. [ p1]) and the value will be the override url with any parameters.
     */
    fun getWebsiteOverrides(): Map<String, String> {
        if (!isDebugActivityEnabled()) {
            // only support overrides when the debug menu is enabled
            return emptyMap()
        }
        return websiteOverridesBuilder.getWebsiteOverrides()
    }

    /**
     * Get the override url that can be used to navigate or null if no matching override is found or
     * the debug menu is disabled.
     */
    fun getWebsiteOverride(url: String): String? =
            if (!isDebugActivityEnabled()) {
                null
            } else {
                websiteOverridesBuilder.getWebsiteOverride(url)
            }

    /**
     * Get full details of any existing website override for the provided [url]. If a matching
     * override is found, this will return a [Triple] where the first value is the actual override
     * url that can be used to navigate, the second value is the original url with any parameter
     * values (ex. [ p1]), and the third value is the override url with any parameter values. This
     * will return null if no matching override is found or if the debug menu is disabled.
     */
    fun getWebsiteOverrideDetails(url: String): Triple<String, String, String>? =
            websiteOverridesBuilder.getWebsiteOverrideDetails(url)

    /**
     * Create or update a website override.
     * @param initialOriginalUrl If an existing override is being updated, this is the original url
     * before the updates were made. This is used to find and update the existing override.
     * @param originalUrl The url an override is being set up for.
     * @param overrideUrl The url that should override the [originalUrl]
     */
    fun createWebsiteOverride(
            initialOriginalUrl: String?,
            originalUrl: String,
            overrideUrl: String
    ) {
        websiteOverridesBuilder.createWebsiteOverride(initialOriginalUrl, originalUrl, overrideUrl)
    }

    /**
     * Delete a website override.
     * @param originalUrl The url you no longer want to override
     */
    fun deleteWebsiteOverride(originalUrl: String) {
        websiteOverridesBuilder.deleteWebsiteOverride(originalUrl)
    }

    /**
     * Apply any existing overrides to the provided [ConfigModel] and then return the modified
     * [ConfigModel]. This can be called whenever the model is built to update it with previously
     * set overrides before the model is persisted again. Storing the overrides in shared prefs
     * separately from the model ensures that the overrides will persist even after an app
     * update/model DB migration.
     */
    suspend fun applyExistingConfigModelOverrides(
            existingModel: ConfigModel
    ): ConfigModel = withContext(Dispatchers.IO) {
        return@withContext if (isDebugActivityEnabled()) {
            configOverridesBuilder.applyExistingOverrides(existingModel) ?: existingModel
        } else {
            existingModel
        }
    }

    /**
     * Apply any new or modified overrides to the provided [ConfigModel] and then persist the model
     * in the Room model DB.
     * @param existingModel the [ConfigModel] to update with the provided [overrides].
     * @param overrides the Map of overrides to apply to the provided [ConfigModel]. The Key is the
     * key mapping to the element that the override should be applied to, and the value is the
     * override value to apply.
     * @return true if [ConfigModel] was updated
     */
    suspend fun updateConfigOverrides(
            existingModel: ConfigModel?,
            overrides: Map<String, Any?>
    ): Boolean = withContext(Dispatchers.IO) {
        if (isDebugActivityEnabled()) {
            val configModel: ConfigModel = existingModel
                    ?: configDao.config()
                    ?: return@withContext false

            return@withContext configOverridesBuilder.updateOverride(configModel, overrides)
                    ?.let { updatedConfigModel ->
                        configDao.update(updatedConfigModel) > 0
                    } ?: run { false }
        } else {
            return@withContext false
        }
    }

    /**
     * Clear all existing [ConfigModel] overrides and then persist the model in the Room model DB.
     * @return true if [ConfigModel] was updated
     */
    /**
     * Clear all existing [ConfigModel] overrides and then persist the model in the Room model DB.
     * @return true if [ConfigModel] was updated
     */
    suspend fun clearConfigOverrides(existingModel: ConfigModel?): Boolean =
            withContext(Dispatchers.IO) {
                val configModel: ConfigModel = existingModel
                        ?: configDao.config()
                        ?: return@withContext false

                return@withContext configOverridesBuilder.clearOverrides(configModel)
                        ?.let { updatedConfigModel ->
                            configDao.update(updatedConfigModel) > 0
                        } ?: run { false }
            }

    /**
     * Get the model map from the provided [ConfigModel] for the specified [configKeyMapping].
     * @param existingModel the [ConfigModel] to iterate over to get the model map
     * @param configKeyMapping the period separated list of map keys to traverse. The last key in
     * this String is the model Map that will be returned.
     */
    suspend fun getConfigModelMap(
            existingModel: ConfigModel,
            configKeyMapping: String?
    ): MutableMap<String, Any?> = withContext(Dispatchers.IO) {
        return@withContext configOverridesBuilder.getConfigModelMap(existingModel, configKeyMapping)
    }

    /**
     * Helper method for checking the enabled state of DebugActivity. Android can provide three
     * general states for this:
     *
     * - DEFAULT = The default state set in the Manifest is used. We can check our boolean resource to determine this value.
     * - ENABLED = DebugActivity is enabled. This will allow the Activity to launch and its intent-filters to be exposed.
     * - DISABLED = There are various disabled states, but all of them mean DebugActivity is disabled.
     */
    fun isDebugActivityEnabled(): Boolean {
        val debugActivityState = context.packageManager.getComponentEnabledSetting(
                ComponentName(context, DebugActivity::class.java)
        )
        return if (debugActivityState == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT) {
            context.resources.getBoolean(R.bool.debug_menu_enabled_default)
        } else {
            debugActivityState == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        }
    }

    /**
     * Enables network monitoring for debugging purposes.
     */
    var isDeviceMonitoringEnabled: Boolean
        get() = debugSharedPrefs.getBoolean(DebugPrefs.Keys.IS_ON_DEVICE_MONITORING_ENABLED, false)
        set(value) = debugSharedPrefs.edit()
                .putBoolean(DebugPrefs.Keys.IS_ON_DEVICE_MONITORING_ENABLED, value).apply()

    /**
     * Disables caching enforced by ModelCachePolicy, allowing for easier network call testing.
     */
    var isModelCachingDisabled: Boolean
        get() = debugSharedPrefs.getBoolean(DebugPrefs.Keys.IS_MODEL_CACHING_DISABLED, false)
        set(value) = debugSharedPrefs.edit()
                .putBoolean(DebugPrefs.Keys.IS_MODEL_CACHING_DISABLED, value).apply()

    suspend fun clearRoomDBTable(roomDBTable: RoomDBTable, fields: Map<String, String>) =
            withContext(Dispatchers.IO) {
                clearRoomDBTableRepository.clearRoomDBTable(
                        roomDBTable = roomDBTable,
                        fields = fields
                )
            }
}
