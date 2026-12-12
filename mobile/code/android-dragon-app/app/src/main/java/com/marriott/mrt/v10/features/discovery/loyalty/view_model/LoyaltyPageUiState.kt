package com.marriott.mrt.v10.features.discovery.loyalty.view_model

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

@Stable
internal class LoyaltyPageUiState(
    initialSelectedTabIndex: Int = 0,
    initialShowBottomSheet: Boolean = false,
    initialBottomSheetItemId: String = ""
) {
    var selectedTabIndex by mutableIntStateOf(initialSelectedTabIndex)
        private set

    var showBottomSheet by mutableStateOf(initialShowBottomSheet)
        private set

    var bottomSheetItemId by mutableStateOf(initialBottomSheetItemId)
        private set

    fun hideBottomSheet() {
        bottomSheetItemId = ""
        showBottomSheet = false
    }

    fun showBottomSheet(itemId: String) {
        bottomSheetItemId = itemId
        showBottomSheet = true
    }

    fun updateSelectedTabIndex(index: Int) {
        selectedTabIndex = index
    }

    companion object {
        val Saver: Saver<LoyaltyPageUiState, *> = Saver(
            save = { it.selectedTabIndex },
            restore = {
                LoyaltyPageUiState(
                    initialSelectedTabIndex = it,
                )
            }
        )
    }
}

@Composable
internal fun rememberLoyaltyPageUiState(initialSelectedTabIndex: Int = 0) = rememberSaveable(
    saver = LoyaltyPageUiState.Saver
) {
    LoyaltyPageUiState(initialSelectedTabIndex = initialSelectedTabIndex)
}
