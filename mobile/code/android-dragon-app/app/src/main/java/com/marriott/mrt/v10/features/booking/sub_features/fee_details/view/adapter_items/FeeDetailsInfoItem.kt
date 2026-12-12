package com.marriott.mrt.v10.features.booking.sub_features.fee_details.view.adapter_items

import com.marriott.mrt.v10.features.booking.adapter_model.BookingFeatureBulletTileItem

/**
 * Represents details of one mandatory fee
 *
 * @param title title of the mandatory fee section (i.e. Resort Fee, Destination Fee, etc)
 * @param bullets list of generic items each representing 1 an item covered by the mandatory fee
 *                currently used for Resort and Destination Fees
 * @param description text value explaining what is covered in the mandatory fee currently used for
 *                    the LA County ordinance fee
 */
data class FeeDetailsInfoItem(
        val title: String?,
        val bullets: List<BookingFeatureBulletTileItem> = emptyList(),
        val description: String? = null
) {

    val contentDescription = mutableListOf<String>().apply {
        title?.let { add(it) }
        description?.let { add(it) }
        bullets.forEach { item ->
            if (item is BookingFeatureBulletTileItem) {
                add(item.featureBulletDetailText)
            }
        }
    }.joinToString()
}
