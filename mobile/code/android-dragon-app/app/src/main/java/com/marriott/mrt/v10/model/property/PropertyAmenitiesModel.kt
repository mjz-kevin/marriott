package com.marriott.mrt.v10.model.property

import androidx.room.Entity
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * This data model holds the Property Amenities /Attributes Information for a property.
 * This is a flat structure and can have different rows for different attributes for a given property.
 */
@Entity(primaryKeys = ["propertyCode", "attributeCode"])
data class PropertyAmenitiesModel(
        val propertyCode: String,
        val attributeCode: String,
        val amenityHeader: String,
        val name: String? = null,
        val typeCode: String? = null,
        val typeDescription: String? = null,
        val description: String? = null,
        val attributeCategory: String? = null,
        val feeDetailsOriginCurrency: String? = null,
        val feeDetailsOriginValue: String? = null,
        val feeDetailsOriginValueDecimalPoint: Int? = null,
        val feeDetailsDescription: String? = null,
        val fee: String? = null,
        val groupId: String? = null,
        val groupName: String? = null
) : BaseModel(currentModelVersion = 1)

const val AMENITY_TYPE_CODE = "Amenity"
const val FACILITY_ATTRIBUTE_CODE = "CNT.1"
const val GUEST_FACILITIES_ATTRIBUTE_CATEGORY = "Guest Facilities"
const val ACCESSIBILITY_ATTRIBUTE_CATEGORY = "Accessibility"
