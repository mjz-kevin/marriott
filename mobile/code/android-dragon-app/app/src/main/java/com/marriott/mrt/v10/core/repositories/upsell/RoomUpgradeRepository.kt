package com.marriott.mrt.v10.core.repositories.upsell

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import com.marriott.mrt.v10.core.persistence.daos.room_upgrade.RoomUpgradeDao
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.upsell.RoomUpgradeModel
import com.marriott.mrt.v10.core.persistence.models.upsell.RoomUpgradeOptionsModel
import com.marriott.mrt.v10.core.repositories.ExpiryPolicy
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyFifteenMinutes
import com.marriott.mrt.v10.core.repositories.cachePolicyNoCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
/**
 * Default policies for [RoomUpgradeOptionsModel].
 */
private val expirePolicy = cachePolicyFifteenMinutes
private val refreshPolicy = cachePolicyFifteenMinutes

/**
 * Extension function for RoomUpgrade observation
 *
 * @param forceRefresh - set policy to no cache when force refresh is true otherwise use default expiration policy
 * @param roomUpgradeCachePolicy- cache policy to refresh the data. default is 15 minutes
 *
 */
fun <T : BaseModel> MRTModelState<T>.observeRoomUpgradeOptions(
        forceRefresh: Boolean = false,
        roomUpgradeCachePolicy: ExpiryPolicy<BaseModel> = refreshPolicy
): Flow<LoadingState<T>> {
    val hasExpired = if (forceRefresh) cachePolicyNoCache else expirePolicy
    return observe(hasExpired, roomUpgradeCachePolicy)
}

/**
 * Room upgrade repository
 */
@Singleton
class RoomUpgradeRepository @Inject constructor(
        private val roomUpgradeBuilder: RoomUpgradeBuilder,
        private val roomUpgradeDao: RoomUpgradeDao,
        private val mrtModelStateManager: MRTModelStateManager,
) {

    /**
     * Get room upgrade options for a reservation
     */
    suspend fun getRoomUpgrade(
            confirmationNumber: String,
            authenticated: Boolean
    ): LoadingState<List<RoomUpgradeModel>> = withContext(Dispatchers.IO) {
        return@withContext roomUpgradeBuilder.build(
                confirmationNumber = confirmationNumber,
                isAuthenticatedUser = authenticated
        ).mapToLoadingState()
    }

    /**
     * Function to get RoomUpgradeOptions for a specific Trip.
     * Returns cached RoomUpgradeOptions model if within cache period else fetches new data from the backend.
     */
    fun getRoomUpgradeOptionsForTrip(
            tripId: String,
            authenticated: Boolean
    ): MRTModelState<RoomUpgradeOptionsModel> = mrtModelStateManager.mrtModelState(
            model = { roomUpgradeDao.getRoomUpgradeOptions(tripId) },
            modelBuilder = {
                roomUpgradeBuilder.buildRoomUpgradeOptions(tripId, authenticated)
            },
            persist = { roomUpgradeDao.insert(it) },
            cacheKey = "RoomUpgradeOptionsModel $tripId"
    )

    /**
     * Deletes the [RoomUpgradeOptionsModel] for the provided confirmation number.
     */
    suspend fun deleteRoomUpgradeOptions(confirmationNumber: String) {
        roomUpgradeDao.deleteRoomUpgradeOptions(confirmationNumber)
    }

    /**
     * Clearing data from database when user signs out
     */
    suspend fun signOut() {
        roomUpgradeDao.clearRoomUpgradeOptions()
    }
}
