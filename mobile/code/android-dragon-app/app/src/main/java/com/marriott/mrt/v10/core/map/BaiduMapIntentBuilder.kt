package com.marriott.mrt.v10.core.map

import android.content.Intent
import android.content.Intent.ACTION_VIEW
import android.net.Uri
import com.baidu.mapapi.model.LatLng
import com.baidu.mapapi.utils.CoordinateConverter

/**
 * This class implements the logic to generate the intent to launch Baidu Map. Baidu map is
 * officially supported by Marriott therefore takes the higher priority to launch if the device
 * has Baidu map installed.
 */
class BaiduMapIntentBuilder(mapConfig: MapConfigAction.() -> Unit) : MapIntentBuilder {
    val config = MapConfigAction().apply(mapConfig)

    companion object {
        const val BAIDU_MAP_URI = "baidumap://map/marker?location=%s&title=%s&coord_type=%s&content=%s&traffic=on&src=%s"
        const val BAIDU_COORD_TYPE = "bd09ll"
        const val GLOBAL_COORD_TYPE = "wgs84"

        /**
         * Method is used only for Baidu Map. Baidu map uses BD09LL coordinate system. To show the
         * property location correctly on Baidu map, we need to convert the coordinates to BD09LL
         * system. This method converts the coordinates from GCJO2
         * ([CoordinateConverter.CoordType.COMMON]) to BD09LL coordinate system.
         *
         * Only needed if property is located in China.
         *
         * @param latitude the latitude to convert
         * @param longitude the longitude to convert
         *
         * @return the converted latitude and longitude values in a [LatLng]
         */
        fun convertCoordinates(
                latitude: Double,
                longitude: Double,
                countryCode: String
        ): LatLng = if (!countryCode.isCountryCN()) {
            LatLng(latitude, longitude)
        } else {
            CoordinateConverter().run {
                from(CoordinateConverter.CoordType.COMMON)
                coord(LatLng(latitude, longitude))
                convert()
            }
        }
    }

    override fun buildIntent() = Intent().apply {
        action = ACTION_VIEW
        val coordinates = convertCoordinates(config.latitude, config.longitude, config.countryCode)
        val coordinateType = if (config.countryCode.isCountryCN()) {
            BAIDU_COORD_TYPE
        } else {
            GLOBAL_COORD_TYPE // use BD09 if location is in china
        }
        val formatterUri = BAIDU_MAP_URI.format(
                "${coordinates.latitude},${coordinates.longitude}",
                Uri.encode(config.name),
                coordinateType,
                Uri.encode(config.address),
                config.packageName
        )
        data = Uri.parse(formatterUri)
    }

}
