package com.marriott.mrt.v10.core.persistence.models.mandatory_fees

import com.google.gson.annotations.SerializedName

/**
 * Data model used to store information about a mandatory fee from the mandatory fee json file
 */
data class MandatoryFeesModel(
    @SerializedName("code")
    val code: String,
    @SerializedName("feeName")
    val feeName: MandatoryFeeNames
)

/**
 * Data model used to store name information of mandatory fees
 */
data class MandatoryFeeNames(
    @SerializedName("en")
    val english: String,
    @SerializedName("fr")
    val french: String
)
