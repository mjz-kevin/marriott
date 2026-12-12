package com.marriott.mrt.v10.features.discovery.brand.view_model

import com.marriott.mrt.v10.features.discovery.brand.DiscoverBrandContent

data class DiscoverBrandState(
        val discoverBrandContents: List<DiscoverBrandContent>? = null,
        val isLoading: Boolean = true
)
