package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items

fun List<RoomListComposeItem>.countInlineRateCards(): Int = sumOf { item ->
    when (item) {
        is OnePageRateCardItem -> 1
        is OnePageRateTypeSectionItem ->
            item.rateCardList.count { it is OnePageRateCardItem }
        else -> 0
    }
}
