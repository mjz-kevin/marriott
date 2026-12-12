package com.marriott.mrt.v10.core.repositories.group_reservations

import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GroupsReslinkType
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.v10.core.persistence.daos.group_reservations.GroupReservationsDao
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupEventType
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyFifteenMinutes
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Generic Policies for GroupReservationsRepository
 */
private val expirePolicy = cachePolicyFifteenMinutes
private val refreshPolicy = cachePolicyFifteenMinutes

/**
 * This observer should used when we need to fetch the information about a group reservation
 */
fun MRTModelState<GroupReservationModel>.observeEventDetails(): Flow<LoadingState<GroupReservationModel>> = observe(
    expirePolicy,
    refreshPolicy
)

@Singleton
class GroupReservationsRepository @Inject constructor(
    private val groupReservationsBuilder: GroupReservationsBuilder,
    private val dttGroupReservationsBuilder: DTTGroupReservationsBuilder,
    private val groupReservationsDao: GroupReservationsDao,
    private val mrtModelStateManager: MRTModelStateManager,
    private val featureFlagRepository: FeatureFlagRepository,
) {

    /**
     * Get details for a group reservation event from an event ID and reslink type
     */
    fun getEventDetails(
        eventId: String,
        eventType: GroupsReslinkType
    ): MRTModelState<GroupReservationModel> = mrtModelStateManager.mrtModelState(
        model = {
            groupReservationsDao.getEventDetailsById(eventId)
        },
        modelBuilder = {
            if (featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_DTT_GROUPS_RESLINK_FEATURE
                )
            ) {
                dttGroupReservationsBuilder.buildEventDetails(
                    eventId = eventId,
                    eventType = GroupEventType.fromGroupsReslinkType(eventType)
                )
            } else {
                groupReservationsBuilder.buildEventDetails(
                    eventId = eventId,
                    eventType = eventType
                )
            }
        },
        persist = {
            groupReservationsDao.insert(it)
        },
        cacheKey = "$eventId GroupReservationModel"
    )
}
