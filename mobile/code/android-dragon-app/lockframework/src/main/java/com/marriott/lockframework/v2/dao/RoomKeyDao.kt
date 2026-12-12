package com.marriott.lockframework.v2.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.lockframework.v2.model.RoomKey
import kotlinx.coroutines.flow.Flow

@Dao
interface RoomKeyDao {

    @Query("SELECT * FROM RoomKey")
    fun getAllKeys(): List<RoomKey>

    @Query("SELECT * FROM RoomKey WHERE vendor = :vendor")
    fun getKeysForVendor(vendor: MobileKeyVendor): List<RoomKey>

    @Query("SELECT * FROM RoomKey WHERE confirmationNumber = :confirmationNumber")
    fun getKeyForConfirmationNumber(confirmationNumber: String): RoomKey?

    @Query("SELECT * FROM RoomKey WHERE confirmationNumber = :confirmationNumber")
    fun getKeyForConfirmationNumberFlow(confirmationNumber: String): Flow<RoomKey?>

    @Query("SELECT * FROM RoomKey WHERE confirmationNumber in (:confirmationNumberList)")
    fun getKeysForConfirmationNumbersFlow(confirmationNumberList: List<String>): Flow<List<RoomKey>>

    @Query("DELETE FROM RoomKey WHERE vendor = :vendor")
    fun deleteKeysForVendor(vendor: MobileKeyVendor)

    @Query("DELETE FROM RoomKey WHERE confirmationNumber = :confirmationNumber")
    fun deleteKeyForConfirmationNumber(confirmationNumber: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(vararg keys: RoomKey)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertKeys(keys: List<RoomKey>)
}
