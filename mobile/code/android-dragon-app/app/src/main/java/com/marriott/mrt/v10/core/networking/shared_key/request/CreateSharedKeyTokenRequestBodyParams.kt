package com.marriott.mrt.v10.core.networking.shared_key.request

import com.google.gson.annotations.SerializedName

/**
 * Request body for creating a shared token.
 */
@Deprecated("Use createDigitalKeyShareToken inside SharedKeyService to create a shared key token with DTT")
data class CreateSharedKeyTokenRequestBodyParams(
        @SerializedName("tripId") private val tripId: String,
        @SerializedName("itemId") private val itemId: String,
        @SerializedName("propertyCode") private val propertyCode: String,
        @SerializedName("startDate") private val startDate: String,
        @SerializedName("endDate") private val endDate: String
)
