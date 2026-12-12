package com.marriott.mrt.v10.features.common.kill_switch

data class KillSwitchState(
        val message: String,
        val isLoading: Boolean = false
)
