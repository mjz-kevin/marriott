package com.marriott.mrt.v10.features.ncp

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken
import com.marriott.mrt.v10.core.models.persistence.property.dbRunOrNull
import com.marriott.mrt.v10.core.networking.dem.response.CallToAction
import com.marriott.mrt.v10.core.networking.dem.response.TargetTracking
import com.marriott.mrt.v10.core.networking.dem.response.TermsAndConditions
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.util.LocaleUtils

data class NativeCampaignTargetResponse(
        val adobeTargetKey: String,
        val sourceSystem: String? = "",
        val sourceIdentifier: String = "",
        val sourceSubIdentifier: String = "", // used for cobrand targeting
        val sourceParameters: Map<String?, Any?> = emptyMap(),
        val position: Int = 0,
        val isCobrandModel: Boolean = false,
        val contentList: List<CampaignContent>?,
        val contentLocale: String = LocaleUtils.getDeviceLanguage()
) {
    companion object {
        fun toCampaignTargetResponse(demModel: DEMModel): NativeCampaignTargetResponse {
            val contentList = demModel.customizeContentList?.takeIf { it.isJsonArray }?.toString()?.let {
                dbRunOrNull {
                    Gson().fromJson<List<CampaignContent>>(
                            it, object : TypeToken<List<CampaignContent>>() {}.type
                    )
                }
            }
            return NativeCampaignTargetResponse(
                    adobeTargetKey = demModel.adobeTargetKey,
                    sourceSystem = demModel.sourceSystem,
                    sourceIdentifier = demModel.sourceIdentifier,
                    sourceSubIdentifier = demModel.sourceSubIdentifier,
                    sourceParameters = demModel.sourceParameters,
                    position = demModel.position,
                    isCobrandModel = demModel.isCobrandModel,
                    contentList = contentList
            )
        }
    }
}

data class CampaignContent(
        @SerializedName("ncpid") val ncpId: String?,
        @SerializedName("tracking") val tracking: TargetTracking?,
        @SerializedName("heroBanner") val heroBanner: List<HeroBanner?>?,
        @SerializedName("headline") val headline: String?,
        @SerializedName("body") val body: String?,
        @SerializedName("content") val content: List<CardContent>?,
        @SerializedName("termsAndConditions") val termsAndConditions: List<TermsAndConditions>?,
        @SerializedName("callToAction") val callToAction: CallToAction?,
        @SerializedName("offerExpirationDate") val offerExpirationDate: String?
)

data class HeroBanner(
        @SerializedName("image") val image: String?
)

data class CardContent(
        @SerializedName("type") val type: String?,
        @SerializedName("sectionName") val sectionName: String?,
        @SerializedName("cards") val cards: List<CardTile>
) {
    companion object {
        const val TYPE_BANNER_CARD = "bannerCard"
        const val TYPE_GRID_CARD = "gridCard"
    }
}

data class CardTile(
        @SerializedName("image") val image: String?,
        @SerializedName("headline") val headline: String?,
        @SerializedName("body") val body: String? = null,
        @SerializedName("label") val label: String? = null,
        @SerializedName("destination") val destination: String?,
        @SerializedName("tracking") val tracking: TargetTracking?
)