package com.marriott.mrt.v10.core.repositories.bright_cove

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.v10.core.networking.bright_cove.BCVideoModel
import com.marriott.mrt.v10.core.persistence.daos.bright_cove.BCVideoDao
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicySixHours
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BCRepository @Inject constructor(
        private val builder: BCBuilder,
        private val bcVideoDao: BCVideoDao,
        private val modelStateManager: MRTModelStateManager
) {
    /**
     * Get the Video Content for a specific Video Id
     */
    fun getVideoContent(videoId: String): MRTModelState<BCVideoModel> = modelStateManager.mrtModelState(
            model = { bcVideoDao.getVideoContent(videoId) },
            modelBuilder = { builder.build(videoId) },
            persist = { bcVideoDao.insert(it) },
            cacheKey = "BCVideoModel - $videoId"
    )
}

/**
 * Extension function for observing Video Content with default cache policy
 */
fun MRTModelState<BCVideoModel>.observeVideoModel(): Flow<LoadingState<BCVideoModel>> = observe(
        cachePolicySixHours,
        cachePolicySixHours,
)
