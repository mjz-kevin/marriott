package com.marriott.mrt.v10.core.networking

import com.marriott.mrt.v10.core.config.CmsEnvironment
import com.marriott.mrt.v10.core.config.DEFAULT_CMS_SLUG
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.util.DeviceUtils
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Resolves the CMS GraphQL host and slug used by the app.
 *
 * Production (and gold) builds always use the compile-time PROD host and [DEFAULT_CMS_SLUG].
 * Debug SharedPreferences overrides are ignored unless this is a non-prod build with the Debug Menu
 * enabled, so third-party tools cannot tamper with slug or host in release traffic.
 */
@Singleton
class CmsConfigResolver @Inject constructor(
    private val debugRepository: DebugRepository,
) {
    fun endpoint(): String = selectedEnvironment().endpoint

    fun slug(): String {
        if (!canApplyDebugOverrides()) {
            return DEFAULT_CMS_SLUG
        }
        val override = debugRepository.getCmsSlugOverride()?.trim()
        return if (override != null && CmsEnvironment.isValidSlug(override)) {
            override
        } else {
            DEFAULT_CMS_SLUG
        }
    }

    fun selectedEnvironment(): CmsEnvironment = when {
        DeviceUtils.BonvoyBuildConfig.isProd() -> CmsEnvironment.PROD
        !canApplyDebugOverrides() -> CmsEnvironment.TEST
        else -> CmsEnvironment.fromEndpoint(debugRepository.getCmsHostOverride()) ?: CmsEnvironment.TEST
    }

    private fun canApplyDebugOverrides(): Boolean =
        !DeviceUtils.BonvoyBuildConfig.isProd() && !DeviceUtils.BonvoyBuildConfig.isGoldBuild() && debugRepository.isDebugActivityEnabled()
}
