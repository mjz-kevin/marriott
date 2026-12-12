package com.marriott.mrt.v10.core.persistence.models.exchange_rate

import androidx.room.Entity
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Exchange Rate between two different currencies. Exchange rate can then be used to calculate
 * displayed values.
 */
@Entity(primaryKeys = ["destinationCurrency", "originCurrency"])
data class ExchangeRateModel(
        val destinationCurrency: String,
        val originCurrency: String,
        val exchangeRate: Double
) : BaseModel(currentModelVersion = 1)
