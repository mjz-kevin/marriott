package com.marriott.mrt.v10.core.persistence.daos.group_reservations

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access group reservation info.
 */
@Dao
interface GroupReservationsDao : BaseDao<GroupReservationModel> {

    /**
     * Get group reservation event details by eventId.
     */
    @Query("SELECT * FROM GroupReservationModel WHERE eventId = :eventId")
    fun getEventDetailsById(eventId: String): Flow<GroupReservationModel?>
}
