package com.marriott.mrt.v10.features.discovery.inspiration.daily_poster.page

import androidx.annotation.DrawableRes
import com.marriott.mrt.v10.core.networking.dem.response.TargetTracking

/**
 *  Json data, check out:
 *  https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/2434598751/Mbox+data+structure+CNAPP_DailyPoster_+iOS+Android+_+Dev+Prod
 */

sealed class PosterUiState {
    data class Success(
            val dateText: String = "",
            val description: String? = null, // quote, max 2 rows
            val posterImageUrl: String = "",
            @DrawableRes val logoRes: Int = 0,
            val hotelName: String = "",
            val ctaText: String = "", // From Json, but not available in current json
            val ctaDestination: String = "", // CTA URL
            val isFavorite: Boolean? = null,
            val tracking: TargetTracking? = null,
            val dayOfMonth: Int = 0,
            val aiContent: Boolean = false,
            val showFavoriteIcon: Boolean = true
    ) : PosterUiState()
    data class Error(val errorMessage: String?) : PosterUiState()
    object Loading : PosterUiState()
}