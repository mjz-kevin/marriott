package com.marriott.mrt.v10.features.search.sub_features.location_input.view_model

import com.marriott.components.generic_adapter.GenericItem

/**
 * Gets the list of pick up where you left off tile items for location input.
 */
data class PickUpWhereYouLeftOffState(
        val puwyloTileItems: List<GenericItem> = emptyList()
)
