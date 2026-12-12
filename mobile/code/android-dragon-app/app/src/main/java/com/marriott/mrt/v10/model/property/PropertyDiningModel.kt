package com.marriott.mrt.v10.model.property

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Data model to hold the property dining info.
 */
@Entity
data class PropertyDiningModel(
        @PrimaryKey
        val propertyCode: String,
        val diningList: List<PropertyDining> = emptyList(),
        val total: Int = 0
) : BaseModel(currentModelVersion = 1)

/**
 * Data Class to hold property fitness information
 */
data class PropertyDining(
        val diningId: String? = null,
        val name: String? = null,
        val description: String? = null,
        val onProperty: Boolean = false,
        val sittingServed: String? = null,
        val distance: Double? = null,
        val distanceDisplay: String? = null,
        val breakfast: Boolean = false,
        val lunch: Boolean = false,
        val dinner: Boolean = false,
        val attire: String? = null,
        val cuisine: String? = null,
        val url: String? = null,
        val reservationRequired: Boolean = false,
        val reservationURL: String? = null,
        val phones: List<String> = emptyList(),
        val emails: List<String> = emptyList(),
        val addressLine1: String? = null,
        val addressCity: String? = null,
        val addressStateProvince: String? = null,
        val addressPostalCode: String? = null,
        val addressCountryDescription: String? = null,
        val operationSchedules: List<OperationSchedule> = emptyList(),
        @Deprecated("Use operationSchedules instead")
        val operatingHours: List<OperatingHours> = emptyList(),
        val images: List<ImageModel> = emptyList(),
        @Deprecated("Global repo has removed this")
        val defaultImage: Int? = null
)

fun PropertyDining.fullAddress(): String? {
    val countryStateAddress = if (addressStateProvince.isNullOrEmpty()) {
        addressCountryDescription
    } else {
        "$addressStateProvince ${addressPostalCode.orEmpty()}"
    }

    return if (!addressLine1.isNullOrEmpty() && !addressCity.isNullOrEmpty()) {
        val baseAddress = "$addressLine1\n$addressCity"
        if (countryStateAddress.isNullOrBlank()) {
            baseAddress
        } else {
            "$baseAddress, $countryStateAddress"
        }
    } else {
        null
    }
}
