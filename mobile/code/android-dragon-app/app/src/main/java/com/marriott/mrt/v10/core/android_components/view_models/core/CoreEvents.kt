package com.marriott.mrt.v10.core.android_components.view_models.core

sealed class CoreEvents {
    object NavigateToKillSwitch : CoreEvents()
    data class DisplayEnhancedUrgentUpdate(
            val title: String?,
            val message: String?,
            val iconUrl: String?,
            val learnMoreUrl: String?,
            val storeUrl: String?
    ) : CoreEvents()

    data class DisplayUrgentUpdate(val message: String?) : CoreEvents()
    data class DisplaySoftUpdate(val message: String?) : CoreEvents()
    data class DisplayMessage(val message: String) : CoreEvents()
    object OnInitialRefreshComplete : CoreEvents()
}
