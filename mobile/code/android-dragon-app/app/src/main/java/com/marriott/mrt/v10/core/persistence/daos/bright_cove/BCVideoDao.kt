package com.marriott.mrt.v10.core.persistence.daos.bright_cove

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.networking.bright_cove.BCVideoModel
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import kotlinx.coroutines.flow.Flow

@Dao
interface BCVideoDao : BaseDao<BCVideoModel> {
    @Query("SELECT * FROM BCVideoModel WHERE id = :videoId")
    fun getVideoContent(videoId: String): Flow<BCVideoModel?>
}
