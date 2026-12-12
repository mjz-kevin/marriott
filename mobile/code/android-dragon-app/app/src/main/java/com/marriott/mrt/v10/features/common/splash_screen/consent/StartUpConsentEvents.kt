package com.marriott.mrt.v10.features.common.splash_screen.consent

/**
 * Class used to handle events for StartUpConsentDialog
 */
sealed class StartUpConsentEvents {
    object AgreeButtonClicked : StartUpConsentEvents()
    object RejectButtonClicked : StartUpConsentEvents()
    data class GoToSplashFragment(val firstTime: Boolean) : StartUpConsentEvents()
}
