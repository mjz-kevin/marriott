package com.marriott.mrt.v10.core.networking

import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.v10.core.config.EndpointConstants
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import javax.inject.Singleton

private const val DYNAMIC_HOST_RESOLVE_TIMEOUT_MS = 1_000L

@Singleton
class DynamicEndpointResolver @Inject constructor(
    private val featureFlagRepository: FeatureFlagRepository,
    private val configRepository: ConfigRepository,
    applicationScope: CoroutineScope,
) {
    // Keep SDK initialization and endpoint construction on the same host for the app session.
    private val resolvedDynamicHost = CompletableDeferred<String?>()

    init {
        applicationScope.launch {
            runCatching { readDynamicHostBaseUrl() }.fold(
                onSuccess = { resolvedDynamicHost.complete(it) },
                onFailure = { e ->
                    resolvedDynamicHost.complete(null)
                },
            )
        }
    }

    fun dsapBaseUrl(): String = resolvedDynamicHostOrAwait() ?: AppConfig.DSAP_API_BASE_URL

    fun gqlEndpoint(): String {
        return resolvedDynamicHostOrAwait()?.let { "$it${EndpointConstants.GQL.GQL_PATH}" }
            ?: AppConfig.MRT_GQL_ENDPOINT
    }

    private fun resolvedDynamicHostOrAwait(): String? = runBlocking {
        withTimeoutOrNull(DYNAMIC_HOST_RESOLVE_TIMEOUT_MS) { resolvedDynamicHost.await() }
    }

    private suspend fun readDynamicHostBaseUrl(): String? {
        if (!featureFlagRepository.getFeatureFlagState(FeatureFlagEntry.MRT_DYNAMIC_HOST_FEATURE)) {
            return null
        }
        return configRepository.getDynamicHostUrl()?.takeIf { it.isNotBlank() }
    }
}
