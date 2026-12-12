package com.marriott.mrt.v10.ui.common.navigation

import com.marriott.mrt.R

data class MRTBottomNavigationUiState(
    val items: List<NavItem> = NAV_ITEMS,
    val selectedItemId: Int = R.id.home,
    val isExpanded: Boolean = true,
    val showNavigationBarSpacer: Boolean = true,
)
