package com.marriott.mrt.core.network.services.config.response

import com.google.gson.annotations.SerializedName

/**
 * Base Network response class for Config responses
 */

open class BaseConfigResponse {
    var lastModified: String? = null
    var httpStatusCode: Int? = null

    private companion object {
        const val DIVISOR = 100
    }

    fun isHttpStatusCodeSuccess(): Boolean {
        return (httpStatusCode?.div(DIVISOR) ?: 0) == 2
    }
}

/**
 * Network response class for Kill switch response
 */
data class KillSwitchResponse(
        @SerializedName("KillAndroid")
        val isSwitchEnabled: Boolean,
        @SerializedName("KillAndroidByLanguage")
        val killAndroidByLanguage: Map<String, LanguageKillSwitch>? = null,
        @SerializedName("KillAndroidTiers")
        val killAndroidTiers: List<String> = ArrayList(),
        @SerializedName("KillFlags")
        val killFlags: Map<String, Any>? = null
) : BaseConfigResponse()

data class LanguageKillSwitch(@SerializedName("KillValue") val killValue: Boolean)

/**
 * Network response class for Late checkout disabled properties response
 */
data class LateCheckoutDisabledPropertiesResponse(
        @SerializedName("LateCheckoutDisabledProperties") val lateCheckoutDisabledProperties:
        HashMap<String, LateCheckoutDisabledProperty>
) : BaseConfigResponse()

data class LateCheckoutDisabledProperty(
        @SerializedName("PropertyCode") val propertyCode: String,
        @SerializedName("PMSType") val pmsType: String
)
