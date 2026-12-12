package com.marriott.mrt.v10.core.persistence.models.brand

import androidx.room.Entity
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Model used to save the localised brand data
 * Composite primary key used so we have the models for different locales.
 */
@Entity(primaryKeys = ["brandCode", "locale"])
data class BrandModel(
        val brandCode: String,
        val locale: String,
        val localizedBrandName: String
) : BaseModel(currentModelVersion = 1)
