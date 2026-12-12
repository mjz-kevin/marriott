package com.marriott.mrt.v10.core.persistence.models.gift_cards

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Model class to represent GiftCard
 * @property cardCurrency card currency (e.g. "USD")
 * @property cardCurrencyCode card currency code (e.g. "840")
 * @property cardISO card ISO number (e.g. "603628")
 * @property certificateBalance card balance amount in double
 * @property certificateExpirationDate card expiration date (null for StoredValue card
 * and null or some date in string format for others e.g."2025-07-28")
 * @property message gift card message, entryGreetingMessage.body
 * @property senderName gift card sender
 * @property serialNumber card serial number (e.g. 259769124)
 */
data class NewGiftCardModel(
    val cardCurrency: String?,
    val cardCurrencyCode: String?,
    val cardISO: String?,
    val certificateBalance: Double?,
    val certificateExpirationDate: String?,
    val message: String?,
    val senderName: String?,
    val serialNumber: String?,
    var cardSeen: Boolean = false
)

@Entity
data class NewGiftCardsModel(
    @PrimaryKey
    val customerId: String = "",
    val newGiftCards: List<NewGiftCardModel> = emptyList()
) : BaseModel(currentModelVersion = 1)
