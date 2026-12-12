package com.marriott.mrt.v10.core.repositories.kill_switch

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.v10.core.persistence.daos.kill_switch.KillSwitchDao
import com.marriott.mrt.v10.core.persistence.models.kill_switch.KillSwitchModel
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_FIVE_MINUTES
import com.marriott.mrt.v10.core.repositories.CachePolicy
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyNoExpire
import com.marriott.mrt.v10.core.repositories.expiryCheckCachePolicy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * KillSwitchResponse doesn't change based on language, so this cache policy ignores the model's
 * language.
 */
val killSwitchCachePolicy: CachePolicy = { model ->
    expiryCheckCachePolicy(
            model,
            CACHE_EXP_FIVE_MINUTES,
            false
    )
}

fun MRTModelState<KillSwitchModel>.observeKillSwitch(): Flow<LoadingState<KillSwitchModel>> =
        observe(killSwitchCachePolicy, cachePolicyNoExpire)

/**
 * Repository that exposes the kill switch status. When turned on, the kill switch disables the app
 * by taking the user to a separate MaintenanceActivity until the kill switch is turned off.
 */
@Singleton
class KillSwitchRepository @Inject constructor(
        private val killSwitchDao: KillSwitchDao,
        private val killSwitchBuilder: KillSwitchBuilder,
        private val mrtModelStateManager: MRTModelStateManager
) {

    /**
     * Use to observe [KillSwitchModel]. If the API fails, the existing model will be
     * provided when one is available, otherwise it will be an Error state.
     */
    fun killSwitch(): MRTModelState<KillSwitchModel> = mrtModelStateManager.mrtModelState(
            model = killSwitchDao::killSwitchFlow,
            modelBuilder = { killSwitchBuilder.build(it) },
            persist = killSwitchDao::insert,
            cacheKey = "KillSwitchModel"
    )

    fun killSwitchFlow(): Flow<KillSwitchModel?> = killSwitchDao.killSwitchFlow()

    /**
     * Get the last known [KillSwitchModel]. While unlikely, this can be null if no kill switch data
     * has ever been fetched/built using the standard killSwitch() method. This should ONLY be used
     * in scenarios where we know we only want the last known value (like splash screen timeout).
     */
    suspend fun lastKnownKillSwitch(): KillSwitchModel? = withContext(Dispatchers.IO) { killSwitchDao.killSwitch() }
}
