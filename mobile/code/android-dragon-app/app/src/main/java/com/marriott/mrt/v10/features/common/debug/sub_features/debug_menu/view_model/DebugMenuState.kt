package com.marriott.mrt.v10.features.common.debug.sub_features.debug_menu.view_model

import com.marriott.mrt.BuildConfig
import com.marriott.mrt.v10.core.config.DEFAULT_CMS_SLUG
import com.marriott.mrt.v10.core.config.EndpointConstants

/**
 * @param showUXLCIOption enables the "ci", "ci-experimental", and "experimental" path params for UXL calls
 * @param uxlCIEnabled whether or not the toggle for adding "ci" path param is enabled
 * @param uxlCIExperimentalEnabled whether or not the toggle for adding "ci-experimental" path param is enabled
 * @param uxlExperimentalEnabled whether or not the toggle for adding "experimental" path param is enabled
 */
data class DebugMenuState(
        val appVersion: String = "",
        val device: String = "",
        val androidOS: String = "",
        val dsapClusterCode: String? = null,
        val dsapClusterCodeDescription: String = "None",
        val loggingURLDescription: String = "",
        val imageSourceIndicatorEnabled: Boolean = false,
        val showUXLForceSafelistingOption: Boolean = !BuildConfig.IS_PROD,
        val showUXLCIOption: Boolean = !BuildConfig.IS_PROD,
        val uxlForceSafelistingEnabled: Boolean = false,
        val uxlOptionalEnvPath: String? = null,
        val tokenExpirationDetails: String? = null,
        val bearerToken: String? = null,
        val refreshToken: String? = null,
        val deviceID: String = "",
        val customerId: String = "",
        val generatedDeviceID: String = "",
        val guestServiceID: String? = null,
        val isLoadLocalTargetDefaultDataEnabled: Boolean = false,
        val isDebugMenuEnabled: Boolean = true,
        val isQtMonitorEnabled: Boolean = false,
        val isEnableDTTUXLMGPHeader: Boolean = false,
        val isAnalyticsBatchingEnabled: Boolean = true,
        val showDeviceNetworkMonitoringOption: Boolean = !BuildConfig.IS_GOLD_BUILD,
        val isDeviceNetworkMonitoringEnabled: Boolean = false,
        val isModelCachingDisabled: Boolean = false,
        val showCmsOptions: Boolean = !BuildConfig.IS_PROD,
        val cmsHostDescription: String = "",
        val cmsSlug: String = DEFAULT_CMS_SLUG,
) {
    val uxlNoTestEnvironmentEnabled: Boolean = uxlOptionalEnvPath == null
    val uxlCIEnabled: Boolean =
            uxlOptionalEnvPath == EndpointConstants.GQL.GQL_CI
    val uxlCIExperimentalEnabled: Boolean =
            uxlOptionalEnvPath == EndpointConstants.GQL.GQL_CI_EXPERIMENTAL
    val uxlExperimentalEnabled: Boolean =
            uxlOptionalEnvPath == EndpointConstants.GQL.GQL_EXPERIMENTAL
}
