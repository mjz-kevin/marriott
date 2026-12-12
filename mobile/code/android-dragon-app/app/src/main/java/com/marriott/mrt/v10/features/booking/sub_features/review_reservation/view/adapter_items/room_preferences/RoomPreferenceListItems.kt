package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.room_preferences

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun RoomPreferenceListItem(
    index: Int,
    item: RoomPreferenceUiItem,
    items: List<RoomPreferenceUiItem>,
    modifier: Modifier = Modifier,
) {
    when (item) {
        is RoomPreferenceUiItem.SubHeader -> {
            RoomPreferenceSubHeaderView(item = item, modifier = modifier)
        }
        is RoomPreferenceUiItem.Preference -> {
            val previousPreferenceTile = items.getOrNull(index - 1) as? RoomPreferenceUiItem.Preference
            if (previousPreferenceTile == null || previousPreferenceTile.subheading != item.subheading) {
                RoomPreferenceGuaranteedGroupHeaderView(
                    text = item.subheading,
                    modifier = modifier,
                )
            }
            RoomPreferenceTileView(item = item, modifier = modifier)
        }
    }
}

fun LazyListScope.roomPreferenceListItems(
    items: List<RoomPreferenceUiItem>,
    modifier: @Composable () -> Modifier = { Modifier },
) {
    items.forEachIndexed { index, item ->
        when (item) {
            is RoomPreferenceUiItem.SubHeader -> {
                item(key = "pref-subheader-${item.text}-$index") {
                    RoomPreferenceSubHeaderView(item = item, modifier = modifier())
                }
            }
            is RoomPreferenceUiItem.Preference -> {
                val previousPreferenceTile = items.getOrNull(index - 1) as? RoomPreferenceUiItem.Preference
                if (previousPreferenceTile == null || previousPreferenceTile.subheading != item.subheading) {
                    item(key = "pref-group-${item.subheading}-$index") {
                        RoomPreferenceGuaranteedGroupHeaderView(
                            text = item.subheading,
                            modifier = modifier(),
                        )
                    }
                }
                item(key = "pref-tile-${item.text}-$index") {
                    RoomPreferenceTileView(item = item, modifier = modifier())
                }
            }
        }
    }
}
