package com.marriott.mrt.v10.model.property

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Data model to hold the property attractions info.
 */
@Entity
data class PropertyAttractionsModel(
        @PrimaryKey
        val propertyCode: String,
        val attractionsList: List<PropertyAttraction> = emptyList(),
        val total: Int = 0
) : BaseModel(currentModelVersion = 1)

/**
 * Data Class to hold property attraction information
 */
data class PropertyAttraction(
        val id: String? = null,
        val name: String? = null,
        val code: String? = null,
        val preferred: Boolean = false,
        val description: String? = null,
        val lookup: String? = null,
        val country: String? = null,
        val distance: String? = null,
        val url: String? = null,
        val phones: List<String> = emptyList(),
        val emails: List<String> = emptyList()
)
