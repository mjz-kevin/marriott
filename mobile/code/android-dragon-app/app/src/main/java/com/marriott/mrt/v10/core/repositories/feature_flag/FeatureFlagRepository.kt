package com.marriott.mrt.v10.core.repositories.feature_flag

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.daos.feature_flag.FeatureFlagDao
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_ON
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_RECIPE_C
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagModelUpdate
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FlagRemoteSource
import com.marriott.mrt.v10.core.persistence.models.populateDefaultModelData
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyNoCache
import com.marriott.mrt.v10.core.repositories.cachePolicyNoExpire
import com.marriott.mrt.v10.core.repositories.cachePolicyThirtyMinutes
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.repositories.observeList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository that provides feature flag data for the app.
 */
@Singleton
class FeatureFlagRepository @Inject constructor(
        private val featureFlagDao: FeatureFlagDao,
        private val featureFlagBuilder: FeatureFlagBuilder,
        private val mrtModelStateManager: MRTModelStateManager,
        private val debugRepository: DebugRepository,
        private val authManager: AuthManager
) {
    private val tag by lazy { FeatureFlagRepository::class.java.simpleName }

    private val featureFlagModelState by lazy {
        mrtModelStateManager.mrtModelStateList(
                sort = { it },
                model = {
                    featureFlagDao.featureFlagsFlow(
                            FeatureFlagEntry.entries.map { it.flagName }
                    )
                },
                modelBuilder = { featureFlagBuilder.build(it) },
                persist = { featureFlags ->
                    // delete any old feature flags we no longer support
                    featureFlagDao.deleteUnsupportedFeatureFlags(
                            FeatureFlagEntry.entries.map { it.flagName }
                    )
                    // insert built feature flags
                    featureFlagDao.insert(featureFlags)
                },
                cacheKey = "Feature-Flags"
        )
    }

    private val isAllDTTEnableFlow = featureFlag(FeatureFlagEntry.MRT_ENABLE_ALL_DTT_FEATURE).map {
        it.isFlagEnabled(FLAG_ON)
    }

    /**
     * Method to determine whether or not a Feature Flag is currently enabled.
     *
     * @param featureFlagEntry The feature flag to check
     * @param enabledValue Optional parameter to specify what value indicates this flag is enabled.
     * This can be customized to check for an A/B recipe value if needed.
     */
    suspend fun isFlagEnabled(
            featureFlagEntry: FeatureFlagEntry,
            enabledValue: String = FLAG_ON
    ): Boolean = isFlagEnabledFlow(featureFlagEntry, enabledValue).first()

    /**
     * Method to determine whether or not a Feature Flag is currently enabled, and to be able to
     * collect on that flag state. This should be used in cases where we want to be aware if the
     * flag state is refreshed while the app is running.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    suspend fun isFlagEnabledFlow(
            featureFlagEntry: FeatureFlagEntry,
            enabledValue: String = FLAG_ON
    ): Flow<Boolean> {
        return checkDttOverrides(featureFlagEntry) ?: featureFlag(featureFlagEntry).flatMapLatest { featureFlag ->
            flow {
                val isEnabled: Boolean = featureFlag.isFlagEnabled(enabledValue)
                leaveFlagBreadcrumbMessage(
                        flagName = featureFlag.flagName,
                        enabled = isEnabled.toString(),
                        source = featureFlag.remoteSource.name
                )
                emit(isEnabled)
            }
        }
    }

    private suspend fun checkDttOverrides(featureFlagEntry: FeatureFlagEntry) =
        when {
            featureFlagEntry == FeatureFlagEntry.MRT_ENABLE_ALL_DTT_FEATURE -> isAllDTTEnableFlow
            featureFlagEntry.isDTT && isAllDTTEnable() ->
                flowOf(featureFlagEntry.flagName != FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED.flagName)

            else -> null
        }

    private suspend fun isAllDTTEnable() = isAllDTTEnableFlow.first()

    private suspend fun checkAbDttOverrides(featureFlagEntry: FeatureFlagEntry) =
        when {
            featureFlagEntry.flagName == FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED.flagName &&
                isAllDTTEnable() -> FLAG_RECIPE_C

            else -> null
        }

    /**
     * Method to determine which A/B feature flag recipe is enabled and to call the provided function for that recipe.
     *
     * @param featureFlagEntry The feature flag to check
     * @param flagRecipes The map of A/B values to check and the function to trigger if that value
     * is enabled
     * @param defaultToFirst If none of the provided A/B recipes are found to be enabled, this will
     * call the first recipe's function (true by default)
     */
    @SuppressWarnings("ReturnCount")
    suspend fun <T> isABFlagEnabled(
        featureFlagEntry: FeatureFlagEntry,
        flagRecipes: Map<String, suspend () -> T?>,
        defaultToFirst: Boolean = true
    ): T? {
        checkAbDttOverrides(featureFlagEntry)?.run {
            return flagRecipes[this]?.invoke()
        }
        val featureFlag = featureFlag(featureFlagEntry).first()
        flagRecipes.forEach {
            if (featureFlag.isFlagEnabled(it.key)) {
                leaveFlagBreadcrumbMessage(
                    flagName = featureFlag.flagName,
                    enabled = "true (${it.key})",
                    source = featureFlag.remoteSource.name
                )
                return it.value.invoke()
            }
        }

        // no match found - default to first
        return if (defaultToFirst) {
            val firstFlagRecipe = flagRecipes.toList().first()
            leaveFlagBreadcrumbMessage(
                flagName = featureFlag.flagName,
                enabled = "true (${firstFlagRecipe.first} - defaultToFirst)",
                source = featureFlag.remoteSource.name
            )
            firstFlagRecipe.second.invoke()
        } else {
            leaveFlagBreadcrumbMessage(
                flagName = featureFlag.flagName,
                enabled = "false (${
                    featureFlag.flagValue.getOrDefault(featureFlagEntry.defaultValue)
                })",
                source = featureFlag.remoteSource.name
            )
            null
        }
    }

    /**
     * Method returns the state of the [FeatureFlagEntry] saved in cache. If there is no state saved
     * then it returns given default value of [FeatureFlagEntry].
     */
    fun getFeatureFlagState(flagEntry: FeatureFlagEntry, enabledValue: String = FLAG_ON): Boolean {
        val featureFlagModel: FeatureFlagModel? = featureFlagDao.featureFlag(flagEntry.flagName)
        leaveFlagBreadcrumbMessage(
                flagName = flagEntry.flagName,
                enabled = featureFlagModel?.isFlagEnabled(enabledValue)?.toString()
                        .getOrDefault((flagEntry.defaultValue == enabledValue).toString()),
                source = featureFlagModel?.remoteSource?.name
                        .getOrDefault(FlagRemoteSource.None.name)
        )
        return featureFlagModel?.isFlagEnabled(enabledValue)
                ?: (flagEntry.defaultValue == enabledValue)
    }

    /**
     * Call to refresh all feature flags and check for Success/Error. This enforces a refresh limit
     * of thirty minutes and should be called on app launch and resume.
     */
    suspend fun refreshAllFeatureFlags(): LoadingState<List<FeatureFlagModel>> {
        val result = featureFlagModelState.observeList(
                cachePolicyThirtyMinutes,
                cachePolicyNoExpire,
                FeatureFlagEntry.entries.size
        ).first { it is LoadingState.Success || it is LoadingState.Error }
        updateBasicTokenAfterRefresh(force = false)
        return result
    }

    /**
     * Call to update a feature flag locally. This can be used when modifying a flag's local value
     *
     * @return the number of feature flags that were updated
     */
    suspend fun updateFeatureFlag(featureFlagModelUpdate: FeatureFlagModelUpdate): Int =
            featureFlagDao.updateFeatureFlagModel(featureFlagModelUpdate)

    /**
     * Method inserts a new flag or updates the existing flag with [FeatureFlagModel.localValue]
     * passed as a parameter. This method is useful when we need to set the flag before the app
     * launch.
     */
    suspend fun insertOrUpdateFeatureFlag(flagName: String, localValue: String?): Int =
            withContext(Dispatchers.IO) {
                featureFlagDao.featureFlag(flagName)?.let {
                    featureFlagDao.updateFeatureFlagModel(
                            FeatureFlagModelUpdate(flagName = flagName, localValue = localValue)
                    )
                } ?: run {
                    val model = FeatureFlagModel(
                            flagName = flagName,
                            remoteSource = FlagRemoteSource.None,
                            flagBoolean = null,
                            flagValue = null,
                            remoteRawValue = null,
                            localValue = localValue
                    )
                    populateDefaultModelData(model)
                    if (featureFlagDao.insertAndReturnId(model) > -1) 1 else 0
                }
            }

    /**
     * FOR DEBUG MENU ONLY.
     * Call to force an immediate refresh of feature flag data. To avoid
     * hitting the backend unnecessarily in production, this should only be used in the debug menu
     * to give the team a way to force an immediate refresh of feature flag data when
     * developing/testing functionality. If the debug menu is disabled, this won't do anything and
     * will return an error state.
     */
    suspend fun forceRefreshAllFeatureFlags(): LoadingState<List<FeatureFlagModel>> {
        return if (debugRepository.isDebugActivityEnabled()) {
            val result = featureFlagModelState.observeList(
                cachePolicyNoCache,
                cachePolicyNoCache,
                FeatureFlagEntry.entries.size
            ).first { it is LoadingState.Success || it is LoadingState.Error }
            updateBasicTokenAfterRefresh(force = true)
            result
        } else {
            // debug menu is disabled - log warning and return error state
            TLogger.w(
                tag,
                "FeatureFlagRepository.forceRefreshAllFeatureFlags() should only be used by the Debug Menu."
            )
            LoadingState.Error(
                error = ApiError(
                    "Force refresh of feature flags is only supported by the Debug Menu"
                )
            )
        }
    }

    /**
     * FOR DEBUG MENU ONLY.
     * Observe multiple feature flags at once to populate the Debug Menu's
     * Feature Flag list. This will always return a value for the flags. If no cached or local flag
     * values are available, this will provide the default values defined with the flags.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun featureFlags(featureFlagEntries: List<FeatureFlagEntry>): Flow<List<FeatureFlagModel>> =
            if (debugRepository.isDebugActivityEnabled()) {
                featureFlagDao.featureFlagsFlow(featureFlagEntries.map { it.flagName })
                        .distinctUntilChanged()
                        .flatMapLatest { featureFlags ->
                            flow {
                                emit(
                                        featureFlagEntries.map { featureFlagEntry ->
                                            featureFlags.find { featureFlag ->
                                                // only use flag if it has a value, else fall back to default
                                                featureFlag.flagName == featureFlagEntry.flagName &&
                                                        (
                                                            featureFlag.flagValue != null ||
                                                                featureFlag.localValue != null
                                                        )
                                            } ?: getDefaultFeatureFlagModel(featureFlagEntry)
                                        }
                                )
                            }
                        }
            } else {
                // debug menu is disabled - log warning and return empty list
                TLogger.w(
                        tag,
                        "FeatureFlagRepository.featureFlags() should only be used by the Debug Menu."
                )
                flow { emit(emptyList()) }
            }

    /**
     * Observe the specified feature flag. This will always return a value for the flag. If no cached
     * or local flag value is available, this will provide the default value defined with the flag.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun featureFlag(featureFlagEntry: FeatureFlagEntry): Flow<FeatureFlagModel> =
            featureFlagDao.featureFlagFlow(featureFlagEntry.flagName).distinctUntilChanged()
                    .flatMapLatest { featureFlag ->
                        flow {
                            when {
                                featureFlag == null || (
                                    featureFlag.flagValue == null &&
                                        featureFlag.localValue == null
                                ) ->
                                    emit(getDefaultFeatureFlagModel(featureFlagEntry))

                                else -> emit(featureFlag)
                            }
                        }
                    }

    /**
     * Method to reads the organic feature flag model from cache. We should not
     * use this method to read the feature flag state. This method returns the
     * Model if exist in the cache otherwise it returns NULL.
     */
    suspend fun getFeatureFlagModel(featureFlagEntry: FeatureFlagEntry): FeatureFlagModel? {
        return try {
            featureFlagDao.featureFlagFlow(featureFlagEntry.flagName).first()
        } catch (e: Exception) {
            TLogger.w("FeatureFlagRepository", "Model not found ${featureFlagEntry.flagName}")
            null
        }
    }

    /**
     * Create a default [FeatureFlagModel] for the given [FeatureFlagEntry] using its flagName and
     * defaultValue.
     */
    private fun getDefaultFeatureFlagModel(featureFlagEntry: FeatureFlagEntry) =
            FeatureFlagModel(
                    flagName = featureFlagEntry.flagName,
                    flagBoolean = null,
                    flagValue = null,
                    localValue = featureFlagEntry.defaultValue,
                    remoteSource = FlagRemoteSource.None,
                    remoteRawValue = null
            )

    private suspend fun updateBasicTokenAfterRefresh(force: Boolean) {
        authManager.updateBasicToken(
                isFlagEnabled(FeatureFlagEntry.MRT_CN_CLIENT_ID_ENABLED),
                force = force
        )
    }

    /**
     * Leave a crash reporter breadcrumb with the provided flag details.
     */
    private fun leaveFlagBreadcrumbMessage(flagName: String, enabled: String, source: String) {
        CrashReporter.leaveBreadcrumbMessage(
                "FlagName: $flagName | Enabled: $enabled | Source: $source"
        )
    }
}
