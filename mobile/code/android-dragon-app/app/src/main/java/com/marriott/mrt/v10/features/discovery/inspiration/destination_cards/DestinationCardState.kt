package com.marriott.mrt.v10.features.discovery.inspiration.destination_cards

import com.marriott.mrt.v10.core.networking.dem.response.TargetTracking

data class DestinationCardState(
        val layoutHint: DestinationCardType?,
        val title: String?, // could be null or empty
        val backgroundImage: String?, // only for RIGHT_STACK
        val label: String?, // only for RIGHT_STACK
        val destination: String?, // only for RIGHT_STACK
        val tracking: TargetTracking?, // only for RIGHT_STACK
        val cells: List<DestinationCellState> // size of 4, 3, 2 for GRID_FOUR, TOP_WIDE & RIGHT_STACK
)

data class DestinationCellState(
        val tracking: TargetTracking?,
        val title: String?,
        val subTitle: String?, // for GRID_FOUR & TOP_WIDE, but can be empty or null; for RIGHT_STACK, always null
        val image: String?,
        val destination: String?
)
