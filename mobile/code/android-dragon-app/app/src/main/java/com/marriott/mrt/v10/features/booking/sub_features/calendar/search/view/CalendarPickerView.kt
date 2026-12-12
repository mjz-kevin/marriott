package com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view_model.CalendarPickerViewModel
import com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view_model.CalendarSpacerItem
import com.marriott.mrt.v10.ui.common.calendar_view.adapter_items.CalendarDayItem
import com.marriott.mrt.v10.ui.common.calendar_view.adapter_items.CalendarMonthItem
import com.marriott.mrt.v10.ui.common.calendar_view.adapter_items.CalendarMonthTileActions
import com.marriott.mrt.v10.ui.common.calendar_view.adapter_items.CalendarMonthTitleItem

@SuppressWarnings("LongMethod")
@Composable
fun CalendarPickerView(viewModel: CalendarPickerViewModel, onDownwardDraggableChanged: (Boolean) -> Unit) {
    val state by viewModel.getCalendarPickerState().observeAsState(viewModel.buildInitialCalendarPickerState())
    val gridState = rememberLazyGridState()

    LaunchedEffect(state.scrollToPosition) {
        state.scrollToPosition?.let {
            gridState.animateScrollToItem(it)
        }
    }

    val downwardDraggable by remember {
        derivedStateOf {
            when {
                gridState.canScrollBackward -> false
                !gridState.isScrollInProgress -> true
                else -> null
            }
        }
    }
    downwardDraggable?.let { draggable ->
        LaunchedEffect(downwardDraggable) {
            onDownwardDraggableChanged(draggable)
        }
    }

    Column {
        WeekTitleBar(state.dayOfWeekLabels)

        // Show loading state
        if (!state.calendarReady) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = colors.skeletonBackground
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                state = gridState,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = generalDimens.space_xlarge)
            ) {
                items(
                    items = state.dateItems,
                    key = { item -> item.getItemId() },
                    span = { item ->
                        when (item) {
                            is CalendarMonthItem -> GridItemSpan(item.span)
                            else -> GridItemSpan(1)
                        }
                    }
                ) { item ->
                    when (item) {
                        is CalendarSpacerItem -> {
                            Spacer(Modifier.height(generalDimens.space_large))
                        }

                        is CalendarDayItem -> {
                            CalendarDayItemView(
                                item = item,
                                modifier = Modifier.aspectRatio(1f)
                            )
                        }

                        is CalendarMonthTitleItem -> {
                            MonthTitleItemView(item = item)
                        }

                        is CalendarMonthItem -> {
                            Spacer(Modifier.height(44.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekTitleBar(weekTitleTexts: List<String>) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(colors.contentBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge)
                .padding(top = generalDimens.space_medium, bottom = generalDimens.space_demi_large)
        ) {
            weekTitleTexts.take(7).forEach { title ->
                Text(
                    text = title,
                    type = Text.Type.OVERLINE,
                    textSize = Text.Size.MEDIUM,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Divider()
    }
}

@Composable
private fun MonthTitleItemView(
    item: CalendarMonthTitleItem
) {
    LaunchedEffect(item.label) {
        (item.getItemActionCallback() as CalendarMonthTileActions).onCalendarMonthTileVisible(
            item.label
        )
    }

    Column(Modifier.height(44.dp).fillMaxWidth(), verticalArrangement = Arrangement.SpaceEvenly) {
        Spacer(Modifier.weight(1f))
        Text(
            text = item.label,
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.SMALL,
            colorType = Text.ColorType.DEFAULT,
            textAlign = TextAlign.Start,
            modifier = Modifier
                .padding(vertical = 13.dp, horizontal = 8.dp)
                .testTag("monthTitle")
        )
        Spacer(Modifier.weight(1f))
    }
}