package com.marriott.mrt.v10.core.location

import android.content.Context
import android.content.Intent
import androidx.annotation.StringRes

fun interface MapUtils {

    /**
     * Get map intent provides a contract for both China and non China builds
     *
     * @param mapConfig - an instance of [MapConfig]
     * @return Map Intent
     */

    fun getMapIntent(mapConfig: MapConfig): Intent?

}

/**
 * Data class created to pass map data to create an intent for map
 */
data class MapConfig(
    var lat: Double,
                     var long: Double,
                     var name: String,
                     var address: String,
                     var countryCode: String,
                     var context: Context,
                     @StringRes
                     var geoFormat: Int,
                     var simplePackageName: String? = null
)
