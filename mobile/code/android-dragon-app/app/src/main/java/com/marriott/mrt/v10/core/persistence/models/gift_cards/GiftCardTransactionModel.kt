package com.marriott.mrt.v10.core.persistence.models.gift_cards

import androidx.room.Entity
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Model class for gift card transactions.
 * @param cardKey ISO + Serial
 * @param position
 * @param amount transaction amount
 * @param storeName
 * @param transactionLocalDate
 * @param transactionLocalTime
 */
@Entity(
    primaryKeys = ["cardKey", "position"]
)
data class GiftCardTransactionModel(
    val cardKey: String, // serial + ISO
    val position: Int = -1,
    val amount: String,
    val storeName: String,
    val transactionLocalDate: String,
    val transactionLocalTime: String
) : BaseModel(currentModelVersion = 1)
