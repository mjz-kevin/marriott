package com.marriott.mrt.v10.features.discovery.view_model

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.marriott.mrt.v10.features.discovery.utils.DiscoverTab

data class DiscoverUIState(
    val tab: DiscoverTab = DiscoverTab.Inspiration,
    val section: String = "",
    val isSignedIn: Boolean = false,
)

@Stable
class SectionState(initialSection: String) {
    var section by mutableStateOf(initialSection)
        private set

    fun updateSection(targetSection: String = "") {
        section = targetSection
    }
}

@Composable
fun rememberSectionState(initialSection: String = ""): SectionState {
    return remember(initialSection) { SectionState(initialSection) }
}
