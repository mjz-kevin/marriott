package com.marriott.mrt.v10.core.networking.dem

import android.content.Context
import com.adobe.marketing.mobile.target.TargetParameters
import com.adobe.marketing.mobile.target.TargetRequest
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.extensions.readResourceFile
import com.marriott.mrt.core.extensions.toFormattedJson
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.network.GsonObject
import com.marriott.mrt.core.network.services.adobe_target.request.AdobeTargetBatchObject
import com.marriott.mrt.core.util.AdobeUtils
import com.marriott.mrt.v10.core.config.TargetMboxNames.LOCAL_DEM_PREFIX
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.networking.dem.response.LineUpItems
import com.marriott.mrt.v10.core.networking.dem.response.SourceContent
import com.marriott.mrt.v10.core.networking.dem.response.TargetCustomizeResponse
import com.marriott.mrt.v10.core.networking.dem.response.TargetResponse
import com.marriott.mrt.v10.core.networking.dem.response.isEmpty
import com.marriott.mrt.v10.core.networking.dem.response.isResponseEmpty
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.dem.DynamicContentGQLBuilder
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.ResourceUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@Singleton
class DEMRequestHelper @Inject constructor(
        private val debugRepository: DebugRepository,
        private val contentBuilder: DynamicContentGQLBuilder,
        @ApplicationContext private val context: Context,
        private val adobeTargetEdgeBridge: AdobeTargetEdgeBridge,
        private val featureFlagRepository: FeatureFlagRepository
) {

    private val tag: String? by lazy { DEMRequestHelper::class.simpleName }

    suspend fun callTarget(
            demParameters: List<DEMParameter>
    ): Either<Map<DEMParameter, TargetResponse>, Exception> {
        val response: Map<DEMParameter, TargetResponse> = fetchContent(demParameters)
        return try {
            Either.Success(response)
        } catch (e: java.lang.Exception) {
            CrashReporter.logWarning("Unknown MBox", message = "callTarget Error ${e.message}", throwable = e)
            Either.Failure(e)
        }
    }

    private suspend fun fetchContent(
            demParameters: List<DEMParameter>,
    ): Map<DEMParameter, TargetResponse> = withContext(Dispatchers.IO) {
        val adobeDEMParamRequests = mutableListOf<DEMParameter>()
        val uxlDEMParamRequests = mutableListOf<DEMParameter>()
        val map = mutableMapOf<DEMParameter, TargetResponse>()

        demParameters.forEachIndexed { _, demParameter ->
            //Do not attempt to load from Adobe Target if target is local or if loadLocalTargetDefaultData is enabled
            if (isLocalContent(demParameter)) {
                map[demParameter] = loadContentFromLocal(demParameter)
            } else if (demParameter.loadFromUXL) {
                // content loading through UXL
                uxlDEMParamRequests.add(demParameter)
            } else {
                // content loading through Adobe Target directly
                adobeDEMParamRequests.add(demParameter)
            }
        }
        //async uxl and adobe
        val uxlJob = async {
            contentBuilder.loadContentFromUXLv2(uxlDEMParamRequests)
        }
        val adobeJob =
                if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_TARGET_TO_EDGE)) {
                    async {
                        val result =
                                adobeTargetEdgeBridge.getContentFromTarget(adobeDEMParamRequests)
                        result.mapValues { processResponse(it.value, it.key) }
                    }
                } else {
                    async {
                        loadContentFromAdobe(adobeDEMParamRequests)
                    }
                }

        //add all uxl and adobe responses
        map.putAll(uxlJob.await())
        map.putAll(adobeJob.await())

        map
    }

    private fun isLocalContent(demParameter: DEMParameter) =
            debugRepository.getLoadLocalTargetDefaultDataEnabled() || demParameter.targetName.startsWith(
                    LOCAL_DEM_PREFIX, true
            )

    private fun processResponse(value: String?, demParameter: DEMParameter): TargetResponse {
        TLogger.d(
                "DEMRequestHelper",
                "MBOX targetName = ${demParameter.targetName} \n\r content = ${value.toFormattedJson()}"
        )
        return value?.orNull()?.let {
            val targetResObj: TargetResponse? = if (demParameter.loadCustomizeSourceContent.not()) {
                processSourceContent(value)
            } else {
                processCustomizeSourceContent(value)
            }

            if (targetResObj?.isResponseEmpty() == true) {
                val map = mutableMapOf<String, Any>(
                        "targetResObj.isResponseEmpty()" to true,
                        "response" to value
                )
                CrashReporter.logWarning("Unknown MBox", message = demParameter.targetName, properties = map)
                null
            } else {
                targetResObj
            }
        } ?: when (demParameter.defaultContentFileId) {
            0 -> TargetResponse()
            else -> loadContentFromLocal(demParameter)
        }
    }

    private fun processSourceContent(value: String) =
            GsonObject.fromJson(
                    value,
                    TargetResponse::class.java
            ).let {
                //checks if the response is null and checks for source content parsing
                checkTargetResponse(it, value)
            }

    fun processCustomizeSourceContent(value: String) =
            GsonObject.fromJson(
                    value,
                    TargetCustomizeResponse::class.java
            ).let { response ->
                val lineUpItems = response.lineUpItems?.map {
                    LineUpItems(
                            source = it.source,
                            sourceIdentifier = it.sourceIdentifier,
                            sourceSubIdentifier = it.sourceSubIdentifier,
                            sourceParameters = it.sourceParameters,
                            sourceContent = null,
                            layoutHint = it.layoutHint,
                            laneTitle = it.laneTitle,
                            customizeSourceContent = it.sourceContent
                    )
                }?.toList()
                TargetResponse(lineUpItems = lineUpItems, analyticsCategory = response.analyticsCategory)
            }

    /**
     * Loads content from local
     */
    private fun loadContentFromLocal(demParameter: DEMParameter): TargetResponse {
        TLogger.d(tag, "Loading Content from Local ${demParameter.targetName}")
        return try {
            //Read content from local
            if (demParameter.loadCustomizeSourceContent.not()) {
                ResourceUtils.readJsonResourceFile(
                        context,
                        demParameter.defaultContentFileId,
                        TargetResponse::class.java
                ) ?: TargetResponse()
            } else {
                processCustomizeSourceContent(context.readResourceFile(demParameter.defaultContentFileId).orEmpty())
            }
        } catch (exception: java.lang.Exception) {
            // In case of exception , return empty target response object
            TLogger.e(tag, exception.message, exception)
            TargetResponse()
        }
    }

    /**
     * For sub-source identifier calls, we are receiving back a raw SourceContent response rather
     * than a response of TargetResponse like we expect. To address that, we had previously
     * tried to parse the response as a TargetResponse. In this function we check to see if the line up
     * items are empty. If they are, we then try to parse as Source content. If that parse
     * is successful then we return back valid data.
     */
    private fun checkTargetResponse(
            targetResObj: TargetResponse,
            rawAdobeResponse: String
    ): TargetResponse {
        if (targetResObj.isResponseEmpty()) {
            //empty, so lets try to parse as Source Content
            val sourceContent: SourceContent = GsonObject.fromJson(
                    rawAdobeResponse,
                    SourceContent::class.java
            )
            val lineUpItem = if (!sourceContent.isEmpty()) {
                LineUpItems(
                        source = listOf(DEMParameter.Companion.SourceSystems.SOURCE_SYSTEM_ADOBE),
                        sourceIdentifier = null,
                        sourceSubIdentifier = null,
                        sourceParameters = null,
                        sourceContent = listOf(sourceContent),
                        layoutHint = null,
                        laneTitle = null
                )
            } else {
                null
            }
            /*
            We were able to construct a new response from the source content found.
             */
            if (lineUpItem != null) {
                return targetResObj.copy(lineUpItems = listOf(lineUpItem))
            }
        }

        return targetResObj
    }

    private suspend fun loadContentFromAdobe(
            demParameters: List<DEMParameter>
    ): Map<DEMParameter, TargetResponse> {
        return suspendCoroutine { continuation ->
            val map = mutableMapOf<DEMParameter, TargetResponse>()
            val adobeDEMParamRequests = ArrayList<AdobeTargetBatchObject>()

            //if the parameter map is empty, return instantly.
            if (demParameters.isEmpty()) {
                continuation.resume(map)
            }

            demParameters.forEachIndexed { index, demParameter ->
                adobeDEMParamRequests += AdobeTargetBatchObject(
                        demParameter.targetName,
                        TargetParameters.Builder()
                                .parameters(
                                        demParameter.getOverriddenAdobeParams(debugRepository)
                                ).build()
                ) { _, value ->
                    // if Target Name has no content associated( i.e. Target doesn't have content for
                    // this mbox or mbox is inactive at target) and we need to local content if available
                    map[demParameter] = processResponse(value, demParameter)
                    // Resume the completion once we receive the responses for all target names
                    if (index == adobeDEMParamRequests.size - 1) {
                        continuation.resume(map)
                    }
                }
            }
            AdobeUtils.getTargetContent(adobeDEMParamRequests as List<TargetRequest>)
        }
    }
}
