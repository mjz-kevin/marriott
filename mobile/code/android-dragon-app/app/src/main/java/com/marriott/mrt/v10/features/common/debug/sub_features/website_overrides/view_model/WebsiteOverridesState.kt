package com.marriott.mrt.v10.features.common.debug.sub_features.website_overrides.view_model

import com.marriott.mrt.v10.features.common.debug.sub_features.website_overrides.view_model.adapter_model.WebsiteOverrideItem

data class WebsiteOverridesState(
        val websiteOverrideItems: List<WebsiteOverrideItem> = emptyList()
)
