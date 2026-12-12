package com.marriott.mrt.v10.core.util

import android.content.Context
import android.icu.text.DecimalFormat
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.toNumericDigitsOnly
import com.marriott.mrt.core.resolver.MRTContentResolver

object NumberAbbreviationUtils {

    private const val THOUSAND = 1000.0
    private const val MILLION = 1000000.0
    private const val BILLION = 1000000000.0

    private val df by lazy { DecimalFormat("#.#") }

    /**
     * Function to short format numeric string.
     * 235 -> 235
     * 1,235 -> 1.2K
     * 6,271,235 -> 6.2M
     * 93,246,571,235 -> 93.2B
     *
     * @param numericString String to parse.
     * @return Short formatted string.
     */
    fun MRTContentResolver.abbreviateNumber(numericString: String?): String? {
        return numericString?.substringBefore(".")?.toNumericDigitsOnly()?.let {
            try {
                val number = it.toLong().getOrDefault()
                when {
                    number >= BILLION -> "${df.format(number / BILLION)}${getString(R.string.NUMBER_BILLION_SYMBOL)}"
                    number >= MILLION -> "${df.format(number / MILLION)}${getString(R.string.NUMBER_MILLION_SYMBOL)}"
                    number >= THOUSAND -> "${df.format(number / THOUSAND)}${getString(R.string.NUMBER_THOUSAND_SYMBOL)}"
                    else -> number.toString()
                }
            } catch (ex: NumberFormatException) {
                null
            }
        }
    }

    /**
     * Function to short format numeric string.
     * 235 -> 235
     * 1,235 -> 1.2K
     * 6,271,235 -> 6.2M
     * 93,246,571,235 -> 93.2B
     *
     * @param numericString String to parse.
     * @return Short formatted string.
     */
    fun MRTContentResolver.calendarRateAbbreviateNumber(numericString: String?): String? {
        return numericString?.substringBefore(".")?.toNumericDigitsOnly()?.let {
            try {
                val number = it.toLong().getOrDefault()
                when {
                    number >= BILLION -> "${df.format(number / BILLION)}B"
                    number >= MILLION -> "${df.format(number / MILLION)}M"
                    number >= THOUSAND -> "${df.format(number / THOUSAND)}K"
                    else -> number.toString()
                }
            } catch (_: NumberFormatException) {
                null
            }
        }
    }

    /**
     * Function to transform numeric abbreviation strings to be content description safe.
     * ex.
     * 40K Points   ->      40 Thousand Points
     * From 50M     ->      From 50 Million
     * 1.2B         ->      1.2 Billion
     */
    fun Context.abbreviationContentDescription(string: String): String {
        getString(R.string.NUMBER_BILLION_SYMBOL).let {
            if (string.contains(it)) {
                return string.replaceFirst(it, getString(R.string.NUMBER_BILLION_ADA_TEXT))
            }
        }
        getString(R.string.NUMBER_MILLION_SYMBOL).let {
            if (string.contains(it)) {
                return string.replaceFirst(it, getString(R.string.NUMBER_MILLION_ADA_TEXT))
            }
        }
        getString(R.string.NUMBER_THOUSAND_SYMBOL).let {
            if (string.contains(it)) {
                return string.replaceFirst(it, getString(R.string.NUMBER_THOUSAND_ADA_TEXT))
            }
        }
        return string
    }
}
