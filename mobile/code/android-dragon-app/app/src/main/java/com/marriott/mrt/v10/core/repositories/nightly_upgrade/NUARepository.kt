package com.marriott.mrt.v10.core.repositories.nightly_upgrade

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.persistence.daos.suite_night.NUAStatusDao
import com.marriott.mrt.v10.core.persistence.daos.trips.TripDetailsDao
import com.marriott.mrt.v10.core.persistence.daos.trips.TripsDao
import com.marriott.mrt.v10.core.persistence.models.copyModelInfo
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatusModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyFifteenMinutes
import com.marriott.mrt.v10.core.repositories.cachePolicyNoCache
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.builders_legacy.LegacyCancelNUABuilder
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.builders_legacy.LegacyNUAStatusBuilder
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.builders_legacy.LegacyRequestNUABuilder
import com.marriott.mrt.v10.features.trips.common.extensions.orderTransactionTripId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Default policies for [NUATripStatusModel].
 */
private val expirePolicy = cachePolicyFifteenMinutes
private val refreshPolicy = cachePolicyFifteenMinutes

/**
 * Extension function for NUA observation
 *
 * @param forceRefresh - set policy to no cache when force refresh is true
 * otherwise use default expiration policy
 */
fun MRTModelState<NUATripStatusModel>.observeNUAStatus(
        forceRefresh: Boolean = false
): Flow<LoadingState<NUATripStatusModel>> {
    val hasExpired = if (forceRefresh) cachePolicyNoCache else expirePolicy
    return observe(hasExpired, refreshPolicy)
}

/**
 * Repo for NUA Status, Options, and Upgrade requests/cancellations.
 */
@Singleton
class NUARepository @Inject constructor(
        private val nuaStatusDao: NUAStatusDao,
        private val tripsDao: TripsDao,
        private val tripDetailsDao: TripDetailsDao,
        private val legacyCancelNUABuilder: LegacyCancelNUABuilder,
        private val cancelNUABuilder: CancelNUABuilder,
        private val legacyNUAStatusBuilder: LegacyNUAStatusBuilder,
        private val nuaStatusBuilder: NUAStatusBuilder,
        private val legacyRequestNUABuilder: LegacyRequestNUABuilder,
        private val requestNUABuilder: RequestNUABuilder,
        private val updateNUABuilder: UpdateNUABuilder,
        private val mrtModelStateManager: MRTModelStateManager,
        private val featureFlagRepository: FeatureFlagRepository
) {

    /**
     * Function that will return the NUA Status for a specific Trip.
     *
     * @param tripId confirmation number for trip
     */
    fun getTripNUAStatus(
            tripId: String
    ): MRTModelState<NUATripStatusModel> = mrtModelStateManager.mrtModelState(
            model = { nuaStatusDao.nuaTripStatusFlow(tripId) },
            modelBuilder = {
                if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_TRIPS_NUA_DTT_FEATURE)) {
                    nuaStatusBuilder.buildTripNUAStatus(tripId, it)
                } else {
                    legacyNUAStatusBuilder.buildTripNUAStatus(tripId, it)
                }
            },
            persist = { nuaStatusDao.insert(it) },
            cacheKey = "SNATripStatusModel $tripId"
    )

    /**
     * Function to request the builder to cancel NUA Request for a specific trip.
     * @param propertyId - confirmation number of the trip
     * @param tripId - tripId for the trip
     */
    suspend fun cancelNUARequest(
            propertyId: String,
            tripId: String
    ): LoadingState<Unit> {
        return if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_TRIPS_NUA_DTT_FEATURE)) {
            val tripDetails = tripDetailsDao.getTripDetails(tripId)
            cancelNUABuilder.submitCancelNUARequest(
                    confirmationNumber = tripId,
                    propertyId = propertyId,
                    orderRevisionNumber = tripDetails?.orderRevisionNumber.getOrDefault(),
                    reservationRevisionNumber = tripDetails?.reservationRevisionNumber.getOrDefault(1),
                    sourceOfRate = tripDetails?.sourceOfRate,
                    uxlMigrationStatus = tripDetails?.uxlMigrationStatus
            ).mapToLoadingState()
        } else {
            legacyCancelNUABuilder
                    .submitCancelNUARequest(
                            confirmationNumber = tripId,
                            itemId = tripItemIdFromDao(tripId)
                    ).mapToLoadingState()
        }
    }

    /**
     * Function to request that the builder submit the user's upgrade requests.
     *
     * @param tripId - Confirmation number for the trip
     * @param propertyId - ID for the associated property
     * @param selectedUpgrades - the upgrades requested for NUA
     * @param isUpdateRequest - check whether we have to call Update Request or only Request
     */
    suspend fun submitNUARequest(
            tripId: String,
            propertyId: String,
            selectedUpgrades: List<String>,
            isUpdateRequest: Boolean = false,
    ): LoadingState<Unit> =
            if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_TRIPS_NUA_DTT_FEATURE)) {
                val tripDetails = tripDetailsDao.getTripDetails(tripId)
                val awardRoomTypes = selectedUpgrades.map { it }
                val transactionTripId = tripDetails?.orderTransactionTripId(tripId).orEmpty()

                if (isUpdateRequest) {
                    updateNUABuilder.submitTripNUAUpdateOrder(
                            tripId = transactionTripId,
                            propertyId = propertyId,
                            reservationRevisionNumber = tripDetails?.reservationRevisionNumber.getOrDefault(1),
                            orderRevisionNumber = tripDetails?.orderRevisionNumber,
                            selectedUpgrades = awardRoomTypes,
                            uxlMigrationStatus = tripDetails?.uxlMigrationStatus
                    ).mapToLoadingState()
                } else {
                    requestNUABuilder.submitNUATripRequest(
                            tripId = transactionTripId,
                            propertyId = propertyId,
                            reservationRevisionNumber = tripDetails?.reservationRevisionNumber.getOrDefault(1),
                            orderRevisionNumber = tripDetails?.orderRevisionNumber,
                            sourceOfRate = tripDetails?.sourceOfRate,
                            selectedUpgrades = awardRoomTypes,
                            uxlMigrationStatus = tripDetails?.uxlMigrationStatus
                    ).mapToLoadingState()
                }
            } else {
                legacyRequestNUABuilder.submitNUATripRequest(
                        confirmationNumber = tripId,
                        itemId = tripItemIdFromDao(tripId),
                        selectedUpgrades = selectedUpgrades
                ).mapToLoadingState()
            }

    /**
     * Quick access into the NUA Status item from the Dao, for use on the SNARequestFlow
     * This avoids us having to pass in the stay dates and we only care about what is cached.
     *
     * @param tripId - confirmation number of the trip
     */
    suspend fun getNUAStatusFromDao(tripId: String): NUATripStatusModel? {
        return nuaStatusDao.nuaTripStatusFlow(tripId).firstOrNull()
    }

    /**
     * Function to be used to request the NUA be hidden from the user
     */
    suspend fun hideNUAMessages(tripId: String) {
        nuaStatusDao.nuaTripStatusFlow(tripId).firstOrNull()?.let {
            val update = it.copy(
                    hideNUAStatus = true
            ).copyModelInfo(it)
            nuaStatusDao.update(update)
        }
    }

    private suspend fun tripItemIdFromDao(confirmationNumber: String) =
            tripsDao.getTrips(TripStatus.ACTIVE)
                    ?.getTripById(confirmationNumber)?.itemId.orEmpty()

}
