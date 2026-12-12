package com.marriott.mrt.v10.core.networking.dem

import com.adobe.marketing.mobile.AdobeCallbackWithError
import com.adobe.marketing.mobile.AdobeError
import com.adobe.marketing.mobile.edge.identity.AuthenticatedState
import com.adobe.marketing.mobile.edge.identity.Identity
import com.adobe.marketing.mobile.edge.identity.IdentityItem
import com.adobe.marketing.mobile.edge.identity.IdentityMap
import com.adobe.marketing.mobile.optimize.DecisionScope
import com.adobe.marketing.mobile.optimize.Optimize
import com.adobe.marketing.mobile.optimize.OptimizeProposition
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.util.AdobeUtils
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key.IDENTITY_NAMESPACE
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import kotlin.jvm.Throws

@Singleton
class AdobeTargetEdgeBridge @Inject constructor(
        private val authManager: AuthManager,
        private val debugRepository: DebugRepository
) {
    private val tag = AdobeTargetEdgeBridge::class.simpleName

    companion object {
        private const val TIMEOUT_DURATION_MILLIS = 10000L
        private const val MAX_BATCH = 30
        private const val DATA_KEY = "__adobe"
        private const val DATA_TARGET_KEY = "target"
        const val NAMESPACE = IDENTITY_NAMESPACE
    }

    init {
        // Clear all propositions if there is any stored
        Optimize.clearCachedPropositions()
    }

    /**
     * Retrieves content from Adobe Target Edge based on the provided DEM parameters.
     *
     * @param demParameters The list of DEM parameters.
     */
    suspend fun getContentFromTarget(
            demParameters: List<DEMParameter>,
            xdmData: Map<String, String> = emptyMap()
    ): Map<DEMParameter, String?> {
        //build decision scopes from dem target names
        val decisionScopes = demParameters.map { DecisionScope(it.targetName) }.toSet().toList()
        //Build a map of the DEM Parameters taking into account if any are overridden via debug menu
        val demParams = buildMap {
            demParameters.forEach { demParam ->
                putAll(demParam.getOverriddenAdobeParams(debugRepository))
            }
        }
        //construct the data object necessary to send this to Target
        val data = mutableMapOf<String, Any>()
        data[DATA_KEY] = mapOf<String, Any>(
                Pair(DATA_TARGET_KEY, demParams)
        )
        //make call to get content from Target Edge
        val results = loadContentFromEdge(decisionScopes, xdmData, data)

        //Map Results to correlate with DEM Parameters requested
        return demParameters.associateWith { entry ->
            // Get the proposition for the current target name & process if found
            results[DecisionScope(entry.targetName)]?.offers?.firstOrNull()?.let {
                // Make A4T call. Currently we are matching it as BAU but we need to enhance it
                // later to its ideal state by making A4T call when user sees the offer
                it.displayed()
                // Read the mbox content and return it
                it.content
            }
        }
    }

    /**
     * Retrieves feature flags from Adobe Target based on the provided feature flag entries.
     *
     * @param featureFlagEntries The list of feature flag entries.
     * @return A map of feature flag names to their corresponding content.
     */
    suspend fun getFeatureFlagsFromTarget(
            featureFlagEntries: List<FeatureFlagEntry>,
    ): Map<String, String> {
        val decisionScopes = featureFlagEntries.map {
            DecisionScope(it.targetFlagName)
        }

        //Send recommended data
        val data = mutableMapOf<String, Any>()
        data[DATA_KEY] = mapOf<String, Any>(
                Pair(DATA_TARGET_KEY, AdobeUtils.mRequestDictionary)
        )

        //make call to get content from Target Edge
        val results = loadContentFromEdge(
                decisionScopes = decisionScopes,
                data = data
        )

        //Map Results to correlate with feature flag names
        return buildMap {
            results.forEach {
                put(it.key.name, it.value.offers?.first()?.content.orEmpty())
            }
        }
    }

    /**
     * Loads the requested Decision Scopes from Target in a Suspend function format.
     *
     * @param decisionScopes -> The decision scopes to request. This must be provided.
     * @param xdmData -> optional experience map.
     * @param data -> extra data to be used for decision scopes. Often DEM Parameters
     */
    private suspend fun loadContentFromEdge(
            decisionScopes: List<DecisionScope>,
            xdmData: Map<String, String> = emptyMap(),
            data: Map<String, Any> = emptyMap()
    ): Map<DecisionScope, OptimizeProposition> {
        //if no scopes provided, stop here
        if (decisionScopes.isEmpty()) {
            return emptyMap()
        }
        //update target with the appropriate authenticated stated
        updateIdentity()
        val responses = mutableMapOf<DecisionScope, OptimizeProposition>()
        //we can only make requests in max batches of 30
        val batches = decisionScopes.chunked(MAX_BATCH)
        batches.forEach { decisionBatch ->
            //request propositions
            TLogger.d(tag, "Requesting content $decisionBatch")
            Optimize.updatePropositions(decisionBatch, xdmData, data)
            val responseData = try {
                fetchPropositions(decisionBatch)
            } catch (exception: TimeoutCancellationException) {
                TLogger.e(tag, "Timed out : ${exception.message}")
                emptyMap()
            }
            responses.putAll(responseData)
        }
        //all done!
        return responses
    }

    /**
     * Fetches the propositions from the Optimize SDK.
     */
    @Throws(TimeoutCancellationException::class)
    private suspend fun fetchPropositions(
            decisionBatch: List<DecisionScope>
    ) = withTimeout(TIMEOUT_DURATION_MILLIS) {
        suspendCoroutine<Map<DecisionScope, OptimizeProposition>> { continuation ->
            TLogger.d(tag, "Fetching content $decisionBatch")
            Optimize.getPropositions(
                    decisionBatch,
                    object :
                        AdobeCallbackWithError<MutableMap<DecisionScope, OptimizeProposition>> {
                        override fun call(/* Response map */
                                          map: MutableMap<DecisionScope, OptimizeProposition>?
                        ) {
                            val response = map?.filterKeys { it in decisionBatch } ?: emptyMap()
                            continuation.resume(response)
                        }

                        override fun fail(/*Error object*/error: AdobeError?) {
                            TLogger.e(tag, "Error Receiving content ${error?.errorName}")
                            continuation.resume(emptyMap())
                        }
                    }
            )

        }
    }

    /**
     * If the user is signed in, this function will update the Adobe Identity manager with
     * the Alt Cust ID
     */
    private fun updateIdentity() {
        val identityMap = IdentityMap()
        authManager.customerId?.orNull()?.let {
            identityMap.addItem(
                    IdentityItem(it, AuthenticatedState.AUTHENTICATED, true),
                    NAMESPACE
            )
        }

        Identity.updateIdentities(identityMap)
    }
}
