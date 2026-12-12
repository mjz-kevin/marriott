package com.marriott.mrt.core.network.services.config.dtt

import com.google.gson.annotations.SerializedName
import com.marriott.mrt.core.network.services.config.response.BaseConfigResponse

/**
 * Provides app config content such as soft/forced upgrade versions and messages, base URLs, etc.
 */
data class DTTPropertiesResponse(
        @SerializedName("dttJson")
        val dttJson: HashMap<String, Any>?
) : BaseConfigResponse() {

    companion object {
        const val KEY_ANDROID = "android"
        const val KEY_ALL_PROPERTIES = "all"
    }
}
