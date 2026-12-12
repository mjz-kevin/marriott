package com.marriott.mrt.v10.core.persistence.models.gift_cards

import android.os.Parcelable
import androidx.annotation.Keep
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DateUtils.isWithinXDays
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import kotlinx.parcelize.Parcelize

private const val GIFT_CARD_EXPIRING_DAYS = 90

/**
 * Model class to represent GiftCard
 * @property cardCurrency card currency (e.g. "USD")
 * @property cardCurrencyCode card currency code (e.g. "840")
 * @property cardISO card ISO number (e.g. "603628")
 * @property cardStatus card status (e.g. ACTIVE/INACTIVE/ON_HOLD/UNKNOWN__)
 * @property certificateBalance card balance amount in double
 * @property certificateExpirationDate card expiration date (null for StoredValue card
 * and null or some date in string format for others e.g."2025-07-28")
 * @property hasHoldNotLost flag to indicate if card is on hold
 * @property isStoredValue flag to indicate if card is a StoredValue card (there
 * will always be one stored value card)
 * @property message new gift card greeting message (if exists)
 * @property senderName new gift card sender (if exists)
 * @property serialNumber card serial number (e.g. 259769124)
 */
data class GiftCardModel(
    val cardCurrency: String?,
    val cardCurrencyCode: String?,
    val cardISO: String?,
    val cardStatus: GiftCardStatus? = GiftCardStatus.UNKNOWN,
    val certificateBalance: Double?,
    val certificateExpirationDate: String?,
    val hasHoldNotLost: Boolean?,
    val isStoredValue: Boolean?,
    val message: String = "",
    val senderName: String = "",
    val serialNumber: String?
) {
    val cardKey: String?
        get() = when {
            cardISO.isNullOrEmpty().not() && serialNumber.isNullOrEmpty().not() -> "$cardISO$serialNumber"
            else -> null
        }

    /**
     * Checks whether the gift card is locked
     * @return true if the card is locked, false otherwise
     */
    fun isGiftCardLocked() =
        this.cardStatus != null && this.hasHoldNotLost != null && this.cardStatus == GiftCardStatus.ON_HOLD && this.hasHoldNotLost

    /**
     * Checks whether the gift card is already expired
     * @return true if the card is expired, false otherwise
     */
    fun isGiftCardAlreadyExpired() =
        DateUtils.isPastDate(this.certificateExpirationDate.getOrDefault())

    /**
     * Checks whether the gift card is reported as lost
     * @return true if the card is reported as lost, false otherwise
     */
    fun isGiftCardReportedAsLost() =
        this.cardStatus != null && this.hasHoldNotLost != null && this.cardStatus == GiftCardStatus.ON_HOLD && !this.hasHoldNotLost

    /**
     * Checks whether the gift card is valid
     * @return true if the card is valid
     */
    fun isGiftCardValid() =
        this.cardISO.isNullOrEmpty().not() && this.serialNumber.isNullOrEmpty().not()

    /**
     * Checks whether the gift card is valid & is not reported as Lost to show transaction history.
     * @return true if the card is valid & transaction history should be shown, false otherwise
     */
    fun shouldShowTransactionHistory() = isGiftCardValid() && !isGiftCardReportedAsLost()

    fun isExpiringSoon(dateResolver: MRTDateResolver) =
        certificateExpirationDate?.run {
            dateResolver.genericDateParse(this)?.time?.isWithinXDays(GIFT_CARD_EXPIRING_DAYS)
        } == true
}

/**
 * Greeting message in view new gift cards response
 * @property senderName sender
 * @property message greeting message
 * @property expiration card's expiry date (if it has)
 */
@Parcelize
data class GiftCardFulfillmentData(
    val senderName: String?,
    val message: String?,
    val expiration: String?
) : Parcelable

/**
 * Model class to represent reportLostGiftCard response
 * @property cardISO, card ISO number (e.g. "603628")
 * @property serialNumber, card serial number (e.g. 259769124)
 */
data class LostGiftCardModel(
    val cardISO: String?,
    val serialNumber: String?,
)

/**
 * Model class to represent hrtGiftCardInfo successful card info response
 * @property cardNumber, full card number
 * @property securityCode, card security code
 */
data class HrtGiftCardInfoModel(
    val cardNumber: String?,
    val securityCode: String?
)

/**
 * enum class to represent mapped gift card statuses from CommercePaymentGiftCardStatus
 */
@Keep
enum class GiftCardStatus {
    ACTIVE,
    CANCELED,
    CANCELLED_FOR_REMITTANCE,
    DEAD,
    EXPIRED,
    FRAUD,
    INACTIVE,
    ON_HOLD,
    REISSUED,
    UNKNOWN;

    companion object {
        /**
         * Status values mapped from [viewGiftCards] (and related mutations) that are kept when
         * building [GiftCardModel] lists. Matches [GiftCardModel.isEligibleForDigitalWalletList]
         * for non–stored-value cards (ACTIVE, EXPIRED, ON_HOLD for locked or lost).
         */
        val eligibleNonStoredGiftCardStatuses: Set<GiftCardStatus> =
            setOf(ACTIVE, EXPIRED, ON_HOLD)
    }
}

/**
 * Model class to represent manageGiftCard successful response
 *
 * @property cardISO card ISO number
 * @property certificateBalance certificate balance
 * @property serialNumber Serial number
 */
data class GiftCardModelBasic(
    val cardISO: String?,
    val certificateBalance: Double? = null,
    val serialNumber: String?
)
