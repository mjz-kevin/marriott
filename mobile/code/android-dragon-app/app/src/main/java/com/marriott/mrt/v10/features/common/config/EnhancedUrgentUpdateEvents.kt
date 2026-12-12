package com.marriott.mrt.v10.features.common.config

sealed class EnhancedUrgentUpdateEvents {
    data class NavigateToLearnMore(val url: String) : EnhancedUrgentUpdateEvents()
    data class NavigateToDownloadNow(val url: String) : EnhancedUrgentUpdateEvents()
}
