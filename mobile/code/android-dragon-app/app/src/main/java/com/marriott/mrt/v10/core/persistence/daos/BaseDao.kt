package com.marriott.mrt.v10.core.persistence.daos

import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Update
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Should be extended by all Data Access Objects (DAOs). A Dao is used to access and update Model data in the Model Room
 * database. This class provides common helper methods for these interactions.
 *
 * @param <T>
 * the type of Model for this Dao
</T> */
interface BaseDao<T : BaseModel> {
    /**
     * Insert a model in the database.
     *
     * @param baseModel
     * the model to be inserted.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(baseModel: T)

    /**
     * Insert an array of models in the database.
     *
     * @param baseModels
     * the models to be inserted.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(baseModels: List<T>)

    /**
     * Update a model from the database.
     *
     * @param baseModel
     * the model to be updated
     *
     * @return Int the number of rows updated
     */
    @Update
    suspend fun update(baseModel: T): Int

    /**
     * Update an array of models from the database.
     *
     * @param baseModels
     * the models to be updated
     */
    @Update
    suspend fun update(baseModels: List<T>)

    /**
     * Delete a model from the database
     *
     * @param model
     * the model to be deleted
     */
    @Delete
    suspend fun delete(model: T)

    /**
     * Delete an array of models from the database
     *
     * @param models
     * the models to be deleted
     */
    @Delete
    suspend fun delete(models: List<T>)

    /**
     * Method inserts the row in database and returns the id
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAndReturnId(baseModel: T): Long
}
