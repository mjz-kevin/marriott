package com.marriott.mrt.v10.core.map

import android.content.Intent

/**
 * A function interface exposes a method every MapBuilder should implement
 */
fun interface MapIntentBuilder {

    companion object {
        const val COUNTRY_CODE_HK = "HK"
        const val COUNTRY_CODE_MO = "MO"
        const val CHINA_COUNTRY_CODE = "CN"
        const val COUNTRY_CODE_TW = "TW"
    }

    /**
     * Method returns a Map intent
     */
    fun buildIntent(): Intent
}
