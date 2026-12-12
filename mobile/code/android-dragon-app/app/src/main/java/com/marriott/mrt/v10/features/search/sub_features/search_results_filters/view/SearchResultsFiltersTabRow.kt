package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
internal fun SearchResultsFiltersTabRow(
    selectedTab: SearchResultsFiltersTab,
    onTabSelected: (SearchResultsFiltersTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(
                horizontal = generalDimens.space_xlarge
            )
            .padding(bottom = generalDimens.space_large),
        horizontalArrangement = Arrangement.spacedBy(generalDimens.space_medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SearchResultsFiltersTab.entries.forEach { tab ->
            SearchResultsFiltersTabPill(
                tab = tab,
                selected = tab == selectedTab,
                onClick = { onTabSelected(tab) },
            )
        }
    }
}

@Composable
private fun SearchResultsFiltersTabPill(
    tab: SearchResultsFiltersTab,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(percent = 50)
    Text(
        text = stringResource(tab.titleResId),
        type = Text.Type.BUTTON,
        textSize = Text.Size.SMALL,
        colorType = if (selected) Text.ColorType.INVERSE else Text.ColorType.DEFAULT,
        maxLines = 1,
        modifier = Modifier
            .semantics {
                role = Role.Tab
                this.selected = selected
            }
            .clip(shape)
            .background(if (selected) colors.actionBackground else Color.Transparent)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(
                horizontal = generalDimens.space_large,
                vertical = generalDimens.space_medium,
            ),
    )
}

@MrtPreview
@Composable
private fun SearchResultsFiltersTabRowPreview() {
    BonvoyTheme {
        SearchResultsFiltersTabRow(
            selectedTab = SearchResultsFiltersTab.DISPLAY_PREFERENCE,
            onTabSelected = {},
        )
    }
}
