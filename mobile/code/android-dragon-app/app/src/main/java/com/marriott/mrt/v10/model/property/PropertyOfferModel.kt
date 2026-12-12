package com.marriott.mrt.v10.model.property

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.offer.OfferInfoModel

/**
 * Data class to hold the MBOP offer information for each property
 */
@Entity
data class PropertyOfferModel(
        @PrimaryKey
        val propertyCode: String,
        val offers: List<OfferInfoModel>
) : BaseModel(currentModelVersion = 1)
