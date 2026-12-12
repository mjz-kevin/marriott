package com.marriott.mrt.v10.core.persistence.models.gpc_lookup

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Entity for GPC lookups data
 */

@Entity
data class GPCLookupsModel(
        @PrimaryKey
        val label: String,
        val dataItem: List<DataItems>
) : BaseModel(currentModelVersion = 1)

data class DataItems(
        val code: String,
        val label: String?,
        val description: String?
)
