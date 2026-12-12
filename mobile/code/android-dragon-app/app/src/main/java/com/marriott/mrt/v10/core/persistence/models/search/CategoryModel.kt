package com.marriott.mrt.v10.core.persistence.models.search

import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.persistence.models.filter.FilterBrand

/**
 * Model for holding category search related data.
 * @param categoryAmenities a list of categories included in a deeplink (amenities, prop types)
 * @param brands a list of [FilterBrand]s associated with a category search
 * @param propertyIds a list of properties codes associated with a category search
 * @param categoryText text used as the SR header text in a category search
 * @param isMarshaCodeSearch whether a MARSHA code was passed to the deeplink
 */
data class CategoryModel(
        val categoryAmenities: List<Amenity> = emptyList(),
        val brands: List<FilterBrand> = emptyList(),
        val propertyIds: List<String> = emptyList(),
        val categoryText: String? = null,
        val isMarshaCodeSearch: Boolean = false
)
