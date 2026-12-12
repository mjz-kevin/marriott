package com.marriott.mrt.v10.core.persistence.daos.qr

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.qr.QRModel

/**
 *  DAO for accessing QRCode in Member Card Screen
 */
@Dao
interface QRDao : BaseDao<QRModel> {

    /**
     * Get the Count of unexpired and unused QRCodes
     */
    @Query("SELECT COUNT(*) FROM QRModel WHERE expirationDateTime > :currentTimeMillis AND isUsed == 0")
    suspend fun getCount(currentTimeMillis: Long): Int

    /**
     * Get a valid QRCode which is not expired and unused.
     */
    @Query("SELECT * FROM QRModel WHERE expirationDateTime > :currentTimeMillis AND isUsed == 0")
    fun getQRCode(currentTimeMillis: Long): QRModel?

    /**
     * Delete all the QRCodes which are expired or used
     */
    @Query("DELETE FROM QRModel WHERE expirationDateTime < :currentTimeMillis OR isUsed == 1")
    suspend fun deleteExpiredNUsedQR(currentTimeMillis: Long)

    /**
     * Delete all the data
     */
    @Query("DELETE FROM QRModel")
    suspend fun clearAll()
}
