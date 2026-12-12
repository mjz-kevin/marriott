package com.marriott.mrt.v10.core.persistence.daos.search

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.search.PickUpWhereYouLeftOffModel
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_THIRTY_DAYS
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store PUWYLO (Pick Up Where You Left Off) data.
 *
 * Documentation on behaviors of PUWYLO can be found here:
 * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/395739889/PUWYLO+Technical+Summary
 */
@Dao
interface PickUpWhereYouLeftOffDao : BaseDao<PickUpWhereYouLeftOffModel> {

    companion object {
        private val PUWYLO_MIN_TIME
            get() = System.currentTimeMillis() - 1000 * CACHE_EXP_THIRTY_DAYS

        private const val CUSTOMER_ID_OR_NULL = "(customerId = :customerId OR customerId IS NULL)"
    }

    /**Checks the active trips to ensure user does not have an active booking for this property(for example, a user abandoned the cart on app, but later booked via web).
    We do not want to show the user a record they have already booked**/
    @Query(
            " DELETE FROM PickUpWhereYouLeftOffModel WHERE $CUSTOMER_ID_OR_NULL" +
                    "AND dateCreated = (SELECT dateCreated FROM PickUpWhereYouLeftOffModel) > :minPickUpWhereYouLeftOffTime " +
                    "OR propertyCode IN (:propertyCodes)"
    )
    fun deleteInvalidRecords(
            customerId: String,
            propertyCodes: List<String>,
            minPickUpWhereYouLeftOffTime: Long = PUWYLO_MIN_TIME
    )

    @Query(
            " DELETE FROM PickUpWhereYouLeftOffModel WHERE $CUSTOMER_ID_OR_NULL"
    )
    fun deletePickUpWhereYouLeftOffRecord(customerId: String)

    @Query(
            "SELECT * FROM PickUpWhereYouLeftOffModel WHERE $CUSTOMER_ID_OR_NULL" +
                    "AND startDate > :currentDate " +
                    "ORDER BY dateCreated DESC" +
                    " LIMIT 1"
    )
    fun getPickUpWhereYouLeftOffItem(
            customerId: String,
            currentDate: Long
    ): Flow<PickUpWhereYouLeftOffModel>

}
