package com.marriott.mrt.v10.features.home.inapp_notice

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_NOW
import com.marriott.mrt.v10.core.repositories.ExpiryPolicy
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.expiryCheckCachePolicy
import com.marriott.mrt.v10.core.util.filterTerminalValues
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HomeNoticeRepository @Inject constructor(
    private val demRepository: DEMContentRepository
) {

    val tag: String? by lazy { HomeNoticeRepository::class.simpleName }

    /** DEFAULT EXPIRY POLICY  **/
    private fun targetExpiryPolicy(): ExpiryPolicy<List<BaseModel>> =
        { models -> expiryCheckCachePolicy(models, CACHE_EXP_NOW) }

    private fun targetRefreshPolicy(): ExpiryPolicy<List<BaseModel>> =
        { models -> expiryCheckCachePolicy(models, CACHE_EXP_NOW) }

    /**
     * Method allows batch call to Adobe
     */
    fun fetchNoticeContent(demList: List<DEMParameter>) = flow {
        //Get mbox data from Target
        demRepository.getDynamicContent(demList)
            .observe(targetExpiryPolicy(), targetRefreshPolicy())
            .filterTerminalValues()
            .filter {
                when (it) {
                    is LoadingState.Error -> true
                    is LoadingState.Success -> {
                        it.value.isNotEmpty()
                    }
                    is LoadingState.Loading -> false
                }
            }
            .collect {
                val state = when (it) {
                    is LoadingState.Error -> LoadingState.Error(error = it.getApiError())
                    else -> LoadingState.Success(
                        value = ArrayList(processDEMModels(it.value(), demList).values)
                    )
                }
                emit(state)
            }
    }

    private suspend fun processDEMModels(
        demModels: List<DEMModel>?,
        demParameters: List<DEMParameter>,
    ): Map<String, HomeNoticeTargetResponse> = withContext(Dispatchers.Default) {
        val map = LinkedHashMap<String, HomeNoticeTargetResponse>()
        demModels?.forEach { demModel ->
            TLogger.d(tag, "TARGET KEY ${demModel.adobeTargetKey}")

            demParameters
                .find { demParameter ->
                    demParameter.targetName == demModel.adobeTargetKey
                }
                ?.let { demParameter ->
                    // convert demModel to notice response
                    try {
                        val noticeTargetResponse = HomeNoticeTargetResponse.toNoticeTargetResponse(
                            demModel
                        )
                        map[demModel.adobeTargetKey] = noticeTargetResponse
                    } catch (e: Exception) {
                        CrashReporter.logWarning(
                            title = "Home in-app notice response parse error",
                            message = "mobx name: ${demModel.adobeTargetKey}, error: ${e.message}",
                        )
                    }
                }
        }
        map
    }
}
