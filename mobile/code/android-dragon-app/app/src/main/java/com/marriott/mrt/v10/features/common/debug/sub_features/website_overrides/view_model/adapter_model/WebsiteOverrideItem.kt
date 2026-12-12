package com.marriott.mrt.v10.features.common.debug.sub_features.website_overrides.view_model.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

data class WebsiteOverrideItem(
        val originalUrl: String,
        val overrideUrl: String,
        private val actions: WebsiteOverrideActions
) : GenericItem() {

    override fun getLayoutId(): Int = R.layout.platform_item_website_override_10

    override fun getItemActionCallback() = actions
}

interface WebsiteOverrideActions : GenericItemActionCallback {
    fun onWebsiteOverrideSelected(item: WebsiteOverrideItem?)
}
