package com.marriott.mrt.v10.model.property

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Data model to hold the property policies info.
 */
@Entity
data class PropertyPoliciesModel(
        @PrimaryKey
        val propertyCode: String,
        val checkInTime: String? = null,
        val checkOutTime: String? = null,
        val petsAllowed: Boolean = false,
        val petsPolicyDescription: String? = null,
        val petsPolicyRefundableFee: Double? = null,
        val petsPolicyNonRefundableFee: Double? = null,
        val petsPolicyAdditionalFee: Double? = null,
        val petsPolicyNumberAllowed: Int? = null,
        val petsPolicyMaxWeight: Int? = null
) : BaseModel(currentModelVersion = 2) {

    /**
     * @return whether the policies model contains any pet data.
     */
    fun hasPetData() = listOf(
            petsPolicyDescription?.orNull(),
            petsPolicyRefundableFee,
            petsPolicyNonRefundableFee,
            petsPolicyNumberAllowed,
            petsPolicyAdditionalFee,
            petsPolicyMaxWeight
    ).any { it != null }
}
