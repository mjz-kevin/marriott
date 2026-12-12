package com.marriott.mrt.v10.features.discovery.inspiration.daily_poster.page

import com.google.gson.annotations.SerializedName
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.networking.dem.response.TargetTracking
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class PosterItem(
        @SerializedName("tracking") val tracking: TargetTracking?,
        @SerializedName("dayOfMonth") val dayOfMonth: Int?,
        @SerializedName("mashaCode") val mashaCode: String?,
        @SerializedName("brandCode") val brandCode: String?,
        @SerializedName("description") val description: String?, // quote, max 2 rows
        @SerializedName("image") val image: String?, // poster image
        @SerializedName("hotelName") val hotelName: String?,
        @SerializedName("destination") val destination: String?, // CTA URL
        @SerializedName("callToAction") val callToAction: String?, // CTA label
        @SerializedName("aiContent") val aiContent: Boolean?
) {
    /**
     * Note: isFavorite should be obtained elsewhere.
     */
    fun toPosterUiState(brandInfo: BrandInfo, contentResolver: MRTContentResolver): PosterUiState.Success {
        return PosterUiState.Success(
                dateText = getTodayAsString(),
                description = description,
                posterImageUrl = image.orEmpty(),
                logoRes = brandInfo.getBrandLogo(brandCode, mashaCode?.orNull(), false) ?: 0,
                hotelName = hotelName.orEmpty(),
                ctaText = callToAction?.orNull() ?: contentResolver.getString(R.string.DAILY_POSTER_CTA_TEXT),
                ctaDestination = destination.orEmpty(),
                isFavorite = null,
                tracking = tracking,
                dayOfMonth = dayOfMonth ?: 0,
                aiContent = aiContent ?: false,
                showFavoriteIcon = mashaCode?.orNull() != null
        )
    }

    /**
     * Used for poster drawer only.
     */
    fun toPosterSimpleUiState(): PosterUiState.Success {
        return PosterUiState.Success(
                posterImageUrl = image.orEmpty(),
                tracking = tracking,
                dayOfMonth = dayOfMonth ?: 0
        )
    }
}

private fun getTodayAsString(): String {
    return LocalDate.now(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("yyyy.MM.dd"))
}