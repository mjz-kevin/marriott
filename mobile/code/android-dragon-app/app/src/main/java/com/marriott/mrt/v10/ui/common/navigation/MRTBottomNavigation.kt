package com.marriott.mrt.v10.ui.common.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.extension.noRippleClickable
import com.marriott.mrt.bonvoy_components.indicator.NavigationIndicator
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
fun MRTBottomNavigation(
    controller: MRTBottomNavigationController,
    modifier: Modifier = Modifier,
) {
    val uiState by controller.uiState.collectAsStateWithLifecycle()
    MRTBottomNavigationView(uiState, controller::onItemSelected, controller::onItemReselected, modifier)
}

@Composable
private fun MRTBottomNavigationView(
    uiState: MRTBottomNavigationUiState,
    onItemSelected: (Int) -> Unit,
    onItemReselected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val minBarHeight = dimensionResource(R.dimen.navigation_bottom_height)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(BonvoyTheme.colors.navBackground)
            .applyIf(uiState.showNavigationBarSpacer) {
                navigationBarsPadding()
            }
    ) {
        if (uiState.isExpanded) {
            HorizontalDivider(
                thickness = BonvoyTheme.generalDimens.divider_height,
                color = BonvoyTheme.colors.divider
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = minBarHeight)
            ) {
                uiState.items.forEach { item ->
                    val itemId = item.itemId ?: return@forEach
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .noRippleClickable(
                                onClick = {
                                    if (itemId == uiState.selectedItemId) {
                                        onItemReselected(itemId)
                                    } else {
                                        onItemSelected(itemId)
                                    }
                                },
                            )
                            .testTag("navigation_bar_item_$itemId"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (item.selected) {
                            NavigationIndicator(modifier = Modifier.width(48.dp))
                        } else {
                            Spacer(Modifier.height(BonvoyTheme.generalDimens.indicator_thickness))
                        }
                        NavItemView(item)
                    }
                }
            }
        }
    }
}

@MrtPreview
@Composable
private fun MRTBottomNavigationPreview() {
    BonvoyTheme {
        MRTBottomNavigationView(
            uiState = MRTBottomNavigationUiState().copy(
                items = NAV_ITEMS.map {
                    if (it.itemId == R.id.home) {
                        it.copy(selected = true)
                    } else {
                        it
                    }
                }
            ),
            onItemSelected = {},
            onItemReselected = {}
        )
    }
}
