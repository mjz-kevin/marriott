package com.marriott.mrt.v10.core.persistence.models.exchange_rate

/**
 * Represents an exchange rate from USD to another currency, as obtained from a GQL data source.
 *
 * @property destinationCurrency The ISO 4217 currency code of the destination currency (e.g., "EUR", "JPY").
 * @property exchangeRate The exchange rate from 1 USD to the `destinationCurrency`.
 * @property currencyDecimalPoint The decimal precision of the destination currency
 */
data class ExchangeRateUsdModel(
        val destinationCurrency: String,
        val exchangeRate: Int,
        val currencyDecimalPoint: Int,
)
