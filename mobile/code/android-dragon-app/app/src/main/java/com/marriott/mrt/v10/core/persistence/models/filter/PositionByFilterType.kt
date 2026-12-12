package com.marriott.mrt.v10.core.persistence.models.filter

/**
 * This is useful to sort the [FilterType] amenities by bitPosition in their own section header
 * @param bitPosition position respective to filterType
 * @param filterType primary category
 */
data class PositionByFilterType(
        val bitPosition: Int,
        val filterType: FilterType
)
