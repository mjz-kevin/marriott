package com.marriott.mrt.v10.model.property

import com.google.gson.internal.LinkedTreeMap
import com.marriott.mrt.core.util.StringConstants
import com.marriott.mrt.core.util.toDefaultBaseUrlIfNeeded

data class RCPropertyInfoModel(
    val rcPropertyInfoData: HashMap<String, LinkedTreeMap<String, String>>
) {
    companion object {
        const val RC_KEY_PROPPATH = "proppath"
        const val RC_KEY_OVERVIEW = "overview"
        const val RC_KEY_DINING = "dining"
        const val RC_KEY_ATTRACTION = "attractions"
        const val RC_KEY_SPA = "spa"
        const val RC_KEY_KIDS = "kids"
        const val RC_KEY_GOLF = "golf"
        const val RC_KEY_TENNIS = "tennis"
        const val RC_KEY_BEACH = "beach"
        const val RC_KEY_CASINO = "casino"
        const val RC_KEY_FITNESS = "fitness"
        const val RC_KEY_ACTIVITIES = "activities"
        const val RC_KEY_EVENTS = "events"
        const val RC_KEY_MAP = "map"

        private const val RC_SEGMENT = "_segment_"
    }

    /**
     * Creates the url for RC hotel amenities
     *
     * */
    fun getUrl(
        hotelInfoMap: LinkedTreeMap<String, String>,
        baseUrl: String,
        rcLocale: String,
        key: String,
        proppath: String
    ): String? {
        val segment = hotelInfoMap[key + RC_SEGMENT + rcLocale]
        return segment?.let {
            baseUrl + proppath + StringConstants.BACK_SLASH_STRING + segment
        }
    }
}

/**
 *  include start with https://cache.marriott.com and https://cache.marriott.com.cn
 */
private const val RC_CACHE_MARRIOTT_URL = "https://cache.marriott.com"

fun RCPropertyInfoModel.withDefaultImageBaseUrl(): RCPropertyInfoModel =
    copy(
        rcPropertyInfoData = HashMap(
            rcPropertyInfoData.mapValues { (_, hotelInfoMap) ->
                LinkedTreeMap<String, String>().apply {
                    hotelInfoMap.forEach { (key, value) ->
                        val updatedValue = if (value.startsWith(RC_CACHE_MARRIOTT_URL, true)) {
                            value.toDefaultBaseUrlIfNeeded()
                        } else {
                            value
                        }
                        this[key] = updatedValue
                    }
                }
            }
        )
    )
