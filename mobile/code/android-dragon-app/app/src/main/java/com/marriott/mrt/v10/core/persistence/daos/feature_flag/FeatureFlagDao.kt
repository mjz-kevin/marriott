package com.marriott.mrt.v10.core.persistence.daos.feature_flag

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagModelUpdate
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access feature flag data
 */
@Dao
interface FeatureFlagDao : BaseDao<FeatureFlagModel> {

    @Query("SELECT * FROM FeatureFlagModel WHERE flagName = :flagName")
    fun featureFlag(flagName: String): FeatureFlagModel?

    @Query("SELECT * FROM FeatureFlagModel WHERE flagName = :flagName")
    fun featureFlagFlow(flagName: String): Flow<FeatureFlagModel?>

    @Query("SELECT * FROM FeatureFlagModel WHERE flagName IN (:flagNames)")
    suspend fun featureFlags(flagNames: List<String>): List<FeatureFlagModel>

    @Query("SELECT * FROM FeatureFlagModel WHERE flagName IN (:flagNames)")
    fun featureFlagsFlow(flagNames: List<String>): Flow<List<FeatureFlagModel>>

    @Query("SELECT * FROM FeatureFlagModel")
    fun allFeatureFlagsFlow(): Flow<List<FeatureFlagModel>>

    @Query("DELETE FROM FeatureFlagModel WHERE flagName NOT IN (:supportedFlagNames)")
    suspend fun deleteUnsupportedFeatureFlags(supportedFlagNames: List<String>)

    @Update(entity = FeatureFlagModel::class)
    suspend fun updateFeatureFlagModel(featureFlagModelUpdate: FeatureFlagModelUpdate): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE, entity = FeatureFlagModel::class)
    suspend fun insertFeatureFlagModel(featureFlagModelUpdate: FeatureFlagModel)
}
