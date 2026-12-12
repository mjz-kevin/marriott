package com.marriott.mrt.v10.model.property

/**
 * Data model to hold the nearby property basic info
 */
data class NearbyPropertyModel(
        val propertyCode: String,
        val propertyName: String,
        val brandCode: String,
        val distance: Double? = null,
        val latitude: Double? = null,
        val longitude: Double? = null,
        val imageUrl: String? = null,
)
