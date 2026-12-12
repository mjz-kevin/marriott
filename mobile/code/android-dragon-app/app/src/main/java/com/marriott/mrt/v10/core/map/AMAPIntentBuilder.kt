package com.marriott.mrt.v10.core.map

import android.content.Intent
import android.content.Intent.ACTION_VIEW
import android.net.Uri
import com.marriott.mrt.v10.core.map.MapIntentBuilder.Companion.CHINA_COUNTRY_CODE
import com.marriott.mrt.v10.core.map.MapIntentBuilder.Companion.COUNTRY_CODE_TW

/**
 * This class implements the logic to create the intent for AMAP. AMAP is widely used in China on
 * Huawei devices.
 */
class AMAPIntentBuilder(mapConfig: MapConfigAction.() -> Unit) : MapIntentBuilder {
    val config = MapConfigAction().apply(mapConfig)

    companion object {
        const val AMAP_URI = "androidamap://viewMap?sourceApplication=%s&lat=%s&lon=%s&poiname=%s&dev=%s"

        // Following constants if coordinate conversion required by AMAP
        const val AMAP_CONVERSION_NOT_REQUIRED = 0
        const val AMAP_CONVERSION_REQUIRED = 1
    }

    override fun buildIntent(): Intent = Intent().apply {
        action = ACTION_VIEW
        val formatterUri = AMAP_URI.format(
                config.packageName,
                config.latitude,
                config.longitude,
                Uri.encode("${config.name},${config.address}"),
                getConversionCodeForAMAP(config.countryCode)
        )
        data = Uri.parse(formatterUri)
    }

    /**
     * Following function determines if the coordinate conversion is required or not.
     *
     * In AMAP, We need the coordinate conversion for HongKong & Macau properties in order to lay them
     * correctly on the  map. Therefore, We are required to pass the value 1 for *dev* parameter
     * for HK & Macau properties which indicates the coordinate conversion to AMAP app and
     * value 0 for China & Taiwan where coordinate conversion is not required.
     *
     */
    private fun getConversionCodeForAMAP(countryCode: String): Int = if (CHINA_COUNTRY_CODE.equals(countryCode, true) ||
            COUNTRY_CODE_TW.equals(countryCode, true)
    ) {
        AMAP_CONVERSION_NOT_REQUIRED
    } else {
        AMAP_CONVERSION_REQUIRED
    }

}
