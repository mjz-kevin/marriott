package com.marriott.mrt.v10.core.persistence.models.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.type.NuaSpecialRequestCode

/**
 * The possible sources of Rate for a trip item.
 */
enum class ProductRateSource(val value: String) {
    UNKNOWN("UNKNOWN__"),
    ACRS("ACRS"),
    DSP("DSP"),
    MARSHA("MARSHA");

    companion object {
        /**
         * Maps a ProductRateSource api value to [ProductRateSource].
         *
         * @param apiValue the ProductRateSource value.
         */
        fun from(apiValue: String?): ProductRateSource? {
            return entries.find { sourceOfRate ->
                sourceOfRate.value.equals(apiValue, ignoreCase = true)
            }
        }
    }
}

/**
 * Function to get NUASpecialRequestCode from ProductRateSource
 */
fun ProductRateSource?.toNuaSpecialRequestCode(): NuaSpecialRequestCode {
    return when (this) {
        ProductRateSource.ACRS -> NuaSpecialRequestCode.UR
        //Marsha or DSP or default return N2
        else -> NuaSpecialRequestCode.N2
    }
}
