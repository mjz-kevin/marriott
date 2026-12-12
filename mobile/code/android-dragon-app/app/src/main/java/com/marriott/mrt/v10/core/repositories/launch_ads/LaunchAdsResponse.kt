package com.marriott.mrt.v10.core.repositories.launch_ads

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.models.persistence.property.dbRunOrNull
import com.marriott.mrt.v10.core.networking.dem.response.CallToAction
import com.marriott.mrt.v10.core.networking.dem.response.TargetTracking
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver

data class LaunchAdsResponse(
        val adobeTargetKey: String?,
        val sourceSystem: String?,
        val adsContent: LaunchAdsContent?,
        val contentLocale: String = LocaleUtils.getDeviceLanguage(),
        val originalDEMModel: DEMModel?
) {
    companion object {
        fun toValidLaunchAdsResponse(demModel: DEMModel, dateResolver: MRTDateResolver): LaunchAdsResponse {
            val contentList = demModel.customizeContentList?.takeIf { it.isJsonArray }?.toString()?.let {
                dbRunOrNull {
                    Gson().fromJson<List<LaunchAdsContent?>>(
                            it, object : TypeToken<List<LaunchAdsContent?>>() {}.type
                    )
                }
            }

            val currentTime = System.currentTimeMillis()
            val content = contentList?.filterNot { launchAdsContent ->
                val expirationDate = launchAdsContent?.parseOfferExpirationDate(dateResolver)
                expirationDate != null && expirationDate < currentTime
            }?.firstOrNull()

            return LaunchAdsResponse(
                    adobeTargetKey = demModel.adobeTargetKey,
                    sourceSystem = demModel.sourceSystem,
                    adsContent = content,
                    originalDEMModel = demModel
            )
        }
    }
}

data class LaunchAdsContent(
        @SerializedName("layoutHint")
        val layoutHint: String?,
        @SerializedName("image")
        val image: String?,
        @SerializedName("headline")
        val headline: String?,
        @SerializedName("body")
        val body: String?,
        @SerializedName("logo")
        val logo: String?,
        @SerializedName("darkModeLogo")
        val darkModeLogo: String?,
        @SerializedName("callToAction")
        val callToAction: CallToAction?,
        @SerializedName("thirdPartyAds")
        val thirdPartyAds: Boolean = false,
        @SerializedName("tracking")
        val tracking: TargetTracking?,
        @SerializedName("offerExpirationDate")
        val offerExpiration: String?
) {
    fun bonvoyLogoEnabled() = logo.isNullOrBlank() || darkModeLogo.isNullOrBlank()
}

fun LaunchAdsContent?.parseOfferExpirationDate(dateResolver: MRTDateResolver): Long? {
    return this?.offerExpiration?.let { it ->
        try {
            dateResolver.getDateFormatter(R.string.DEM_CONTENT_EXPIRATION_TIMESTAMP).parse(offerExpiration)?.time
        } catch (e: Exception) {
            null
        }
    }
}