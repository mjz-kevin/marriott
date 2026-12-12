package com.marriott.mrt.v10.features.loyalty.account_hub.security_hub.viewModel

data class SecurityHubState(
        val showMFASwitch: Boolean = false,
        val isMFAEnabled: Boolean = false,
        val isBiometricEnabled: Boolean = false,
        val touchIdEnabled: Boolean = false
)
