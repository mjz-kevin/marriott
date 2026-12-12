package com.marriott.mrt.v10.model.property

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Data model to hold the property fitness info.
 */
@Entity
data class PropertyFitnessModel(
        @PrimaryKey
        val propertyCode: String,
        val fitnessList: List<PropertyFitness> = emptyList(),
        val total: Int = 0
) : BaseModel(currentModelVersion = 1)

/**
 * Data Class to hold property fitness information
 */
data class PropertyFitness(
        val fitnessId: String? = null,
        val name: String? = null,
        val categoryCode: String? = null,
        val categoryDescription: String? = null,
        val description: String? = null,
        val fitnessDescription: String? = null,
        val onProperty: Boolean = false,
        val url: String? = null,
        val freeWeights: String? = null,
        val cardioEquip: String? = null,
        val equipment: String? = null,
        val classes: String? = null,
        val services: String? = null,
        val guestPrivileges: String? = null,
        val distanceValue: Float? = null,
        val distanceUnitCode: String? = null,
        val distanceUnitDescription: String? = null,
        val distanceDescription: String? = null,
        val operationHours: String? = null,
        val phones: List<String> = emptyList()
)
