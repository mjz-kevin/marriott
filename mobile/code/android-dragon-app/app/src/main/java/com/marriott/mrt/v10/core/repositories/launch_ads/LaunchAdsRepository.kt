package com.marriott.mrt.v10.core.repositories.launch_ads

import androidx.annotation.VisibleForTesting
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.v10.core.persistence.daos.dem.DEMContentDao
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_NOW
import com.marriott.mrt.v10.core.repositories.ExpiryPolicy
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.dem.DEMContentBuilder
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.expiryCheckCachePolicy
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.collections.firstOrNull
import kotlin.collections.map

@Singleton
class LaunchAdsRepository @Inject constructor(
        private val modelStateManager: MRTModelStateManager,
        private val dateResolver: MRTDateResolver,
        private val demContentDao: DEMContentDao,
        private val builder: DEMContentBuilder,
) {
    val tag: String? by lazy { LaunchAdsRepository::class.simpleName }

    @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
    val demSort: (List<DEMModel>) -> List<DEMModel> = { modelList ->
        val currentTime = System.currentTimeMillis()
        modelList.sortedBy { it.position }.onEach { eachModel ->
            eachModel.demContentList.removeAll {
                it.expirationDate != null && it.expirationDate < currentTime
            }
        }
    }

    /**
     * Fetch the remote data and store them into DB if it is not expired
     */
    suspend fun fetchLaunchAdsContent(
            demParameter: DEMParameter,
    ): LaunchAdsResponse? = fetchDynamicContent(
            demParameters = listOf(demParameter),
            cachePolicy = { models -> expiryCheckCachePolicy(models, CACHE_EXP_NOW) },
            targetExpPolicy = { models -> expiryCheckCachePolicy(models, CACHE_EXP_NOW) }
    ).filterSuccessfulValues().firstOrNull()?.firstOrNull()


    @OptIn(ExperimentalCoroutinesApi::class)
    private fun fetchDynamicContent(
            demParameters: List<DEMParameter>,
            cachePolicy: ExpiryPolicy<List<BaseModel>>,
            targetExpPolicy: ExpiryPolicy<List<BaseModel>>,
    ) = flow {
        val modelFlow = MutableStateFlow<List<DEMModel>>(emptyList())
        modelStateManager.mrtModelStateList(
                model = {
                    modelFlow.flatMapLatest {
                        if (it.isNotEmpty()) flowOf(it) else demContentDao.getDynamicContent(
                                demParameters.map { it.targetName })
                    }
                },
                sort = demSort,
                modelBuilder = { builder.build(demParameters) },
                persist = { modelFlow.emit(it) },
                cacheKey = demParameters.hashCode().toString()
        ).observe(cachePolicy, targetExpPolicy).filterTerminalValues().collect {
            val state = when (it) {
                is LoadingState.Error -> LoadingState.Error(error = it.getApiError())
                else -> LoadingState.Success(
                        value = ArrayList(processDEMModels(demParameters, it).values)
                )
            }
            emit(state)
        }
    }

    private suspend fun processDEMModels(
            demParameters: List<DEMParameter>,
            it: LoadingState<List<DEMModel>>,
    ): Map<String, LaunchAdsResponse> = withContext(Dispatchers.Default) {
        val map = LinkedHashMap<String, LaunchAdsResponse>()
        it.value()?.forEach { demModel ->
            demParameters
                    .find { demParameter -> demParameter.targetName == demModel.adobeTargetKey }
                    ?.let { LaunchAdsResponse.toValidLaunchAdsResponse(demModel, dateResolver) }
                    .addModelToMap(map)
        }
        map
    }

    /**
     *  Add Model to Map
     */
    private fun LaunchAdsResponse?.addModelToMap(map: LinkedHashMap<String, LaunchAdsResponse>) = this?.adobeTargetKey?.let {
        map.computeIfPresent(adobeTargetKey) { _, model ->
            model.copy(adsContent = model.adsContent)
        } ?: map.computeIfAbsent(adobeTargetKey) {
            this
        }
    }

    suspend fun saveLaunchAdsContent(content: DEMModel?) {
        content?.let { demContentDao.insert(it) }
    }

    suspend fun getValidLaunchAdsResponse(demParameter: DEMParameter): LaunchAdsResponse? {
        val adsDEMModel = demContentDao.getDynamicContent(demParameter.targetName).firstOrNull()
        return adsDEMModel?.let {
            LaunchAdsResponse.toValidLaunchAdsResponse(adsDEMModel, dateResolver)
        }
    }
}