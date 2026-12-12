package com.marriott.mrt.v10.core.persistence.daos.user

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.payment.PaymentMethodsModel
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentMethodDao : BaseDao<PaymentMethodsModel> {

    @Query("SELECT * FROM PaymentMethodsModel WHERE id = :id")
    fun paymentMethodsByIdFlow(id: String): Flow<PaymentMethodsModel?>

    @Query("DELETE FROM PaymentMethodsModel WHERE id = :id")
    suspend fun deletePaymentMethodsById(id: String)

    /**
     * Delete all the data
     */
    @Query("DELETE FROM PaymentMethodsModel")
    suspend fun clearAll()
}
