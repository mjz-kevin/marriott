package com.marriott.mrt.v10.core.persistence.models.ambassador

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

@Entity
data class AmbassadorUserSelectedExperience(
        @PrimaryKey val label: String,
        val events: List<Events>
) : BaseModel(currentModelVersion = 1) {
    data class Events(
            val code: String,
            val label: String?
    )
}
