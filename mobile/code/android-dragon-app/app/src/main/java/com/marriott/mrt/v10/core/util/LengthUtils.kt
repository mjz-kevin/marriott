package com.marriott.mrt.v10.core.util

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import java.util.Locale

object LengthUtils {
    private const val MILES_PER_METER = 0.00062137119f
    private const val KILOMETERS_PER_METER = .001

    /**
     * All of these countries typically display room size in sqft
     * (even if the country may use the metric system).
     */
    private val imperialRoomSize = listOf(
        Locale.US.country,
        Locale.CANADA.country,
        LocaleUtils.HONG_KONG_COUNTRY_CODE,
        LocaleUtils.SINGAPORE_COUNTRY_CODE,
        Locale.UK.country,
        LocaleUtils.INDIA_COUNTRY_CODE,
        LocaleUtils.PAKISTAN_COUNTRY_CODE,
        LocaleUtils.BANGLADESH_COUNTRY_CODE,
        LocaleUtils.NEPAL_COUNTRY_CODE,
        LocaleUtils.MALAYSIA_COUNTRY_CODE,
    )

    /**
     * Returns a function that converts the provided distance (in meters) to be output in
     * Kilometers or miles. If [distance] is null, returns null.
     *
     * ex. 1.2 mi or 1.2 km
     */
    fun formattedDistanceString(distance: Double?, contentResolver: MRTContentResolver): String? {
        if (distance == null) {
            return null
        }

        val unitRes = if (isLocaleMetric()) {
            R.string.PROPERTY_RESULTS_KILOMETERS
        } else {
            R.string.PROPERTY_RESULTS_MILES
        }

        return "%.1f %s".format(metersToLocaleDistance(distance), contentResolver.getString(unitRes))
    }

    /**
     * Returns true the device's locale, default country is not US
     */
    fun isLocaleMetric(): Boolean {
        return Locale.getDefault().country != Locale.US.country
    }

    /**
     * Even though most countries internationally use the metric system,
     * commonly the listings for room sizes are still displayed in sqft for these countries.
     */
    fun showRoomSizeInImperial(): Boolean {
        return imperialRoomSize.any { it == Locale.getDefault().country }
    }

    /**
     * Returns the distance in km or mi based on the device's locale
     *
     * US scenario -- 1000 meters returns 0.621371
     * Metric Scenario -- 1000 meters returns 1.0
     */
    fun metersToLocaleDistance(meters: Double): Double {
        return if (isLocaleMetric()) {
            metersToKilometer(meters)
        } else {
            metersToMiles(meters)
        }
    }

    private fun metersToMiles(meters: Double): Double = meters * MILES_PER_METER
    private fun metersToKilometer(meters: Double): Double = meters * KILOMETERS_PER_METER
}
