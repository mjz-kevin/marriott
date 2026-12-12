package com.marriott.mrt.v10.features.common.debug.sub_features.adobe_overrides.view_model

import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelDescription

data class AdobeOverridesState(
        val title: String = "Adobe Parameters",
        val altCustomerId: String? = null,
        val rpcCode: String? = null,
        val offerCode: String? = null,
        val specialMessage: String? = null,
        val ecid: String? = null,
        val propertyCode: String? = null,
        val memberLevels: List<String> =
                listOf(
                        LevelDescription.BASIC,
                        LevelDescription.SILVER,
                        LevelDescription.GOLD,
                        LevelDescription.PLATINUM,
                        LevelDescription.TITANIUM,
                        LevelDescription.AMBASSADOR
                ),
        val countryCodes: List<String> = emptyList(),
        val languageCodes: List<String> = emptyList(),
        val currencyCode: List<String> = emptyList(),
        val ipAddressList: List<String> = emptyList(),
)
