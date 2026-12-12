package com.marriott.mrt.v10.model.property

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Data model to hold the property Airport info.
 */
@Entity
data class PropertyAirportModel(
        @PrimaryKey
        val propertyCode: String,
        val airports: List<PropertyAirport> = emptyList(),
) : BaseModel(currentModelVersion = 1)

data class PropertyAirport(
        val id: String? = null,
        val name: String? = null,
        val alternativeTransport: String? = null,
        val attribute: String? = null,
        val complimentaryShuttle: Boolean = false,
        val phoneNumber: String? = null,
        val distanceValue: Float? = null,
        val distanceUnitCode: String? = null,
        val distanceUnitDescription: String? = null,
        val distanceDescription: String? = null,
        val drivingDirections: String? = null,
        val fees: List<AirportFee> = emptyList(),
        val hasCourtesyPhone: Boolean = false,
        val url: String? = null,
        val primaryAirport: Boolean = false,
        val shuttlePhone: String? = null,
        val shuttleOperationHours: String? = null,
        val vacationsByMarriottAirport: Boolean = false
)

data class AirportFee(
        val value: Int? = null,
        val valueDecimalPoint: Int? = null,
        val currency: String? = null,
        val code: String? = null,
        val frequency: String? = null,
        val description: String? = null
)
