package com.marriott.mrt.v10.core.networking.shared_key.response

import com.google.gson.annotations.SerializedName
import com.marriott.mrt.core.network.response.NetworkResponse
import com.marriott.mrt.core.network.services.common.models.RateAmount
import com.marriott.mrt.core.network.services.trips.response.trips.Item

/**
 * Response that comes back for the /v2/trips/:tripId/items/:itemId  API
 * Shared Key API
 *
 */
@Deprecated(
    "Use confirmDigitalKeyInvitationSent inside SharedKeyService to confirm the shared key token was sent with DTT"
)
data class UpdateMpgWithSharedKeyTokenResponse(
        @SerializedName("id")
        val id: String,

        @SerializedName("isGuestViewable")
        val isGuestViewable: Boolean,

        @SerializedName("rateAmounts")
        val rateAmounts: List<RateAmount>,

        @SerializedName("items")
        val items: List<Item>

) : NetworkResponse()
