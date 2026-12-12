package com.marriott.mrt.v10.features.ncp

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_SIX_HOURS
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_TWELVE_HOURS
import com.marriott.mrt.v10.core.repositories.ExpiryPolicy
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.expiryCheckCachePolicy
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NativeCampaignRepository @Inject constructor(
        private val demRepository: DEMContentRepository,
        private val dateResolver: MRTDateResolver
) {

    val tag: String? by lazy { NativeCampaignRepository::class.simpleName }

    /** DEFAULT EXPIRY POLICY  **/
    private fun targetExpiryPolicy(): ExpiryPolicy<List<BaseModel>> =
            { models -> expiryCheckCachePolicy(models, CACHE_EXP_TWELVE_HOURS) }

    private fun targetRefreshPolicy(): ExpiryPolicy<List<BaseModel>> =
            { models -> expiryCheckCachePolicy(models, CACHE_EXP_SIX_HOURS) }

    /**
     * Method allows batch call to Adobe
     */
     fun fetchCampaignContent(demList: List<DEMParameter>) = flow {
        //Get mbox data from Target
        demRepository.getDynamicContent(demList)
                .observe( targetExpiryPolicy(), targetRefreshPolicy())
                .filterTerminalValues()
                .collect {
                    val state = when (it) {
                        is LoadingState.Error -> LoadingState.Error(error = it.getApiError())
                        else -> LoadingState.Success(
                                value = ArrayList(processDEMModels(it, demList).values)
                        )
                    }
                    emit(state)
                }
    }

    private suspend fun processDEMModels(
            demModels: LoadingState<List<DEMModel>>,
            demParameters: List<DEMParameter>
    ): Map<String, NativeCampaignTargetResponse> = withContext(Dispatchers.Default) {
        val map = LinkedHashMap<String, NativeCampaignTargetResponse>()
        demModels.value()?.forEach { demModel ->
            TLogger.d(tag, "TARGET KEY ${demModel.adobeTargetKey}")
            demParameters
                    .find { demParameter -> demParameter.targetName == demModel.adobeTargetKey }
                    ?.let { demParameter ->
                        val currentTime = System.currentTimeMillis()
                        with(NativeCampaignTargetResponse.toCampaignTargetResponse(demModel), {
                            copy(contentList = contentList?.filterNot { campaignContent ->
                                val expirationDate = campaignContent.offerExpirationDate?.parseOfferExpirationDate()
                                expirationDate != null && expirationDate < currentTime
                            })
                        })
                    }.addModelToMap(map)
        }
        map
    }

    /**
     *  Add Model to Map
     */
    private fun NativeCampaignTargetResponse?.addModelToMap(map: LinkedHashMap<String, NativeCampaignTargetResponse>) = this?.let {
        map.computeIfPresent(adobeTargetKey) { _, model: NativeCampaignTargetResponse ->
            model.copy(contentList = model.contentList?.toMutableList()?.apply {
                addAll(contentList.orEmpty())
            })
        } ?: map.computeIfAbsent(adobeTargetKey) {
            this
        }
    }

    private fun String?.parseOfferExpirationDate(): Long? {
        return this?.let { offerExpiration ->
            try {
                dateResolver.getDateFormatter(R.string.DEM_CONTENT_EXPIRATION_TIMESTAMP).parse(offerExpiration)?.time
            } catch (e: Exception) {
                null
            }
        }
    }
}
