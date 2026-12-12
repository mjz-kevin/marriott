package com.marriott.mrt.v10.model.property

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Data model to hold the property swimming info.
 */
@Entity
data class PropertySwimmingModel(
        @PrimaryKey
        val propertyCode: String,
        val swimmingList: List<PropertySwimming> = emptyList(),
        val total: Int = 0
) : BaseModel(currentModelVersion = 1)

/**
 * Data Class to hold property swimming information
 */
data class PropertySwimming(
        val swimmingId: String? = null,
        val name: String? = null,
        val categoryCode: String? = null,
        val categoryDescription: String? = null,
        val description: String? = null,
        val onProperty: Boolean = false,
        val detailsList: List<String> = emptyList(),
        val operationHours: String? = null,
        val phones: List<String> = emptyList()
)
