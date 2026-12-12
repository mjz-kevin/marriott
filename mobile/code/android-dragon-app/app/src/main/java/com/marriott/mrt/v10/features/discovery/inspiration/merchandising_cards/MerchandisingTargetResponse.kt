package com.marriott.mrt.v10.features.discovery.inspiration.merchandising_cards

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.models.persistence.property.dbRunOrNull
import com.marriott.mrt.v10.core.networking.dem.response.TargetTracking
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.util.DateUtils.hasElapsedNDaysToToday
import com.marriott.mrt.v10.features.discovery.inspiration.InspirationBaseTargetResponse
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.collections.orEmpty

private const val MAXIMUM_NEW_ITEM_DURATION_DAY = 3
data class MerchandisingTargetResponse(
        val adobeTargetKey: String,
        val sourceSystem: String? = "",
        val sourceIdentifier: String = "",
        val contentList: List<MerchandisingContent>? // actually just 1 element
) : InspirationBaseTargetResponse {
    companion object {

        const val MERCHANDISING_MINIMUM_SIZE = 4

        fun toMerchandisingTargetResponse(demModel: DEMModel): MerchandisingTargetResponse {
            val contentList =
                    demModel.customizeContentList?.takeIf { it.isJsonArray }?.toString()?.let {
                        dbRunOrNull {
                            Gson().fromJson<List<MerchandisingContent>>(
                                    it, object : TypeToken<List<MerchandisingContent>>() {}.type
                            )
                        }
                    }
            return MerchandisingTargetResponse(
                    adobeTargetKey = demModel.adobeTargetKey,
                    sourceSystem = demModel.sourceSystem,
                    sourceIdentifier = demModel.sourceIdentifier,
                    contentList = contentList
            )
        }
    }

    fun fallbackIfInvalid(buildFallbackResponse: () -> MerchandisingTargetResponse): MerchandisingTargetResponse {
        return if (contentList?.firstOrNull()?.content.orEmpty().size < MERCHANDISING_MINIMUM_SIZE) {
            buildFallbackResponse()
        } else {
            this
        }
    }
}

data class MerchandisingContent(
        @SerializedName("content") val content: List<MerchandisingCardItem>?
)

data class MerchandisingCardItem(
        @SerializedName("tracking") val tracking: TargetTracking?,
        @SerializedName("layoutHint") val layoutHint: String?,
        @SerializedName("postDate") val postDate: String?,
        @SerializedName("expirationDate") val expirationDate: String?,
        @SerializedName("tag") val tag: String?,
        @SerializedName("image") val image: String?,
        @SerializedName("title") val title: String?,
        @SerializedName("subTitle") val subTitle: String?,
        @SerializedName("destination") val destination: String?
) {
    fun isNew(): Boolean {
        return parsePostDateToMilli()
                ?.hasElapsedNDaysToToday(MAXIMUM_NEW_ITEM_DURATION_DAY).getOrFalse().not()
    }

    fun parsePostDateToMilli(): Long? {
        if (postDate.isNullOrBlank()) return null

        return try {
            ZonedDateTime.parse(postDate)
                    .withZoneSameInstant(ZoneId.systemDefault()).toInstant().toEpochMilli()
        } catch (_: Exception) {
            null
        }
    }
}