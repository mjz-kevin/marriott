package com.marriott.mrt.v10.core.networking.traveler_content

import com.google.gson.annotations.SerializedName
import com.marriott.mrt.core.network.response.NetworkResponse

data class TravelerContentResponse(
        @SerializedName("destinations")
        val destinations: List<TravelerDestinationContent>
) : NetworkResponse()

data class TravelerDestinationContent(
        @SerializedName("slug") val slug: String,
        @SerializedName("type") val type: String,
        @SerializedName("searchEnabled") val searchEnabled: Boolean,
        @SerializedName("searchRadiusMeters") val searchRadiusMeters: Double?,
        @SerializedName("location") val location: TravelerLocationModel,
        @SerializedName("categoryName") val categoryName: String,
        @SerializedName("actionURL") val actionURL: String,
        @SerializedName("imageURL") val imageURL: String,
        @SerializedName("imageWidth") val imageWidth: Int?,
        @SerializedName("imageHeight") val imageHeight: Int?
) : NetworkResponse()

data class TravelerLocationModel(
        val latitude: Double?,
        val longitude: Double?,
        val city: String?,
        val regionCode: String?,
        val countryCode: String
) : NetworkResponse()
