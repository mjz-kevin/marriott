package com.marriott.mrt.v10.features.home.inapp_notice

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.marriott.mrt.v10.core.models.persistence.property.dbRunOrNull
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel

class HomeNoticeTargetResponse(
    val adobeTargetKey: String,
    val sourceSystem: String? = "",
    val sourceIdentifier: String = "",
    val contentList: List<HomeNoticeItem>?
) {
    companion object {
        fun toNoticeTargetResponse(demModel: DEMModel): HomeNoticeTargetResponse {
            val contentList = demModel.customizeContentList?.takeIf { it.isJsonArray }?.toString()?.let {
                dbRunOrNull {
                    Gson().fromJson<List<HomeNoticeItem>>(
                        it,
                        object : TypeToken<List<HomeNoticeItem>>() {}.type
                    )
                }
            }
            return HomeNoticeTargetResponse(
                adobeTargetKey = demModel.adobeTargetKey,
                sourceSystem = demModel.sourceSystem,
                sourceIdentifier = demModel.sourceIdentifier,
                contentList = contentList
            )
        }
    }
}
