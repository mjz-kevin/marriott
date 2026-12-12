package com.marriott.mrt.v10.core.persistence.models.ambassador

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.gpc_lookup.DataItems

/**
 * Entity for AmbassadorExperience lookups data
 */

@Entity
data class AmbassadorExperienceModel(
        @PrimaryKey val label: String,
        val experienceItems: List<DataItems>
) : BaseModel(currentModelVersion = 1)
