package com.marriott.mrt.v10.features.common.debug.sub_features.virtualized.view_model

import com.marriott.components.generic_adapter.GenericItem

/**
 * State for virtualized services.
 */
data class VirtualizedServicesState(
        val title: String = "Virtualized Services",
        val enabled: Boolean = true,
        val url: String = "",
        val port: String = "",
        val specificServiceEnabled: Boolean = false,
        val services: List<GenericItem> = emptyList()
)
