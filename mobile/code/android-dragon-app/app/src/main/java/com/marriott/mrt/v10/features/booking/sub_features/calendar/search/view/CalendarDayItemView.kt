package com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.AutoSizeTextConstraint
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.ui.common.calendar_view.adapter_items.CalendarDayItem
import com.marriott.mrt.v10.ui.common.calendar_view.adapter_items.CalendarDayItemSelectedActions

@SuppressWarnings("LongMethod", "CyclomaticComplexMethod")
@Composable
fun CalendarDayItemView(item: CalendarDayItem, modifier: Modifier) {
    val dayState by item.viewState.observeAsState(item.buildInitialState())

    Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                    .size(44.dp)
                    .applyIf(dayState.enabled) {
                        clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                        ) {
                            (item.getItemActionCallback() as CalendarDayItemSelectedActions).dateSelected(
                                    item.currentCalendar
                            )
                        }
                    }
    ) {
        if (dayState.isSaturday) {
            VerticalDivider(
                    Modifier.align(Alignment.CenterStart),
                    color = colors.cardBorderDefault
            )
        }
        if (dayState.isSunday) {
            VerticalDivider(
                    Modifier.align(Alignment.CenterEnd),
                    color = colors.cardBorderDefault
            )
        }
        if (dayState.showDaySelectedCircle || dayState.showEndSelectedShadow || dayState.showStartSelectedShadow) {
            val widthFraction = if (dayState.showDaySelectedCircle) .5f else 1f
            val align = when {
                dayState.showEndSelectedShadow && dayState.showStartSelectedShadow -> Alignment.Center
                dayState.showStartSelectedShadow -> Alignment.CenterStart
                dayState.showEndSelectedShadow -> Alignment.CenterEnd
                else -> Alignment.Center
            }
            Box(
                    modifier = Modifier
                            .fillMaxWidth(widthFraction)
                            .fillMaxHeight()
                            .padding(vertical = 2.dp)
                            .background(
                                    color = colors.actionTertiary
                            )
                            .align(align)
            )
        }
        Box(
                modifier = Modifier
                        .fillMaxSize()
                        .applyIf(dayState.showDaySelectedCircle) {
                            background(color = colors.actionBackground, shape = CircleShape)
                        }
                        .align(Alignment.Center)
        )
        {
            val showHolidays =
                    dayState.holidayLabel != null && ((dayState.showDateOnly && dayState.shouldShowHolidayWhenOnlyDisplayingDate)
                            || (!dayState.showDateOnly && dayState.shouldShowHolidayWhenDisplayingDateAndPrice))

            if (showHolidays) {
                Text(
                        text = dayState.holidayLabel!!,
                        type = Text.Type.BODY,
                        textSize = Text.Size.XX_SMALL,
                        autoSizeTextConstraint = AutoSizeTextConstraint.Width(),
                        colorType = Text.ColorType.CUSTOM(
                                colorResource(
                                        if (dayState.showDaySelectedCircle)
                                            R.color.brand_action_reverse
                                        else
                                            dayState.holidayTextColor
                                )
                        ),
                        modifier = Modifier
                                .height(17.dp)
                                .align(Alignment.TopCenter)
                                .padding(top = 2.dp)

                )
            }
            else {
                Box(Modifier.height(17.dp)
                            .align(Alignment.TopCenter)
                            .padding(top = 2.dp))
            }

            Text(
                    text = dayState.dayLabel,
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.SMALL,
                    colorType = Text.ColorType.CUSTOM(colorResource(dayState.dateTextColor)),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center)
                            .height(18.dp)
            )

            if (dayState.isLoading && dayState.enabled) {
                SkeletonLoader(
                        modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = generalDimens.space_small)
                                .size(width = 28.dp, height = generalDimens.space_medium),
                        cornerRadius = generalDimens.border_radius_m
                )
            } else if (dayState.subText != null && !dayState.showDateOnly && !(dayState.showDaySelectedCircle && dayState.showStartSelectedShadow)) { // Hide price on end date
                Text(
                        text = dayState.subText!!,
                        type = Text.Type.BODY,
                        textSize = Text.Size.X_SMALL,
                        colorType = Text.ColorType.CUSTOM(colorResource(dayState.subTextColor)),
                        modifier = Modifier
                                .height(18.dp)
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 4.dp)

                )
            }
            else {
                Box(Modifier.height(18.dp)
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 4.dp))
            }
        }
    }
}