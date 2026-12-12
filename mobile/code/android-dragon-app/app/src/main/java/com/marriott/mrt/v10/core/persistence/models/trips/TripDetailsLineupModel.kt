package com.marriott.mrt.v10.core.persistence.models.trips

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * TODO: [TripDetailsLineupModel] is deprecated. We have removed the fields to ensure the table is cleared.
 *     Fully remove this Entity/Table once auto migration is stable.
 */
@Entity
data class TripDetailsLineupModel(
        @PrimaryKey val id: String
)
