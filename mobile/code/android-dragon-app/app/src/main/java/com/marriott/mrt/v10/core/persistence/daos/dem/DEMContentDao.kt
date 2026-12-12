package com.marriott.mrt.v10.core.persistence.daos.dem

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.util.LocaleUtils
import kotlinx.coroutines.flow.Flow

/**
 * Class to manage DEM Content( Dynamic Experience Manager content) in the Room DB
 */
@Dao
interface DEMContentDao : BaseDao<DEMModel> {

    @Query("Select * from DEMModel where adobeTargetKey =:targetKey and contentLocale = :language")
    fun getDynamicContent(targetKey: String, language: String = LocaleUtils.getDeviceLanguage()): Flow<DEMModel>

    @Query("Select * from DEMModel where adobeTargetKey in (:targetKeys) and contentLocale = :language")
    fun getDynamicContent(
            targetKeys: List<String>,
            language: String = LocaleUtils.getDeviceLanguage()
    ): Flow<List<DEMModel>>

    @Query("Delete from DEMModel")
    suspend fun clear()

    @Query(
            "Select * from DEMModel where adobeTargetKey =:targetKey and contentLocale = :language and sourceIdentifier = :sourceIdentifier and sourceSystem = 'cobrand'"
    )
    fun getCobrandContent(
            targetKey: String,
            sourceIdentifier: String,
            language: String = LocaleUtils.getDeviceLanguage()
    ): Flow<DEMModel>
}
