package com.marriott.mrt.v10.core.util.gql_fragment_extensions

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttMonetaryAmount
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.util.Convert
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice

/**
 * Convert Monetary Amount  to a [RatePrice]
 */
fun AndroidDttMonetaryAmount.toRatePrice(
        code: String? = null,
        description: String? = null
) = try {
    val value = Convert.formatToDecimalPlaces(
            amount.toString().toDoubleOrNull(),
            decimalPoint
    )

    //TODO Only one currency is supported in DTT check and remove this local currency
    RatePrice(
            originCurrency = currency,
            localCurrency = currency,
            originValue = value,
            localValue = value,
            code = code,
            description = description
    )
} catch (e: Exception) {
    TLogger.e("MonetaryAmount", e.message)
    null
}
