package com.marriott.mrt.v10.core.persistence.daos.exchange_rate

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.exchange_rate.ExchangeRateModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao for currency conversions between various currencies.
 */
@Deprecated("This has been replaced with ExchangeRateSetDao as part of DTT currency conversion [APP-35789]")
@Dao
interface ExchangeRateDao : BaseDao<ExchangeRateModel> {

    @Query(
            "SELECT * FROM ExchangeRateModel WHERE destinationCurrency = :destinationCurrency AND originCurrency = :originCurrency LIMIT 1"
    )
    fun getExchangeRateFlow(destinationCurrency: String, originCurrency: String): Flow<ExchangeRateModel>
}
