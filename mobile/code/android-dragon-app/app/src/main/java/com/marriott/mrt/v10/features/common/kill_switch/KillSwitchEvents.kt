package com.marriott.mrt.v10.features.common.kill_switch

sealed class KillSwitchEvents {
    object NavigateToApp : KillSwitchEvents()
    data class NavigateToBookOnWeb(val url: String) : KillSwitchEvents()
}
