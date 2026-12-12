package com.marriott.mrt.v10.features.booking.adapter_model

import androidx.annotation.StyleRes
import com.marriott.mrt.R
import kotlinx.parcelize.Parcelize

/**
 * This class consists of a label text and rate text for different tiles in the
 * summary of charges pricing breakdown on Rate Variations and Review Reservation Screen.
 * This supports dynamic text style for the row.
 *
 * ex. Sat, Dec 19                  411.15 USD
 * ex. Total Price Per Room         831.15 USD
 */
@Parcelize
data class RateSplitTileItem(
        val label: String,
        val rate: String,
        val isDividerVisible: Boolean = false,
        @StyleRes val textStyleRes: Int = R.style.Text_Label_Small_Alternate
) : ParcelableGenericItem() {
    override fun getLayoutId() = R.layout.list_item_rate_split_tile_10
}
