package com.marriott.mrt.v10.core.persistence.models.lookup

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

@Entity
data class LookupModel(
        @PrimaryKey
        val typeId: String,
        val dataItemList: List<DataItem>,
        val label: String?,
) : BaseModel(currentModelVersion = 1)

data class DataItem(
        val code: String,
        val label: String?,
        val description: String?,
        val country: String? = null,
        val level: String? = null,
        val nightsRequired: String? = null
)
