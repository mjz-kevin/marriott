package com.marriott.mrt.v10.core.persistence.models.booking

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Informs which Central Reservation System (CRS) a property belongs to on the backend.
 * ex. Marsha
 * ex. DSP - also known as - Enhanced Reservation System (ERS)
 * ex. ACRS - Advanced Central Reservation System
 *
 * @param propertyId the 5-digit unique identifier for a property
 * @param crsSystem which reservation system the hotel belongs to (ex. ACRS, DSP, MARSHA)
 * @param isDTT whether or not calls for this property should be directed through DTT UXL
 */
@Entity
data class PropertyReservationSystemModel(
    @PrimaryKey val propertyId: String,
    val crsSystem: String?,
    val isDTT: Boolean
) : BaseModel(currentModelVersion = 1)
