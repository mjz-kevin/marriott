package com.marriott.mrt.v10.features.common.debug.sub_features.website_overrides.view_model

sealed class WebsiteOverridesEvents {

    data class NavigateToCreateWebsiteOverride(val originalUrl: String?, val overrideUrl: String?) : WebsiteOverridesEvents()

    object NavigateBack : WebsiteOverridesEvents()
}
