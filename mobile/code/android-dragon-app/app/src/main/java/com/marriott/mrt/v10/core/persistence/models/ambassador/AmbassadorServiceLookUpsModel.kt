package com.marriott.mrt.v10.core.persistence.models.ambassador

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Entity for Ambassador Service LookUps Data
 * @param label
 * @param contactMethodOptions
 * @param contactTimeOptions
 */
@Entity
data class AmbassadorServiceLookUpsModel(
        @PrimaryKey
        val label: String,
        val contactMethodOptions: List<ContactMethodOptions>,
        val contactTimeOptions: List<ContactTimeOptions>,
) : BaseModel(currentModelVersion = 1) {
    data class ContactMethodOptions(val baseLookUpsModel: BaseLookUpsModel)

    data class ContactTimeOptions(val baseLookUpsModel: BaseLookUpsModel)

    data class BaseLookUpsModel(
            val code: String,
            val label: String?,
            val description: String?
    )
}
