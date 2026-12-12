package com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state

import com.google.gson.annotations.SerializedName
import com.marriott.mrt.v10.core.networking.dem.response.TargetTracking
import com.marriott.mrt.v10.core.persistence.models.dem.CustomizeContent

data class RedeemEarnContent(
    @SerializedName("tracking") val tracking: TargetTracking?,
    @SerializedName("imageURL") val imageURL: String?,
    @SerializedName("headlineText") val headlineText: String?,
    @SerializedName("bodyText") val bodyText: String?,
    @SerializedName("destinationURL") val destinationURL: String?,
    @SerializedName("offerExpirationDate") val offerExpirationDate: String?,
) : CustomizeContent {
    override fun fetchExpirationDate() = offerExpirationDate
}
