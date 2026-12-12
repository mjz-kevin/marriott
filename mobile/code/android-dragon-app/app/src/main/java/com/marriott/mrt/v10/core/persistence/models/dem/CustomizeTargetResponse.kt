package com.marriott.mrt.v10.core.persistence.models.dem

import com.google.gson.Gson
import com.marriott.mrt.v10.core.models.persistence.property.dbRunOrNull
import com.marriott.mrt.v10.core.util.LocaleUtils

data class CustomizeTargetResponse(
        val adobeTargetKey: String,
        val sourceSystem: String? = "",
        val sourceIdentifier: String = "",
        val sourceSubIdentifier: String = "",
        val sourceParameters: Map<String?, Any?> = emptyMap(),
        val position: Int = 0,
        val isCobrandModel: Boolean = false,
        val contentList: List<CustomizeContent>?,
        val contentLocale: String = LocaleUtils.getDeviceLanguage()
) {
    companion object {
        fun parse(demModel: DEMModel, type: java.lang.reflect.Type): CustomizeTargetResponse {
            val contentList = demModel.customizeContentList?.takeIf { it.isJsonArray }?.toString()?.let {
                dbRunOrNull {
                    Gson().fromJson<List<CustomizeContent>>(it, type)
                }
            }
            return CustomizeTargetResponse(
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

    fun addModelToMap(map: LinkedHashMap<String, CustomizeTargetResponse>) =
            map.computeIfPresent(adobeTargetKey) { _, model: CustomizeTargetResponse ->
                model.copy(contentList = model.contentList?.toMutableList()?.apply {
                    addAll(contentList.orEmpty())
                })
            } ?: map.computeIfAbsent(adobeTargetKey) {
                this
            }
}

interface CustomizeContent {
    /**
     * the data string should format as yyyy-MM-dd'T'HH:mm:ssXXX
     */
    fun fetchExpirationDate(): String?
}

