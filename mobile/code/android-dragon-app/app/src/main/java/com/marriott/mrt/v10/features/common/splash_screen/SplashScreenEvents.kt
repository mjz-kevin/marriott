package com.marriott.mrt.v10.features.common.splash_screen

import android.net.Uri

sealed class SplashScreenEvents {
    data class NavigateToApp(
            val isTimeout: Boolean,
            val data: Uri?,
            val deepLinkGraphId: Int? = null,
    ) : SplashScreenEvents()

    data class CheckBranchIOData(val hasBranchDeepLink: Boolean) : SplashScreenEvents()
    data object NavigateToKillSwitch : SplashScreenEvents()
    data object OnInitialRefreshComplete : SplashScreenEvents()
    data object RunDefaultCoreDataFlow : SplashScreenEvents()
}
