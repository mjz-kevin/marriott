package com.marriott.mrt.v10.features.common.debug.sub_features.feature_flags.view_model

import com.marriott.mrt.v10.features.common.debug.sub_features.feature_flags.view_model.adapter_model.FeatureFlagItem

data class FeatureFlagsState(
        val featureFlagItems: List<FeatureFlagItem> = emptyList()
)
