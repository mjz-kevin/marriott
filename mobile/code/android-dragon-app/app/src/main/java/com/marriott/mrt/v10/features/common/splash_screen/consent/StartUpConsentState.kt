package com.marriott.mrt.v10.features.common.splash_screen.consent

/**
 * State Class to store StartUpConsent Data
 */
data class StartUpConsentState(
        val startUpConsentTileItems: List<StartUpConsentTileItem> = emptyList(),
        val headerString: String = "",
        val agreeButtonText: String = "",
        val rejectButtonText: String = "",
        val consentRequired: Boolean = false
)

/**
 * Class used to populate consent body in ConsentFragment
 */
data class StartUpConsentTileItem(
        val bulletPoint: String,
        val content: String
)
