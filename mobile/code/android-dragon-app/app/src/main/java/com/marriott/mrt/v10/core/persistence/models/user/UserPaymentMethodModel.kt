package com.marriott.mrt.v10.core.persistence.models.user

import androidx.room.Ignore
import com.marriott.mrt.v10.core.util.payments.CreditCardType
import com.marriott.mrt.v10.core.util.payments.PaymentCardUtils
import java.text.SimpleDateFormat

/**
 * This data model holds the user's payment information
 */
data class UserPaymentMethodModel(
        val id: String, // a unique payment method id
        val customerId: String, // user's rewards number
        val encodedPaymentData: String? = null, // encoded payment information
        val paymentMethodType: String? = null, // Payment Type like Credit Card, Debit Card etc.
        val issuerType: String?, // card type code - V, A, etc.
        val last4DigitCardNumber: String, // Last 4 digits of the card
        val cardNickName: String? = null, // Card nick name
        val purposeCode: String? = null, // Purpose code  of the card - B for Business, P for Pleasure
        val purposeDescription: String? = null, // Name of the Purpose
        val createTimestamp: String? = null, // Creation time
        val updateTimestamp: String? = null, // Update time
        val expMonth: Int, // Expiration Month
        val expYear: Int, // Expiration Year - YYYY
        val isCoBrand: Boolean = false, // Flag to indicate if the instance holds the cobrand card information
        val coBrandIssuerCode: String? = null,
        val coBrandProductCode: String? = null,
        val isPreferred: Boolean = false, // Flag to indicate if the instance holds user's prefer card
        val freedomPayToken: String?,
        val revisionToken: String? = null
) {
    /**
     * @return Card number preview with the last 4 digits.
     */
    val formattedLastFourDigits = "•••• $last4DigitCardNumber"

    @Ignore
    val creditCardType = CreditCardType.getCreditCardTypeFromCode(issuerType)

    /**
     * @return Card Label: card nickname if non-blank OR default back to card purpose if non-blank.
     * The API sometimes returns empty string or " " for cards without nicknames.
     *
     * Can be null in cases of temporary card, which has no nickname or purpose.
     */
    fun getCardLabel(): String? = if (!cardNickName.isNullOrBlank()) {
        cardNickName
    } else if (!purposeDescription.isNullOrBlank()) {
        purposeDescription
    } else {
        null
    }

    /**
     * @return [true] if the credit card has already expired
     */
    fun isExpired(): Boolean = PaymentCardUtils.isCCExpired(expMonth, expYear)

    /**
     * @return [true] if the credit card will be expiring within 1 year
     */
    fun isExpiring(): Boolean = PaymentCardUtils.isCCExpired(expMonth, expYear - 1) && !isExpired()
}

/**
 * Formats card expiry date using a given date formatter. Note that card expiry date does not
 * have date of month component, so the formatter should only use year and month components.
 */
fun UserPaymentMethodModel.formattedExpiryDate(formatter: SimpleDateFormat): String =
        formatter.format(PaymentCardUtils.getCCExpiryDate(expMonth, expYear))
