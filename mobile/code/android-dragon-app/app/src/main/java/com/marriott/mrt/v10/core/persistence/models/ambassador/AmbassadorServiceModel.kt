package com.marriott.mrt.v10.core.persistence.models.ambassador

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Data model to hold the Ambassador User service preferences
 * @param customerId
 * @param contactMethod
 * @param contactTimes
 * @param favoriteBusinessBrands
 * @param favoriteLeisureBrands
 *
 */
@Entity
data class AmbassadorServiceModel(
        @PrimaryKey val customerId: String = "",
        val contactMethod: ContactMethod? = null,
        val contactTimes: List<ContactTime> = emptyList(),
        val favoriteBusinessBrands: List<BusinessBrand> = emptyList(),
        val favoriteLeisureBrands: List<LeisureBrand> = emptyList(),
) : BaseModel(currentModelVersion = 1) {
    data class ContactMethod(val baseServiceModel: BaseServiceModel)

    data class ContactTime(val baseServiceModel: BaseServiceModel)

    data class BusinessBrand(val baseServiceModel: BaseServiceModel)

    data class LeisureBrand(val baseServiceModel: BaseServiceModel)

    data class BaseServiceModel(
            val code: String,
            val value: String
    )
}
