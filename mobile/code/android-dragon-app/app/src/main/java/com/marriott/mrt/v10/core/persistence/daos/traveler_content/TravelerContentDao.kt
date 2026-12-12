package com.marriott.mrt.v10.core.persistence.daos.traveler_content

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.traveler_content.TravelerDestinationModel
import kotlinx.coroutines.flow.Flow

@Dao
interface TravelerContentDao : BaseDao<TravelerDestinationModel> {

    @Query("SELECT * FROM TravelerDestinationModel WHERE countryCode = :countryCode ORDER BY destinationType")
    fun getTravelerDestinations(
            countryCode: String
    ): Flow<List<TravelerDestinationModel>>
}
