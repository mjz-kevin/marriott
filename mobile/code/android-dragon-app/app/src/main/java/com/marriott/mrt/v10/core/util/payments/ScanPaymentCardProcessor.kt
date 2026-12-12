package com.marriott.mrt.v10.core.util.payments

import androidx.core.text.isDigitsOnly
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.removeWhitespace
import com.marriott.mrt.core.util.IntegerConstants
import com.marriott.mrt.core.util.StringConstants
import org.apache.commons.lang3.StringUtils
import java.lang.Exception
import java.text.CharacterIterator
import java.text.StringCharacterIterator
import java.util.HashSet

/**
 * Class used to process string data from scan credit cards to get valid credit card number, expiration date,
 * and card provider data.
 */
object ScanPaymentCardProcessor {
    private const val CREDIT_CARD_NUMBER_MIN_LENGTH = 13
    private val intervalLookup: Map<Pair<String, String>, CreditCardType> = mapOf(
            Pair("2221", "2720") to CreditCardType.MASTERCARD, // MasterCard 2-series
            Pair("300", "305") to CreditCardType.DINERS_CLUB, // Diners Club (Discover)
            Pair("309", "309") to CreditCardType.DINERS_CLUB, // Diners Club (Discover)
            Pair("34", "34") to CreditCardType.AMERICAN_EXPRESS, // AmEx
            Pair("3528", "3589") to CreditCardType.JAPANESE_CREDIT_BUREAU, // JCB
            Pair("36", "36") to CreditCardType.DINERS_CLUB, // Diners Club (Discover)
            Pair("37", "37") to CreditCardType.AMERICAN_EXPRESS, // AmEx
            Pair("38", "39") to CreditCardType.DINERS_CLUB, // Diners Club (Discover)
            Pair("4", "4") to CreditCardType.VISA, // Visa
            Pair("50", "50") to CreditCardType.MASTERCARD, // MasterCard - Maestro
            Pair("51", "55") to CreditCardType.MASTERCARD, // MasterCard
            Pair("56", "59") to CreditCardType.MASTERCARD, // MasterCard - Maestro
            Pair("6011", "6011") to CreditCardType.DISCOVER, // Discover
            Pair("61", "61") to CreditCardType.MASTERCARD, // MasterCard - Maestro
            Pair("62", "62") to CreditCardType.DISCOVER, // China UnionPay (Discover)
            Pair("63", "63") to CreditCardType.MASTERCARD, // MasterCard - Maestro
            Pair("644", "649") to CreditCardType.DISCOVER, // Discover
            Pair("65", "65") to CreditCardType.DISCOVER, // Discover
            Pair("66", "69") to CreditCardType.MASTERCARD, // MasterCard - Maestro
            Pair("88", "88") to CreditCardType.DISCOVER, // China UnionPay (Discover)
    )

    /**
     * Removes any spaces on the string and checks if string is a valid credit card using [CREDIT_CARD_NUMBER_MIN_LENGTH], [isDigitsOnly] and [checkLuhnAlgorithm]
     * functions
     *
     * @param data
     * @return
     */
    fun isCreditCardNumber(data: String?): Boolean {
        return data?.let {
            val dataEdited = data.removeWhitespace()
            val b1 = dataEdited.length >= CREDIT_CARD_NUMBER_MIN_LENGTH
            val allDigits = dataEdited.isDigitsOnly()
            val b2 = checkLuhnAlgorithm(dataEdited)
            b1 && allDigits && b2
        }.getOrFalse()
    }

    /**
     * Determines if the string is a valid expiration date.
     *
     * @param data
     * @return String if valid otherwise null
     */
    fun getCreditCardExpiryDate(data: String?): String? {
        if (data != null) {
            if (data.contains(StringConstants.BACK_SLASH_STRING)) {
                for (da in data.split(StringUtils.SPACE.toRegex()).toTypedArray()) {
                    if (da.replace(StringConstants.BACK_SLASH_STRING, StringUtils.EMPTY).isDigitsOnly() &&
                            (da.length == IntegerConstants.INDEX_FIVE || da.length == IntegerConstants.INDEX_SEVEN)
                    ) {
                        val split = da.split(StringConstants.BACK_SLASH_STRING.toRegex()).toTypedArray()
                        if (split.size == 2) {
                            var month = 13
                            try {
                                month = split[0].toInt()
                            } catch (e: Exception) {
                            }
                            return if (month <= 12) da else null
                        }
                    }
                }
            }
        }
        return null
    }

    /**
     * Uses the Luhn algorithm to check the validity of the [cardNumber].
     *
     * @param cardNumber
     * @return
     */
    private fun checkLuhnAlgorithm(cardNumber: String?): Boolean {
        var evenDigit = 0
        var sumOfDigits = 0
        val sums = arrayOf(
                intArrayOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9),
                intArrayOf(0, 2, 4, 6, 8, 1, 3, 5, 7, 9)
        )
        val iter: CharacterIterator = StringCharacterIterator(cardNumber)
        var c = iter.last()
        while (c != CharacterIterator.DONE) {
            if (!Character.isDigit(c)) {
                return false
            }
            val cInt = c - '0'
            sumOfDigits += sums[evenDigit++ and 0x1][cInt]
            c = iter.previous()
        }
        return sumOfDigits % 10 == 0
    }

    /**
     * based on card number will find possible provider from within
     * the [intervalLookup] list
     *
     * @param cardNumber
     * @return
     */
    fun getCreditCardProvider(cardNumber: String?): CreditCardType {
        return cardNumber?.let {
            val editedCardNumber = it.removeWhitespace()
            val possibleCardTypes = HashSet<CreditCardType>()
            for (entry in intervalLookup) {
                isNumberInInterval(
                        number = editedCardNumber,
                        intervalStart = entry.key.first,
                        intervalEnd = entry.key.second
                ).let { isPossibleCard ->
                    if (isPossibleCard) {
                        possibleCardTypes.add(entry.value)
                    }
                }
            }
            return when {
                possibleCardTypes.size == IntegerConstants.INDEX_ONE -> {
                    possibleCardTypes.iterator().next()
                }

                else -> {
                    CreditCardType.UNKNOWN
                }
            }
        } ?: CreditCardType.UNKNOWN
    }

    /**
     * Determines if [number] is within the intervals of those from the [intervalLookup]
     * credit card provider list
     *
     * @param number card number string
     * @param intervalStart card provider start
     * @param intervalEnd card provider end
     * @return
     */
    private fun isNumberInInterval(
            number: String?,
            intervalStart: String,
            intervalEnd: String
    ): Boolean {
        return number?.let {
            val numCompareStart = number.length.coerceAtMost(intervalStart.length)
            val numCompareEnd = number.length.coerceAtMost(intervalEnd.length)
            // number is too low
            (
                    number.substring(IntegerConstants.INDEX_ZERO, numCompareStart).toInt() >= intervalStart
                            .substring(0, numCompareStart).toInt() && // number is too high
                            number.substring(IntegerConstants.INDEX_ZERO, numCompareEnd)
                                    .toInt() <= intervalEnd.substring(IntegerConstants.INDEX_ZERO, numCompareEnd)
                            .toInt()
                    )
        }.getOrFalse()
    }
}
