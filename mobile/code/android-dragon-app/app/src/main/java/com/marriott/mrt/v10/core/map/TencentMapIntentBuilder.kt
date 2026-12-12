package com.marriott.mrt.v10.core.map

import android.content.Intent
import android.content.Intent.ACTION_VIEW
import android.net.Uri
import com.marriott.mrt.v10.core.map.MapIntentBuilder.Companion.COUNTRY_CODE_HK
import com.marriott.mrt.v10.core.map.MapIntentBuilder.Companion.COUNTRY_CODE_MO

/**
 * This class implements the logic to generate the intent for map intent for Tencent Map.
 * Tencent Map is one of most popular map in China.
 */
class TencentMapIntentBuilder(mapConfig: MapConfigAction.() -> Unit) : MapIntentBuilder {
    val config = MapConfigAction().apply(mapConfig)

    private companion object {
        const val GPS_OFFSET_TENCENT_LAT = 0.0025302
        const val GPS_OFFSET_TENCENT_LONG = 0.005111

        const val TENCENT_MAP_URI = "qqmap://map/marker?marker=coord:%s;title:%s;addr:%s&referer=%s"
    }

    override fun buildIntent(): Intent = Intent().apply {
        action = ACTION_VIEW
        val coordinates = offsetCoordinatesForTencent(
                config.latitude,
                config.longitude,
                config.countryCode
        )
        val formatterUri = TENCENT_MAP_URI.format(
                "${coordinates.first},${coordinates.second}",
                Uri.encode(config.name),
                Uri.encode(config.address),
                config.packageName
        )
        data = Uri.parse(formatterUri)
    }

    /**
     * Calculate coordinates for  HK and MO reason; Used for Tencent map
     *
     * @param latitude
     * @param longitude
     * @param countryCode
     *
     * @return [Pair]
     */
    private fun offsetCoordinatesForTencent(
            latitude: Double,
            longitude: Double,
            countryCode: String
    ): Pair<Double, Double> {
        return when (countryCode) {
            COUNTRY_CODE_HK,
            COUNTRY_CODE_MO -> {
                Pair(latitude - GPS_OFFSET_TENCENT_LAT, longitude + GPS_OFFSET_TENCENT_LONG)
            }

            else ->
                Pair(latitude, longitude)
        }
    }
}
