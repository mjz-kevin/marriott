package com.marriott.mrt.v10.core.persistence.models.exchange_rate

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Represents a set of exchange rates, typically retrieved from a remote source and cached locally.
 *
 * This entity stores a list of [ExchangeRateUsdModel] objects, each representing an exchange rate between
 * the base currency (USD) and a destination currency. The set itself is identified by a unique key.
 *
 * @property exchangeRateSetKey The primary key for this entity in the database. Defaults to "ExchangeRateSetModel".
 * @property exchangeRates The list of [ExchangeRateUsdModel] objects representing the exchange rates within this set.
 *                         Defaults to an empty list.
 * @constructor Creates an [ExchangeRateSetModel] instance.
 */
@Entity
data class ExchangeRateSetModel(
        @PrimaryKey
        val exchangeRateSetKey: String = "ExchangeRateSetModel",
        val exchangeRates: List<ExchangeRateUsdModel> = emptyList()
) : BaseModel(currentModelVersion = 1)
