package com.marriott.mrt.v10.features.common.feature_highlights.view_model

sealed class FeatureHighlightsEvents {
    data class NavigateToNextItem(val position: Int) : FeatureHighlightsEvents()
    object NavigateBackToApp : FeatureHighlightsEvents()
}
