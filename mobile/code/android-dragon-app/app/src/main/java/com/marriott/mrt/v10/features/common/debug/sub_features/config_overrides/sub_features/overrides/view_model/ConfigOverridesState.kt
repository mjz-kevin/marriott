package com.marriott.mrt.v10.features.common.debug.sub_features.config_overrides.sub_features.overrides.view_model

import com.marriott.components.generic_adapter.GenericItem

data class ConfigOverridesState(
        val searchHint: String = "Search",
        val configOverridesItems: List<GenericItem> = emptyList()
)
