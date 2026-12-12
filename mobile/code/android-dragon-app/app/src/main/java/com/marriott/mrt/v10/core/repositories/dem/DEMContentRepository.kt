package com.marriott.mrt.v10.core.repositories.dem

import androidx.annotation.VisibleForTesting
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.persistence.daos.dem.DEMContentDao
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_SIX_HOURS
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_TWELVE_HOURS
import com.marriott.mrt.v10.core.repositories.ExpiryPolicy
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandBuilder
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter.Companion.SourceSystems.SOURCE_SYSTEM_COBRAND
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter.Companion.SourceSystems.SOURCE_SYSTEM_COBRAND_DCA
import com.marriott.mrt.v10.core.repositories.expiryCheckCachePolicy
import com.marriott.mrt.v10.core.util.filterTerminalValues
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DEMContentRepository @Inject constructor(
        private val demContentDao: DEMContentDao,
        private val builder: DEMContentBuilder,
        private val coBrandBuilder: CoBrandBuilder,
        private val modelStateManager: MRTModelStateManager
) {

    val tag: String? by lazy { DEMContentRepository::class.simpleName }

    /** DEFAULT EXPIRY POLICY  **/
    private fun targetExpiryPolicy(): ExpiryPolicy<List<BaseModel>> =
            { models ->
                expiryCheckCachePolicy(models, CACHE_EXP_TWELVE_HOURS)
            }

    private fun targetRefreshPolicy(): ExpiryPolicy<List<BaseModel>> =
            { models -> expiryCheckCachePolicy(models, CACHE_EXP_SIX_HOURS) }

    /**
     * Fetch dynamic content from Cache,
     * This function will not call API even if the cache is empty.
     */
    fun fetchDynamicContentFromCache(
            demParameter: List<DEMParameter>
    ): Flow<List<DEMModel>> = demContentDao.getDynamicContent(
            demParameter.map {
                it.targetName
            }
    )

    /**
     * Method to call a single Mbox
     */
    suspend fun fetchDynamicContent(
            targetKey: DEMParameter,
            cachePolicy: ExpiryPolicy<List<BaseModel>> = targetExpiryPolicy(),
            targetExpPolicy: ExpiryPolicy<List<BaseModel>> = targetRefreshPolicy(),
    ): Flow<LoadingState<List<DEMModel>>> =
            fetchDynamicContent(listOf(targetKey), cachePolicy, targetExpPolicy)

    /**
     * Method allows batch call to Adobe
     */
    suspend fun fetchDynamicContent(
            demList: List<DEMParameter>,
            cachePolicy: ExpiryPolicy<List<BaseModel>> = targetRefreshPolicy(),
            targetExpPolicy: ExpiryPolicy<List<BaseModel>> = targetExpiryPolicy(),
    ) = flow {
        //Get mbox data from Target
        getDynamicContent(demList)
                .observe(cachePolicy, targetExpPolicy).filterTerminalValues().collect {
                    val state = when (it) {
                        is LoadingState.Error -> {
                            LoadingState.Error(error = it.getApiError())
                        }

                        else -> {
                            LoadingState.Success(
                                    value = ArrayList(processModelsFromTarget(it, demList).values)
                            )
                        }
                    }
                    emit(state)
                }
    }

    /**
     * Method to process the response from Target. We may require to call some additional systems to fetch the
     * other content for DEM tiles
     */
    private suspend fun processModelsFromTarget(
            it: LoadingState<List<DEMModel>>,
            demList: List<DEMParameter>
    ): Map<String, DEMModel> = withContext(Dispatchers.Default) {
        val map = LinkedHashMap<String, DEMModel>()
        it.value()?.forEach { demModel ->
            TLogger.d(tag, "TARGET KEY ${demModel.adobeTargetKey}")
            when {
                demModel.isSourceSystemCoBrand() -> {
                    //find DEMParameter for Cobrand and fetch the content
                    demList.find { demParameter -> demParameter.targetName == demModel.adobeTargetKey }
                            ?.let { demParameter ->
                                fetchCoBrandContent(
                                        cobrandMbox = demModel.sourceSubIdentifier,
                                        sourceIdentifier = demModel.sourceIdentifier,
                                        sourceParameters = demModel.sourceParameters,
                                        demParameter = demParameter,
                                        loadFromUXL = demModel.sourceSystem.equals(
                                                SOURCE_SYSTEM_COBRAND_DCA,
                                                true
                                        )
                                )
                            }.addModelToMap(map)
                }

                else -> {
                    demModel.addModelToMap(map)
                }
            }
        }
        map
    }

    /**
     * This method deletes the Dynamic content from Database
     */
    suspend fun clearData() {
        demContentDao.clear()
    }

    /**
     * Utility to request cobrand content from the cobrandbuilder.
     *
     * This gets triggered when an mBox is hit that is for cobrand and is NOT the content mBox.
     *
     */
    private suspend fun fetchCoBrandContent(
            cobrandMbox: String,
            sourceIdentifier: String,
            sourceParameters: Map<String?, Any?>,
            demParameter: DEMParameter,
            loadFromUXL: Boolean,
    ): DEMModel? {
        val subMBox = TargetMbox.Cobrand(
                cobrandMbox,
                demParameter.defaultContentFileId,
                demParameter.position
        )
        //get back subMBox and rename it to original requested mBox.
        return coBrandBuilder.buildCoBrandDEM(
                target = subMBox,
                sourceIdentifier = sourceIdentifier,
                sourceParameters = sourceParameters,
                loadFromUXL = loadFromUXL,
                sourceTarget = demParameter.targetName,
                memberCountry = demParameter.adobeParams[DEMParameter.Companion.Consumer.KEY_MRT_MEMBER_COUNTRY],
                tripId = demParameter.adobeParams[DEMParameter.Companion.Cobrand.KEY_TRIP_ID]
        ).mapToLoadingState()
                .value()
                ?.copy(adobeTargetKey = demParameter.targetName)

    }

    /**
     * Method fetches the content from Target. method returns unexpired response from DB otherwise makes a network call to fetch latest content
     */
    fun getDynamicContent(
            targetKeys: List<DEMParameter>,
    ): MRTModelState<List<DEMModel>> = modelStateManager.mrtModelStateList(
            model = {
                demContentDao.getDynamicContent(targetKeys.map { it.targetName })
            },
            sort = demSort,
            modelBuilder = {
                builder.build(targetKeys)
            },
            persist = demContentDao::insert,
            cacheKey = targetKeys.hashCode().toString()
    )

    suspend fun getDynamicContentFromNetwork(
            targetKeys: List<DEMParameter>,
    ): List<DEMModel>? {
        val result = try {
            builder.build(targetKeys)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Either.Failure(ApiError(message = e.message))
        }
        return when (result) {
            is Either.Success -> demSort(result.value)
            is Either.Failure -> null
        }
    }

    @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
    val demSort: (List<DEMModel>) -> List<DEMModel> = { modelList ->
        val currentTime = System.currentTimeMillis()
        modelList.sortedBy { it.position }.onEach { eachModel ->
            //let's remove any item that is expired
            eachModel.demContentList.removeAll {
                it.expirationDate != null && it.expirationDate < currentTime
            }
        }
    }

    /**
     *  checks if the source system is CoBrand
     */
    private fun DEMModel.isSourceSystemCoBrand() =
            sourceSystem.equals(SOURCE_SYSTEM_COBRAND, true) || sourceSystem.equals(
                    SOURCE_SYSTEM_COBRAND_DCA, true
            )

    /**
     *  Add Model to Map
     */
    private fun DEMModel?.addModelToMap(map: LinkedHashMap<String, DEMModel>) = this?.let {
        map.computeIfPresent(adobeTargetKey) { _, model: DEMModel ->
            model.demContentList.addAll(demContentList)
            model
        } ?: map.computeIfAbsent(adobeTargetKey) {
            this
        }
    }

}
