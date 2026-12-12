package com.marriott.mrt.v10.core.repositories.config

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.util.DefaultImageSourceUrlHolder
import com.marriott.mrt.v10.core.persistence.daos.config.ConfigDao
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyNoCache
import com.marriott.mrt.v10.core.repositories.cachePolicyNoExpire
import com.marriott.mrt.v10.core.repositories.cachePolicyThirtyMinutes
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository that provides config data for the app. This supports functionality such as forced
 * updates, soft updates, notifications, etc. and also provides core data like base URLs,
 * welcome messages, etc.
 */
@Singleton
class ConfigRepository @Inject constructor(
        private val configDao: ConfigDao,
        private val configBuilder: ConfigBuilder,
        private val mrtModelStateManager: MRTModelStateManager,
        private val debugRepository: DebugRepository
) {

    /**
     * Observe config data. This should always return a value, so [LoadingState] is not exposed. If
     * the API fails and we don't have cached config data, the builder will fall back to use the
     * local files that ship with the app.
     */
    fun config(): Flow<ConfigModel> = mrtModelStateManager.mrtModelState(
            model = configDao::configFlow,
            modelBuilder = configBuilder::build,
            persist = configDao::insert,
            cacheKey = "ConfigModel"
    ).observe(cachePolicyNoExpire, cachePolicyNoExpire).flatMapLatest {
        flow {
            if (it is LoadingState.Success) {
                updateDefaultImageSourceUrl(it.value)
                emit(it.value)
            } else {
                TLogger.w("ConfigRepository", "Config data was unavailable! This should never happen.")
            }
        }
    }

    /**
     * Get the last known [ConfigModel]. While unlikely, this can be null if no config data has
     * ever been fetched/built using the standard refreshConfig() and config() methods. This should
     * ONLY be used in scenarios where we know we only want the last known value (like splash screen
     * timeout).
     */
    suspend fun lastKnownConfig(): ConfigModel? = withContext(Dispatchers.IO) { configDao.config() }

    /**
     * Call to refresh config data. No LoadingState is provided here because ConfigBuilder will
     * always return a successful ConfigModel. A refresh limit of thirty minutes is enforced so this
     * can always be called on resume.
     */
    suspend fun refreshConfig(): ConfigModel? {
        return mrtModelStateManager.mrtModelState(
                model = configDao::configFlow,
                modelBuilder = configBuilder::build,
                persist = configDao::insert,
                cacheKey = "ConfigModel"
        ).observe(cachePolicyThirtyMinutes, cachePolicyNoExpire)
                .firstOrNull { it is LoadingState.Success }?.value()
    }

    /**
     * FOR DEBUG MENU ONLY. Call to force an immediate refresh of config data. To avoid hitting the
     * backend unnecessarily in production, this should only be used in the debug menu to give
     * the team a way to force an immediate refresh of config data when developing/testing
     * functionality. If the debug menu is disabled, this won't do anything and will return null.
     */
    suspend fun forceRefreshConfig(): ConfigModel? =
            if (debugRepository.isDebugActivityEnabled()) {
                mrtModelStateManager.mrtModelState(
                        model = configDao::configFlow,
                        modelBuilder = configBuilder::build,
                        persist = configDao::insert,
                        cacheKey = "ConfigModel"
                ).observe(cachePolicyNoCache, cachePolicyNoCache)
                        .firstOrNull { it is LoadingState.Success }?.value()
            } else {
                null
            }

    /**
     * Call to update the Config model after the user has been shown the soft update message.
     * This will set the lastShownSoftUpdateVersion to the version required by the message so we
     * know not to show the soft update again.
     */
    suspend fun updateLastShownSoftUpdateVersion() {
        withContext(Dispatchers.IO) {
            configDao.config()?.apply {
                lastShownSoftUpdateVersion = softUpdate?.minAppVersion
                configDao.update(this)
            }
        }
    }

    /**
     * Call to update the Config model after the user has been shown the notification message.
     * This will update the lastShownNotificationVersion and lastShownNotificationMessage so we
     * know not to show the notification again.
     */
    suspend fun updateLastShownNotification() {
        withContext(Dispatchers.IO) {
            configDao.config()?.apply {
                lastShownNotificationVersion = notification?.messageVersion
                configDao.update(this)
            }
        }
    }

    /** Persisted dynamic DSAP/GQL host override; used by network interceptors. */
    suspend fun getDynamicHostUrl(): String? = configDao.getDynamicHostUrl()

    private fun updateDefaultImageSourceUrl(config: ConfigModel) {
        DefaultImageSourceUrlHolder.update(
                config.mobileNativeAppLinks[DefaultImageSourceUrlHolder.KEY_DEFAULT_IMAGE_SOURCE_URL]
        )
    }
}
