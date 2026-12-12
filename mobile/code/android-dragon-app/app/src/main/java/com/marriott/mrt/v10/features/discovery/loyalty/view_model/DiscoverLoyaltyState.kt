package com.marriott.mrt.v10.features.discovery.loyalty.view_model

import com.marriott.mrt.v10.features.discovery.loyalty.model.CncmsData

data class DiscoverLoyaltyState(
    val levelType: String? = null,
    val points: Int? = null,
    val isLoading: Boolean = true,
    val discoverLoyaltyData: CncmsData? = null,
    val propertySubSectionMap: Map<String, Map<String, PropertyInfo>> = emptyMap(),
    val hiddenPropertySubSectionIds: List<String> = emptyList(),
)

data class PropertyInfo(
    val code: String? = null,
    val title: String? = null,
    val subTitle: String? = null,
    val image: String? = null,
    val destination: String? = null,
)
