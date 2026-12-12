package com.marriott.mrt.v10.features.home.view_model.adapter_model

import androidx.annotation.DrawableRes
import com.marriott.mrt.R

/**
 * Category Search Chip Item
 */
data class CategorySearchChipItem(
        val ctaText: String,
        val destinationUrl: String,
        val analyticsLocation: String,
        private val isInverse: Boolean,
        private val ctaImageName: String,
) {

    companion object {
        val iconMap = mapOf(
                "resort" to R.drawable.ic_resort_10,
                "spa" to R.drawable.ic_spa_10,
                "golf" to R.drawable.ic_golf_10,
                "beach" to R.drawable.ic_beach_10,
                "tennis" to R.drawable.ic_tennis_10,
                "pool" to R.drawable.ic_pool_10,
                "new" to R.drawable.ic_new_10,
                "casino" to R.drawable.ic_casino_10,
                "charging stations" to R.drawable.ic_ev_charging_station_10,
                "family friendly" to R.drawable.ic_family_travel_10,
                "ski" to R.drawable.ic_skiing_10,
                "star" to R.drawable.ic_star_black_10,
                "luxury" to R.drawable.ic_luxury_10,
                "homes and villas" to R.drawable.ic_homes_and_villas_10,
                "location" to R.drawable.ic_location_10
        )
    }

    @DrawableRes
    val imageRes: Int? = iconMap[ctaImageName.lowercase()]
}
