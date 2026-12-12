package com.marriott.mrt.v10.core.networking.shared_key.response

import com.google.gson.annotations.SerializedName
import com.marriott.mrt.core.network.response.NetworkResponse
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKeysModel
import com.marriott.mrt.v10.core.util.date.MRTDateResolver

/**
 * Response for getting the list of recipient shared keys for a device id
 */
@Deprecated("Use sharedDigitalKeyTokens inside SharedKeyService to fetch recipient shared keys with DTT")
data class GetRecipientSharedKeysResponse(
        @SerializedName("trips") val keys: List<RecipientSharedKeyTokenResponse>,
        @SerializedName("total") val count: Int
) : NetworkResponse()

fun GetRecipientSharedKeysResponse.toRecipientSharedKeysModel(dateResolver: MRTDateResolver): RecipientSharedKeysModel =
        RecipientSharedKeysModel(
                sharedKeys = keys.map {
                    it.toRecipientSharedKey()
                }.sortedByDescending { dateResolver.stringToCalendar(it.startDate)?.timeInMillis },
                count = this.count
        )
