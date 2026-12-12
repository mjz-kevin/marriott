package com.marriott.mrt.bonvoy_components.demo

import androidx.appcompat.app.AppCompatDelegate
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel

class DemoViewModel : MarriottBaseComposeViewModel<DemoState, DemoEvent, DemoIntent>() {

    override fun buildInitialState() = DemoState

    override fun processIntent(intent: DemoIntent) {
        when (intent) {
            is DemoIntent.ToggleDarkMode -> toggleLightDark(intent.isDarkMode)
        }
    }

    private fun toggleLightDark(isDarkMode: Boolean) {
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
    }
}
