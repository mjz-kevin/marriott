package com.marriott.mrt.v10.features.common.splash_screen

data class SplashScreenState(
        val isConsentAccepted: Boolean = true,
        val logoRevealState: LogoRevealState = LogoRevealState.LOADING
)

enum class LogoRevealState {
    LOADING, OPENING
}
