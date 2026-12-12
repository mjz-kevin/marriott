package com.marriott.mrt.v10.core.persistence.models.gift_cards

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

@Entity
data class GiftCardsModel(
    @PrimaryKey
    val customerId: String = "",
    val giftCards: List<GiftCardModel> = emptyList()
) : BaseModel(currentModelVersion = 1)
