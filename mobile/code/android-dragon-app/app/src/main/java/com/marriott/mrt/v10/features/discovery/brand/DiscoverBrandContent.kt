package com.marriott.mrt.v10.features.discovery.brand

import com.google.gson.annotations.SerializedName
import com.marriott.mrt.v10.core.networking.dem.response.TargetTracking
import com.marriott.mrt.v10.core.persistence.models.dem.CustomizeContent

data class DiscoverBrandContent(
        @SerializedName("tracking") val tracking: TargetTracking?,
        @SerializedName("image") val image: String?,
        @SerializedName("headline") val headline: String?,
        @SerializedName("body") val body: String?,
        @SerializedName("destination") val destination: String?,
        @SerializedName("expirationDate") val expirationDate: String?,
) : CustomizeContent {
    override fun fetchExpirationDate() = expirationDate
}
