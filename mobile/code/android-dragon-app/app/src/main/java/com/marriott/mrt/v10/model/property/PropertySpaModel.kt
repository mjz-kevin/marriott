package com.marriott.mrt.v10.model.property

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Data model to hold the property spa info.
 */
@Entity
data class PropertySpaModel(
        @PrimaryKey
        val propertyCode: String,
        val spaList: List<PropertySpa> = emptyList(),
        val total: Int = 0
) : BaseModel(currentModelVersion = 1)

/**
 * Data Class to hold property spa information
 */
data class PropertySpa(
        val spaId: String? = null,
        val name: String? = null,
        val description: String? = null,
        val appointmentRequired: Boolean = false,
        val spaServicesList: List<String> = emptyList(),
        val bookNowURL: String? = null,
        val url: String? = null,
        val operationHours: String? = null,
        val phones: List<String> = emptyList(),
        val emails: List<String> = emptyList(),
        val onProperty: Boolean = false,
        val distanceDetailsValue: Float? = null,
        val distanceUnitCode: String? = null,
        val distanceUnitDescription: String? = null,
        val distanceDirection: String? = null,
        val distanceDescription: String? = null
)
