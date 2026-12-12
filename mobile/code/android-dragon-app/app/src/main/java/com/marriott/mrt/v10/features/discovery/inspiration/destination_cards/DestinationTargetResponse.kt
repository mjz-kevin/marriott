package com.marriott.mrt.v10.features.discovery.inspiration.destination_cards

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.marriott.mrt.v10.core.models.persistence.property.dbRunOrNull
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.features.discovery.inspiration.InspirationBaseTargetResponse

data class DestinationTargetResponse(
        val adobeTargetKey: String,
        val sourceSystem: String? = "",
        val sourceIdentifier: String = "",
        val contentList: List<DestinationCardContent>? // actually just 1 element
) : InspirationBaseTargetResponse {
    companion object {
        fun toDestinationTargetResponse(demModel: DEMModel): DestinationTargetResponse {
            val contentList =
                    demModel.customizeContentList?.takeIf { it.isJsonArray }?.toString()?.let {
                        dbRunOrNull {
                            Gson().fromJson<List<DestinationCardContent>>(
                                    it, object : TypeToken<List<DestinationCardContent>>() {}.type
                            )
                        }
                    }
            return DestinationTargetResponse(
                    adobeTargetKey = demModel.adobeTargetKey,
                    sourceSystem = demModel.sourceSystem,
                    sourceIdentifier = demModel.sourceIdentifier,
                    contentList = contentList
            )
        }
    }

    fun fallbackIfInvalid(buildFallbackResponse: () -> DestinationTargetResponse): DestinationTargetResponse {
        return if (contentList?.firstOrNull()?.content.isNullOrEmpty()) {
            buildFallbackResponse()
        } else {
            this
        }
    }
}