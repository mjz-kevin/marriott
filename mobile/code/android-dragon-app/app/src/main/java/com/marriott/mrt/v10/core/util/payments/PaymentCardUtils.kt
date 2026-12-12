package com.marriott.mrt.v10.core.util.payments

import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.Expiration
import com.marriott.mrt.v10.core.util.DateUtils.isInFuture
import com.marriott.mrt.v10.core.util.DateUtils.setToLastDayOfMonth
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.ValidationUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolverImpl.Companion.CARD_EXPIRY_FORMATTER
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date

/**
 * Utility class for handling payment card information.
 */
object PaymentCardUtils {

    private const val CREDIT_CARD_NUMBER_MIN_LENGTH = 17 // 14 #s + 3 spaces
    private const val CREDIT_CARD_NUMBER_MIN_LENGTH_AMEX = 15 // 13 #s + 2 spaces

    private const val CVV_MIN_LENGTH = 3
    private const val CVC_MIN_LENGTH_AMEX = 4

    private const val EXPIRATION_DATE_FORMAT = "^(0[1-9]|1[0-2])\\/([0-9]{2})\$"

    /**
     * Formats a credit card number with the correct spacing between groups of 4 digits.
     * ex. 0000 0000 0000 0000
     *
     * For AMEX cards formats differently (4 6 5).
     * ex. 0000 000000 00000
     */
    fun formatCreditCardNumber(cardNumber: String, cardTypeCode: String?): String {
        val clean = cardNumber.replace(" ", "")
        return when (clean.length) {
            in 0..4 -> clean
            in 5..8 -> "${clean.substring(0, 4)} ${clean.substring(4)}"
            else ->
                // format AMEX card number
                if (CreditCardType.AMERICAN_EXPRESS.code.equals(cardTypeCode, true)) {
                    if (clean.length <= 10) {
                        "${clean.substring(0, 4)} ${clean.substring(4)}"
                    } else {
                        "${clean.substring(0, 4)} ${clean.substring(4, 10)} ${clean.substring(10)}"
                    }
                } else {
                    if (clean.length <= 12) {
                        "${clean.substring(0, 4)} ${clean.substring(4, 8)} ${clean.substring(8)}"
                    } else {
                        "${clean.substring(0, 4)} ${
                            clean.substring(4, 8)
                        } ${clean.substring(8, 12)} ${clean.substring(12)}"
                    }
                }
        }
    }

    /**
     * Determines if the credit card number meets the minimum length requirement, based on card type.
     */
    fun isCompleteCreditCardNumber(cardNumber: String, cardTypeCode: String?) =
            cardNumber.length >=
                    if (CreditCardType.AMERICAN_EXPRESS.code.equals(cardTypeCode, true)) {
                        CREDIT_CARD_NUMBER_MIN_LENGTH_AMEX
                    } else {
                        CREDIT_CARD_NUMBER_MIN_LENGTH
                    }

    /**
     * Formats with the "/" delimiter between the MM/YY of the expiration date
     * when the min character requirement is met.
     * ex. MM/yy -> 09/21
     */
    fun formatExpirationDate(expDate: String) =
            if (expDate.length >= 3 && !expDate.contains("/")) {
                "${expDate.substring(0, 2)}/${expDate.substring(2)}"
            } else {
                expDate
            }

    /**
     * Parses an expiration date from the [expiryDate] String using the [dateParser] format
     * and returns an [Expiration] object.
     */
    fun getExpirationObject(expiryDate: String, dateParser: SimpleDateFormat): Expiration? {
        return try {
            val expiryCal = dateParser.parse(expiryDate)?.toCalendar()
            expiryCal?.let {
                Expiration().apply {
                    month = expiryCal[Calendar.MONTH] + 1
                    year = expiryCal[Calendar.YEAR]
                }
            }
        } catch (e: ParseException) {
            null
        }
    }

    /**
     * Determines if the string matches the MM/YY date format and is a future date.
     */
    fun isValidExpirationDate(expDate: String) =
            ValidationUtils.isInputValid(expDate, EXPIRATION_DATE_FORMAT) &&
                    getCCExpiryDate(expDate)?.isInFuture() == true

    /**
     * Converts MM/YY date format into a Date object on the last day of the month at 11:59:59.999 PM.
     */
    private fun getCCExpiryDate(dateString: String): Date? =
            CARD_EXPIRY_FORMATTER.parse(dateString)?.setToLastDayOfMonth()

    /**
     * Takes in Year and Month and outputs a Date Representation
     * for last day of provide month in the provided year.
     *
     * Accounts for the offset in indices where Jan is 0.
     */
    fun getCCExpiryDate(expMonth: Int, expYear: Int): Date =
            Calendar.getInstance().apply {
                set(Calendar.YEAR, expYear)
                set(Calendar.MONTH, expMonth - 1)
            }.setToLastDayOfMonth().time

    /**
     * Determines if a credit card is expired based on its expiration date.
     *
     * @param expMonth the month the credit card expires
     * @param expYear the year the credit card expires
     */
    fun isCCExpired(expMonth: Int, expYear: Int): Boolean =
            Calendar.getInstance().time.after(getCCExpiryDate(expMonth, expYear))

    /**
     * Determines if the CVV / CVC code meets the correct length requirement, based on card type.
     */
    fun isCompleteCvv(cvv: String, cardTypeCode: String?) =
            cvv.length ==
                    if (CreditCardType.AMERICAN_EXPRESS.code.equals(cardTypeCode, true)) {
                        CVC_MIN_LENGTH_AMEX
                    } else {
                        CVV_MIN_LENGTH
                    }

    /**
     * Returns a credit card string masked with the appropriate amount and format of "•" based on card type.
     * Example AMEX: "•••• •••••• •1234"
     * Example VISA: "•••• •••• •••• 1234"
     *
     * @param lastFour the last four digits of the card that will be shown at the end of the masked number
     * @param cardTypeCode the optional card type code - common formatting ("•••• •••• •••• 1234") will be used if not provided
     */
    fun getMaskedCCNumber(lastFour: String, cardTypeCode: String?): String {
        return if (CreditCardType.AMERICAN_EXPRESS.code.equals(cardTypeCode, true)) {
            "•••• •••••• •$lastFour"
        } else {
            "•••• •••• •••• $lastFour"
        }
    }
}
