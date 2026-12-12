package com.marriott.mrt.v10.features.discovery.inspiration.daily_poster

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.marriott.mrt.v10.core.models.persistence.property.dbRunOrNull
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.features.discovery.inspiration.InspirationBaseTargetResponse
import com.marriott.mrt.v10.features.discovery.inspiration.daily_poster.page.PosterItem
import java.time.LocalDate
import java.time.ZoneId

class PosterTargetResponse(
        val adobeTargetKey: String,
        val sourceSystem: String? = "",
        val sourceIdentifier: String = "",
        val contentList: List<PosterItem>?
) : InspirationBaseTargetResponse {
    companion object {
        fun toPosterTargetResponse(demModel: DEMModel): PosterTargetResponse {
            val contentList = demModel.customizeContentList?.takeIf { it.isJsonArray }?.toString()?.let {
                dbRunOrNull {
                    Gson().fromJson<List<PosterItem>>(
                            it, object : TypeToken<List<PosterItem>>() {}.type
                    )
                }
            }
            return PosterTargetResponse(
                    adobeTargetKey = demModel.adobeTargetKey,
                    sourceSystem = demModel.sourceSystem,
                    sourceIdentifier = demModel.sourceIdentifier,
                    contentList = contentList
            )
        }
    }

    fun getPosterOfToday(): PosterItem?{
        val dayOfMonth = LocalDate.now(ZoneId.systemDefault()).dayOfMonth
        return contentList?.firstOrNull() {item ->
            item.dayOfMonth == dayOfMonth
        }
    }

    fun fallbackIfInvalid(buildFallbackResponse: () -> PosterTargetResponse): PosterTargetResponse {
        val posterToday = getPosterOfToday()
        return if (posterToday == null || posterToday.image.isNullOrEmpty()) {
            buildFallbackResponse()
        } else {
            this
        }
    }
}