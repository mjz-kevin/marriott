package com.marriott.mrt.v10.core.networking.shared_key.response

import com.google.gson.annotations.SerializedName
import com.marriott.mrt.core.network.response.NetworkResponse
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKey

/**
 * Response for a recipient shared key token.
 */
@Deprecated(
        "Use digitalKeyShareToken inside SharedKeyService to validate a shared key token with DTT, " +
                "Use sharedDigitalKeyTokens inside SharedKeyService to fetch recipient shared keys with DTT"
)
data class RecipientSharedKeyTokenResponse(
        @SerializedName("sharedKeyToken") val sharedKeyToken: String,
        @SerializedName("tripId") val tripId: String,
        @SerializedName("itemId") val itemId: String,
        @SerializedName("propertyCode") val propertyCode: String,
        @SerializedName("startDate") val startDate: String,
        @SerializedName("endDate") val endDate: String
) : NetworkResponse()

fun RecipientSharedKeyTokenResponse.toRecipientSharedKey(): RecipientSharedKey =
        RecipientSharedKey(
                sharedKeyToken = this.sharedKeyToken,
                tripId = this.tripId,
                itemId = this.itemId,
                propertyCode = this.propertyCode,
                startDate = this.startDate,
                endDate = this.endDate
        )
