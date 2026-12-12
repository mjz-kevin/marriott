package com.marriott.mrt.v10.features.common.config

data class EnhancedUrgentUpdateState(
        val title: String? = null,
        val message: String? = null,
        val iconImageUrl: String? = null,
        val learnMoreUrl: String? = null,
        val downloadUrl: String? = null
) {

    val showGooglePlayButton: Boolean
        get() = false

    val showChinaButton: Boolean
        get() = !downloadUrl.isNullOrEmpty()
}
