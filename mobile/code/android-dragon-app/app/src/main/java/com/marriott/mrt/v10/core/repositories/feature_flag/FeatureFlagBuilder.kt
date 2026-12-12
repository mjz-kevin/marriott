package com.marriott.mrt.v10.core.repositories.feature_flag

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.RetrofitEndpoint
import com.marriott.mrt.core.extensions.toBooleanStrictOrNullIgnoreCase
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys
import com.marriott.mrt.core.network.services.config.ConfigService
import com.marriott.mrt.core.target.FeatureFlagTargetRequest
import com.marriott.mrt.core.util.AdobeUtils
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import com.marriott.mrt.v10.core.networking.dem.AdobeTargetEdgeBridge
import com.marriott.mrt.v10.core.networking.executeModelProviderRequest
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants.ApplicationStatePrefs
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FlagRemoteSource
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.DeviceUtils.Versions
import com.marriott.mrt.v10.core.util.KeyFlagUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Named
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

private const val ADOBE_TARGET_BATCH_LIMIT = 50
private const val FEATURE_FLAG_VALUE_TARGET = "target"

/**
 * Builder class responsible for fetching all feature flag data and building FeatureFlagModel's.
 */
class FeatureFlagBuilder @Inject constructor(
        @ApplicationContext private val context: Context,
        private val adobeTargetEdgeBridge: AdobeTargetEdgeBridge,
        @Named(ApplicationStatePrefs.NAME) private val applicationStatePrefs: SharedPreferences,
        private val keyFlagUtils: KeyFlagUtils,
        @Named(NetworkEndpointModule.DSAPCONFIG_ENDPOINT) val endpoint: RetrofitEndpoint
) {

    /**
     * Builds all feature flags from the feature flag Artifactory endpoint and Adobe Target.
     */
    suspend fun build(
            existingModels: List<FeatureFlagModel>?
    ): Either<List<FeatureFlagModel>, ApiError> = withContext(Dispatchers.IO) {
        // fetch feature flags from Artifactory
        when (val featureFlagResponse = callFeatureFlagAPI(existingModels)) {
            is Either.Success -> {
                featureFlagResponse.value.let {
                    // store lastModified value for future requests
                    if (it.isSuccessful) {
                        val lastModified = it.headers()[HeaderKeys.LAST_MODIFIED]
                        applicationStatePrefs.edit {
                            putString(
                                    ApplicationStatePrefs.Keys.versionedKeyArtifactoryLastModified(),
                                    lastModified
                            )
                        }
                        parseResponse(it, existingModels)
                    } else if (!existingModels.isNullOrEmpty()) {
                        // artifactory called failed, likely due to a 304 Not-Modified response
                        // if we have cached models, use those to check Target for flag updates
                        parseResponse(it, existingModels)
                    } else {
                        Either.Failure(ApiError("Failed to fetch feature flags: ${it.code()}"))
                    }
                }
            }

            is Either.Failure -> {
                if (!existingModels.isNullOrEmpty()) {
                    // artifactory called failed - if we have cached models, use those to check
                    // Target for flag updates
                    parseResponse(null, existingModels)
                } else {
                    Either.Failure(ApiError("Failed to fetch feature flags"))
                }
            }

            null -> {
                Either.Failure(
                        ApiError(
                                "Failed to fetch feature flags. Device is not connected to the network."
                        )
                )
            }
        }
    }

    private suspend fun parseResponse(
            featureFlagResponse: Response<HashMap<String, Any>>?,
            existingModels: List<FeatureFlagModel>?
    ): Either.Success<MutableList<FeatureFlagModel>> {
        val featureFlags = mutableListOf<FeatureFlagModel>()
        val requestedAdobeTargetFlags = mutableListOf<FeatureFlagEntry>()
        for (entry in FeatureFlagEntry.entries) {
            // If the artifactory response is successful, get the flag values from the response.
            // If the artifactory response failed or is a 304 (not modified), get the flag
            // values from the existing models. This allows us to still check for updates to
            // Adobe Target and version-specific flags.
            val featureFlagObject = if (featureFlagResponse?.isSuccessful == true) {
                keyFlagUtils.getValue<Any?>(entry.flagName, featureFlagResponse.body())
            } else {
                existingModels?.find { it.flagName == entry.flagName }?.remoteRawValue
            }

            when {
                (featureFlagObject as? String).isAdobeTargetSource() -> {
                    requestedAdobeTargetFlags.add(entry)
                }

                (featureFlagObject as? String).isVersionString() -> {
                    featureFlags.add(
                            buildFFModelForVersion(
                                    featureFlagObject as String,
                                    entry,
                                    existingModels
                            )
                    )
                }

                (featureFlagObject as? List<Map<String, Any?>>) != null -> {
                    featureFlags.add(
                            buildModelForRulesFlag(entry, featureFlagObject, existingModels)
                    )
                }

                featureFlagObject?.toString()?.isNotEmpty() == true -> {
                    featureFlags.add(
                            buildModelForFFState(entry, featureFlagObject, existingModels)
                    )
                }

                else -> {
                    // nothing found in Artifactory - use default value
                    featureFlags.add(
                            buildModelFromDefault(entry, existingModels)
                    )
                }
            }
        }

        // fetch flags from Adobe Target if Artifactory returned 'target' as the value
        if (requestedAdobeTargetFlags.isNotEmpty()) {
            val flagVal = AdobeUtils.shouldCallEdge()
            val adobeTargetFlags = if (flagVal) {
                getFeaturesFlagsFromEdgeBridge(existingModels, requestedAdobeTargetFlags)
            } else {
                fetchAdobeTargetFeatureFlags(
                        existingModels,
                        requestedAdobeTargetFlags
                )
            }
            featureFlags.addAll(adobeTargetFlags)
        }

        return Either.Success(featureFlags)
    }

    private fun buildModelFromDefault(
            entry: FeatureFlagEntry,
            existingModels: List<FeatureFlagModel>?
    ) =
            buildFeatureFlagModel(
                    flagName = entry.flagName,
                    flagBoolean = entry.defaultValue.toBooleanStrictOrNullIgnoreCase(),
                    flagValue = entry.defaultValue,
                    localValue = existingModels?.find {
                        it.flagName == entry.flagName
                    }?.localValue,
                    remoteSource = if (entry.dark) FlagRemoteSource.Dark else FlagRemoteSource.None,
                    remoteRawValue = null,
                    defaultValue = entry.defaultValue
            )

    private fun buildModelForFFState(
            entry: FeatureFlagEntry,
            featureFlagObject: Any,
            existingModels: List<FeatureFlagModel>?
    ) =
            buildFeatureFlagModel(
                    flagName = entry.flagName,
                    flagBoolean = featureFlagObject.toString().toBooleanStrictOrNullIgnoreCase(),
                    flagValue = featureFlagObject.toString(),
                    localValue = existingModels?.find {
                        it.flagName == entry.flagName
                    }?.localValue,
                    remoteSource = if (entry.dark) FlagRemoteSource.Dark else FlagRemoteSource.Artifactory,
                    remoteRawValue = featureFlagObject.toString(),
                    defaultValue = entry.defaultValue
            )

    private fun buildModelForRulesFlag(
            entry: FeatureFlagEntry,
            featureFlagObject: List<Map<String, Any?>>,
            existingModels: List<FeatureFlagModel>?
    ) =
            buildFeatureFlagModel(
                    flagName = entry.flagName,
                    flagBoolean = null, // rules will be evaluated when read since conditions may change
                    flagValue = featureFlagObject.toString(),
                    localValue = existingModels?.find {
                        it.flagName == entry.flagName
                    }?.localValue,
                    remoteSource = if (entry.dark) FlagRemoteSource.Dark else FlagRemoteSource.Artifactory,
                    remoteRawValue = featureFlagObject.toString(),
                    defaultValue = entry.defaultValue
            )

    private fun buildFFModelForVersion(
            flagVersionValue: String,
            entry: FeatureFlagEntry,
            existingModels: List<FeatureFlagModel>?
    ): FeatureFlagModel {
        //featureFlags.add(
        return buildFeatureFlagModel(
                flagName = entry.flagName,
                flagBoolean = !Versions.isNewerVersion(flagVersionValue),
                flagValue = flagVersionValue,
                localValue = existingModels?.find {
                    it.flagName == entry.flagName
                }?.localValue,
                remoteSource = if (entry.dark) FlagRemoteSource.Dark else FlagRemoteSource.Artifactory,
                remoteRawValue = flagVersionValue,
                defaultValue = entry.defaultValue
        )
    }

    private suspend fun callFeatureFlagAPI(
            existingModels: List<FeatureFlagModel>?
    ): Either<Response<HashMap<String, Any>>, ApiError>? =
            if (DeviceUtils.isDeviceConnected(context)) {
                // only use lastModified value if we have existing models, otherwise
                // we need to get data from the API to build those models
                val ifModifiedSince = applicationStatePrefs.getString(
                        ApplicationStatePrefs.Keys.versionedKeyArtifactoryLastModified(),
                        null
                ).takeIf {
                    existingModels.isNullOrEmpty().not()
                }
                executeModelProviderRequest {
                    endpoint.service<ConfigService>().getAllFeatureFlagsValue(
                        ifModifiedSince = ifModifiedSince
                    )
                }
            } else {
                // return null if no call was attempted due to lack of network
                null
            }

    /**
     * Loops through the list of requestedAdobeTargetFlags to fetch feature flags from Adobe Target
     * in batches
     */
    private suspend fun getFeaturesFlagsFromEdgeBridge(
            existingModels: List<FeatureFlagModel>?,
            requestedAdobeTargetFlags: List<FeatureFlagEntry>
    ): List<FeatureFlagModel> = withContext(Dispatchers.IO) {
        val adobeTargetFlags = mutableMapOf<String, FeatureFlagModel>()
        val data = adobeTargetEdgeBridge.getFeatureFlagsFromTarget(requestedAdobeTargetFlags)

        requestedAdobeTargetFlags.forEach { requestedAdobeTargetFlag ->
            val targetValue = data[requestedAdobeTargetFlag.targetFlagName]
            adobeTargetFlags[requestedAdobeTargetFlag.flagName] = buildFeatureFlagModel(
                    flagName = requestedAdobeTargetFlag.flagName,
                    flagBoolean = targetValue?.toBooleanStrictOrNullIgnoreCase()
                            ?: requestedAdobeTargetFlag.defaultValue.toBooleanStrictOrNullIgnoreCase(),
                    flagValue = targetValue
                            ?: requestedAdobeTargetFlag.defaultValue,
                    localValue = existingModels?.find {
                        it.flagName == requestedAdobeTargetFlag.flagName
                    }?.localValue,
                    remoteSource = if (requestedAdobeTargetFlag.dark) {
                        FlagRemoteSource.Dark
                    } else if (targetValue.isNullOrEmpty()) {
                        FlagRemoteSource.None
                    } else {
                        FlagRemoteSource.Target
                    },
                    remoteRawValue = FEATURE_FLAG_VALUE_TARGET,
                    defaultValue = requestedAdobeTargetFlag.defaultValue
            )
        }
        adobeTargetFlags.values.toList()
    }

    /**
     * Loops through the list of requestedAdobeTargetFlags to fetch feature flags from Adobe Target
     * in batches
     */
    private suspend fun fetchAdobeTargetFeatureFlags(
            existingModels: List<FeatureFlagModel>?,
            requestedAdobeTargetFlags: List<FeatureFlagEntry>
    ): List<FeatureFlagModel> {
        return suspendCoroutine { continuation ->
            val adobeTargetFlags = mutableListOf<FeatureFlagModel>()
            var start = 0
            var end = 0
            do {
                end += ADOBE_TARGET_BATCH_LIMIT
                if (end > requestedAdobeTargetFlags.size) {
                    end = requestedAdobeTargetFlags.size
                }

                AdobeUtils.getTargetContent(
                        requestedAdobeTargetFlags.subList(
                                start,
                                end
                        ).map { requestedAdobeTargetFlag ->
                            FeatureFlagTargetRequest(
                                    requestedAdobeTargetFlag.targetFlagName
                            ) { _, value ->
                                val targetValue = value?.trim()
                                adobeTargetFlags.add(
                                        buildFeatureFlagModel(
                                                flagName = requestedAdobeTargetFlag.flagName,
                                                flagBoolean = targetValue?.toBooleanStrictOrNullIgnoreCase()
                                                        ?: requestedAdobeTargetFlag.defaultValue.toBooleanStrictOrNullIgnoreCase(),
                                                flagValue = targetValue
                                                        ?: requestedAdobeTargetFlag.defaultValue,
                                                localValue = existingModels?.find {
                                                    it.flagName == requestedAdobeTargetFlag.flagName
                                                }?.localValue,
                                                remoteSource = if (requestedAdobeTargetFlag.dark) {
                                                    FlagRemoteSource.Dark
                                                } else if (targetValue.isNullOrEmpty()) {
                                                    FlagRemoteSource.None
                                                } else {
                                                    FlagRemoteSource.Target
                                                },
                                                remoteRawValue = FEATURE_FLAG_VALUE_TARGET,
                                                defaultValue = requestedAdobeTargetFlag.defaultValue
                                        )
                                )

                                if (adobeTargetFlags.size == requestedAdobeTargetFlags.size) {
                                    continuation.resume(adobeTargetFlags)
                                }
                            }
                        }
                )

                start = end
            } while (end < requestedAdobeTargetFlags.size)
        }
    }

    /**
     * @return true if this String equals "target"
     */
    private fun String?.isAdobeTargetSource(): Boolean =
            FEATURE_FLAG_VALUE_TARGET.equals(this?.trim(), true)

    /**
     * @return true if this String is a numeric value with any number of decimals.
     */
    private fun String?.isVersionString(): Boolean =
            this?.trim()?.replace(".", "")?.toIntOrNull() != null

    /**
     * Utility to encapsulate the logic behind building feature flags and handling
     * "dark" flags.
     */
    private fun buildFeatureFlagModel(
            flagName: String,
            flagBoolean: Boolean?,
            flagValue: String?,
            localValue: String?,
            remoteSource: FlagRemoteSource,
            remoteRawValue: String?,
            defaultValue: String
    ): FeatureFlagModel {
        return if (remoteSource == FlagRemoteSource.Dark) {
            FeatureFlagModel(
                    flagName = flagName,
                    flagBoolean = defaultValue.toBooleanStrictOrNullIgnoreCase(),
                    flagValue = defaultValue,
                    localValue = localValue,
                    remoteSource = FlagRemoteSource.Dark,
                    remoteRawValue = remoteRawValue
            )
        } else {
            FeatureFlagModel(
                    flagName = flagName,
                    flagBoolean = flagBoolean,
                    flagValue = flagValue,
                    localValue = localValue,
                    remoteSource = remoteSource,
                    remoteRawValue = remoteRawValue
            )
        }
    }
}
