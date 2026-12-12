package com.marriott.mrt.v10.features.common.debug.sub_features.virtualized.adapter_items

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * Header used to break out sections for partial services in the [VirtualizedServicesFragment]
 */
data class VirtualServiceHeaderItem(
        val header: String
) : GenericItem() {

    override fun getLayoutId() = R.layout.list_item_virtual_services_header_10

}
