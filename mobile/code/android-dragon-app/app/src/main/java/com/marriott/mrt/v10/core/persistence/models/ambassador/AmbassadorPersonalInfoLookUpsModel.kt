package com.marriott.mrt.v10.core.persistence.models.ambassador

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

@Entity
data class AmbassadorPersonalInfoLookUpsModel(
        @PrimaryKey
        val label: String,
        val industryOccupationList: List<IndustryOccupationLookup>,
        val petTypeList: List<PetTypeLookup>,
        val petOptions: List<PetOptionsLookup>
) : BaseModel(currentModelVersion = 1) {
    data class IndustryOccupationLookup(
            val code: String,
            val label: String?,
            val description: String?
    )

    data class PetTypeLookup(
            val code: String?,
            val label: String?,
            val description: String?
    )

    data class PetOptionsLookup(
            val code: String?,
            val label: String?,
            val description: String?
    )
}
