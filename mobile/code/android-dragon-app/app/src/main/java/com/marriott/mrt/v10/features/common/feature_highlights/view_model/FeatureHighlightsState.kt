package com.marriott.mrt.v10.features.common.feature_highlights.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.common.feature_highlights.view_model.adapter_model.FeatureHighlightsItem

data class FeatureHighlightsState(
        val featureHighlightsItems: List<FeatureHighlightsItem> = emptyList(),
        @StringRes val nextTextResId: Int = R.string.FEATURE_HIGHLIGHTS_NEXT
)
