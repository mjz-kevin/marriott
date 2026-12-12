package com.marriott.mrt.v10.features.discovery.inspiration.destination_cards

import com.google.gson.annotations.SerializedName
import com.marriott.mrt.v10.core.networking.dem.response.TargetTracking

/**
 *
 * For Json data structure, See:
 * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/2433306891/Mbox+data+structure+CNAPP_Destination_+iOS+Android+_+Dev+Prod
 *
 */

data class DestinationCardContent(
        @SerializedName("content") val content: List<DestinationCardItem>?
)

data class DestinationCardItem(
        @SerializedName("expirationDate") val expirationDate: String?, // for all 3 types
        @SerializedName("layoutHint") val layoutHint: String?,
        @SerializedName("title") val title: String?, // could be null or empty
        @SerializedName("backgroundImage") val backgroundImage: String?, // only for RIGHT_STACK
        @SerializedName("label") val label: String?, // only for RIGHT_STACK
        @SerializedName("destination") val destination: String?, // only for RIGHT_STACK
        @SerializedName("tracking") val tracking: TargetTracking?, // only for RIGHT_STACK
        // size of 4, 3, 2 for GRID_FOUR, TOP_WIDE & RIGHT_STACK
        @SerializedName("content") val cells: List<DestinationCellItem>?
) {
    fun getCardType(): DestinationCardType? {
        return when (layoutHint) {
            DestinationCardType.GRID_FOUR.layout -> DestinationCardType.GRID_FOUR
            DestinationCardType.TOP_WIDE.layout -> DestinationCardType.TOP_WIDE
            DestinationCardType.RIGHT_STACK.layout -> DestinationCardType.RIGHT_STACK
            else -> null
        }
    }

    fun toDestinationCardState(): DestinationCardState {
        val cellStates = cells?.map { cellItem ->
            cellItem.toDestinationCellState()
        }
        return DestinationCardState(
                layoutHint = getCardType(),
                title = title,
                backgroundImage = backgroundImage,
                label = label,
                destination = destination,
                tracking = tracking,
                cells = cellStates.orEmpty()
        )
    }
}

data class DestinationCellItem(
        @SerializedName("tracking") val tracking: TargetTracking?,
        @SerializedName("title") val title: String?,
        // for GRID_FOUR & TOP_WIDE, but can be empty or null; for RIGHT_STACK, always null
        @SerializedName("subTitle") val subTitle: String?,
        @SerializedName("image") val image: String?,
        @SerializedName("destination") val destination: String?
) {
    fun toDestinationCellState(): DestinationCellState {
        return DestinationCellState(
                tracking = tracking,
                title = title,
                subTitle = subTitle,
                image = image,
                destination = destination
        )
    }
}

enum class DestinationCardType(val layout: String) {
    GRID_FOUR("gridFour"),
    TOP_WIDE("topWide"),
    RIGHT_STACK("rightStack")
}