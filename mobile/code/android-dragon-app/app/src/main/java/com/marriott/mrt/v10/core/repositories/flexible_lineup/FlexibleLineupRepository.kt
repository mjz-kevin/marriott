package com.marriott.mrt.v10.core.repositories.flexible_lineup

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.v10.core.persistence.daos.flexible_lineup.FlexibleLineupDao
import com.marriott.mrt.v10.core.persistence.models.flexible_lineup.FlexibleLineupModel
import com.marriott.mrt.v10.core.repositories.CachePolicy
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyOneWeek
import com.marriott.mrt.v10.core.repositories.cachePolicyTwentyFourHours
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

fun MRTModelState<FlexibleLineupModel>.observeFlexibleLineup(
        hasExpired: CachePolicy = cachePolicyOneWeek,
        shouldRefresh: CachePolicy = cachePolicyTwentyFourHours
): Flow<LoadingState<FlexibleLineupModel>> = observe(hasExpired, shouldRefresh)

/**
 * Repository that provides flexible lineup data. Flexible lineup is used to determine the order
 * of which the content lanes appear on the home screen.
 */
@Singleton
class FlexibleLineupRepository @Inject constructor(
        private val flexibleLineupDao: FlexibleLineupDao,
        private val builder: FlexibleLineupBuilder,
        private val modelStateManager: MRTModelStateManager,
) {

    /**
     * Method fetches the flexible lineup from Target.
     * @param demParameters List of [DEMParameter]s to be passed to Target.
     */
    fun getFlexibleLineup(demParameters: List<DEMParameter>) =
            modelStateManager.mrtCustomerModelState(
                    model = { customerId ->
                        flexibleLineupDao.getFlexibleLineup(customerId)
                    },
                    modelBuilder = { _, customerId ->
                        builder.build(customerId, demParameters)
                    },
                    persist = flexibleLineupDao::insert,
                    cacheKey = "FlexibleLineupModel"
            )
}
