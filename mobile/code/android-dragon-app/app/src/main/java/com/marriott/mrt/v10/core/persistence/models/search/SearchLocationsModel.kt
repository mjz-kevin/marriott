package com.marriott.mrt.v10.core.persistence.models.search

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import kotlin.collections.ArrayList

/**
 * Model used to display location search suggestions results based on search query.
 */
@Entity
data class SearchLocationsModel(
        @PrimaryKey val queryText: String = "",
        val suggestions: List<LocationSuggestionModel> = ArrayList()
) : BaseModel(currentModelVersion = 1)

/**
 * Data Class to hold a location suggestion search result.
 */
data class LocationSuggestionModel(
        val id: String,
        val locationName: String
)
