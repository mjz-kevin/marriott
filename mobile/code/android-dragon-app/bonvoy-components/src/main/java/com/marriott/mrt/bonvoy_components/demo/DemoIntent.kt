package com.marriott.mrt.bonvoy_components.demo

sealed class DemoIntent {
    data class ToggleDarkMode(val isDarkMode: Boolean) : DemoIntent()
}
