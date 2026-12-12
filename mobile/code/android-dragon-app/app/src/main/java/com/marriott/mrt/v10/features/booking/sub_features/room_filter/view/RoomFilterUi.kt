@file:OptIn(ExperimentalFoundationApi::class)

package com.marriott.mrt.v10.features.booking.sub_features.room_filter.view

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.booking.sub_features.room_filter.view_model.RoomFilterIntent
import com.marriott.mrt.v10.features.booking.sub_features.room_filter.view_model.RoomFilterItem
import com.marriott.mrt.v10.features.booking.sub_features.room_filter.view_model.RoomFilterState

object RoomFilterUi : BaseComposeUI<RoomFilterState, RoomFilterIntent>() {

    @Composable
    override fun BuildUI(
        state: RoomFilterState,
        processIntent: (RoomFilterIntent) -> Unit,
    ) {
        CollapsibleHeaderLayout(
            title = stringResource(R.string.FILTERS_TITLE),
            leftIcon = R.drawable.ic_close_10,
            leftDescription = R.string.CLOSE_ADA,
            onLeftIconClicked = { processIntent(RoomFilterIntent.NavigateBack) },
            rightActions = {
                TextButton(
                    label = stringResource(R.string.SEARCH_FILTER_CLEAR_BUTTON),
                    action = { processIntent(RoomFilterIntent.ClearAll) },
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.contentBackground),
            ) {
                RoomFilterList(
                    state = state,
                    processIntent = processIntent,
                    modifier = Modifier.weight(1f),
                )
                PrimaryButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = generalDimens.space_xlarge)
                        .padding(
                            top = generalDimens.space_large,
                            bottom = generalDimens.space_demi_xlarge
                        ),
                    label = stringResource(R.string.FAF_FLOATING_BUTTON_TITLE),
                    onClick = { processIntent(RoomFilterIntent.ShowResults) },
                )
            }
        }
    }
}

@Composable
private fun RoomFilterList(
    state: RoomFilterState,
    processIntent: (RoomFilterIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val grouped = state.filterItems.groupBy { it.subheading.orEmpty() }
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        grouped.forEach { (category, items) ->
            if (category.isNotEmpty()) {
                stickyHeader(key = "header_$category") {
                    Text(
                        text = category,
                        type = Text.Type.OVERLINE,
                        textSize = Text.Size.MEDIUM,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.contentBackground)
                            .padding(
                                top = generalDimens.space_demi_xlarge,
                                start = generalDimens.space_xlarge,
                                bottom = generalDimens.space_large,
                            ),
                    )
                }
            }
            items(items, key = { "$category-${it.id}" }) { item ->
                RoomFilterItemView(item) {
                    processIntent(RoomFilterIntent.ToggleFilter(item.id))
                }
            }
        }
    }
}

@Composable
private fun RoomFilterItemView(item: RoomFilterItem, onCheckedChanged: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCheckedChanged)
            .padding(horizontal = generalDimens.space_xlarge),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = item.label,
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.LARGE,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(
                    top = generalDimens.space_large,
                    bottom = generalDimens.space_large,
                    end = generalDimens.space_large
                )
        )
        Checkbox(
            checked = item.isChecked,
            modifier = Modifier.size(generalDimens.space_demi_xlarge),
            colors = CheckboxDefaults.colors(
                checkedColor = colors.actionBackground,
                uncheckedColor = colors.checkboxUnchecked,
                checkmarkColor = colors.baseBackground
            ),
            onCheckedChange = {
                onCheckedChanged()
            }
        )
    }
}

@Preview
@Composable
private fun RoomFilterUiPreview() {
    BonvoyTheme {
        RoomFilterUi.BuildUI(
            state = RoomFilterState(
                filterItems = listOf(
                    RoomFilterItem(
                        id = "A1",
                        label = "Hearing Accessible Room",
                        subheading = "Accessibility",
                        isChecked = true,
                    ),
                    RoomFilterItem(
                        id = "B4",
                        label = "2 Twin Beds",
                        subheading = "Bed",
                        isChecked = false,
                    ),
                    RoomFilterItem(
                        id = "C7",
                        label = "Feather free room",
                        subheading = "Room",
                        isChecked = true,
                    ),
                ),
            ),
            processIntent = {},
        )
    }
}
