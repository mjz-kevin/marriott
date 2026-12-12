package com.marriott.mrt.v10.core.persistence.models.gift_cards

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Model class to represent FAQ answers
 * @property question
 * @property answer plaintext from html/markdown/plaintext answers
 * @property order
 */
@Entity
data class GiftCardAemFaqItemModel(
    @SerializedName("question") val question: String,
    @SerializedName("answer") val answer: String,
    @PrimaryKey @SerializedName("order") val order: Int
) : BaseModel(currentModelVersion = 1)
