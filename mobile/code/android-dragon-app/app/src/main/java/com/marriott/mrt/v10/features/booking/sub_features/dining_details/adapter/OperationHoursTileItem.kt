package com.marriott.mrt.v10.features.booking.sub_features.dining_details.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * A operation hours item for showing day and hours open
 */
data class OperationHoursTileItem(
        val days: String,
        val hours: String
) : GenericItem() {
    override fun getLayoutId(): Int = R.layout.list_item_operation_hours_10
}
