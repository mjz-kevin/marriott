package com.marriott.mrt.core.network.services.trips.request

import com.google.gson.annotations.SerializedName

/**
 * Request body to force deduct points from multi-room points reservations
 * via the POST /v2/trips/{tripId}/items/{itemId}
 */
data class PostV2TripsBookRequestBodyParams(
        @SerializedName("confirm")
        val confirm: Boolean,

        @SerializedName("deductPoints")
        val deductPoints: Boolean,

        @SerializedName("reunify")
        val reunify: Boolean? = null
)
