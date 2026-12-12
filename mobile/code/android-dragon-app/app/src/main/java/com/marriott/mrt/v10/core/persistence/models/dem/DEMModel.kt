package com.marriott.mrt.v10.core.persistence.models.dem

import androidx.room.Entity
import com.google.gson.JsonElement
import com.marriott.mrt.core.extensions.emptyToNull
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.util.LocaleUtils

@Entity(primaryKeys = ["adobeTargetKey", "contentLocale"])
data class DEMModel(
        val adobeTargetKey: String,
        val sourceSystem: String? = "",
        val sourceIdentifier: String = "",
        val sourceSubIdentifier: String = "", // used for cobrand targeting
        val sourceParameters: Map<String?, Any?> = emptyMap(),
        val position: Int = 0,
        val isCobrandModel: Boolean = false,
        val demContentList: MutableList<DEMContent> = mutableListOf(),
        val customizeContentList: JsonElement? = null,
        val contentLocale: String = LocaleUtils.getDeviceLanguage()
) : BaseModel(currentModelVersion = 1)

fun DEMModel.getContentListOrNull() = demContentList.emptyToNull()
