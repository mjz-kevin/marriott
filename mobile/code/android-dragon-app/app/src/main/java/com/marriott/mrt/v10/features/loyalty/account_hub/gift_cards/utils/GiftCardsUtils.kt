package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.utils

import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardModel
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardStatus
import com.marriott.mrt.v10.features.booking.common.CurrencyUtils
import java.text.DecimalFormat

/**
 * object class for gift cards related utility methods
 */
object GiftCardsUtils {
    const val CARD_EXPIRING_SOON_DURATION = 90 //expiry is within 90 days is treated as soon
    private const val GIFT_CARD_CHUNK = 4
    private const val ISO_PREFIX_LENGTH = 4

    /**
     * Builds a masked card number from the combined card key (ISO + serial number),
     * aligned with the iOS implementation.
     *
     * @param cardNumber the combined card key (cardISO + serialNumber, e.g. "603628259778580")
     * @return masked card number in the format "XXXX••Y•" where X = first 4 digits (ISO prefix),
     *         Y = last digit (serial number suffix), or null if input is null/empty
     */
    fun getMaskedCardNumber(cardNumber: String?): String? {
        if (cardNumber.isNullOrEmpty()) return null
        return "${cardNumber.take(ISO_PREFIX_LENGTH)}••${cardNumber.takeLast(1)}•"
    }

    private fun getCurrencySymbol(currencyCode: String?): String? {
        return try {
            if (!currencyCode.isNullOrEmpty()) {
                CurrencyUtils.getCurrencySymbol(currencyCode) ?: ""
            } else {
                ""
            }
        } catch (_: Exception) {
            ""
        }
    }

    // Breaks up every 4 chars and adds a space
    internal fun String.chunkAndJoin() = this.chunked(GIFT_CARD_CHUNK).joinToString(" ")

    /**
     * Returns the string resource ID for the given [GiftCardStatus].
     *
     * @param cardStatus the status of the gift card, may be null
     * @param hasHoldNotLost true if the card is on hold but not lost
     * @return a string resource ID that corresponds to the provided status
     */
    @StringRes
    fun getCardStatusLabel(
        cardStatus: GiftCardStatus?,
        hasHoldNotLost: Boolean
    ): Int {
        return when (cardStatus) {
            GiftCardStatus.ACTIVE -> R.string.DIGITAL_WALLET_GIFT_CARDS_STATUS_ACTIVE
            GiftCardStatus.CANCELED,
            GiftCardStatus.CANCELLED_FOR_REMITTANCE -> R.string.DIGITAL_WALLET_GIFT_CARDS_STATUS_CANCELED
            GiftCardStatus.DEAD -> R.string.DIGITAL_WALLET_GIFT_CARDS_STATUS_DEAD
            GiftCardStatus.EXPIRED -> R.string.DIGITAL_WALLET_GIFT_CARDS_STATUS_EXPIRED
            GiftCardStatus.FRAUD -> R.string.DIGITAL_WALLET_GIFT_CARDS_STATUS_FRAUD
            GiftCardStatus.INACTIVE -> R.string.DIGITAL_WALLET_GIFT_CARDS_STATUS_INACTIVE
            GiftCardStatus.ON_HOLD -> {
                if (hasHoldNotLost) {
                    R.string.DIGITAL_WALLET_GIFT_CARDS_STATUS_LOCKED
                } else {
                    R.string.DIGITAL_WALLET_GIFT_CARDS_STATUS_ON_HOLD
                }
            }
            GiftCardStatus.REISSUED -> R.string.DIGITAL_WALLET_GIFT_CARDS_STATUS_REISSUED
            else -> R.string.DIGITAL_WALLET_GIFT_CARDS_STATUS_UNKNOWN
        }
    }

    /**
     * get formatted gift card balance
     * This method does return empty if the amount is zero
     * @param currencyCode String, e.g. "USD"
     * @param giftCardAmount String, "100.00" or "100.50"
     * @param isCurrencyLabelRequired
     * - True
     * @return e.g. "$100 USD" or "$100.50 USD" or "-$100 USD" or "-$100.50 USD"
     * - False
     * @return e.g. "$100" or "$100.50" or "-$100" or "-$100.50"
     * @param isPlusSignRequired : (+) indicate the positive value of the amount if required for any UI
     * @param contentResolver : It helps to return the String value from Resource ID.
     */
    fun getFormattedGiftCardAmount(
        currencyCode: String,
        giftCardAmount: Double,
        isCurrencyLabelRequired: Boolean = true,
        isPlusSignRequired: Boolean = false,
        contentResolver: MRTContentResolver
    ): String {
        val currencySymbol = getCurrencySymbol(
            currencyCode = currencyCode
        )
        return when {
            validateAmount(
                giftCardAmount.toString()
            ) && currencySymbol.isNullOrEmpty().not() && isCurrencyLabelRequired ->
                "${
                    formatGiftCardAmount(
                        giftCardAmount = formattedAmount(giftCardAmount, contentResolver),
                        currencySymbol = currencySymbol.getOrDefault(),
                        isPlusSignRequired = isPlusSignRequired
                    )
                } $currencyCode"

            validateAmount(giftCardAmount.toString()) -> formatGiftCardAmount(
                giftCardAmount = formattedAmount(giftCardAmount, contentResolver),
                currencySymbol = currencySymbol.getOrDefault(),
                isPlusSignRequired = isPlusSignRequired
            )

            else -> ""
        }
    }

    private fun formatGiftCardAmount(
        giftCardAmount: String,
        currencySymbol: String,
        isPlusSignRequired: Boolean,
    ): String {
        return when {
            giftCardAmount.startsWith("-") &&
                giftCardAmount.length > 1 ->
                "-$currencySymbol${giftCardAmount.substring(1)}"

            isPlusSignRequired -> "+$currencySymbol$giftCardAmount"

            else -> "$currencySymbol$giftCardAmount"
        }
    }

    private fun validateAmount(giftCardAmount: String): Boolean {
        val regex = Regex("^0+(\\.0+)?$") // if the amount start with (e.g; 0, 0.0, 0.0....0, 00.0000, 0..00.00...0)
        return giftCardAmount.matches(regex).not()
    }

    private fun formattedAmount(
        giftCardAmount: Double,
        contentResolver: MRTContentResolver
    ): String {
        val formatter = DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_TWO_DECIMALS))
        return formatter.format(giftCardAmount)
    }

    /**
     * Filters the given list of gift cards by excluding those that are stored value cards
     * or have a canceled status.
     *
     * @param giftCards The list of [GiftCardModel] to be filtered.
     * @return A filtered list of [GiftCardModel] excluding stored value cards and those
     *         with statuses `CANCELED` or `CANCELLED_FOR_REMITTANCE`.
     */
    fun getAvailableGiftCardsExcludingStoredValueAndCancelledCards(
        giftCards: List<GiftCardModel>
    ): List<GiftCardModel> {
        return giftCards.filter {
            it.isStoredValue == false &&
                it.cardStatus in GiftCardStatus.eligibleNonStoredGiftCardStatuses
        }.reversed() // We will be presenting gift cards from newest to oldest on UI
    }

    /**
     * get current and formatted gift card balance
     * This method does not filter out zero dollars and
     * is exclusively used on gift cards list and details pages.
     * @param currencyCode String, e.g. "USD"
     * @param giftCardAmount Double, 100.00 or 100.50 or 0.0
     * @param isCurrencyLabelRequired
     * - True
     * @return e.g. "$100 USD" or "$100.50 USD"
     * - False
     * @return e.g. "$100" or "$0.00"
     */
    fun getCurrentAndFormattedGiftCardBalance(
        currencyCode: String,
        giftCardAmount: Double,
        isCurrencyLabelRequired: Boolean = true,
        contentResolver: MRTContentResolver
    ): String {
        val currencySymbol = getCurrencySymbol(
            currencyCode = currencyCode
        ).getOrDefault()
        var formattedBalance = formatGiftCardAmount(
            giftCardAmount = formattedAmount(giftCardAmount, contentResolver),
            currencySymbol = currencySymbol.getOrDefault(),
            isPlusSignRequired = false
        )

        if (isCurrencyLabelRequired) {
            formattedBalance += " $currencyCode"
        }
        return formattedBalance
    }
}
