package com.marriott.mrt.v10.core.repositories.room_details

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.v10.core.persistence.daos.room_details.RoomTypeDetailsDao
import com.marriott.mrt.v10.core.persistence.models.room_details.RoomTypeDetailsModel
import com.marriott.mrt.v10.core.repositories.CachePolicy
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyFifteenMinutes
import com.marriott.mrt.v10.core.repositories.trips.DTTTripsRouter
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * This observer should used when we need to fetch the information about the room features
 */
fun MRTModelState<RoomTypeDetailsModel>.observeRoomTypeDetails(
        hasExpired: CachePolicy = cachePolicyFifteenMinutes,
        shouldRefresh: CachePolicy = cachePolicyFifteenMinutes
): Flow<LoadingState<RoomTypeDetailsModel>> = observe(hasExpired, shouldRefresh)

@Singleton
class RoomDetailsRepository @Inject constructor(
        private val legacyRoomDetailsBuilder: RoomDetailsBuilder,
        private val propertyRoomDetailsBuilder: PropertyRoomDetailsBuilder,
        private val roomTypeDetailsDao: RoomTypeDetailsDao,
        private val stateManager: MRTModelStateManager,
        private val dttTripsRouter: DTTTripsRouter
) {

    /**
     * Returns the Room Type Details based on property code and room type
     */
    fun getRoomTypeDetails(
            propertyCode: String,
            roomTypeId: String
    ): MRTModelState<RoomTypeDetailsModel> =
            stateManager.mrtModelState(
                    model = { roomTypeDetailsDao.getRoomTypeDetails(propertyCode, roomTypeId) },
                    modelBuilder = {
                        dttTripsRouter.routeBuilder(
                                dttCall = {
                                    propertyRoomDetailsBuilder.buildRoomTypeDetails(
                                            propertyCode = propertyCode,
                                            roomTypeId = roomTypeId
                                    )
                                },
                                bauCall = {
                                    legacyRoomDetailsBuilder.buildRoomTypeDetails(
                                            propertyCode = propertyCode,
                                            roomTypeId = roomTypeId
                                    )
                                },
                                propertyCode = propertyCode
                        )
                    },
                    persist = { roomTypeDetailsDao.insert(it) },
                    cacheKey = "$propertyCode $roomTypeId RoomTypeDetailsModel"
            )
}
