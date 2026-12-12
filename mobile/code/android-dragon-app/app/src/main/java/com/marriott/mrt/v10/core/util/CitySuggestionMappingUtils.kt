package com.marriott.mrt.v10.core.util

import com.marriott.mrt.v10.core.persistence.models.config.CitySuggestionMapping

object CitySuggestionMappingUtils {

    fun resolveDisplayName(
        query: String,
        locationName: String,
        mappings: Map<String, CitySuggestionMapping>?,
    ): String {
        val mapping = mappings?.get(query.replace(" ", "")) ?: return locationName
        return if (mapping.originalSuggestions.contains(locationName)) {
            mapping.updatedSuggestion
        } else {
            locationName
        }
    }
}
