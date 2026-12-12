package com.marriott.mrt.v10.features.booking.common

import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getEnumValue
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import java.util.Currency
import java.util.Locale

/**
 * Helper Class that uses the java Currency library
 *
 * Looks like that library pulls from ISO 4217 currency codes. Here are the different symbols. Seems like we should be safe to use this library.
 * ISO 4217 - https://www.xe.com/iso4217.php
 * symbols - https://www.xe.com/symbols/
 */
object CurrencyUtils {

    /**
     * Get the currency symbol based on the the [currencyCode]
     * and Locale if code is not a [CurrencyType].
     *
     * First we check the hard-coded enum so that we match iOS,
     * only if we can't find it we check the Java library.
     *
     * if the library returns the code instead of the symbol then we return null.
     */
    fun getCurrencySymbol(currencyCode: String?) =
        currencyCode?.uppercase()?.let { currency ->
            currency.getEnumValue<CurrencyType>()?.symbol
                ?: runCatching { Currency.getInstance(currencyCode) }
                    .getOrNull()
                    ?.getSymbol(Locale.getDefault())
                    .takeIf {
                        // default value is currency code if symbol is empty
                        // if symbol is the same as the currency code return nothing
                        it != currency
                    }
        }

    /**
     * Returns a per-night currency label, or per-room-per-night for multi-room bookings.
     */
    fun getCurrencyLabel(
        contentResolver: MRTContentResolver,
        originCurrency: String,
        isMultiRoom: Boolean,
    ): String {
        val formatResId = if (isMultiRoom) {
            R.string.CURRENCY_PER_ROOM_PER_NIGHT
        } else {
            R.string.CURRENCY_PER_NIGHT
        }
        return contentResolver.getString(formatResId, originCurrency)
    }
}
